package com.faculty.appointment.service;

import com.faculty.appointment.dto.TimetableSlotRequest;
import com.faculty.appointment.dto.TimetableSlotResponse;
import com.faculty.appointment.exception.ResourceNotFoundException;
import com.faculty.appointment.model.Faculty;
import com.faculty.appointment.model.TimetableSlot;
import com.faculty.appointment.repository.FacultyRepository;
import com.faculty.appointment.repository.TimetableSlotRepository;
import com.faculty.appointment.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TimetableService {

    private final TimetableSlotRepository timetableSlotRepository;
    private final FacultyRepository facultyRepository;

    public TimetableSlotResponse addSlot(TimetableSlotRequest request) {
        Long facultyId = SecurityUtils.getCurrentUserId();
        Faculty faculty = facultyRepository.findById(facultyId)
                .orElseThrow(() -> new ResourceNotFoundException("Faculty not found with id: " + facultyId));

        if (!request.getEndTime().isAfter(request.getStartTime())) {
            throw new IllegalArgumentException("End time must be after start time");
        }

        TimetableSlot slot = TimetableSlot.builder()
                .faculty(faculty)
                .dayOfWeek(request.getDayOfWeek())
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .build();

        return toResponse(timetableSlotRepository.save(slot));
    }

    public List<TimetableSlotResponse> getSlotsForFaculty(Long facultyId) {
        return timetableSlotRepository.findByFaculty_Id(facultyId).stream()
                .map(this::toResponse)
                .sorted(Comparator
                        .comparingInt((TimetableSlotResponse r) -> r.getDayOfWeek().getValue())
                        .thenComparing(TimetableSlotResponse::getStartTime))
                .toList();
    }

    public List<TimetableSlotResponse> getMySlots() {
        return getSlotsForFaculty(SecurityUtils.getCurrentUserId());
    }

    public void deleteSlot(Long slotId) {
        TimetableSlot slot = timetableSlotRepository.findById(slotId)
                .orElseThrow(() -> new ResourceNotFoundException("Timetable slot not found with id: " + slotId));

        Long currentFacultyId = SecurityUtils.getCurrentUserId();
        if (!slot.getFaculty().getId().equals(currentFacultyId)) {
            throw new IllegalArgumentException("You can only delete your own timetable slots");
        }

        timetableSlotRepository.delete(slot);
    }

    private TimetableSlotResponse toResponse(TimetableSlot slot) {
        return TimetableSlotResponse.builder()
                .id(slot.getId())
                .facultyId(slot.getFaculty().getId())
                .facultyName(slot.getFaculty().getName())
                .dayOfWeek(slot.getDayOfWeek())
                .startTime(slot.getStartTime())
                .endTime(slot.getEndTime())
                .build();
    }
}