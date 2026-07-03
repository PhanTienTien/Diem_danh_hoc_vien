package com.tientien.tntt.service.impl;

import com.tientien.auth.entity.User;
import com.tientien.auth.repository.UserRepository;
import com.tientien.common.enums.Role;
import com.tientien.common.exception.BusinessException;
import com.tientien.common.exception.ErrorCode;
import com.tientien.common.response.ApiResponse;
import com.tientien.common.util.ValidatorUtil;
import com.tientien.tntt.dto.AttendanceRateDTO;
import com.tientien.tntt.dto.ClassAttendanceSummaryDTO;
import com.tientien.tntt.dto.ClassDTO;
import com.tientien.tntt.dto.CreateClassRequest;
import com.tientien.tntt.dto.UpdateClassRequest;
import com.tientien.tntt.entity.Attendance;
import com.tientien.tntt.entity.Attendance.AttendanceStatus;
import com.tientien.tntt.entity.Class;
import com.tientien.tntt.entity.Enrollment;
import com.tientien.tntt.entity.GLV;
import com.tientien.tntt.entity.Student;
import com.tientien.tntt.repository.AttendanceRepository;
import com.tientien.tntt.repository.ClassAttendanceSummaryRepository;
import com.tientien.tntt.repository.ClassRepository;
import com.tientien.tntt.repository.EnrollmentRepository;
import com.tientien.tntt.repository.GLVRepository;
import com.tientien.tntt.service.ClassService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ClassServiceImpl implements ClassService {

    private final ClassRepository classRepository;
    private final GLVRepository glvRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final AttendanceRepository attendanceRepository;
    private final ClassAttendanceSummaryRepository summaryRepository;
    private final UserRepository userRepository;
    
    // Manual log variable to bypass @Slf4 issue
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ClassServiceImpl.class);
    
    @Override
    @Transactional
    public ResponseEntity<ApiResponse<Class>> createClass(CreateClassRequest request, String createdBy) {
        try {
            validateCreateClassRequest(request);
            
            if (classRepository.findByClassNameAndAcademicYear(request.getClassName(), request.getAcademicYear()).isPresent()) {
                throw new BusinessException(ErrorCode.CLASS_ALREADY_EXISTS);
            }
            
            Class classEntity = Class.builder()
                    .className(request.getClassName())
                    .gradeLevel(request.getGradeLevel())
                    .academicYear(request.getAcademicYear())
                    .maxStudents(request.getMaxStudents())
                    .description(request.getDescription())
                    .leaderGlvId(resolveLeaderGlvId(request.getLeaderGlvId(), request.getLeaderGlvEmail()))
                    .createdBy(createdBy)
                    .build();
            
            Class savedClass = classRepository.save(classEntity);
            log.info("Class created: {} - {}", savedClass.getClassName(), savedClass.getAcademicYear());
            
            return ResponseEntity.ok()
                    .body(ApiResponse.success("Class created successfully", savedClass));
                    
        } catch (BusinessException e) {
            log.error("Business error while creating class: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage(), e.getMessage()));
        } catch (Exception e) {
            log.error("Unexpected error while creating class: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(ErrorCode.INTERNAL_SERVER_ERROR.getCode(), "Failed to create class"));
        }
    }
    
    @Override
    @Transactional
    public ResponseEntity<ApiResponse<Class>> updateClass(Long id, UpdateClassRequest request, String updatedBy) {
        try {
            Class classEntity = classRepository.findById(id)
                    .orElseThrow(() -> new BusinessException(ErrorCode.CLASS_NOT_FOUND));
            
            if (request.getClassName() != null) {
                classEntity.setClassName(request.getClassName());
            }
            if (request.getGradeLevel() != null) {
                classEntity.setGradeLevel(request.getGradeLevel());
            }
            if (request.getAcademicYear() != null) {
                classEntity.setAcademicYear(request.getAcademicYear());
            }
            if (request.getMaxStudents() != null) {
                classEntity.setMaxStudents(request.getMaxStudents());
            }
            if (request.getDescription() != null) {
                classEntity.setDescription(request.getDescription());
            }
            if (request.getLeaderGlvEmail() != null) {
                String email = request.getLeaderGlvEmail().trim();
                classEntity.setLeaderGlvId(email.isEmpty() ? null : resolveLeaderGlvIdFromEmail(email));
            } else if (request.getLeaderGlvId() != null) {
                classEntity.setLeaderGlvId(request.getLeaderGlvId());
            }
            
            Class updatedClass = classRepository.save(classEntity);
            log.info("Class updated: {} - {}", updatedClass.getClassName(), updatedClass.getAcademicYear());
            
            return ResponseEntity.ok()
                    .body(ApiResponse.success("Class updated successfully", updatedClass));
                    
        } catch (BusinessException e) {
            log.error("Business error while updating class: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage(), e.getMessage()));
        } catch (Exception e) {
            log.error("Unexpected error while updating class: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(ErrorCode.INTERNAL_SERVER_ERROR.getCode(), "Failed to update class"));
        }
    }
    
    @Override
    @Transactional
    public ResponseEntity<ApiResponse<String>> deleteClass(Long id) {
        try {
            Class classEntity = classRepository.findById(id)
                    .orElseThrow(() -> new BusinessException(ErrorCode.CLASS_NOT_FOUND));
            
            classRepository.delete(classEntity);
            log.info("Class deleted: {} - {}", classEntity.getClassName(), classEntity.getAcademicYear());
            
            return ResponseEntity.ok()
                    .body(ApiResponse.success("Class deleted successfully", "Class deleted"));
                    
        } catch (BusinessException e) {
            log.error("Business error while deleting class: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage(), e.getMessage()));
        } catch (Exception e) {
            log.error("Unexpected error while deleting class: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(ErrorCode.INTERNAL_SERVER_ERROR.getCode(), "Failed to delete class"));
        }
    }
    
    @Override
    public ResponseEntity<ApiResponse<ClassDTO>> getClassById(Long id) {
        try {
            Class classEntity = classRepository.findById(id)
                    .orElseThrow(() -> new BusinessException(ErrorCode.CLASS_NOT_FOUND));
            validateTeacherAccessToClass(classEntity);
            log.info("Fetched class: {} - {}", classEntity.getClassName(), classEntity.getAcademicYear());

            ClassDTO classDTO = convertToDTO(classEntity);
            return ResponseEntity.ok()
                    .body(ApiResponse.success("Class retrieved successfully", classDTO));

        } catch (BusinessException e) {
            log.error("Business error while fetching class: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage(), e.getMessage()));
        } catch (Exception e) {
            log.error("Unexpected error while fetching class: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(ErrorCode.INTERNAL_SERVER_ERROR.getCode(), "Failed to fetch class"));
        }
    }
    
    @Override
    public ResponseEntity<ApiResponse<Page<ClassDTO>>> searchClasses(String academicYear, Integer gradeLevel, String keyword, Pageable pageable) {
        try {
            User currentUser = getCurrentUser();
            Page<Class> classes;
            if (currentUser != null && currentUser.getRole() == Role.GLV) {
                Set<Long> managedClassIds = getManagedClassIds(currentUser);
                if (managedClassIds.isEmpty()) {
                    classes = Page.empty(pageable);
                } else {
                    List<Class> filteredClasses = classRepository.searchClasses(academicYear, gradeLevel, keyword, Pageable.unpaged())
                            .stream()
                            .filter(classEntity -> managedClassIds.contains(classEntity.getId()))
                            .collect(Collectors.toList());
                    int start = (int) pageable.getOffset();
                    int end = Math.min(start + pageable.getPageSize(), filteredClasses.size());
                    List<Class> pageContent = start >= filteredClasses.size() ? List.of() : filteredClasses.subList(start, end);
                    classes = new PageImpl<>(pageContent, pageable, filteredClasses.size());
                }
            } else {
                classes = classRepository.searchClasses(academicYear, gradeLevel, keyword, pageable);
            }
            Page<ClassDTO> classDTOs = classes.map(this::convertToDTO);
            log.info("Search completed with {} results", classDTOs.getTotalElements());

            return ResponseEntity.ok()
                    .body(ApiResponse.success("Class search completed successfully", classDTOs));

        } catch (Exception e) {
            log.error("Error while searching classes: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(ErrorCode.INTERNAL_SERVER_ERROR.getCode(), "Failed to search classes"));
        }
    }
    
    private void validateCreateClassRequest(CreateClassRequest request) {
        ValidatorUtil.validateNotBlank(request.getClassName(), "Class name");
        ValidatorUtil.validateNotBlank(request.getAcademicYear(), "Academic year");

        if (request.getGradeLevel() == null || request.getGradeLevel() < 1 || request.getGradeLevel() > 12) {
            throw new BusinessException(ErrorCode.INVALID_GRADE_LEVEL);
        }
    }

    private Long resolveLeaderGlvId(Long leaderGlvId, String leaderGlvEmail) {
        if (leaderGlvEmail != null && !leaderGlvEmail.trim().isEmpty()) {
            return resolveLeaderGlvIdFromEmail(leaderGlvEmail.trim());
        }
        return leaderGlvId;
    }

    private Long resolveLeaderGlvIdFromEmail(String email) {
        return glvRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessException(ErrorCode.GLV_NOT_FOUND))
                .getId();
    }

    private ClassDTO convertToDTO(Class classEntity) {
        ClassDTO.GlvInfoDTO leaderGlv = null;
        if (classEntity.getLeaderGlvId() != null) {
            GLV glv = glvRepository.findById(classEntity.getLeaderGlvId()).orElse(null);
            if (glv != null) {
                leaderGlv = ClassDTO.GlvInfoDTO.builder()
                        .id(glv.getId())
                        .christianName(glv.getChristianName())
                        .fullName(glv.getFullName())
                        .email(glv.getEmail())
                        .phoneNumber(glv.getPhoneNumber())
                        .build();
            }
        }

        return ClassDTO.builder()
                .id(classEntity.getId())
                .className(classEntity.getClassName())
                .academicYear(classEntity.getAcademicYear())
                .gradeLevel(classEntity.getGradeLevel())
                .teacherId(classEntity.getTeacherId())
                .maxStudents(classEntity.getMaxStudents())
                .description(classEntity.getDescription())
                .leaderGlvId(classEntity.getLeaderGlvId())
                .leaderGlv(leaderGlv)
                .build();
    }
    
    @Override
    public ResponseEntity<ApiResponse<ClassAttendanceSummaryDTO>> getClassAttendanceSummary(Long id, LocalDate startDate, LocalDate endDate) {
        try {
            Class classEntity = classRepository.findById(id)
                    .orElseThrow(() -> new BusinessException(ErrorCode.CLASS_NOT_FOUND));
            validateTeacherAccessToClass(classEntity);
            
            // Default to current month if dates not provided
            if (startDate == null) {
                startDate = LocalDate.now().withDayOfMonth(1);
            }
            if (endDate == null) {
                endDate = LocalDate.now().withDayOfMonth(LocalDate.now().lengthOfMonth());
            }
            
            // Get all students in the class for the academic year
            List<Enrollment> enrollments = enrollmentRepository.findByClassEntityIdAndAcademicYear(id, classEntity.getAcademicYear());
            List<Student> students = enrollments.stream()
                    .map(Enrollment::getStudent)
                    .filter(student -> !student.getIsDeleted())
                    .collect(Collectors.toList());
            
            // Calculate attendance summary for each student
            List<ClassAttendanceSummaryDTO.StudentAttendanceSummary> studentSummaries = new ArrayList<>();
            double totalAttendanceRate = 0.0;
            
            for (Student student : students) {
                long totalSessions = attendanceRepository.countTotalSessions(student.getId(), startDate, endDate);
                long attendedSessions = attendanceRepository.countAttendedSessions(student.getId(), startDate, endDate);
                double attendanceRate = totalSessions > 0 ? (attendedSessions * 100.0 / totalSessions) : 0.0;
                totalAttendanceRate += attendanceRate;
                
                ClassAttendanceSummaryDTO.StudentAttendanceSummary summary = 
                    ClassAttendanceSummaryDTO.StudentAttendanceSummary.builder()
                        .studentId(student.getId())
                        .studentCode(student.getStudentCode())
                        .fullName(student.getFullName())
                        .attendanceRate(Math.round(attendanceRate * 10.0) / 10.0)
                        .attendedSessions(attendedSessions)
                        .totalSessions(totalSessions)
                        .build();
                
                studentSummaries.add(summary);
            }
            
            // Calculate average attendance rate for the class
            double averageAttendanceRate = students.size() > 0 ? totalAttendanceRate / students.size() : 0.0;
            
            ClassAttendanceSummaryDTO dto = ClassAttendanceSummaryDTO.builder()
                    .classId(classEntity.getId())
                    .className(classEntity.getClassName())
                    .academicYear(classEntity.getAcademicYear())
                    .gradeLevel(classEntity.getGradeLevel())
                    .averageAttendanceRate(Math.round(averageAttendanceRate * 10.0) / 10.0)
                    .totalStudents((long) students.size())
                    .startDate(startDate)
                    .endDate(endDate)
                    .studentSummaries(studentSummaries)
                    .build();
            
            return ResponseEntity.ok(ApiResponse.success(dto));
            
        } catch (BusinessException e) {
            log.error("Business error while fetching class attendance summary: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage(), e.getMessage()));
        } catch (Exception e) {
            log.error("Error while fetching class attendance summary: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(ErrorCode.INTERNAL_SERVER_ERROR.getCode(), "Failed to fetch class attendance summary"));
        }
    }

    @Override
    public ResponseEntity<ApiResponse<List<ClassDTO>>> getClassesWithoutAttendanceForToday() {
        try {
            LocalDate today = LocalDate.now();

            User currentUser = getCurrentUser();
            List<Class> allClasses;
            if (currentUser != null && currentUser.getRole() == Role.GLV) {
                Set<Long> managedClassIds = getManagedClassIds(currentUser);
                allClasses = managedClassIds.isEmpty()
                        ? List.of()
                        : classRepository.findAll().stream()
                                .filter(classEntity -> managedClassIds.contains(classEntity.getId()))
                                .collect(Collectors.toList());
            } else {
                allClasses = classRepository.findAll();
            }

            // Filter classes that don't have attendance summary for today
            List<ClassDTO> classesWithoutAttendance = allClasses.stream()
                    .filter(classEntity -> {
                        // Check if there's no attendance summary for this class today
                        return summaryRepository.findByClassEntityIdAndAttendanceDate(classEntity.getId(), today).isEmpty();
                    })
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());

            log.info("Found {} classes without attendance for today", classesWithoutAttendance.size());

            return ResponseEntity.ok()
                    .body(ApiResponse.success("Classes without attendance retrieved successfully", classesWithoutAttendance));

        } catch (Exception e) {
            log.error("Error while fetching classes without attendance: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(ErrorCode.INTERNAL_SERVER_ERROR.getCode(), "Failed to fetch classes without attendance"));
        }
    }

    @Override
    @Transactional
    public ResponseEntity<ApiResponse<GLV>> assignGlvToClass(Long classId, Long glvId, String updatedBy) {
        try {
            Class classEntity = classRepository.findById(classId)
                    .orElseThrow(() -> new BusinessException(ErrorCode.CLASS_NOT_FOUND));
            GLV glv = glvRepository.findById(glvId)
                    .orElseThrow(() -> new BusinessException(ErrorCode.GLV_NOT_FOUND));

            glv.setResponsibleClass(classEntity.getClassName());
            GLV saved = glvRepository.save(glv);
            log.info("GLV {} assigned to class {}", saved.getEmail(), classEntity.getClassName());

            return ResponseEntity.ok()
                    .body(ApiResponse.success("GLV assigned to class successfully", saved));

        } catch (BusinessException e) {
            log.error("Business error while assigning GLV to class: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage(), e.getMessage()));
        } catch (Exception e) {
            log.error("Unexpected error while assigning GLV to class: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(ErrorCode.INTERNAL_SERVER_ERROR.getCode(), "Failed to assign GLV to class"));
        }
    }

    @Override
    @Transactional
    public ResponseEntity<ApiResponse<String>> removeGlvFromClass(Long classId, Long glvId, String updatedBy) {
        try {
            classRepository.findById(classId)
                    .orElseThrow(() -> new BusinessException(ErrorCode.CLASS_NOT_FOUND));
            GLV glv = glvRepository.findById(glvId)
                    .orElseThrow(() -> new BusinessException(ErrorCode.GLV_NOT_FOUND));

            glv.setResponsibleClass(null);
            glvRepository.save(glv);
            log.info("GLV {} removed from class assignment", glv.getEmail());

            return ResponseEntity.ok()
                    .body(ApiResponse.success("GLV removed from class successfully", "OK"));

        } catch (BusinessException e) {
            log.error("Business error while removing GLV from class: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage(), e.getMessage()));
        } catch (Exception e) {
            log.error("Unexpected error while removing GLV from class: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(ErrorCode.INTERNAL_SERVER_ERROR.getCode(), "Failed to remove GLV from class"));
        }
    }

    private User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getName() == null) {
            return null;
        }
        return userRepository.findByUsername(authentication.getName()).orElse(null);
    }

    private void validateTeacherAccessToClass(Class classEntity) {
        User currentUser = getCurrentUser();
        if (currentUser != null && currentUser.getRole() == Role.GLV &&
                !getManagedClassIds(currentUser).contains(classEntity.getId())) {
            throw new BusinessException(ErrorCode.INSUFFICIENT_PERMISSIONS, "GLV can only access assigned classes");
        }
    }

    private Set<Long> getManagedClassIds(User currentUser) {
        Set<Long> managedClassIds = new HashSet<>();
        managedClassIds.addAll(classRepository.findByTeacherId(currentUser.getId()).stream()
                .map(Class::getId)
                .collect(Collectors.toSet()));

        glvRepository.findByEmail(currentUser.getEmail())
                .map(GLV::getResponsibleClass)
                .filter(className -> className != null && !className.isBlank())
                .ifPresent(className -> managedClassIds.addAll(
                        classRepository.findByClassName(className).stream()
                                .map(Class::getId)
                                .collect(Collectors.toSet())
                ));

        return managedClassIds;
    }
}
