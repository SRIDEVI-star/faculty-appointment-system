package com.faculty.appointment.dto;

import com.faculty.appointment.model.AppointmentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppointmentResponse {

    private Long id;

    private Long studentId;
    private String studentName;

    private Long facultyId;
    private String facultyName;

    private LocalDateTime requestedStartTime;
    private String reason;
    private boolean urgent;
    private AppointmentStatus status;
    private LocalDateTime createdAt;
}