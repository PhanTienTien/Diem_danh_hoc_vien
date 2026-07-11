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
    // Effective absence count for the school year (2 EXCUSED absences count as 1 ABSENT,
    // per org policy of a 3-absence cap). Drives ranking/eligibility for both the
    // top-attendance and needs-improvement lists — see ReportServiceImpl.buildRankingData.
    private Long absentCount;
    // Just the converted portion of absentCount (EXCUSED/2 + LATE/3) — excludes real ABSENT,
    // which the UI already implies via totalSessions - attendedSessions. Display-only; ranking
    // and the 3-absence cap still use the full absentCount above.
    private Long convertedAbsentCount;
    private Integer rank;
}
