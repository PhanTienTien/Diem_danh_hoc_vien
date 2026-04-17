package com.tientien.tntt.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.tientien.common.enums.StudentStatus;
import com.tientien.core.base.BaseEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;

@Entity
@Table(name = "students")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Student extends BaseEntity {
    
    @Column(name = "student_code", unique = true, nullable = false)
    private String studentCode;

    @Column(name = "qr_code", unique = true, nullable = false)
    private String qrCode;

    @Column(name = "christian_name")
    private String christianName;

    @Column(name = "full_name", nullable = false)
    private String fullName;
    
    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;
    
    @Column(name = "parent_phone")
    private String parentPhone;
    
    @Column(name = "parent_email")
    private String parentEmail;
    
    @Column(name = "address")
    private String address;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StudentStatus status;
    
    @Column(name = "join_date")
    private LocalDate joinDate;
    
    // Manual builder method to bypass Lombok issues
    public static StudentBuilder builder() {
        return new StudentBuilder();
    }
    
    // Manual builder class
    public static class StudentBuilder {
        private String studentCode;
        private String qrCode;
        private String christianName;
        private String fullName;
        private LocalDate dateOfBirth;
        private String parentPhone;
        private String parentEmail;
        private String address;
        private StudentStatus status;
        private LocalDate joinDate;
        private String createdBy;
        
        public StudentBuilder studentCode(String studentCode) {
            this.studentCode = studentCode;
            return this;
        }
        
        public StudentBuilder qrCode(String qrCode) {
            this.qrCode = qrCode;
            return this;
        }

        public StudentBuilder christianName(String christianName) {
            this.christianName = christianName;
            return this;
        }

        public StudentBuilder fullName(String fullName) {
            this.fullName = fullName;
            return this;
        }
        
        public StudentBuilder dateOfBirth(LocalDate dateOfBirth) {
            this.dateOfBirth = dateOfBirth;
            return this;
        }
        
        public StudentBuilder parentPhone(String parentPhone) {
            this.parentPhone = parentPhone;
            return this;
        }
        
        public StudentBuilder parentEmail(String parentEmail) {
            this.parentEmail = parentEmail;
            return this;
        }
        
        public StudentBuilder address(String address) {
            this.address = address;
            return this;
        }
        
        public StudentBuilder status(StudentStatus status) {
            this.status = status;
            return this;
        }
        
        public StudentBuilder joinDate(LocalDate joinDate) {
            this.joinDate = joinDate;
            return this;
        }
        
        public StudentBuilder createdBy(String createdBy) {
            this.createdBy = createdBy;
            return this;
        }
        
        public Student build() {
            Student student = new Student();
            student.studentCode = this.studentCode;
            student.qrCode = this.qrCode;
            student.christianName = this.christianName;
            student.fullName = this.fullName;
            student.dateOfBirth = this.dateOfBirth;
            student.parentPhone = this.parentPhone;
            student.parentEmail = this.parentEmail;
            student.address = this.address;
            student.status = this.status != null ? this.status : StudentStatus.ACTIVE;
            student.joinDate = this.joinDate;
            student.createdBy = this.createdBy;
            return student;
        }
    }
    
    // Manual getters and setters to bypass Lombok issues
    public String getStudentCode() {
        return studentCode;
    }
    
    public void setStudentCode(String studentCode) {
        this.studentCode = studentCode;
    }
    
    public String getQrCode() {
        return qrCode;
    }
    
    public void setQrCode(String qrCode) {
        this.qrCode = qrCode;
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
    
    public LocalDate getDateOfBirth() {
        return dateOfBirth;
    }
    
    public void setDateOfBirth(LocalDate dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }
    
    public String getParentPhone() {
        return parentPhone;
    }
    
    public void setParentPhone(String parentPhone) {
        this.parentPhone = parentPhone;
    }
    
    public String getParentEmail() {
        return parentEmail;
    }
    
    public void setParentEmail(String parentEmail) {
        this.parentEmail = parentEmail;
    }
    
    public String getAddress() {
        return address;
    }
    
    public void setAddress(String address) {
        this.address = address;
    }
    
    public StudentStatus getStatus() {
        return status;
    }
    
    public void setStatus(StudentStatus status) {
        this.status = status;
    }
    
    public LocalDate getJoinDate() {
        return joinDate;
    }
    
    public void setJoinDate(LocalDate joinDate) {
        this.joinDate = joinDate;
    }
}
