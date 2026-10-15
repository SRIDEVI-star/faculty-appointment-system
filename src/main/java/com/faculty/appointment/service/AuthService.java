package com.faculty.appointment.service;

import com.faculty.appointment.dto.AuthResponse;
import com.faculty.appointment.dto.LoginRequest;
import com.faculty.appointment.dto.RegisterRequest;
import com.faculty.appointment.model.*;
import com.faculty.appointment.repository.AdminRepository;
import com.faculty.appointment.repository.FacultyRepository;
import com.faculty.appointment.repository.StudentRepository;
import com.faculty.appointment.repository.UserRepository;
import com.faculty.appointment.security.JwtService;
import com.faculty.appointment.security.UserDetailsImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final FacultyRepository facultyRepository;
    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email is already registered");
        }

        User savedUser;

        switch (request.getRole()) {
            case STUDENT -> savedUser = studentRepository.save(
                    Student.builder()
                            .name(request.getName())
                            .email(request.getEmail())
                            .password(passwordEncoder.encode(request.getPassword()))
                            .role(Role.STUDENT)
                            .rollNumber(request.getRollNumber())
                            .department(request.getDepartment())
                            .build()
            );
            case FACULTY -> savedUser = facultyRepository.save(
                    Faculty.builder()
                            .name(request.getName())
                            .email(request.getEmail())
                            .password(passwordEncoder.encode(request.getPassword()))
                            .role(Role.FACULTY)
                            .department(request.getDepartment())
                            .cabinNumber(request.getCabinNumber())
                            .availabilityStatus(AvailabilityStatus.NOT_AVAILABLE)
                            .build()
            );
            case ADMIN -> savedUser = adminRepository.save(
                    Admin.builder()
                            .name(request.getName())
                            .email(request.getEmail())
                            .password(passwordEncoder.encode(request.getPassword()))
                            .role(Role.ADMIN)
                            .build()
            );
            default -> throw new IllegalArgumentException("Invalid role");
        }

        String token = jwtService.generateToken(new UserDetailsImpl(savedUser));

        return AuthResponse.builder()
                .token(token)
                .id(savedUser.getId())
                .name(savedUser.getName())
                .email(savedUser.getEmail())
                .role(savedUser.getRole())
                .build();
    }

    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new IllegalStateException("User not found after authentication"));

        if (!user.isActive()) {
            throw new IllegalArgumentException("This account has been deactivated. Contact admin for assistance.");
        }

        String token = jwtService.generateToken(userDetails);

        return AuthResponse.builder()
                .token(token)
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                .build();
    }
}