package com.tientien.tntt.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.tientien.core.base.BaseEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "class_attendance_summary",
       uniqueConstraints = @UniqueConstraint(columnNames = {"class_id", "attendance_date"}))
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class ClassAttendanceSummary extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "class_id", nullable = false)
    private Class classEntity;

    @Column(name = "attendance_date", nullable = false)
    private LocalDate attendanceDate;

    @Column(name = "total_students", nullable = false)
    private Integer totalStudents;

    @Column(name = "present_count", nullable = false)
    private Integer presentCount;

    @Column(name = "late_count", nullable = false)
    private Integer lateCount;

    @Column(name = "absent_count", nullable = false)
    private Integer absentCount;

    @Column(name = "excused_count", nullable = false)
    private Integer excusedCount;

    @Column(name = "notes")
    private String notes;

    // Manual builder method
    public static ClassAttendanceSummaryBuilder builder() {
        return new ClassAttendanceSummaryBuilder();
    }

    // Manual builder class
    public static class ClassAttendanceSummaryBuilder {
        private Class classEntity;
        private LocalDate attendanceDate;
        private Integer totalStudents;
        private Integer presentCount;
        private Integer lateCount;
        private Integer absentCount;
        private Integer excusedCount;
        private String notes;
        private String createdBy;

        public ClassAttendanceSummaryBuilder classEntity(Class classEntity) {
            this.classEntity = classEntity;
            return this;
        }

        public ClassAttendanceSummaryBuilder attendanceDate(LocalDate attendanceDate) {
            this.attendanceDate = attendanceDate;
            return this;
        }

        public ClassAttendanceSummaryBuilder totalStudents(Integer totalStudents) {
            this.totalStudents = totalStudents;
            return this;
        }

        public ClassAttendanceSummaryBuilder presentCount(Integer presentCount) {
            this.presentCount = presentCount;
            return this;
        }

        public ClassAttendanceSummaryBuilder lateCount(Integer lateCount) {
            this.lateCount = lateCount;
            return this;
        }

        public ClassAttendanceSummaryBuilder absentCount(Integer absentCount) {
            this.absentCount = absentCount;
            return this;
        }

        public ClassAttendanceSummaryBuilder excusedCount(Integer excusedCount) {
            this.excusedCount = excusedCount;
            return this;
        }

        public ClassAttendanceSummaryBuilder notes(String notes) {
            this.notes = notes;
            return this;
        }

        public ClassAttendanceSummaryBuilder createdBy(String createdBy) {
            this.createdBy = createdBy;
            return this;
        }

        public ClassAttendanceSummary build() {
            ClassAttendanceSummary summary = new ClassAttendanceSummary();
            summary.classEntity = this.classEntity;
            summary.attendanceDate = this.attendanceDate;
            summary.totalStudents = this.totalStudents;
            summary.presentCount = this.presentCount;
            summary.lateCount = this.lateCount;
            summary.absentCount = this.absentCount;
            summary.excusedCount = this.excusedCount;
            summary.notes = this.notes;
            summary.setCreatedBy(this.createdBy);
            return summary;
        }
    }
}
