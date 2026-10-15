package com.faculty.appointment.dto;

import com.faculty.appointment.model.AvailabilityStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FacultyResponse {

    private Long id;
    private String name;
    private String email;
    private String department;
    private String cabinNumber;
    private AvailabilityStatus availabilityStatus;
}