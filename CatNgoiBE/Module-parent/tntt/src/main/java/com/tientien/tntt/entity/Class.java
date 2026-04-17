package com.tientien.tntt.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.tientien.core.base.BaseEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Entity
@Table(name = "classes")
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Class extends BaseEntity {
    
    @Column(name = "class_name", nullable = false)
    private String className;
    
    @Column(name = "grade_level", nullable = false)
    private Integer gradeLevel;
    
    @Column(name = "academic_year", nullable = false)
    private String academicYear;
    
    @Column(name = "teacher_id")
    private Long teacherId;
    
    @Column(name = "max_students")
    private Integer maxStudents;
    
    @Column(name = "description")
    private String description;
    
    @Column(name = "leader_glv_id")
    private Long leaderGlvId;
    
    // Manual builder method to bypass Lombok issues
    public static ClassBuilder builder() {
        return new ClassBuilder();
    }
    
    // Manual builder class
    public static class ClassBuilder {
        private String className;
        private Integer gradeLevel;
        private String academicYear;
        private Long teacherId;
        private Integer maxStudents;
        private String description;
        private Long leaderGlvId;
        private String createdBy;
        
        public ClassBuilder className(String className) {
            this.className = className;
            return this;
        }
        
        public ClassBuilder gradeLevel(Integer gradeLevel) {
            this.gradeLevel = gradeLevel;
            return this;
        }
        
        public ClassBuilder academicYear(String academicYear) {
            this.academicYear = academicYear;
            return this;
        }
        
        public ClassBuilder teacherId(Long teacherId) {
            this.teacherId = teacherId;
            return this;
        }
        
        public ClassBuilder maxStudents(Integer maxStudents) {
            this.maxStudents = maxStudents;
            return this;
        }
        
        public ClassBuilder description(String description) {
            this.description = description;
            return this;
        }
        
        public ClassBuilder leaderGlvId(Long leaderGlvId) {
            this.leaderGlvId = leaderGlvId;
            return this;
        }
        
        public ClassBuilder createdBy(String createdBy) {
            this.createdBy = createdBy;
            return this;
        }
        
        public Class build() {
            Class classEntity = new Class();
            classEntity.className = this.className;
            classEntity.gradeLevel = this.gradeLevel;
            classEntity.academicYear = this.academicYear;
            classEntity.teacherId = this.teacherId;
            classEntity.maxStudents = this.maxStudents;
            classEntity.description = this.description;
            classEntity.leaderGlvId = this.leaderGlvId;
            classEntity.createdBy = this.createdBy;
            return classEntity;
        }
    }
    
    // Manual getters and setters to bypass Lombok issues
    public String getClassName() {
        return className;
    }
    
    public void setClassName(String className) {
        this.className = className;
    }
    
    public Integer getGradeLevel() {
        return gradeLevel;
    }
    
    public void setGradeLevel(Integer gradeLevel) {
        this.gradeLevel = gradeLevel;
    }
    
    public String getAcademicYear() {
        return academicYear;
    }
    
    public void setAcademicYear(String academicYear) {
        this.academicYear = academicYear;
    }
    
    public Long getTeacherId() {
        return teacherId;
    }
    
    public void setTeacherId(Long teacherId) {
        this.teacherId = teacherId;
    }
    
    public Integer getMaxStudents() {
        return maxStudents;
    }
    
    public void setMaxStudents(Integer maxStudents) {
        this.maxStudents = maxStudents;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public Long getLeaderGlvId() {
        return leaderGlvId;
    }
    
    public void setLeaderGlvId(Long leaderGlvId) {
        this.leaderGlvId = leaderGlvId;
    }
}
