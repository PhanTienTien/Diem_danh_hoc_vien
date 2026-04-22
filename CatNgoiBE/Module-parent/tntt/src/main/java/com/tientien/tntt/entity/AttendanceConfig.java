package com.tientien.tntt.entity;

import com.tientien.core.base.BaseEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.time.LocalTime;

@Entity
@Table(name = "attendance_config")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceConfig extends BaseEntity {

    @Column(name = "day_of_week", nullable = false)
    private Integer dayOfWeek = 0;    // Ngày trong tuần (0=Chủ nhật, 1=Thứ 2, ..., 6=Thứ 7)

    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;      // Giờ bắt đầu lớp học (VD: 07:30)

    @Column(name = "late_threshold", nullable = false)
    private LocalTime lateThreshold;  // Sau giờ này là đi muộn (VD: 07:40)

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;  // Config có đang active không

    @Column(name = "description")
    private String description;       // Mô tả (VD: "Cấu hình giờ học mùa hè")

    // Singleton pattern - chỉ có 1 config active tại 1 thời điểm
    public static AttendanceConfigBuilder builder() {
        return new AttendanceConfigBuilder();
    }

    public static class AttendanceConfigBuilder {
        private Integer dayOfWeek = 0;
        private LocalTime startTime;
        private LocalTime lateThreshold;
        private Boolean isActive = true;
        private String description;
        private String createdBy;
        private String updatedBy;

        public AttendanceConfigBuilder dayOfWeek(Integer dayOfWeek) {
            this.dayOfWeek = dayOfWeek;
            return this;
        }

        public AttendanceConfigBuilder startTime(LocalTime startTime) {
            this.startTime = startTime;
            return this;
        }

        public AttendanceConfigBuilder lateThreshold(LocalTime lateThreshold) {
            this.lateThreshold = lateThreshold;
            return this;
        }

        public AttendanceConfigBuilder isActive(Boolean isActive) {
            this.isActive = isActive;
            return this;
        }

        public AttendanceConfigBuilder description(String description) {
            this.description = description;
            return this;
        }

        public AttendanceConfigBuilder createdBy(String createdBy) {
            this.createdBy = createdBy;
            return this;
        }

        public AttendanceConfigBuilder updatedBy(String updatedBy) {
            this.updatedBy = updatedBy;
            return this;
        }

        public AttendanceConfig build() {
            AttendanceConfig config = new AttendanceConfig();
            config.dayOfWeek = this.dayOfWeek;
            config.startTime = this.startTime;
            config.lateThreshold = this.lateThreshold;
            config.isActive = this.isActive;
            config.description = this.description;
            config.setCreatedBy(this.createdBy);
            config.setUpdatedBy(this.updatedBy);
            return config;
        }
    }
}
