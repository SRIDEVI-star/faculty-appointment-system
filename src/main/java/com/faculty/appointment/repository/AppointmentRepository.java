package com.faculty.appointment.repository;

import com.faculty.appointment.model.Appointment;
import com.faculty.appointment.model.AppointmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    List<Appointment> findByStudent_Id(Long studentId);

    List<Appointment> findByFaculty_Id(Long facultyId);

    List<Appointment> findByFaculty_IdAndStatus(Long facultyId, AppointmentStatus status);

    List<Appointment> findByStudent_IdAndStatus(Long studentId, AppointmentStatus status);
}