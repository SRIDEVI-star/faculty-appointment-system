package com.faculty.appointment.controller;

import com.faculty.appointment.dto.CourseResponse;
import com.faculty.appointment.dto.FacultyResponse;
import com.faculty.appointment.dto.TimetableSlotResponse;
import com.faculty.appointment.model.AvailabilityStatus;
import com.faculty.appointment.service.FacultyService;
import com.faculty.appointment.service.TimetableService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/faculty")
@RequiredArgsConstructor
public class FacultyController {

    private final FacultyService facultyService;
    private final TimetableService timetableService;

    @GetMapping
    public ResponseEntity<List<FacultyResponse>> getAllFaculty(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) AvailabilityStatus availability
    ) {
        return ResponseEntity.ok(facultyService.searchFaculty(search, department, availability));
    }

    @GetMapping("/departments")
    public ResponseEntity<List<String>> getDepartments() {
        return ResponseEntity.ok(facultyService.getDistinctDepartments());
    }

    @GetMapping("/{id}")
    public ResponseEntity<FacultyResponse> getFacultyById(@PathVariable Long id) {
        return ResponseEntity.ok(facultyService.getFacultyById(id));
    }

    @PutMapping("/{id}/availability")
    @PreAuthorize("hasRole('FACULTY')")
    public ResponseEntity<FacultyResponse> updateAvailability(
            @PathVariable Long id,
            @RequestParam AvailabilityStatus status
    ) {
        return ResponseEntity.ok(facultyService.updateAvailability(id, status));
    }

    @GetMapping("/{id}/courses")
    public ResponseEntity<List<CourseResponse>> getCoursesForFaculty(@PathVariable Long id) {
        return ResponseEntity.ok(facultyService.getCoursesForFaculty(id));
    }

    @GetMapping("/{id}/timetable")
    public ResponseEntity<List<TimetableSlotResponse>> getFacultyTimetable(@PathVariable Long id) {
        return ResponseEntity.ok(timetableService.getSlotsForFaculty(id));
    }
}