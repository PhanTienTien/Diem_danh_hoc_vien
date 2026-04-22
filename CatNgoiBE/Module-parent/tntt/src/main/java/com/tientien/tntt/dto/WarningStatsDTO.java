package com.tientien.tntt.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WarningStatsDTO {
    private long totalWarnings;
    private long unacknowledgedWarnings;
    private long warningCount;
    private long criticalCount;
}
