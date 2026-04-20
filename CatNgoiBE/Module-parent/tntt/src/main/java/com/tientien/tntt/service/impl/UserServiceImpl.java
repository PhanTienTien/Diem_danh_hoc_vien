package com.tientien.tntt.service.impl;

import com.tientien.auth.entity.User;
import com.tientien.auth.repository.UserRepository;
import com.tientien.common.enums.UserStatus;
import com.tientien.common.exception.BusinessException;
import com.tientien.common.exception.ErrorCode;
import com.tientien.common.response.ApiResponse;
import com.tientien.tntt.dto.UpdateUserRequest;
import com.tientien.tntt.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(UserServiceImpl.class);
    
    @Override
    public ResponseEntity<ApiResponse<List<User>>> getAllUsers(Pageable pageable) {
        try {
            Page<User> userPage = userRepository.findAll(pageable);
            log.info("Fetched {} users", userPage.getTotalElements());
            
            return ResponseEntity.ok()
                    .body(ApiResponse.success("Users retrieved successfully", userPage.getContent()));
                    
        } catch (Exception e) {
            log.error("Error while fetching all users: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(ErrorCode.INTERNAL_SERVER_ERROR.getCode(), "Failed to fetch users"));
        }
    }
    
    @Override
    public ResponseEntity<ApiResponse<User>> getUserById(Long id) {
        try {
            User user = userRepository.findById(id)
                    .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
            log.info("Fetched user: {}", user.getUsername());
            
            return ResponseEntity.ok()
                    .body(ApiResponse.success("User retrieved successfully", user));
                    
        } catch (BusinessException e) {
            log.error("Business error while fetching user: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage(), e.getMessage()));
        } catch (Exception e) {
            log.error("Unexpected error while fetching user: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(ErrorCode.INTERNAL_SERVER_ERROR.getCode(), "Failed to fetch user"));
        }
    }
    
    @Override
    @Transactional
    public ResponseEntity<ApiResponse<User>> updateUser(Long id, UpdateUserRequest request) {
        try {
            User user = userRepository.findById(id)
                    .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
            
            if (request.getUsername() != null && !request.getUsername().isEmpty()) {
                // Check if username already exists
                if (userRepository.existsByUsername(request.getUsername()) && 
                    !request.getUsername().equals(user.getUsername())) {
                    throw new BusinessException(ErrorCode.USERNAME_ALREADY_EXISTS);
                }
                user.setUsername(request.getUsername());
            }
            if (request.getEmail() != null && !request.getEmail().isEmpty()) {
                // Check if email already exists
                if (userRepository.existsByEmail(request.getEmail()) && 
                    !request.getEmail().equals(user.getEmail())) {
                    throw new BusinessException(ErrorCode.EMAIL_ALREADY_EXISTS);
                }
                user.setEmail(request.getEmail());
            }
            if (request.getPassword() != null && !request.getPassword().isEmpty()) {
                user.setPassword(passwordEncoder.encode(request.getPassword()));
            }
            if (request.getRole() != null) {
                user.setRole(request.getRole());
            }
            if (request.getStatus() != null) {
                user.setStatus(request.getStatus());
            }
            
            User updatedUser = userRepository.save(user);
            log.info("User updated: {}", updatedUser.getUsername());
            
            return ResponseEntity.ok()
                    .body(ApiResponse.success("User updated successfully", updatedUser));
                    
        } catch (BusinessException e) {
            log.error("Business error while updating user: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage(), e.getMessage()));
        } catch (Exception e) {
            log.error("Unexpected error while updating user: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(ErrorCode.INTERNAL_SERVER_ERROR.getCode(), "Failed to update user"));
        }
    }
    
    @Override
    @Transactional
    public ResponseEntity<ApiResponse<String>> deleteUser(Long id) {
        try {
            User user = userRepository.findById(id)
                    .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
            
            userRepository.delete(user);
            log.info("User deleted: {}", user.getUsername());
            
            return ResponseEntity.ok()
                    .body(ApiResponse.success("User deleted successfully", "User deleted"));
                    
        } catch (BusinessException e) {
            log.error("Business error while deleting user: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage(), e.getMessage()));
        } catch (Exception e) {
            log.error("Unexpected error while deleting user: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(ErrorCode.INTERNAL_SERVER_ERROR.getCode(), "Failed to delete user"));
        }
    }
    
    @Override
    @Transactional
    public ResponseEntity<ApiResponse<User>> updateUserStatus(Long id, UserStatus status) {
        try {
            User user = userRepository.findById(id)
                    .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
            
            user.setStatus(status);
            User updatedUser = userRepository.save(user);
            log.info("User status updated: {} - {}", user.getUsername(), status);
            
            return ResponseEntity.ok()
                    .body(ApiResponse.success("User status updated successfully", updatedUser));
                    
        } catch (BusinessException e) {
            log.error("Business error while updating user status: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error(e.getMessage(), e.getMessage()));
        } catch (Exception e) {
            log.error("Unexpected error while updating user status: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error(ErrorCode.INTERNAL_SERVER_ERROR.getCode(), "Failed to update user status"));
        }
    }
}
