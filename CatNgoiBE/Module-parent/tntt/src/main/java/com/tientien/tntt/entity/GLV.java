package com.tientien.tntt.entity;

import com.tientien.common.enums.TeacherPosition;
import com.tientien.common.enums.TruongNghanh;
import com.tientien.core.base.BaseEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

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

    @Column(name = "email", nullable = false, unique = true)
    private String email;
    
    @Column(name = "phone_number", nullable = false)
    private String phoneNumber;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "position", nullable = false)
    private TeacherPosition position;
    
    @Column(name = "responsible_class")
    private String responsibleClass;
    
    @Column(name = "responsible_subject")
    private String responsibleSubject;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "truong_nghanh")
    private TruongNghanh truongNghanh;
    
    public static GLVBuilder builder() {
        return new GLVBuilder();
    }
    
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

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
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
    
    public TruongNghanh getTruongNghanh() {
        return truongNghanh;
    }
    
    public void setTruongNghanh(TruongNghanh truongNghanh) {
        this.truongNghanh = truongNghanh;
    }
    
    public static class GLVBuilder {
        private String christianName;
        private String fullName;
        private String email;
        private String phoneNumber;
        private TeacherPosition position;
        private String responsibleClass;
        private String responsibleSubject;
        private TruongNghanh truongNghanh;
        private String createdBy;
        
        public GLVBuilder christianName(String christianName) {
            this.christianName = christianName;
            return this;
        }
        
        public GLVBuilder fullName(String fullName) {
            this.fullName = fullName;
            return this;
        }

        public GLVBuilder email(String email) {
            this.email = email;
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
        
        public GLVBuilder truongNghanh(TruongNghanh truongNghanh) {
            this.truongNghanh = truongNghanh;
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
            glv.email = this.email;
            glv.phoneNumber = this.phoneNumber;
            glv.position = this.position;
            glv.responsibleClass = this.responsibleClass;
            glv.responsibleSubject = this.responsibleSubject;
            glv.truongNghanh = this.truongNghanh;
            glv.createdBy = this.createdBy;
            return glv;
        }
    }
}
