package com.tientien.tntt.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AcknowledgeWarningRequest {
    @NotNull(message = "Warning ID is required")
    private Long warningId;

    private String notes;
}
