package com.tientien.tntt.dto;

import com.tientien.common.enums.StudentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentDTO {
    
    private Long id;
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
    private ClassInfoDTO classInfo;
    
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ClassInfoDTO {
        private Long id;
        private String className;
        private String academicYear;
    }
}
