package com.faculty.appointment.service;

import com.faculty.appointment.model.Appointment;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final JavaMailSender mailSender;

    public void sendAppointmentStatusEmail(Appointment appointment) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(appointment.getStudent().getEmail());
            message.setSubject("Appointment " + appointment.getStatus());
            message.setText(
                    "Hello " + appointment.getStudent().getName() + ",\n\n" +
                            "Your appointment request with " + appointment.getFaculty().getName() +
                            " for " + appointment.getRequestedStartTime() + " has been " + appointment.getStatus() + ".\n\n" +
                            "Reason given: " + appointment.getReason()
            );
            mailSender.send(message);
        } catch (Exception e) {
            log.error("Failed to send appointment status email: {}", e.getMessage());
        }
    }

    public void sendUrgentRequestEmail(Appointment appointment) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(appointment.getFaculty().getEmail());
            message.setSubject("URGENT: New appointment request");
            message.setText(
                    "Hello " + appointment.getFaculty().getName() + ",\n\n" +
                            "You have received an URGENT appointment request from " + appointment.getStudent().getName() +
                            " for " + appointment.getRequestedStartTime() + ".\n\n" +
                            "Reason: " + appointment.getReason()
            );
            mailSender.send(message);
        } catch (Exception e) {
            log.error("Failed to send urgent request email: {}", e.getMessage());
        }
    }
}