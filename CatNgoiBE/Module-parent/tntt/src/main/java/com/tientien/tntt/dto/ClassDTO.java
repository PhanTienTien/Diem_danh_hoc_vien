package com.tientien.tntt.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClassDTO {
    
    private Long id;
    private String className;
    private String academicYear;
    private Integer gradeLevel;
    private Long teacherId;
    private Integer maxStudents;
    private String description;
    private Long leaderGlvId;
    private GlvInfoDTO leaderGlv;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GlvInfoDTO {
        private Long id;
        private String christianName;
        private String fullName;
        private String email;
        private String phoneNumber;
    }
}
