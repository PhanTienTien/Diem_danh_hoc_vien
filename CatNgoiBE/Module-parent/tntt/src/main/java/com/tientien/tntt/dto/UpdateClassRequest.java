package com.tientien.tntt.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
public class UpdateClassRequest {
    
    private String className;
    
    @Min(value = 1, message = "Grade level must be at least 1")
    @Max(value = 12, message = "Grade level must be at most 12")
    private Integer gradeLevel;
    
    private String academicYear;
    
    private Long teacherId;
    
    @Min(value = 1, message = "Max students must be at least 1")
    private Integer maxStudents;
    
    private String description;
    
    private Long leaderGlvId;

    private String leaderGlvEmail;
    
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

    public String getLeaderGlvEmail() {
        return leaderGlvEmail;
    }

    public void setLeaderGlvEmail(String leaderGlvEmail) {
        this.leaderGlvEmail = leaderGlvEmail;
    }
}
