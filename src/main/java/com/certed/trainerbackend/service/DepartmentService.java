package com.certed.trainerbackend.service;

import com.certed.trainerbackend.dto.DepartmentRequest;
import com.certed.trainerbackend.entity.Department;

import java.util.List;

public interface DepartmentService {

    Department createDepartment(DepartmentRequest request);

    List<Department> getAllDepartments();

    Department getDepartmentById(Integer id);

    Department updateDepartment(Integer id, DepartmentRequest request);

    void deleteDepartment(Integer id);
}