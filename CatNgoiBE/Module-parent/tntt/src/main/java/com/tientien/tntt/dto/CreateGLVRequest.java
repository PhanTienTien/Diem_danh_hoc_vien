package com.tientien.tntt.dto;

import com.tientien.common.enums.TeacherPosition;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateGLVRequest {
    
    @NotBlank(message = "Christian name is required")
    private String christianName;
    
    @NotBlank(message = "Full name is required")
    private String fullName;
    
    @NotBlank(message = "Phone number is required")
    private String phoneNumber;
    
    @NotNull(message = "Position is required")
    private TeacherPosition position;
    
    private String responsibleClass;
    
    private String responsibleSubject;
    
    private Boolean isLeader;
    
    // Manual getters and setters to bypass Lombok issues
    public String getChristianName() {
        return christianName;
    }
    
    public void setChristianName(String christianName) {
        this.christianName = christianName;
    }
    
    public String getFullName() {
        return fullName;
    }
    
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }
    
    public String getPhoneNumber() {
        return phoneNumber;
    }
    
    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }
    
    public TeacherPosition getPosition() {
        return position;
    }
    
    public void setPosition(TeacherPosition position) {
        this.position = position;
    }
    
    public String getResponsibleClass() {
        return responsibleClass;
    }
    
    public void setResponsibleClass(String responsibleClass) {
        this.responsibleClass = responsibleClass;
    }
    
    public String getResponsibleSubject() {
        return responsibleSubject;
    }
    
    public void setResponsibleSubject(String responsibleSubject) {
        this.responsibleSubject = responsibleSubject;
    }
    
    public Boolean getIsLeader() {
        return isLeader;
    }
    
    public void setIsLeader(Boolean isLeader) {
        this.isLeader = isLeader;
    }
}
