package com.faculty.appointment.service;

import com.faculty.appointment.dto.CourseResponse;
import com.faculty.appointment.dto.FacultyResponse;
import com.faculty.appointment.exception.ResourceNotFoundException;
import com.faculty.appointment.model.AvailabilityStatus;
import com.faculty.appointment.model.Faculty;
import com.faculty.appointment.repository.FacultyRepository;
import com.faculty.appointment.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FacultyService {

    private final FacultyRepository facultyRepository;

    public List<FacultyResponse> searchFaculty(String search, String department, AvailabilityStatus availability) {
        String normalizedSearch = search == null ? null : search.trim().toLowerCase();

        return facultyRepository.findAll().stream()
                .filter(f -> normalizedSearch == null || normalizedSearch.isBlank()
                        || f.getName().toLowerCase().contains(normalizedSearch)
                        || (f.getDepartment() != null && f.getDepartment().toLowerCase().contains(normalizedSearch)))
                .filter(f -> department == null || department.isBlank() || department.equalsIgnoreCase(f.getDepartment()))
                .filter(f -> availability == null || availability == f.getAvailabilityStatus())
                .map(this::toFacultyResponse)
                .toList();
    }

    public List<String> getDistinctDepartments() {
        return facultyRepository.findAll().stream()
                .map(Faculty::getDepartment)
                .filter(d -> d != null && !d.isBlank())
                .distinct()
                .sorted()
                .toList();
    }

    public FacultyResponse getFacultyById(Long id) {
        Faculty faculty = facultyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Faculty not found with id: " + id));
        return toFacultyResponse(faculty);
    }

    public FacultyResponse updateAvailability(Long facultyId, AvailabilityStatus status) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        if (!currentUserId.equals(facultyId)) {
            throw new IllegalArgumentException("You can only update your own availability");
        }

        Faculty faculty = facultyRepository.findById(facultyId)
                .orElseThrow(() -> new ResourceNotFoundException("Faculty not found with id: " + facultyId));
        faculty.setAvailabilityStatus(status);
        return toFacultyResponse(facultyRepository.save(faculty));
    }

    public List<CourseResponse> getCoursesForFaculty(Long facultyId) {
        Faculty faculty = facultyRepository.findById(facultyId)
                .orElseThrow(() -> new ResourceNotFoundException("Faculty not found with id: " + facultyId));

        return faculty.getCourses().stream()
                .map(course -> CourseResponse.builder()
                        .id(course.getId())
                        .courseCode(course.getCourseCode())
                        .courseName(course.getCourseName())
                        .facultyId(faculty.getId())
                        .facultyName(faculty.getName())
                        .build())
                .toList();
    }

    private FacultyResponse toFacultyResponse(Faculty faculty) {
        return FacultyResponse.builder()
                .id(faculty.getId())
                .name(faculty.getName())
                .email(faculty.getEmail())
                .department(faculty.getDepartment())
                .cabinNumber(faculty.getCabinNumber())
                .availabilityStatus(faculty.getAvailabilityStatus())
                .build();
    }
}