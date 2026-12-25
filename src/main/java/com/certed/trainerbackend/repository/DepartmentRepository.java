package com.certed.trainerbackend.repository;

import com.certed.trainerbackend.entity.Department;
import com.certed.trainerbackend.entity.DepartmentStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DepartmentRepository extends JpaRepository<Department, Integer> {

    List<Department> findByStatus(DepartmentStatus status);

    boolean existsByDepartmentNameIgnoreCase(String departmentName);
}