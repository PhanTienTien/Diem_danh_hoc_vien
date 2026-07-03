package com.tientien.tntt.controller;

import com.tientien.common.enums.TeacherPosition;
import com.tientien.common.response.ApiResponse;
import com.tientien.tntt.dto.CreateGLVRequest;
import com.tientien.tntt.dto.UpdateGLVRequest;
import com.tientien.tntt.entity.GLV;
import com.tientien.tntt.service.GLVService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Validated
@RestController
@RequestMapping("/api/glv")
@RequiredArgsConstructor
public class GLVController {
    
    private final GLVService glvService;
    
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'GLV')")
    public ResponseEntity<ApiResponse<GLV>> createGLV(@Valid @RequestBody CreateGLVRequest request) {
        return glvService.createGLV(request, getCurrentUsername());
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'GLV')")
    public ResponseEntity<ApiResponse<GLV>> getGLV(@PathVariable Long id) {
        return glvService.getGLVById(id);
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'GLV')")
    public ResponseEntity<ApiResponse<GLV>> updateGLV(@PathVariable Long id, 
                                                     @Valid @RequestBody UpdateGLVRequest request) {
        return glvService.updateGLV(id, request, getCurrentUsername());
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<String>> deleteGLV(@PathVariable Long id) {
        return glvService.deleteGLV(id);
    }
    
    @GetMapping("/position/{position}")
    @PreAuthorize("hasAnyRole('ADMIN', 'GLV')")
    public ResponseEntity<ApiResponse<List<GLV>>> getGLVsByPosition(@PathVariable TeacherPosition position) {
        return glvService.getGLVsByPosition(position);
    }
    
    @GetMapping("/class/{className}")
    @PreAuthorize("hasAnyRole('ADMIN', 'GLV')")
    public ResponseEntity<ApiResponse<List<GLV>>> getGLVsByClass(@PathVariable String className) {
        return glvService.getGLVsByClass(className);
    }
    
    @GetMapping("/class/{className}/leader")
    @PreAuthorize("hasAnyRole('ADMIN', 'GLV')")
    public ResponseEntity<ApiResponse<GLV>> getLeaderByClass(@PathVariable String className) {
        return glvService.getLeaderByClass(className);
    }
    
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'GLV', 'USER')")
    public ResponseEntity<ApiResponse<List<GLV>>> getAllGLVs(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(1000) int size) {
        Pageable pageable = PageRequest.of(page, size);
        return glvService.getAllGLVs(pageable);
    }
    
    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('ADMIN', 'GLV', 'USER')")
    public ResponseEntity<ApiResponse<List<GLV>>> searchGLV(@RequestParam String keyword) {
        return glvService.searchGLV(keyword);
    }
    
    @GetMapping("/leaders")
    @PreAuthorize("hasAnyRole('ADMIN', 'GLV', 'USER')")
    public ResponseEntity<ApiResponse<List<GLV>>> getAllLeaders() {
        return glvService.getAllLeaders();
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
