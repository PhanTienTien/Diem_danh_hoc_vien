package com.tientien.tntt.controller;

import com.tientien.common.response.ApiResponse;
import com.tientien.tntt.dto.ClassAttendanceSummaryDTO;
import com.tientien.tntt.dto.ClassDTO;
import com.tientien.tntt.dto.CreateClassRequest;
import com.tientien.tntt.dto.UpdateClassRequest;
import com.tientien.tntt.entity.Class;
import com.tientien.tntt.entity.GLV;
import com.tientien.tntt.service.ClassService;
import com.tientien.tntt.service.GLVService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Validated
@RestController
@RequestMapping("/api/classes")
@RequiredArgsConstructor
public class ClassController {
    
    private final ClassService classService;
    private final GLVService glvService;
    
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'GLV')")
    public ResponseEntity<ApiResponse<Class>> createClass(@Valid @RequestBody CreateClassRequest request) {
        return classService.createClass(request, getCurrentUsername());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ClassDTO>> getClass(@PathVariable Long id) {
        return classService.getClassById(id);
    }
    
    @GetMapping("/{id}/glv")
    @PreAuthorize("hasAnyRole('ADMIN', 'GLV', 'USER')")
    public ResponseEntity<ApiResponse<List<GLV>>> getClassGLVs(@PathVariable Long id) {
        ResponseEntity<ApiResponse<ClassDTO>> classResponse = classService.getClassById(id);
        if (classResponse.getStatusCode().is2xxSuccessful() && classResponse.getBody().getData() != null) {
            String className = classResponse.getBody().getData().getClassName();
            return glvService.getGLVsByClass(className);
        }
        return ResponseEntity.badRequest()
                .body(ApiResponse.error("Class not found", "Class not found"));
    }

    @GetMapping("/{id}/leader")
    @PreAuthorize("hasAnyRole('ADMIN', 'GLV', 'USER')")
    public ResponseEntity<ApiResponse<GLV>> getClassLeader(@PathVariable Long id) {
        ResponseEntity<ApiResponse<ClassDTO>> classResponse = classService.getClassById(id);
        if (classResponse.getStatusCode().is2xxSuccessful() && classResponse.getBody().getData() != null) {
            String className = classResponse.getBody().getData().getClassName();
            return glvService.getLeaderByClass(className);
        }
        return ResponseEntity.badRequest()
                .body(ApiResponse.error("Class not found", "Class not found"));
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'GLV')")
    public ResponseEntity<ApiResponse<Class>> updateClass(@PathVariable Long id, 
                                                          @Valid @RequestBody UpdateClassRequest request) {
        return classService.updateClass(id, request, getCurrentUsername());
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<String>> deleteClass(@PathVariable Long id) {
        return classService.deleteClass(id);
    }
    
    @GetMapping
    public ResponseEntity<ApiResponse<Page<ClassDTO>>> getClasses(
            @RequestParam(required = false) String academicYear,
            @RequestParam(required = false) Integer gradeLevel,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
        Pageable pageable = PageRequest.of(page, size);
        return classService.searchClasses(academicYear, gradeLevel, null, pageable);
    }
    
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<Page<ClassDTO>>> searchClasses(
            @RequestParam(required = false) String academicYear,
            @RequestParam(required = false) Integer gradeLevel,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
        Pageable pageable = PageRequest.of(page, size);
        return classService.searchClasses(academicYear, gradeLevel, keyword, pageable);
    }
    
    @GetMapping("/{id}/attendance-summary")
    public ResponseEntity<ApiResponse<ClassAttendanceSummaryDTO>> getClassAttendanceSummary(
            @PathVariable Long id,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return classService.getClassAttendanceSummary(id, startDate, endDate);
    }

    @GetMapping("/without-attendance-today")
    public ResponseEntity<ApiResponse<List<ClassDTO>>> getClassesWithoutAttendanceForToday() {
        return classService.getClassesWithoutAttendanceForToday();
    }

    @PostMapping("/{classId}/assign-glv")
    @PreAuthorize("hasAnyRole('ADMIN', 'GLV')")
    public ResponseEntity<ApiResponse<GLV>> assignGlvToClass(
            @PathVariable Long classId,
            @RequestParam Long glvId) {
        return classService.assignGlvToClass(classId, glvId, getCurrentUsername());
    }

    @DeleteMapping("/{classId}/assign-glv/{glvId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'GLV')")
    public ResponseEntity<ApiResponse<String>> removeGlvFromClass(
            @PathVariable Long classId,
            @PathVariable Long glvId) {
        return classService.removeGlvFromClass(classId, glvId, getCurrentUsername());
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
