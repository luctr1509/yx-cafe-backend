package com.yx.cafe.service;

import com.yx.cafe.dto.request.EmployeeApproveRequest;
import com.yx.cafe.dto.request.EmployeeUpdateRequest;
import com.yx.cafe.dto.request.SalaryUpdateRequest;
import com.yx.cafe.dto.response.EmployeeResponse;
import com.yx.cafe.dto.response.SuccessResponse;
import com.yx.cafe.enums.EmployeePosition;
import com.yx.cafe.exception.BusinessException;
import com.yx.cafe.exception.DatabaseException;
import com.yx.cafe.exception.NotFoundException;
import com.yx.cafe.exception.ValidationException;
import com.yx.cafe.model.Employee;
import com.yx.cafe.model.User;
import com.yx.cafe.model.WorkShift;
import com.yx.cafe.model.security.UserPrincipal;
import com.yx.cafe.repository.UserRepository;
import com.yx.cafe.repository.WorkShiftRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final UserRepository userRepository;
    private final WorkShiftRepository workShiftRepository;

    public EmployeeResponse getCurrentEmployee() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
            String loggedInUserId = userPrincipal.getId();

            User user = userRepository.findById(loggedInUserId)
                    .orElseThrow(() -> new NotFoundException("Employee not found with id: " + loggedInUserId));

            if (!(user instanceof Employee employee)) {
                throw new BusinessException("User is not an employee");
            } else {
                EmployeeResponse response = new EmployeeResponse();
                response.setEmail(user.getEmail());
                response.setFirstName(user.getFirstName());
                response.setLastName(user.getLastName());
                response.setRole(user.getRole());

                response.setPosition(employee.getPosition());
                response.setSalary(employee.getSalary());
                response.setHireDate(employee.getHireDate());
                response.setGender(employee.getGender());
                response.setPhone(employee.getPhone());
                response.setAddress(employee.getAddress());
                response.setDateOfBirth(employee.getDateOfBirth());
                response.setAvatarUrl(employee.getAvatarUrl());

                return response;
            }

        } catch (BusinessException | NotFoundException e) {
            throw e;
        } catch (Exception e) {
            throw new DatabaseException("Failed to retrieve employee: " + e.getMessage());
        }
    }

    public SuccessResponse approveEmployee(String id, EmployeeApproveRequest request) {
        try {
            EmployeePosition position = request.getPosition();
            Double salary = request.getSalary();

            if (position == null || position == EmployeePosition.NONE) {
                throw new ValidationException("Position cannot be null or NONE");
            }
            if (salary == null || salary <= 0) {
                throw new ValidationException("Salary must be positive");
            }

            userRepository.findById(id)
                    .map(user -> {
                        if (!(user instanceof Employee employee)) {
                            throw new BusinessException("User is not an employee");
                        }

                        if (employee.getPosition() != null && employee.getPosition() != EmployeePosition.NONE) {
                            throw new BusinessException("Employee is already approved");
                        }

                        employee.setPosition(position);
                        employee.setSalary(salary);
                        employee.setHireDate(LocalDate.now());
                        employee.setRemainingLeaves(16);
                        return userRepository.save(employee);
                    })
                    .orElseThrow(() -> new NotFoundException("Employee not found with id: " + id));

            return new SuccessResponse("Employee approved successfully");
        } catch (ValidationException | BusinessException | NotFoundException e) {
            throw e;
        } catch (Exception e) {
            throw new DatabaseException("Failed to approve employee: " + e.getMessage());
        }
    }

    public List<Employee> getSignedEmployees() {
        try {
            return userRepository.findAll().stream()
                    .filter(user -> user instanceof Employee)
                    .map(user -> (Employee) user)
                    .filter(employee -> employee.getPosition() != null &&
                            employee.getPosition() != EmployeePosition.NONE)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            throw new DatabaseException("Failed to retrieve signed employees: " + e.getMessage());
        }
    }

    public List<Employee> getUnsignedEmployees() {
        try {
            return userRepository.findAll().stream()
                    .filter(user -> user instanceof Employee)
                    .map(user -> (Employee) user)
                    .filter(employee -> employee.getPosition() == null ||
                            employee.getPosition() == EmployeePosition.NONE)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            throw new DatabaseException("Failed to retrieve unsigned employees: " + e.getMessage());
        }
    }

    public SuccessResponse updateEmployeeSalary(String id, SalaryUpdateRequest request) {
        try {
            Double salary = request.getSalary();
            if (salary == null || salary <= 0) {
                throw new ValidationException("Salary must be positive");
            }

            userRepository.findById(id)
                    .map(user -> {
                        if (!(user instanceof Employee employee)) {
                            throw new BusinessException("User is not an employee");
                        }
                        employee.setSalary(salary);
                        return userRepository.save(employee);
                    })
                    .orElseThrow(() -> new NotFoundException("Employee not found with id: " + id));

            return new SuccessResponse("Employee salary updated successfully");
        } catch (ValidationException | BusinessException | NotFoundException e) {
            throw e;
        } catch (Exception e) {
            throw new DatabaseException("Failed to update employee salary: " + e.getMessage());
        }
    }

    public SuccessResponse rejectEmployee(String id) {
        try {
            Employee employee = userRepository.findById(id)
                    .map(user -> {
                        if (!(user instanceof Employee)) {
                            throw new BusinessException("User is not an employee");
                        }
                        return (Employee) user;
                    })
                    .orElseThrow(() -> new NotFoundException("Employee not found with id: " + id));

            userRepository.delete(employee);
            return new SuccessResponse("Employee rejected successfully");
        } catch (BusinessException | NotFoundException e) {
            throw e;
        } catch (Exception e) {
            throw new DatabaseException("Failed to reject employee: " + e.getMessage());
        }
    }

    public SuccessResponse updateEmployeeDetails(EmployeeUpdateRequest updateRequest) {
        try {
            if (updateRequest == null) {
                throw new ValidationException("Employee update request cannot be null");
            }
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
            String loggedInUserId = userPrincipal.getId();

            userRepository.findById(loggedInUserId)
                    .map(user -> {
                        if (!(user instanceof Employee employee)) {
                            throw new BusinessException("User is not an employee");
                        }

                        employee.setFirstName(updateRequest.getFirstName());
                        employee.setLastName(updateRequest.getLastName());
                        employee.setGender(updateRequest.getGender());
                        employee.setPhone(updateRequest.getPhone());
                        employee.setAddress(updateRequest.getAddress());
                        employee.setDateOfBirth(updateRequest.getDateOfBirth());
                        return userRepository.save(employee);
                    })
                    .orElseThrow(() -> new NotFoundException("Employee not found with id: " + loggedInUserId));

            return new SuccessResponse("Employee details updated successfully");
        } catch (ValidationException | BusinessException | NotFoundException e) {
            throw e;
        } catch (Exception e) {
            throw new DatabaseException("Failed to update employee details: " + e.getMessage());
        }
    }

    public List<Employee> getEmployeesByWorkShiftId(String shiftId) {
        try {
            WorkShift shift = workShiftRepository.findById(shiftId)
                    .orElseThrow(() -> new NotFoundException("WorkShift not found with id: " + shiftId));

            return userRepository.findAllById(shift.getEmployeeIds()).stream()
                    .filter(user -> user instanceof Employee)
                    .map(user -> (Employee) user)
                    .toList();
        } catch (NotFoundException e) {
            throw e;
        } catch (Exception e) {
            throw new DatabaseException("Failed to retrieve employees by work shift: " + e.getMessage());
        }
    }
}
