package com.tientien.tntt.service;

import com.tientien.common.response.ApiResponse;
import com.tientien.tntt.dto.ClassAttendanceSummaryDTO;
import com.tientien.tntt.dto.ClassDTO;
import com.tientien.tntt.dto.CreateClassRequest;
import com.tientien.tntt.dto.UpdateClassRequest;
import com.tientien.tntt.entity.Class;
import com.tientien.tntt.entity.GLV;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.List;

public interface ClassService {
    
    ResponseEntity<ApiResponse<Class>> createClass(CreateClassRequest request, String createdBy);
    
    ResponseEntity<ApiResponse<Class>> updateClass(Long id, UpdateClassRequest request, String updatedBy);
    
    ResponseEntity<ApiResponse<String>> deleteClass(Long id);
    
    ResponseEntity<ApiResponse<ClassDTO>> getClassById(Long id);

    ResponseEntity<ApiResponse<Page<ClassDTO>>> searchClasses(String academicYear, Integer gradeLevel, String keyword, Pageable pageable);
    
    ResponseEntity<ApiResponse<ClassAttendanceSummaryDTO>> getClassAttendanceSummary(Long id, LocalDate startDate, LocalDate endDate);

    ResponseEntity<ApiResponse<List<ClassDTO>>> getClassesWithoutAttendanceForToday();

    ResponseEntity<ApiResponse<GLV>> assignGlvToClass(Long classId, Long glvId, String updatedBy);

    ResponseEntity<ApiResponse<String>> removeGlvFromClass(Long classId, Long glvId, String updatedBy);
}
