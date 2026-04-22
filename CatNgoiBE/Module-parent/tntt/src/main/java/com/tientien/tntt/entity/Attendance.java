package com.tientien.tntt.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.tientien.core.base.BaseEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "attendance",
       uniqueConstraints = @UniqueConstraint(columnNames = {"student_id", "attendance_date"}))
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Attendance extends BaseEntity {
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;
    
    @Column(name = "attendance_date", nullable = false)
    private LocalDate attendanceDate;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AttendanceStatus status;
    
    @Column(name = "check_in_time")
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss", timezone = "Asia/Ho_Chi_Minh")
    private LocalDateTime checkInTime;
    
    @Column(name = "notes")
    private String notes;
    
    // Manual getters/setters for BaseEntity fields to bypass Lombok issues
    public String getRecordedBy() {
        return this.createdBy;
    }
    
    public void setRecordedBy(String recordedBy) {
        this.createdBy = recordedBy;
    }
    
    public String getUpdatedBy() {
        return this.updatedBy;
    }
    
    public void setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy;
    }
    
    // Manual builder method to bypass Lombok issues
    public static AttendanceBuilder builder() {
        return new AttendanceBuilder();
    }
    
    // Manual builder class
    public static class AttendanceBuilder {
        private Student student;
        private LocalDate attendanceDate;
        private AttendanceStatus status;
        private LocalDateTime checkInTime;
        private String notes;
        private String recordedBy;
        private String updatedBy;
        
        public AttendanceBuilder student(Student student) {
            this.student = student;
            return this;
        }
        
        public AttendanceBuilder attendanceDate(LocalDate attendanceDate) {
            this.attendanceDate = attendanceDate;
            return this;
        }
        
        public AttendanceBuilder status(AttendanceStatus status) {
            this.status = status;
            return this;
        }
        
        public AttendanceBuilder checkInTime(LocalDateTime checkInTime) {
            this.checkInTime = checkInTime;
            return this;
        }
        
        public AttendanceBuilder notes(String notes) {
            this.notes = notes;
            return this;
        }
        
        public AttendanceBuilder recordedBy(String recordedBy) {
            this.recordedBy = recordedBy;
            return this;
        }
        
        public AttendanceBuilder updatedBy(String updatedBy) {
            this.updatedBy = updatedBy;
            return this;
        }
        
        public Attendance build() {
            Attendance attendance = new Attendance();
            attendance.student = this.student;
            attendance.attendanceDate = this.attendanceDate;
            attendance.status = this.status;
            attendance.checkInTime = this.checkInTime;
            attendance.notes = this.notes;
            attendance.setRecordedBy(this.recordedBy);
            attendance.setUpdatedBy(this.updatedBy);
            return attendance;
        }
    }
    
    public enum AttendanceStatus {
        PRESENT,
        ABSENT,
        LATE,
        EXCUSED
    }
}
