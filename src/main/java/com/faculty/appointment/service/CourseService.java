package com.faculty.appointment.service;

import com.faculty.appointment.dto.CourseRequest;
import com.faculty.appointment.dto.CourseResponse;
import com.faculty.appointment.exception.ResourceNotFoundException;
import com.faculty.appointment.model.Course;
import com.faculty.appointment.model.Faculty;
import com.faculty.appointment.repository.CourseRepository;
import com.faculty.appointment.repository.FacultyRepository;
import com.faculty.appointment.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CourseService {

    private final CourseRepository courseRepository;
    private final FacultyRepository facultyRepository;

    public CourseResponse createCourse(CourseRequest request) {
        Long facultyId = SecurityUtils.getCurrentUserId();
        Faculty faculty = facultyRepository.findById(facultyId)
                .orElseThrow(() -> new ResourceNotFoundException("Faculty not found with id: " + facultyId));

        Course course = Course.builder()
                .courseCode(request.getCourseCode())
                .courseName(request.getCourseName())
                .faculty(faculty)
                .build();

        return toCourseResponse(courseRepository.save(course));
    }

    public List<CourseResponse> getAllCourses() {
        return courseRepository.findAll().stream()
                .map(this::toCourseResponse)
                .toList();
    }

    public CourseResponse updateCourse(Long courseId, CourseRequest request) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + courseId));

        Long currentFacultyId = SecurityUtils.getCurrentUserId();
        if (!course.getFaculty().getId().equals(currentFacultyId)) {
            throw new IllegalArgumentException("You can only update your own courses");
        }

        course.setCourseCode(request.getCourseCode());
        course.setCourseName(request.getCourseName());
        return toCourseResponse(courseRepository.save(course));
    }

    public void deleteCourse(Long courseId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + courseId));

        Long currentFacultyId = SecurityUtils.getCurrentUserId();
        if (!course.getFaculty().getId().equals(currentFacultyId)) {
            throw new IllegalArgumentException("You can only delete your own courses");
        }

        courseRepository.delete(course);
    }

    private CourseResponse toCourseResponse(Course course) {
        return CourseResponse.builder()
                .id(course.getId())
                .courseCode(course.getCourseCode())
                .courseName(course.getCourseName())
                .facultyId(course.getFaculty().getId())
                .facultyName(course.getFaculty().getName())
                .build();
    }
}