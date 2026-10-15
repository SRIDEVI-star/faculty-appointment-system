package com.faculty.appointment.repository;

import com.faculty.appointment.model.AvailabilityStatus;
import com.faculty.appointment.model.Faculty;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FacultyRepository extends JpaRepository<Faculty, Long> {

    Optional<Faculty> findByEmail(String email);

    List<Faculty> findByAvailabilityStatus(AvailabilityStatus status);

    List<Faculty> findByDepartment(String department);
}