package com.example.demo.service;

import com.example.demo.Exception.DuplicateResourceException;
import com.example.demo.Exception.ResourceNotFoundException;
import com.example.demo.dto.DepartmentRequest;
import com.example.demo.dto.DepartmentResponse;
import com.example.demo.entity.Department;
import com.example.demo.entity.Employee;
import com.example.demo.repo.DepartmentRepository;
import com.example.demo.repo.EmployeeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DepartmentService {

    private static final Logger logger = LoggerFactory.getLogger(DepartmentService.class);

    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;

    public DepartmentService(DepartmentRepository departmentRepository, EmployeeRepository employeeRepository) {
        this.departmentRepository = departmentRepository;
        this.employeeRepository = employeeRepository;
    }

    @Transactional
    public DepartmentResponse createDepartment(DepartmentRequest request) {
        logger.info("Creating department: {}", request.getName());

        if (departmentRepository.existsByName(request.getName())) {
            logger.warn("Failed to create department - name already exists: {}", request.getName());
            throw new DuplicateResourceException("Department name already exists");
        }

        Department dept = Department.builder()
                .name(request.getName())
                .description(request.getDescription())
                .location(request.getLocation())
                .build();

        if (request.getManagerId() != null) {
            Employee manager = employeeRepository.findById(request.getManagerId())
                    .orElseThrow(() -> {
                        logger.error("Manager not found with id: {}", request.getManagerId());
                        return new ResourceNotFoundException("Manager not found");
                    });
            dept.setManager(manager);
            logger.info("Assigned manager id: {} to department: {}", request.getManagerId(), request.getName());
        }

        Department saved = departmentRepository.save(dept);
        logger.info("Department created successfully: {}, id: {}", saved.getName(), saved.getId());
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public DepartmentResponse getDepartmentById(Long id) {
        logger.debug("Fetching department with id: {}", id);

        Department dept = departmentRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Department not found with id: {}", id);
                    return new ResourceNotFoundException("Department not found");
                });
        return toResponse(dept);
    }

    @Transactional(readOnly = true)
    public Page<DepartmentResponse> getAllDepartments(String search, Pageable pageable) {
        logger.debug("Fetching departments with search: {}", search);

        if (search != null && !search.isBlank()) {
            return departmentRepository.findByNameContainingIgnoreCase(search, pageable)
                    .map(this::toResponse);
        }
        return departmentRepository.findAll(pageable).map(this::toResponse);
    }

    @Transactional
    public DepartmentResponse updateDepartment(Long id, DepartmentRequest request) {
        logger.info("Updating department with id: {}", id);

        Department dept = departmentRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Department not found with id: {}", id);
                    return new ResourceNotFoundException("Department not found");
                });

        if (request.getName() != null && !request.getName().equals(dept.getName())) {
            if (departmentRepository.existsByName(request.getName())) {
                logger.warn("Failed to update department - name already exists: {}", request.getName());
                throw new DuplicateResourceException("Department name already exists");
            }
            logger.info("Updating department name from {} to {}", dept.getName(), request.getName());
            dept.setName(request.getName());
        }
        if (request.getDescription() != null) {
            logger.info("Updating description for department: {}", id);
            dept.setDescription(request.getDescription());
        }
        if (request.getLocation() != null) {
            logger.info("Updating location for department: {}", id);
            dept.setLocation(request.getLocation());
        }

        if (request.getManagerId() != null) {
            Employee manager = employeeRepository.findById(request.getManagerId())
                    .orElseThrow(() -> {
                        logger.error("Manager not found with id: {}", request.getManagerId());
                        return new ResourceNotFoundException("Manager not found");
                    });
            dept.setManager(manager);
            logger.info("Updated manager to id: {} for department: {}", request.getManagerId(), id);
        }

        Department updated = departmentRepository.save(dept);
        logger.info("Department updated successfully: {}, id: {}", updated.getName(), updated.getId());
        return toResponse(updated);
    }

    @Transactional
    public void deleteDepartment(Long id) {
        logger.info("Deleting department with id: {}", id);

        Department dept = departmentRepository.findById(id)
                .orElseThrow(() -> {
                    logger.warn("Department not found with id: {}", id);
                    return new ResourceNotFoundException("Department not found");
                });

        if (!dept.getEmployees().isEmpty()) {
            logger.warn("Cannot delete department {} - has {} active employees",
                    dept.getName(), dept.getEmployees().size());
            throw new DuplicateResourceException("Cannot delete department with active employees");
        }

        departmentRepository.delete(dept);
        logger.info("Department deleted successfully: {}, id: {}", dept.getName(), dept.getId());
    }

    private DepartmentResponse toResponse(Department d) {
        DepartmentResponse res = new DepartmentResponse();
        res.setId(d.getId());
        res.setName(d.getName());
        res.setDescription(d.getDescription());
        res.setLocation(d.getLocation());
        if (d.getManager() != null) {
            res.setManagerId(d.getManager().getId());
            res.setManagerName(d.getManager().getFullName());
        }
        res.setEmployeeCount(d.getEmployees().size());
        res.setCreatedAt(d.getCreatedAt());
        res.setUpdatedAt(d.getUpdatedAt());
        return res;
    }
}