package com.faculty.appointment.controller;

import com.faculty.appointment.dto.TimetableSlotRequest;
import com.faculty.appointment.dto.TimetableSlotResponse;
import com.faculty.appointment.service.TimetableService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/faculty/timetable")
@RequiredArgsConstructor
public class TimetableController {

    private final TimetableService timetableService;

    @PostMapping
    @PreAuthorize("hasRole('FACULTY')")
    public ResponseEntity<TimetableSlotResponse> addSlot(@Valid @RequestBody TimetableSlotRequest request) {
        return ResponseEntity.ok(timetableService.addSlot(request));
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('FACULTY')")
    public ResponseEntity<List<TimetableSlotResponse>> getMySlots() {
        return ResponseEntity.ok(timetableService.getMySlots());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('FACULTY')")
    public ResponseEntity<Void> deleteSlot(@PathVariable Long id) {
        timetableService.deleteSlot(id);
        return ResponseEntity.noContent().build();
    }
}