package com.faculty.appointment.service;

import com.faculty.appointment.dto.AppointmentRequest;
import com.faculty.appointment.dto.AppointmentResponse;
import com.faculty.appointment.exception.ResourceNotFoundException;
import com.faculty.appointment.model.*;
import com.faculty.appointment.repository.AppointmentRepository;
import com.faculty.appointment.repository.FacultyRepository;
import com.faculty.appointment.repository.StudentRepository;
import com.faculty.appointment.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final StudentRepository studentRepository;
    private final FacultyRepository facultyRepository;
    private final NotificationService notificationService;

    public AppointmentResponse createAppointment(AppointmentRequest request) {
        Long studentId = SecurityUtils.getCurrentUserId();

        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + studentId));

        Faculty faculty = facultyRepository.findById(request.getFacultyId())
                .orElseThrow(() -> new ResourceNotFoundException("Faculty not found with id: " + request.getFacultyId()));

        Appointment appointment = Appointment.builder()
                .student(student)
                .faculty(faculty)
                .requestedStartTime(request.getRequestedStartTime())
                .reason(request.getReason())
                .urgent(request.isUrgent())
                .status(AppointmentStatus.PENDING)
                .build();

        Appointment saved = appointmentRepository.save(appointment);

        if (saved.isUrgent()) {
            notificationService.sendUrgentRequestEmail(saved);
        }

        return toResponse(saved);
    }

    public List<AppointmentResponse> getAppointmentsForCurrentStudent() {
        return appointmentRepository.findByStudent_Id(SecurityUtils.getCurrentUserId()).stream()
                .map(this::toResponse)
                .toList();
    }

    public List<AppointmentResponse> getAppointmentsForCurrentFaculty() {
        return appointmentRepository.findByFaculty_Id(SecurityUtils.getCurrentUserId()).stream()
                .map(this::toResponse)
                .toList();
    }

    public AppointmentResponse approveAppointment(Long appointmentId) {
        return updateStatus(appointmentId, AppointmentStatus.APPROVED);
    }

    public AppointmentResponse rejectAppointment(Long appointmentId) {
        return updateStatus(appointmentId, AppointmentStatus.REJECTED);
    }

    private AppointmentResponse updateStatus(Long appointmentId, AppointmentStatus newStatus) {
        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found with id: " + appointmentId));

        Long currentFacultyId = SecurityUtils.getCurrentUserId();
        if (!appointment.getFaculty().getId().equals(currentFacultyId)) {
            throw new IllegalArgumentException("You can only manage your own appointment requests");
        }

        appointment.setStatus(newStatus);
        Appointment saved = appointmentRepository.save(appointment);
        notificationService.sendAppointmentStatusEmail(saved);
        return toResponse(saved);
    }

    private AppointmentResponse toResponse(Appointment appointment) {
        return AppointmentResponse.builder()
                .id(appointment.getId())
                .studentId(appointment.getStudent().getId())
                .studentName(appointment.getStudent().getName())
                .facultyId(appointment.getFaculty().getId())
                .facultyName(appointment.getFaculty().getName())
                .requestedStartTime(appointment.getRequestedStartTime())
                .reason(appointment.getReason())
                .urgent(appointment.isUrgent())
                .status(appointment.getStatus())
                .createdAt(appointment.getCreatedAt())
                .build();
    }
}