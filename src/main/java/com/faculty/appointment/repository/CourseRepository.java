package com.faculty.appointment.repository;

import com.faculty.appointment.model.Course;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CourseRepository extends JpaRepository<Course, Long> {

    List<Course> findByFaculty_Id(Long facultyId);
}