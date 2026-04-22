package com.tientien.tntt.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.tientien.core.base.BaseEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "attendance_warnings")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class AttendanceWarning extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private com.tientien.common.enums.WarningLevel level;

    @Column(name = "reason", nullable = false, length = 500)
    private String reason;

    @Column(name = "warning_date", nullable = false)
    private LocalDate warningDate;

    @Column(name = "acknowledged")
    private Boolean acknowledged = false;

    @Column(name = "acknowledged_by")
    private String acknowledgedBy;

    @Column(name = "acknowledged_at")
    private java.time.LocalDateTime acknowledgedAt;

    // Manual builder method to bypass Lombok issues
    public static AttendanceWarningBuilder builder() {
        return new AttendanceWarningBuilder();
    }

    // Manual builder class
    public static class AttendanceWarningBuilder {
        private Student student;
        private com.tientien.common.enums.WarningLevel level;
        private String reason;
        private LocalDate warningDate;
        private Boolean acknowledged;
        private String acknowledgedBy;
        private java.time.LocalDateTime acknowledgedAt;
        private String createdBy;

        public AttendanceWarningBuilder student(Student student) {
            this.student = student;
            return this;
        }

        public AttendanceWarningBuilder level(com.tientien.common.enums.WarningLevel level) {
            this.level = level;
            return this;
        }

        public AttendanceWarningBuilder reason(String reason) {
            this.reason = reason;
            return this;
        }

        public AttendanceWarningBuilder warningDate(LocalDate warningDate) {
            this.warningDate = warningDate;
            return this;
        }

        public AttendanceWarningBuilder acknowledged(Boolean acknowledged) {
            this.acknowledged = acknowledged;
            return this;
        }

        public AttendanceWarningBuilder acknowledgedBy(String acknowledgedBy) {
            this.acknowledgedBy = acknowledgedBy;
            return this;
        }

        public AttendanceWarningBuilder acknowledgedAt(java.time.LocalDateTime acknowledgedAt) {
            this.acknowledgedAt = acknowledgedAt;
            return this;
        }

        public AttendanceWarningBuilder createdBy(String createdBy) {
            this.createdBy = createdBy;
            return this;
        }

        public AttendanceWarning build() {
            AttendanceWarning warning = new AttendanceWarning();
            warning.student = this.student;
            warning.level = this.level;
            warning.reason = this.reason;
            warning.warningDate = this.warningDate;
            warning.acknowledged = this.acknowledged != null ? this.acknowledged : false;
            warning.acknowledgedBy = this.acknowledgedBy;
            warning.acknowledgedAt = this.acknowledgedAt;
            warning.setCreatedBy(this.createdBy);
            return warning;
        }
    }
}
