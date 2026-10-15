package com.faculty.appointment.service;

import com.faculty.appointment.exception.ResourceNotFoundException;
import com.faculty.appointment.model.Student;
import com.faculty.appointment.repository.StudentRepository;
import com.faculty.appointment.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class StudentService {

    private final StudentRepository studentRepository;

    public Student getCurrentStudentProfile() {
        Long studentId = SecurityUtils.getCurrentUserId();
        return studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + studentId));
    }
}