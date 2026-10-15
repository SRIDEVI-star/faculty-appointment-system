package com.faculty.appointment.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    // Notifications are sent automatically as emails by NotificationService
    // whenever an appointment is created (if urgent) or approved/rejected.
    // There's no separate Notification table in this design, so this
    // controller is intentionally minimal.

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Notifications are sent automatically via email on appointment events.");
    }
}