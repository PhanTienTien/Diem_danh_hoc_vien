package com.tientien.tntt.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class QrAttendanceRequest {

    @NotBlank(message = "QR code cannot be blank")
    private String qrCode;

    private Long classId;

    // Manual getters and setters to bypass Lombok issues
    public String getQrCode() {
        return qrCode;
    }

    public void setQrCode(String qrCode) {
        this.qrCode = qrCode;
    }

    public Long getClassId() {
        return classId;
    }

    public void setClassId(Long classId) {
        this.classId = classId;
    }
}
