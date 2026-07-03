package com.tientien.tntt.service.impl;

import com.tientien.auth.entity.User;
import com.tientien.auth.repository.UserRepository;
import com.tientien.common.enums.Role;
import com.tientien.common.enums.StudentStatus;
import com.tientien.common.exception.BusinessException;
import com.tientien.common.exception.ErrorCode;
import com.tientien.common.response.ApiResponse;
import com.tientien.common.util.ValidatorUtil;
import com.tientien.tntt.dto.AttendanceRateDTO;
import com.tientien.tntt.dto.CreateStudentRequest;
import com.tientien.tntt.dto.StudentDTO;
import com.tientien.tntt.dto.UpdateStudentRequest;
import com.tientien.tntt.entity.Attendance;
import com.tientien.tntt.entity.Attendance.AttendanceStatus;
import com.tientien.tntt.entity.Class;
import com.tientien.tntt.entity.Enrollment;
import com.tientien.tntt.entity.GLV;
import com.tientien.tntt.entity.Student;
import com.tientien.tntt.repository.AttendanceRepository;
import com.tientien.tntt.repository.ClassRepository;
import com.tientien.tntt.repository.EnrollmentRepository;
import com.tientien.tntt.repository.GLVRepository;
import com.tientien.tntt.repository.StudentRepository;
import com.tientien.tntt.service.StudentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StudentServiceImpl implements StudentService {
    
    private final StudentRepository studentRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final ClassRepository classRepository;
    private final AttendanceRepository attendanceRepository;
    private final GLVRepository glvRepository;
    private final UserRepository userRepository;
    
    // Manual log variable to bypass @Slf4 issue
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(StudentServiceImpl.class);
    
    @Override
    @Transactional
    public ResponseEntity<ApiResponse<Student>> createStudent(CreateStudentRequest request, String createdBy) {
        try {
            validateCreateStudentRequest(request);

            // Check if student code already exists
            if (studentRepository.existsByStudentCode(request.getStudentCode())) {
                throw new BusinessException(ErrorCode.STUDENT_CODE_EXISTS, "Student code already exists: " + request.getStudentCode());
            }

            String qrCode = generateQrCode();

            Student student = Student.builder()
                    .studentCode(request.getStudentCode())
                    .qrCode(qrCode)
                    .christianName(request.getChristianName())
                    .fullName(request.getFullName())
                    .dateOfBirth(request.getDateOfBirth())
                    .parentPhone(request.getParentPhone())
                    .status(StudentStatus.ACTIVE)
                    .joinDate(LocalDate.now())
                    .createdBy(createdBy)
                    .build();
            
            Student savedStudent = studentRepository.save(student);
            log.info("Student created: {} with code: {}", savedStudent.getFullName(), savedStudent.getStudentCode());
            
            // Create enrollment if classId is provided
            if (request.getClassId() != null) {
                Class classEntity = classRepository.findById(request.getClassId())
                        .orElseThrow(() -> new BusinessException(ErrorCode.CLASS_NOT_FOUND, "Class not found"));
                validateTeacherAccessToClass(classEntity);
                
                String academicYear = request.getAcademicYear();
                if (academicYear == null || academicYear.isEmpty()) {
                    academicYear = LocalDate.now().getYear() + "-" + (LocalDate.now().getYear() + 1);
                }
                
                Enrollment enrollment = Enrollment.builder()
                        .student(savedStudent)
                        .classEntity(classEntity)
                        .academicYear(academicYear)
                        .enrollDate(LocalDate.now().atStartOfDay())
                        .createdBy(createdBy)
                        .build();
                
                enrollmentRepository.save(enrollment);
                log.info("Student {} enrolled in class {} for year {}", 
                        savedStudent.getFullName(), classEntity.getClassName(), academicYear);
            }
            
            return ResponseEntity.ok()
                    .body(ApiResponse.success("Student created successfully", savedStudent));
                    
        } catch (BusinessException e) {
            log.error("Business error while creating student: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage(), e.getMessage()));
        } catch (Exception e) {
            log.error("Unexpected error while creating student: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(ErrorCode.INTERNAL_SERVER_ERROR.getCode(), "Failed to create student"));
        }
    }
    
    @Override
    @Transactional
    public ResponseEntity<ApiResponse<Student>> updateStudent(Long id, UpdateStudentRequest request, String updatedBy) {
        try {
            Student student = studentRepository.findById(id)
                    .orElseThrow(() -> new BusinessException(ErrorCode.STUDENT_NOT_FOUND));
            validateTeacherAccessToStudent(student.getId());
            
            if (request.getStudentCode() != null) {
                // Check if new student code is different and not already used by another student
                if (!student.getStudentCode().equals(request.getStudentCode()) &&
                    studentRepository.existsByStudentCode(request.getStudentCode())) {
                    throw new BusinessException(ErrorCode.STUDENT_CODE_EXISTS, "Student code already exists: " + request.getStudentCode());
                }
                student.setStudentCode(request.getStudentCode());
            }
            if (request.getChristianName() != null) {
                student.setChristianName(request.getChristianName());
            }
            if (request.getFullName() != null) {
                student.setFullName(request.getFullName());
            }
            if (request.getDateOfBirth() != null) {
                student.setDateOfBirth(request.getDateOfBirth());
            }
            if (request.getParentPhone() != null) {
                student.setParentPhone(request.getParentPhone());
            }
            if (request.getStatus() != null) {
                student.setStatus(request.getStatus());
            }
            
            Student updatedStudent = studentRepository.save(student);
            log.info("Student updated: {}", updatedStudent.getStudentCode());
            
            return ResponseEntity.ok()
                    .body(ApiResponse.success("Student updated successfully", updatedStudent));
                    
        } catch (BusinessException e) {
            log.error("Business error while updating student: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage(), e.getMessage()));
        } catch (Exception e) {
            log.error("Unexpected error while updating student: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(ErrorCode.INTERNAL_SERVER_ERROR.getCode(), "Failed to update student"));
        }
    }
    
    @Override
    @Transactional
    public ResponseEntity<ApiResponse<String>> deleteStudent(Long id) {
        try {
            Student student = studentRepository.findById(id)
                    .orElseThrow(() -> new BusinessException(ErrorCode.STUDENT_NOT_FOUND));
            
            if (student.getStatus() == StudentStatus.ACTIVE) {
                student.setStatus(StudentStatus.INACTIVE);
                studentRepository.save(student);
                log.info("Student deactivated: {}", student.getStudentCode());
            }
            
            return ResponseEntity.ok()
                    .body(ApiResponse.success("Student deleted successfully"));
                    
        } catch (BusinessException e) {
            log.error("Business error while deleting student: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage(), e.getMessage()));
        } catch (Exception e) {
            log.error("Unexpected error while deleting student: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(ErrorCode.INTERNAL_SERVER_ERROR.getCode(), "Failed to delete student"));
        }
    }
    
    @Override
    public ResponseEntity<ApiResponse<Student>> getStudentById(Long id) {
        try {
            Student student = studentRepository.findById(id)
                    .orElseThrow(() -> new BusinessException(ErrorCode.STUDENT_NOT_FOUND));
            validateTeacherAccessToStudent(student.getId());
            log.info("Fetched student: {}", student.getStudentCode());
            
            return ResponseEntity.ok()
                    .body(ApiResponse.success("Student retrieved successfully", student));
                    
        } catch (BusinessException e) {
            log.error("Business error while fetching student: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage(), e.getMessage()));
        } catch (Exception e) {
            log.error("Unexpected error while fetching student: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(ErrorCode.INTERNAL_SERVER_ERROR.getCode(), "Failed to fetch student"));
        }
    }
    
    @Override
    public ResponseEntity<ApiResponse<Student>> getStudentByCode(String studentCode) {
        try {
            Student student = studentRepository.findByStudentCode(studentCode)
                    .orElseThrow(() -> new BusinessException(ErrorCode.STUDENT_NOT_FOUND));
            validateTeacherAccessToStudent(student.getId());
            log.info("Fetched student by code: {}", student.getStudentCode());
            
            return ResponseEntity.ok()
                    .body(ApiResponse.success("Student retrieved successfully", student));
                    
        } catch (BusinessException e) {
            log.error("Business error while fetching student by code: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage(), e.getMessage()));
        } catch (Exception e) {
            log.error("Unexpected error while fetching student by code: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(ErrorCode.INTERNAL_SERVER_ERROR.getCode(), "Failed to fetch student by code"));
        }
    }
    
    @Override
    public ResponseEntity<ApiResponse<Student>> getStudentByQrCode(String qrCode) {
        try {
            Student student = studentRepository.findByQrCode(qrCode)
                    .orElseThrow(() -> new BusinessException(ErrorCode.QR_CODE_INVALID));
            validateTeacherAccessToStudent(student.getId());
            log.info("Fetched student by QR code: {}", student.getStudentCode());
            
            return ResponseEntity.ok()
                    .body(ApiResponse.success("Student retrieved successfully", student));
                    
        } catch (BusinessException e) {
            log.error("Business error while fetching student by QR code: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage(), e.getMessage()));
        } catch (Exception e) {
            log.error("Unexpected error while fetching student by QR code: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(ErrorCode.INTERNAL_SERVER_ERROR.getCode(), "Failed to fetch student by QR code"));
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public ResponseEntity<ApiResponse<Page<StudentDTO>>> getStudents(StudentStatus status, Pageable pageable) {
        try {
            User currentUser = getCurrentUser();
            Page<Student> students;
            if (currentUser != null && currentUser.getRole() == Role.GLV) {
                Set<Long> managedClassIds = getManagedClassIds(currentUser);
                students = managedClassIds.isEmpty()
                        ? Page.empty(pageable)
                        : studentRepository.findByClassIdsAndStatus(managedClassIds, status, pageable);
            } else if (status != null) {
                students = studentRepository.findByStatus(status, pageable);
            } else {
                students = studentRepository.findAll(pageable);
            }
            
            Page<StudentDTO> studentDTOs = mapPageToDTO(students);
            log.info("Fetched {} students", studentDTOs.getTotalElements());

            return ResponseEntity.ok()
                    .body(ApiResponse.success("Students retrieved successfully", studentDTOs));

        } catch (Exception e) {
            log.error("Error while fetching students: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(ErrorCode.INTERNAL_SERVER_ERROR.getCode(), "Failed to fetch students"));
        }
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseEntity<ApiResponse<Page<StudentDTO>>> searchStudents(String keyword, StudentStatus status, Pageable pageable) {
        try {
            User currentUser = getCurrentUser();
            Page<Student> students;
            if (currentUser != null && currentUser.getRole() == Role.GLV) {
                Set<Long> managedClassIds = getManagedClassIds(currentUser);
                students = managedClassIds.isEmpty()
                        ? Page.empty(pageable)
                        : studentRepository.searchStudentsByClassIds(managedClassIds, keyword, status, pageable);
            } else {
                students = studentRepository.searchStudents(keyword, status, pageable);
            }
            Page<StudentDTO> studentDTOs = mapPageToDTO(students);
            log.info("Search completed with {} results", studentDTOs.getTotalElements());
            
            return ResponseEntity.ok()
                    .body(ApiResponse.success("Student search completed successfully", studentDTOs));
                    
        } catch (Exception e) {
            log.error("Error while searching students: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(ErrorCode.INTERNAL_SERVER_ERROR.getCode(), "Failed to search students"));
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public ResponseEntity<ApiResponse<List<StudentDTO>>> getStudentsByClass(Long classId, String academicYear) {
        try {
            Class classEntity = classRepository.findById(classId)
                    .orElseThrow(() -> new BusinessException(ErrorCode.CLASS_NOT_FOUND));
            validateTeacherAccessToClass(classEntity);

            List<Enrollment> enrollments;
            if (academicYear != null && !academicYear.isEmpty()) {
                enrollments = enrollmentRepository.findByClassEntityIdAndAcademicYear(classId, academicYear);
            } else {
                enrollments = enrollmentRepository.findByClassEntityId(classId);
            }

            List<StudentDTO> students = enrollments.stream()
                    .map(Enrollment::getStudent)
                    .filter(student -> !student.getIsDeleted())
                    .map(this::convertToDTO)
                    .collect(Collectors.toList());

            log.info("Fetched {} students for class {}", students.size(), classId);

            return ResponseEntity.ok()
                    .body(ApiResponse.success("Students retrieved successfully", students));

        } catch (BusinessException e) {
            log.error("Business error while fetching students by class: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage(), e.getMessage()));
        } catch (Exception e) {
            log.error("Error while fetching students by class: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(ErrorCode.INTERNAL_SERVER_ERROR.getCode(), "Failed to fetch students by class"));
        }
    }
    
    private void validateCreateStudentRequest(CreateStudentRequest request) {
        ValidatorUtil.validateNotBlank(request.getFullName(), "Full name");
        ValidatorUtil.validateNotBlank(request.getParentPhone(), "Parent phone");
        
        if (request.getDateOfBirth() != null && request.getDateOfBirth().isAfter(LocalDate.now())) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "Date of birth cannot be in the future");
        }
    }
    
    private String generateStudentCode() {
        String prefix = "STU";
        String datePart = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String randomPart = String.format("%04d", (int) (Math.random() * 10000));
        String studentCode = prefix + datePart + randomPart;
        
        while (studentRepository.existsByStudentCode(studentCode)) {
            randomPart = String.format("%04d", (int) (Math.random() * 10000));
            studentCode = prefix + datePart + randomPart;
        }
        
        return studentCode;
    }
    
    private String generateQrCode() {
        String qrCode;
        do {
            qrCode = UUID.randomUUID().toString().replace("-", "").toUpperCase();
        } while (studentRepository.existsByQrCode(qrCode));
        
        return qrCode;
    }
    
    /** Batch-loads enrollments for all students in a page to avoid N+1 queries. */
    private Page<StudentDTO> mapPageToDTO(Page<Student> page) {
        List<Long> ids = page.getContent().stream().map(Student::getId).collect(Collectors.toList());
        Map<Long, Enrollment> latestEnrollmentByStudent = ids.isEmpty()
                ? new HashMap<>()
                : enrollmentRepository.findByStudentIdIn(ids).stream()
                        .collect(Collectors.toMap(
                                e -> e.getStudent().getId(),
                                e -> e,
                                (existing, next) -> existing.getEnrollDate().isAfter(next.getEnrollDate()) ? existing : next
                        ));
        return page.map(student -> convertToDTOWithEnrollment(student, latestEnrollmentByStudent.get(student.getId())));
    }

    private StudentDTO convertToDTOWithEnrollment(Student student, Enrollment enrollment) {
        StudentDTO.ClassInfoDTO classInfo = null;
        if (enrollment != null && enrollment.getClassEntity() != null) {
            Class cls = enrollment.getClassEntity();
            classInfo = StudentDTO.ClassInfoDTO.builder()
                    .id(cls.getId())
                    .className(cls.getClassName())
                    .academicYear(enrollment.getAcademicYear())
                    .build();
        }
        return StudentDTO.builder()
                .id(student.getId())
                .studentCode(student.getStudentCode())
                .qrCode(student.getQrCode())
                .christianName(student.getChristianName())
                .fullName(student.getFullName())
                .dateOfBirth(student.getDateOfBirth())
                .parentPhone(student.getParentPhone())
                .status(student.getStatus())
                .joinDate(student.getJoinDate())
                .classInfo(classInfo)
                .build();
    }

    private StudentDTO convertToDTO(Student student) {
        List<Enrollment> enrollments = enrollmentRepository.findByStudentId(student.getId());
        Enrollment enrollment = enrollments.stream()
                .max(Comparator.comparing(Enrollment::getEnrollDate))
                .orElse(null);
        return convertToDTOWithEnrollment(student, enrollment);
    }
    
    @Override
    public ResponseEntity<ApiResponse<AttendanceRateDTO>> getStudentAttendanceRate(Long id, LocalDate startDate, LocalDate endDate) {
        try {
            Student student = studentRepository.findById(id)
                    .orElseThrow(() -> new BusinessException(ErrorCode.STUDENT_NOT_FOUND));
            validateTeacherAccessToStudent(student.getId());
            
            // Default to current month if dates not provided
            if (startDate == null) {
                startDate = LocalDate.now().withDayOfMonth(1);
            }
            if (endDate == null) {
                endDate = LocalDate.now().withDayOfMonth(LocalDate.now().lengthOfMonth());
            }
            
            long totalSessions = attendanceRepository.countTotalSessions(id, startDate, endDate);
            long attendedSessions = attendanceRepository.countAttendedSessions(id, startDate, endDate);
            long absentSessions = attendanceRepository.countAttendanceByStatus(id, AttendanceStatus.ABSENT, startDate, endDate);
            long lateSessions = attendanceRepository.countAttendanceByStatus(id, AttendanceStatus.LATE, startDate, endDate);
            long excusedSessions = attendanceRepository.countAttendanceByStatus(id, AttendanceStatus.EXCUSED, startDate, endDate);
            
            double attendanceRate = totalSessions > 0 ? (attendedSessions * 100.0 / totalSessions) : 0.0;
            
            AttendanceRateDTO dto = AttendanceRateDTO.builder()
                    .studentId(student.getId())
                    .studentCode(student.getStudentCode())
                    .fullName(student.getFullName())
                    .attendanceRate(Math.round(attendanceRate * 10.0) / 10.0)
                    .totalSessions(totalSessions)
                    .attendedSessions(attendedSessions)
                    .absentSessions(absentSessions)
                    .lateSessions(lateSessions)
                    .excusedSessions(excusedSessions)
                    .startDate(startDate)
                    .endDate(endDate)
                    .build();
            
            return ResponseEntity.ok(ApiResponse.success(dto));
            
        } catch (BusinessException e) {
            log.error("Business error while fetching attendance rate: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage(), e.getMessage()));
        } catch (Exception e) {
            log.error("Error while fetching attendance rate: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(ErrorCode.INTERNAL_SERVER_ERROR.getCode(), "Failed to fetch attendance rate"));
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
            throw new BusinessException(ErrorCode.INSUFFICIENT_PERMISSIONS, "GLV can only manage students in assigned classes");
        }
    }

    private void validateTeacherAccessToStudent(Long studentId) {
        User currentUser = getCurrentUser();
        if (currentUser != null && currentUser.getRole() == Role.GLV &&
                !enrollmentRepository.existsByStudentIdAndClassIds(studentId, getManagedClassIds(currentUser))) {
            throw new BusinessException(ErrorCode.INSUFFICIENT_PERMISSIONS, "GLV can only manage students in assigned classes");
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
