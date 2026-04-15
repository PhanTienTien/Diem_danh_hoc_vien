package com.tientien.tntt.service.impl;

import com.tientien.common.enums.StudentStatus;
import com.tientien.common.exception.BusinessException;
import com.tientien.common.exception.ErrorCode;
import com.tientien.common.response.ApiResponse;
import com.tientien.common.util.ValidatorUtil;
import com.tientien.tntt.dto.CreateStudentRequest;
import com.tientien.tntt.dto.UpdateStudentRequest;
import com.tientien.tntt.entity.Student;
import com.tientien.tntt.repository.StudentRepository;
import com.tientien.tntt.service.StudentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class StudentServiceImpl implements StudentService {
    
    private final StudentRepository studentRepository;
    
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
                    .parentEmail(request.getParentEmail())
                    .address(request.getAddress())
                    .status(StudentStatus.ACTIVE)
                    .joinDate(LocalDate.now())
                    .createdBy(createdBy)
                    .build();
            
            Student savedStudent = studentRepository.save(student);
            log.info("Student created: {} with code: {}", savedStudent.getFullName(), savedStudent.getStudentCode());
            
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
            if (request.getParentEmail() != null) {
                student.setParentEmail(request.getParentEmail());
            }
            if (request.getAddress() != null) {
                student.setAddress(request.getAddress());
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
    public ResponseEntity<ApiResponse<Page<Student>>> getStudents(StudentStatus status, Pageable pageable) {
        try {
            Page<Student> students;
            if (status != null) {
                students = studentRepository.findByStatus(status, pageable);
            } else {
                students = studentRepository.findAll(pageable);
            }
            log.info("Fetched {} students", students.getTotalElements());
            
            return ResponseEntity.ok()
                    .body(ApiResponse.success("Students retrieved successfully", students));
                    
        } catch (Exception e) {
            log.error("Error while fetching students: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(ErrorCode.INTERNAL_SERVER_ERROR.getCode(), "Failed to fetch students"));
        }
    }
    
    @Override
    public ResponseEntity<ApiResponse<Page<Student>>> searchStudents(String keyword, StudentStatus status, Pageable pageable) {
        try {
            Page<Student> students = studentRepository.searchStudents(keyword, status, pageable);
            log.info("Search completed with {} results", students.getTotalElements());
            
            return ResponseEntity.ok()
                    .body(ApiResponse.success("Student search completed successfully", students));
                    
        } catch (Exception e) {
            log.error("Error while searching students: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(ErrorCode.INTERNAL_SERVER_ERROR.getCode(), "Failed to search students"));
        }
    }
    
    private void validateCreateStudentRequest(CreateStudentRequest request) {
        ValidatorUtil.validateNotBlank(request.getFullName(), "Full name");
        ValidatorUtil.validateNotBlank(request.getParentPhone(), "Parent phone");
        
        if (request.getParentEmail() != null && !request.getParentEmail().isEmpty()) {
            ValidatorUtil.validateEmail(request.getParentEmail());
        }
        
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
}
