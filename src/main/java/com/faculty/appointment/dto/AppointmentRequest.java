package com.faculty.appointment.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppointmentRequest {

    @NotNull(message = "Faculty id is required")
    private Long facultyId;

    @NotNull(message = "Requested start time is required")
    @Future(message = "Requested start time must be in the future")
    private LocalDateTime requestedStartTime;

    @NotBlank(message = "Reason is required")
    private String reason;

    private boolean urgent;
}