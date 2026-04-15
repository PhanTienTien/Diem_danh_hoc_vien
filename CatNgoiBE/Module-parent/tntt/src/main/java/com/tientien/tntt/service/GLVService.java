package com.tientien.tntt.service;

import com.tientien.common.enums.TeacherPosition;
import com.tientien.common.response.ApiResponse;
import com.tientien.tntt.dto.CreateGLVRequest;
import com.tientien.tntt.dto.UpdateGLVRequest;
import com.tientien.tntt.entity.GLV;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;

import java.util.List;

public interface GLVService {
    
    ResponseEntity<ApiResponse<GLV>> createGLV(CreateGLVRequest request, String createdBy);
    
    ResponseEntity<ApiResponse<GLV>> updateGLV(Long id, UpdateGLVRequest request, String updatedBy);
    
    ResponseEntity<ApiResponse<String>> deleteGLV(Long id);
    
    ResponseEntity<ApiResponse<GLV>> getGLVById(Long id);
    
    ResponseEntity<ApiResponse<List<GLV>>> getGLVsByPosition(TeacherPosition position);
    
    ResponseEntity<ApiResponse<List<GLV>>> getGLVsByClass(String className);
    
    ResponseEntity<ApiResponse<GLV>> getLeaderByClass(String className);
    
    ResponseEntity<ApiResponse<List<GLV>>> getAllGLVs(Pageable pageable);
    
    ResponseEntity<ApiResponse<List<GLV>>> searchGLV(String keyword);
    
    ResponseEntity<ApiResponse<List<GLV>>> getAllLeaders();
}
