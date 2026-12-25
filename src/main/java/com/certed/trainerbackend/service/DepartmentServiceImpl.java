package com.certed.trainerbackend.service;

import com.certed.trainerbackend.dto.DepartmentRequest;
import com.certed.trainerbackend.entity.Department;
import com.certed.trainerbackend.entity.DepartmentStatus;
import com.certed.trainerbackend.repository.DepartmentRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DepartmentServiceImpl implements DepartmentService {

    private final DepartmentRepository departmentRepository;

    public DepartmentServiceImpl(
            DepartmentRepository departmentRepository) {
        this.departmentRepository = departmentRepository;
    }

    @Override
    public Department createDepartment(DepartmentRequest request) {

        if (request.getDepartmentName() == null ||
                request.getDepartmentName().trim().isEmpty()) {

            throw new RuntimeException("Department name is required");
        }

        String departmentName =
                request.getDepartmentName().trim();

        if (departmentRepository
                .existsByDepartmentNameIgnoreCase(departmentName)) {

            throw new RuntimeException(
                    "Department already exists"
            );
        }

        Department department = new Department();

        department.setDepartmentName(departmentName);
        department.setDescription(request.getDescription());
        department.setRemark(request.getRemark());

        if (request.getStatus() != null) {
            department.setStatus(request.getStatus());
        } else {
            department.setStatus(DepartmentStatus.ACTIVE);
        }

        return departmentRepository.save(department);
    }

    @Override
    public List<Department> getAllDepartments() {

        return departmentRepository.findAll();
    }

    @Override
    public Department getDepartmentById(Integer id) {

        return departmentRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Department not found with id: " + id
                        )
                );
    }

    @Override
    public Department updateDepartment(
            Integer id,
            DepartmentRequest request) {

        Department department =
                departmentRepository.findById(id)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Department not found with id: " + id
                                )
                        );

        if (request.getDepartmentName() != null &&
                !request.getDepartmentName().trim().isEmpty()) {

            String departmentName =
                    request.getDepartmentName().trim();

            department.setDepartmentName(departmentName);
        }

        department.setDescription(request.getDescription());
        department.setRemark(request.getRemark());

        if (request.getStatus() != null) {
            department.setStatus(request.getStatus());
        }

        return departmentRepository.save(department);
    }

    @Override
    public void deleteDepartment(Integer id) {

        if (!departmentRepository.existsById(id)) {

            throw new RuntimeException(
                    "Department not found with id: " + id
            );
        }

        departmentRepository.deleteById(id);
    }
}