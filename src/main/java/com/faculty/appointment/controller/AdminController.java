package com.faculty.appointment.controller;

import com.faculty.appointment.model.Faculty;
import com.faculty.appointment.model.Student;
import com.faculty.appointment.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/students")
    public ResponseEntity<List<Student>> getAllStudents() {
        return ResponseEntity.ok(adminService.getAllStudents());
    }

    @GetMapping("/faculty")
    public ResponseEntity<List<Faculty>> getAllFaculty() {
        return ResponseEntity.ok(adminService.getAllFaculty());
    }

    @PutMapping("/students/{id}/deactivate")
    public ResponseEntity<Void> deactivateStudent(@PathVariable Long id) {
        adminService.deactivateStudent(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/students/{id}/reactivate")
    public ResponseEntity<Void> reactivateStudent(@PathVariable Long id) {
        adminService.reactivateStudent(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/faculty/{id}/deactivate")
    public ResponseEntity<Void> deactivateFaculty(@PathVariable Long id) {
        adminService.deactivateFaculty(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/faculty/{id}/reactivate")
    public ResponseEntity<Void> reactivateFaculty(@PathVariable Long id) {
        adminService.reactivateFaculty(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/departments")
    public ResponseEntity<List<String>> getAllDepartments() {
        return ResponseEntity.ok(adminService.getAllDepartments());
    }
}