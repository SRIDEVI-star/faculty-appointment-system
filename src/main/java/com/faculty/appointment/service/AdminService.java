package com.faculty.appointment.service;

import com.faculty.appointment.exception.ResourceNotFoundException;
import com.faculty.appointment.model.Faculty;
import com.faculty.appointment.model.Student;
import com.faculty.appointment.repository.FacultyRepository;
import com.faculty.appointment.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final StudentRepository studentRepository;
    private final FacultyRepository facultyRepository;

    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    public List<Faculty> getAllFaculty() {
        return facultyRepository.findAll();
    }

    public void deactivateStudent(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id));
        student.setActive(false);
        studentRepository.save(student);
    }

    public void reactivateStudent(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id));
        student.setActive(true);
        studentRepository.save(student);
    }

    public void deactivateFaculty(Long id) {
        Faculty faculty = facultyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Faculty not found with id: " + id));
        faculty.setActive(false);
        facultyRepository.save(faculty);
    }

    public void reactivateFaculty(Long id) {
        Faculty faculty = facultyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Faculty not found with id: " + id));
        faculty.setActive(true);
        facultyRepository.save(faculty);
    }

    public List<String> getAllDepartments() {
        return facultyRepository.findAll().stream()
                .map(Faculty::getDepartment)
                .filter(dept -> dept != null && !dept.isBlank())
                .distinct()
                .toList();
    }
}