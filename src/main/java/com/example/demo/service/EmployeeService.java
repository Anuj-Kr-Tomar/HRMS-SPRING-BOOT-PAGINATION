package com.example.demo.service;

import com.example.demo.Exception.DuplicateResourceException;
import com.example.demo.Exception.ResourceNotFoundException;
import com.example.demo.dto.CreateEmployeeRequest;
import com.example.demo.dto.UpdateEmployeeRequest;
import com.example.demo.dto.EmployeeResponse;
import com.example.demo.entity.Department;
import com.example.demo.entity.Employee;
import com.example.demo.entity.EmploymentStatus;
import com.example.demo.repo.DepartmentRepository;
import com.example.demo.repo.EmployeeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class EmployeeService {

    private static final Logger logger = LoggerFactory.getLogger(EmployeeService.class);

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;

    public EmployeeService(EmployeeRepository employeeRepository,
                           DepartmentRepository departmentRepository) {
        this.employeeRepository = employeeRepository;
        this.departmentRepository = departmentRepository;
    }

    @Transactional
    public EmployeeResponse createEmployee(CreateEmployeeRequest request) {
        logger.info("Creating employee for email: {}", request.getEmail());

        if (employeeRepository.existsByEmail(request.getEmail())) {
            logger.warn("Failed to create employee - email already exists: {}", request.getEmail());
            throw new DuplicateResourceException("Email already exists");
        }

        Department dept = departmentRepository.findById(request.getDepartmentId())
                .orElseThrow(() -> {
                    logger.error("Department not found with id: {}", request.getDepartmentId());
                    return new ResourceNotFoundException("Department not found");
                });

        Employee employee = Employee.builder()
                .employeeCode(generateEmployeeCode())
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .gender(request.getGender())
                .dateOfBirth(request.getDateOfBirth())
                .joiningDate(request.getJoiningDate())
                .department(dept)
                .designation(request.getDesignation())
                .salary(request.getSalary())
                .status(EmploymentStatus.ACTIVE)
                .build();

        if (request.getManagerId() != null) {
            Employee manager = employeeRepository.findById(request.getManagerId())
                    .orElseThrow(() -> {
                        logger.error("Manager not found with id: {}", request.getManagerId());
                        return new ResourceNotFoundException("Manager not found");
                    });
            employee.setManager(manager);
            logger.info("Assigned manager id: {} to employee", request.getManagerId());
        }

        Employee saved = employeeRepository.save(employee);
        logger.info("Employee created successfully: {}, code: {}", saved.getEmail(), saved.getEmployeeCode());
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public EmployeeResponse getEmployeeById(Long id) {
        logger.debug("Fetching employee with id: {}", id);

        Employee emp = employeeRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Employee not found with id: {}", id);
                    return new ResourceNotFoundException("Employee not found");
                });
        return toResponse(emp);
    }

    @Transactional(readOnly = true)
    public Page<EmployeeResponse> getAllEmployees(String search, Long departmentId,
                                                  EmploymentStatus status, Pageable pageable) {
        logger.debug("Fetching employees with search: {}, departmentId: {}, status: {}", search, departmentId, status);

        if (search != null && !search.isBlank()) {
            return employeeRepository
                    .findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
                            search, search, search, pageable)
                    .map(this::toResponse);
        }
        if (departmentId != null) {
            return employeeRepository.findByDepartmentId(departmentId, pageable)
                    .map(this::toResponse);
        }
        if (status != null) {
            return employeeRepository.findByStatus(status, pageable)
                    .map(this::toResponse);
        }
        return employeeRepository.findByStatus(EmploymentStatus.ACTIVE, pageable).map(this::toResponse);
    }

    @Transactional
    public EmployeeResponse updateEmployee(Long id, UpdateEmployeeRequest request) {
        logger.info("Updating employee with id: {}", id);

        Employee emp = employeeRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Employee not found with id: {}", id);
                    return new ResourceNotFoundException("Employee not found");
                });

        if (request.getPhone() != null) emp.setPhone(request.getPhone());
        if (request.getDesignation() != null) {
            logger.info("Updating designation from {} to {}", emp.getDesignation(), request.getDesignation());
            emp.setDesignation(request.getDesignation());
        }
        if (request.getSalary() != null) emp.setSalary(request.getSalary());
        if (request.getJoiningDate() != null) emp.setJoiningDate(request.getJoiningDate());

        if (request.getDepartmentId() != null) {
            Department dept = departmentRepository.findById(request.getDepartmentId())
                    .orElseThrow(() -> {
                        logger.error("Department not found with id: {}", request.getDepartmentId());
                        return new ResourceNotFoundException("Department not found");
                    });
            emp.setDepartment(dept);
            logger.info("Updated department to id: {}", request.getDepartmentId());
        }

        if (request.getManagerId() != null) {
            Employee manager = employeeRepository.findById(request.getManagerId())
                    .orElseThrow(() -> {
                        logger.error("Manager not found with id: {}", request.getManagerId());
                        return new ResourceNotFoundException("Manager not found");
                    });
            emp.setManager(manager);
            logger.info("Updated manager to id: {}", request.getManagerId());
        }

        Employee updated = employeeRepository.save(emp);
        logger.info("Employee updated successfully: {}, id: {}", updated.getEmail(), updated.getId());
        return toResponse(updated);
    }

    @Transactional
    public void deleteEmployee(Long id) {
        logger.info("Soft deleting employee with id: {}", id);

        Employee emp = employeeRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Employee not found with id: {}", id);
                    return new ResourceNotFoundException("Employee not found");
                });

        emp.setStatus(EmploymentStatus.TERMINATED);
        employeeRepository.save(emp);
        logger.info("Employee soft deleted (TERMINATED): {}, id: {}", emp.getEmail(), emp.getId());
    }

    private String generateEmployeeCode() {
        return "EMP-" + java.time.Year.now().getValue() + "-" +
                UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
    }

    private EmployeeResponse toResponse(Employee e) {
        EmployeeResponse res = new EmployeeResponse();
        res.setId(e.getId());
        res.setEmployeeCode(e.getEmployeeCode());
        res.setFirstName(e.getFirstName());
        res.setLastName(e.getLastName());
        res.setEmail(e.getEmail());
        res.setPhone(e.getPhone());
        res.setJoiningDate(e.getJoiningDate());
        res.setDesignation(e.getDesignation());
        res.setDepartmentId(e.getDepartment().getId());
        res.setDepartmentName(e.getDepartment().getName());
        if (e.getManager() != null) res.setManagerId(e.getManager().getId());
        res.setSalary(e.getSalary());
        res.setStatus(e.getStatus());
        res.setCreatedAt(e.getCreatedAt());
        res.setUpdatedAt(e.getUpdatedAt());
        return res;
    }
}