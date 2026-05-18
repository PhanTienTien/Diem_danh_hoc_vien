package com.tientien.tntt.controller;

import com.tientien.common.response.ApiResponse;
import com.tientien.common.enums.StudentStatus;
import com.tientien.tntt.dto.AttendanceRateDTO;
import com.tientien.tntt.dto.CreateStudentRequest;
import com.tientien.tntt.dto.StudentDTO;
import com.tientien.tntt.dto.UpdateStudentRequest;
import com.tientien.tntt.entity.Student;
import com.tientien.tntt.service.StudentService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@Slf4j
@Validated
@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
public class StudentController {
    
    private final StudentService studentService;
    
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'GLV')")
    public ResponseEntity<ApiResponse<Student>> createStudent(@Valid @RequestBody CreateStudentRequest request) {
        return studentService.createStudent(request, getCurrentUsername());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Student>> getStudent(@PathVariable Long id) {
        return studentService.getStudentById(id);
    }
    
    @GetMapping("/code/{studentCode}")
    public ResponseEntity<ApiResponse<Student>> getStudentByCode(@PathVariable String studentCode) {
        return studentService.getStudentByCode(studentCode);
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'GLV')")
    public ResponseEntity<ApiResponse<Student>> updateStudent(@PathVariable Long id, 
                                                             @Valid @RequestBody UpdateStudentRequest request) {
        return studentService.updateStudent(id, request, getCurrentUsername());
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<String>> deleteStudent(@PathVariable Long id) {
        return studentService.deleteStudent(id);
    }
    
    @GetMapping
    public ResponseEntity<ApiResponse<Page<StudentDTO>>> getStudents(
            @RequestParam(required = false) StudentStatus status,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        return studentService.getStudents(status, pageable);
    }
    
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<Page<StudentDTO>>> searchStudents(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) StudentStatus status,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        return studentService.searchStudents(keyword, status, pageable);
    }
    
    @GetMapping("/class/{classId}")
    public ResponseEntity<ApiResponse<java.util.List<StudentDTO>>> getStudentsByClass(
            @PathVariable Long classId,
            @RequestParam(required = false) String academicYear) {
        return studentService.getStudentsByClass(classId, academicYear);
    }
    
    @GetMapping("/{id}/attendance-rate")
    public ResponseEntity<ApiResponse<AttendanceRateDTO>> getStudentAttendanceRate(
            @PathVariable Long id,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return studentService.getStudentAttendanceRate(id, startDate, endDate);
    }
    
    private String getCurrentUsername() {
        org.springframework.security.core.Authentication authentication = 
            org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null) {
            return authentication.getName();
        }
        return "system";
    }
}
