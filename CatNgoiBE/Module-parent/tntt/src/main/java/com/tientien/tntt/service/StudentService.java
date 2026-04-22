package com.tientien.tntt.service;

import com.tientien.common.response.ApiResponse;
import com.tientien.tntt.dto.AttendanceRateDTO;
import com.tientien.tntt.dto.CreateStudentRequest;
import com.tientien.tntt.dto.StudentDTO;
import com.tientien.tntt.dto.UpdateStudentRequest;
import com.tientien.tntt.entity.Student;
import com.tientien.common.enums.StudentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.List;

public interface StudentService {
    
    ResponseEntity<ApiResponse<Student>> createStudent(CreateStudentRequest request, String createdBy);
    
    ResponseEntity<ApiResponse<Student>> updateStudent(Long id, UpdateStudentRequest request, String updatedBy);
    
    ResponseEntity<ApiResponse<String>> deleteStudent(Long id);
    
    ResponseEntity<ApiResponse<Student>> getStudentById(Long id);
    
    ResponseEntity<ApiResponse<Student>> getStudentByCode(String studentCode);
    
    ResponseEntity<ApiResponse<Student>> getStudentByQrCode(String qrCode);
    
    ResponseEntity<ApiResponse<Page<StudentDTO>>> getStudents(StudentStatus status, Pageable pageable);

    ResponseEntity<ApiResponse<Page<StudentDTO>>> searchStudents(String keyword, StudentStatus status, Pageable pageable);
    
    ResponseEntity<ApiResponse<List<StudentDTO>>> getStudentsByClass(Long classId, String academicYear);
    
    ResponseEntity<ApiResponse<AttendanceRateDTO>> getStudentAttendanceRate(Long id, LocalDate startDate, LocalDate endDate);
}
