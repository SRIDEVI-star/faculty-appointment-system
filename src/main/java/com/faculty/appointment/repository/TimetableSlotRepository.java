package com.faculty.appointment.repository;

import com.faculty.appointment.model.TimetableSlot;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TimetableSlotRepository extends JpaRepository<TimetableSlot, Long> {

    List<TimetableSlot> findByFaculty_Id(Long facultyId);
}