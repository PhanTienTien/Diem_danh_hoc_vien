package com.tientien.tntt.entity;

import com.tientien.common.enums.TeacherPosition;
import com.tientien.core.base.BaseEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "glv")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class GLV extends BaseEntity {
    
    @Column(name = "christian_name", nullable = false)
    private String christianName;
    
    @Column(name = "full_name", nullable = false)
    private String fullName;
    
    @Column(name = "phone_number", nullable = false)
    private String phoneNumber;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "position", nullable = false)
    private TeacherPosition position;
    
    @Column(name = "responsible_class")
    private String responsibleClass;
    
    @Column(name = "responsible_subject")
    private String responsibleSubject;
    
    @Column(name = "is_leader", nullable = false)
    private Boolean isLeader = false;
    
    // Manual builder method to bypass Lombok issues
    public static GLVBuilder builder() {
        return new GLVBuilder();
    }
    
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
    
    // Manual builder class
    public static class GLVBuilder {
        private String christianName;
        private String fullName;
        private String phoneNumber;
        private TeacherPosition position;
        private String responsibleClass;
        private String responsibleSubject;
        private Boolean isLeader = false;
        private String createdBy;
        
        public GLVBuilder christianName(String christianName) {
            this.christianName = christianName;
            return this;
        }
        
        public GLVBuilder fullName(String fullName) {
            this.fullName = fullName;
            return this;
        }
        
        public GLVBuilder phoneNumber(String phoneNumber) {
            this.phoneNumber = phoneNumber;
            return this;
        }
        
        public GLVBuilder position(TeacherPosition position) {
            this.position = position;
            return this;
        }
        
        public GLVBuilder responsibleClass(String responsibleClass) {
            this.responsibleClass = responsibleClass;
            return this;
        }
        
        public GLVBuilder responsibleSubject(String responsibleSubject) {
            this.responsibleSubject = responsibleSubject;
            return this;
        }
        
        public GLVBuilder isLeader(Boolean isLeader) {
            this.isLeader = isLeader;
            return this;
        }
        
        public GLVBuilder createdBy(String createdBy) {
            this.createdBy = createdBy;
            return this;
        }
        
        public GLV build() {
            GLV glv = new GLV();
            glv.christianName = this.christianName;
            glv.fullName = this.fullName;
            glv.phoneNumber = this.phoneNumber;
            glv.position = this.position;
            glv.responsibleClass = this.responsibleClass;
            glv.responsibleSubject = this.responsibleSubject;
            glv.isLeader = this.isLeader != null ? this.isLeader : false;
            glv.createdBy = this.createdBy;
            return glv;
        }
    }
}
