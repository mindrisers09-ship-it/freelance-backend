
package com.certed.trainerbackend.repository;

import com.certed.trainerbackend.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EmployeeRepository
        extends JpaRepository<Employee, Integer> {

    Optional<Employee> findByEmail(String email);

    Optional<Employee> findByEmailIgnoreCase(String email);

    boolean existsByEmail(String email);

    boolean existsByEmpCode(String empCode);

    boolean existsByEmailIgnoreCase(String email);
}
