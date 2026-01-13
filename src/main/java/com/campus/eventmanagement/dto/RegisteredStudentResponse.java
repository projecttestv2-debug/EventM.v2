package com.campus.eventmanagement.dto;

import com.campus.eventmanagement.model.EventRegistration;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Registered Student Response DTO
 * Response for registered students endpoints
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegisteredStudentResponse {

    private Long registrationId;
    private Long studentId;
    private String studentName;
    private String studentEmail;
    private LocalDateTime registeredAt;

    /**
     * Convert EventRegistration entity to RegisteredStudentResponse DTO
     */
    public static RegisteredStudentResponse fromRegistration(EventRegistration registration) {
        RegisteredStudentResponse response = new RegisteredStudentResponse();
        response.setRegistrationId(registration.getId());
        response.setStudentId(registration.getStudent().getId());
        response.setStudentName(registration.getStudent().getUsername());
        response.setStudentEmail(registration.getStudent().getEmail());
        response.setRegisteredAt(registration.getRegisteredAt());
        return response;
    }
}
