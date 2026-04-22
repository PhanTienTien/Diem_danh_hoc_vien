package com.tientien.tntt.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StudentRankingDTO {
    
    private Long studentId;
    private String studentCode;
    private String fullName;
    private String className;
    private String academicYear;
    private Double attendanceRate;
    private Long attendedSessions;
    private Long totalSessions;
    private Integer rank;

    // Constructor for JPQL queries (rank is not included in the query)
    public StudentRankingDTO(Long studentId, String studentCode, String fullName, String className,
                            String academicYear, Double attendanceRate, Long attendedSessions, Long totalSessions) {
        this.studentId = studentId;
        this.studentCode = studentCode;
        this.fullName = fullName;
        this.className = className;
        this.academicYear = academicYear;
        this.attendanceRate = attendanceRate;
        this.attendedSessions = attendedSessions;
        this.totalSessions = totalSessions;
        this.rank = null;
    }
}
