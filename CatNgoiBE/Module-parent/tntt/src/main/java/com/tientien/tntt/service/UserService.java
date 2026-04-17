package com.tientien.tntt.service;

import com.tientien.auth.entity.User;
import com.tientien.common.enums.UserStatus;
import com.tientien.common.response.ApiResponse;
import com.tientien.tntt.dto.UpdateUserRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;

import java.util.List;

public interface UserService {
    
    ResponseEntity<ApiResponse<List<User>>> getAllUsers(Pageable pageable);
    
    ResponseEntity<ApiResponse<User>> getUserById(Long id);
    
    ResponseEntity<ApiResponse<User>> updateUser(Long id, UpdateUserRequest request);
    
    ResponseEntity<ApiResponse<String>> deleteUser(Long id);
    
    ResponseEntity<ApiResponse<User>> updateUserStatus(Long id, UserStatus status);
}
