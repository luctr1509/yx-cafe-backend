package com.yx.cafe.service;

import com.yx.cafe.dto.request.EmployeeRegisterRequest;
import com.yx.cafe.dto.request.LoginRequest;
import com.yx.cafe.dto.request.RegisterRequest;
import com.yx.cafe.dto.response.LoginResponse;
import com.yx.cafe.dto.response.SuccessResponse;
import com.yx.cafe.dto.response.TokenValidationResponse;
import com.yx.cafe.enums.EmployeePosition;
import com.yx.cafe.enums.UserRole;
import com.yx.cafe.exception.BusinessException;
import com.yx.cafe.exception.DatabaseException;
import com.yx.cafe.exception.NotFoundException;
import com.yx.cafe.exception.ValidationException;
import com.yx.cafe.model.Employee;
import com.yx.cafe.model.User;
import com.yx.cafe.model.security.UserPrincipal;
import com.yx.cafe.repository.UserRepository;
import com.yx.cafe.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public TokenValidationResponse validateToken(String authHeader) {
        try {

            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                throw new ValidationException("Invalid authorization header");
            }

            String token = authHeader.substring(7);
            String email = jwtUtil.extractUsername(token);
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new NotFoundException("User not found"));

            boolean isValid = jwtUtil.validateToken(token, new UserPrincipal(user));
            return new TokenValidationResponse(isValid, isValid ? user.getRole().name() : null);

        } catch (NotFoundException | ValidationException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException("Token validation failed: " + e.getMessage());
        }
    }

    public SuccessResponse register(RegisterRequest request) {
        try {
            if (userRepository.existsByEmail(request.getEmail())) {
                throw new ValidationException("Email is already in use");
            }

            User user = User.builder()
                    .email(request.getEmail())
                    .password(passwordEncoder.encode(request.getPassword()))
                    .firstName(request.getFirstName())
                    .lastName(request.getLastName())
                    .role(UserRole.CUSTOMER)
                    .build();

            userRepository.save(user);

            return new SuccessResponse("User registered successfully!");

        } catch (ValidationException e) {
            throw e;
        } catch (Exception e) {
            throw new DatabaseException("Failed to register user: " + e.getMessage());
        }

    }

    public LoginResponse login(LoginRequest request) {
        try {
            User user = userRepository.findByEmail(request.getEmail())
                    .orElseThrow(() -> new ValidationException("Invalid email or password"));

            if (user instanceof  Employee employee && employee.getPosition() == EmployeePosition.NONE) {
                throw new ValidationException("Employee is not approved yet");
            }

            if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
                throw new ValidationException("Invalid email or password");
            }

            String token = jwtUtil.generateToken(new UserPrincipal(user));
            return new LoginResponse(token);

        } catch (ValidationException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException("Login failed: " + e.getMessage());
        }
    }

    public SuccessResponse registerEmployee(EmployeeRegisterRequest request) {
        try {
            if (userRepository.findByEmail(request.getEmail()).isPresent()) {
                throw new ValidationException("Email is already in use");
            }

            Employee employee = Employee.builder()
                    .email(request.getEmail())
                    .password(passwordEncoder.encode(request.getPassword()))
                    .firstName(request.getFirstName())
                    .lastName(request.getLastName())
                    .role(UserRole.EMPLOYEE)
                    .position(EmployeePosition.NONE)
                    .gender(request.getGender())
                    .phone(request.getPhone())
                    .address(request.getAddress())
                    .dateOfBirth(request.getDateOfBirth())
                    .hireDate(LocalDate.now())
                    .avatarUrl(request.getAvatarUrl())
                    .build();

            userRepository.save(employee);

            return new SuccessResponse("Employee registered successfully!");

        } catch (ValidationException e) {
            throw e;
        } catch (Exception e) {
            throw new DatabaseException("Failed to register employee: " + e.getMessage());
        }
    }
}

