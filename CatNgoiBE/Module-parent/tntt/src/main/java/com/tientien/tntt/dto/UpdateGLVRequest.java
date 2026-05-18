package com.tientien.tntt.dto;

import com.tientien.common.enums.TeacherPosition;
import com.tientien.common.enums.TruongNghanh;
import lombok.Data;

@Data
public class UpdateGLVRequest {
    
    private String christianName;
    
    private String fullName;

    private String email;
    
    private String phoneNumber;
    
    private TeacherPosition position;
    
    private String responsibleClass;
    
    private String responsibleSubject;
    
    private TruongNghanh truongNghanh;
    
    public String getChristianName() {
        return christianName;
    }
    
    public void setChristianName(String christianName) {
        this.christianName = christianName;
    }
    
    public String getFullName() {
        return fullName;
    }
    
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getPhoneNumber() {
        return phoneNumber;
    }
    
    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }
    
    public TeacherPosition getPosition() {
        return position;
    }
    
    public void setPosition(TeacherPosition position) {
        this.position = position;
    }
    
    public String getResponsibleClass() {
        return responsibleClass;
    }
    
    public void setResponsibleClass(String responsibleClass) {
        this.responsibleClass = responsibleClass;
    }
    
    public String getResponsibleSubject() {
        return responsibleSubject;
    }
    
    public void setResponsibleSubject(String responsibleSubject) {
        this.responsibleSubject = responsibleSubject;
    }
    
    public TruongNghanh getTruongNghanh() {
        return truongNghanh;
    }
    
    public void setTruongNghanh(TruongNghanh truongNghanh) {
        this.truongNghanh = truongNghanh;
    }
}
