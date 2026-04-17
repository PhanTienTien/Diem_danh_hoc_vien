package com.tientien.tntt.dto;

import com.tientien.common.enums.Role;
import com.tientien.common.enums.UserStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateUserRequest {
    
    private Role role;
    
    private UserStatus status;
    
    // Manual getters and setters to bypass Lombok issues
    public Role getRole() {
        return role;
    }
    
    public void setRole(Role role) {
        this.role = role;
    }
    
    public UserStatus getStatus() {
        return status;
    }
    
    public void setStatus(UserStatus status) {
        this.status = status;
    }
}
