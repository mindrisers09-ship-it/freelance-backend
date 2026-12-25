package com.certed.trainerbackend.service;

import com.certed.trainerbackend.entity.AccountStatus;
import com.certed.trainerbackend.entity.Employee;
import com.certed.trainerbackend.entity.User;
import com.certed.trainerbackend.repository.EmployeeRepository;
import com.certed.trainerbackend.repository.UserRepository;
import java.util.Set;
import java.util.HashSet;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.security.SecureRandom;
import java.util.List;
import java.util.Optional;

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // Email Service
    private final EmailService emailService;

    public EmployeeService(
            EmployeeRepository employeeRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            EmailService emailService
    ) {
        this.employeeRepository = employeeRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
    }


    // =========================================================
    // GET ALL EMPLOYEES
    // =========================================================

    public List<Employee> getAllEmployees() {

        return employeeRepository.findAll();
    }


    // =========================================================
    // GET EMPLOYEE BY ID
    // =========================================================

    public Optional<Employee> getEmployeeById(Integer id) {

        return employeeRepository.findById(id);
    }


    // =========================================
    // GET EMPLOYEE BY EMAIL
    // CURRENT LOGGED-IN EMPLOYEE
    // =========================================

    public Optional<Employee> getEmployeeByEmail(String email) {

        if (email == null || email.trim().isEmpty()) {
            return Optional.empty();
        }

        return employeeRepository.findByEmail(
                email.trim().toLowerCase()
        );
    }



    // =========================================================
    // SAVE EMPLOYEE
    // EMPLOYEE + USER + EMAIL AUTOMATICALLY CREATE
    // =========================================================

    @Transactional
    public Employee saveEmployee(Employee employee) {

        // -----------------------------------------------------
        // Check Employee Email
        // -----------------------------------------------------

        if (employee.getEmail() == null ||
                employee.getEmail().trim().isEmpty()) {

            throw new RuntimeException(
                    "Employee email is required"
            );
        }

        String employeeEmail =
                employee.getEmail().trim().toLowerCase();


        // -----------------------------------------------------
        // Check if email already exists in USERS
        // -----------------------------------------------------

        if (userRepository.existsByEmail(employeeEmail)) {
    throw new ResponseStatusException(
        HttpStatus.CONFLICT,
        "An account with this email already exists. Please use another email."
    );
}


        // -----------------------------------------------------
        // Set normalized email
        // -----------------------------------------------------

        employee.setEmail(employeeEmail);


        // -----------------------------------------------------
        // SAVE EMPLOYEE
        // -----------------------------------------------------
// New employee accounts remain inactive until Admin activates them.
employee.setAccountStatus(AccountStatus.INACTIVE);

Employee savedEmployee =
        employeeRepository.save(employee);


        // -----------------------------------------------------
        // GENERATE EMPLOYEE CODE
        // -----------------------------------------------------

        String empCode = String.format(
                "EMP-%05d",
                savedEmployee.getId()
        );

        savedEmployee.setEmpCode(empCode);

        savedEmployee =
                employeeRepository.save(savedEmployee);


        // -----------------------------------------------------
        // GENERATE RANDOM PASSWORD
        // -----------------------------------------------------

        String generatedPassword =
                generatePassword();


        // -----------------------------------------------------
        // CREATE USER LOGIN ACCOUNT
        // -----------------------------------------------------

        User user = new User();

        user.setFullName(
                savedEmployee.getName()
        );

        user.setEmail(
                savedEmployee.getEmail()
        );

        // IMPORTANT:
        // Database me encrypted password save hoga
        user.setPassword(
                passwordEncoder.encode(
                        generatedPassword
                )
        );

      user.setRole("EMPLOYEE");

// Prevent login until Admin activates the employee account.
user.setEnabled(false);


        // -----------------------------------------------------
        // SAVE USER
        // -----------------------------------------------------

        userRepository.save(user);


        // -----------------------------------------------------
        // SEND LOGIN CREDENTIALS EMAIL
        // -----------------------------------------------------

        try {

            emailService.sendEmployeeCredentials(
                    savedEmployee.getEmail(),
                    savedEmployee.getName(),
                    generatedPassword
            );

            System.out.println(
                    "LOGIN CREDENTIAL EMAIL SENT TO: "
                            + savedEmployee.getEmail()
            );

        } catch (Exception emailError) {

            /*
             * Employee and User already created.
             *
             * Email failure should not hide the actual
             * employee creation.
             */

            System.err.println(
                    "=========================================="
            );

            System.err.println(
                    "EMPLOYEE CREATED BUT EMAIL FAILED"
            );

            System.err.println(
                    "Email: "
                            + savedEmployee.getEmail()
            );

            System.err.println(
                    "Email Error: "
                            + emailError.getMessage()
            );

            System.err.println(
                    "=========================================="
            );
        }


        // -----------------------------------------------------
        // DEVELOPMENT LOG
        // -----------------------------------------------------

        System.out.println(
                "=========================================="
        );

        System.out.println(
                "EMPLOYEE CREATED SUCCESSFULLY"
        );

        System.out.println(
                "Employee ID: "
                        + savedEmployee.getId()
        );

        System.out.println(
                "Employee Code: "
                        + savedEmployee.getEmpCode()
        );

        System.out.println(
                "Login Email: "
                        + savedEmployee.getEmail()
        );

        System.out.println(
                "Temporary Password: "
                        + generatedPassword
        );

        System.out.println(
                "Role: EMPLOYEE"
        );

        System.out.println(
                "=========================================="
        );


        return savedEmployee;
    }


    // =========================================================
    // UPDATE EMPLOYEE
    // EMP CODE WILL NOT CHANGE
    // =========================================================

    @Transactional
    public Employee updateEmployee(
            Integer id,
            Employee employeeDetails
    ) {

        Employee employee =
                employeeRepository.findById(id)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Employee not found with id: "
                                                + id
                                )
                        );


        // -----------------------------------------------------
        // OLD EMAIL
        // -----------------------------------------------------

        String oldEmail =
                employee.getEmail();

        String newEmail =
                employeeDetails.getEmail();


        if (newEmail != null) {
            newEmail =
                    newEmail.trim().toLowerCase();
        }


        // -----------------------------------------------------
        // BASIC DETAILS
        // -----------------------------------------------------

        employee.setName(
                employeeDetails.getName()
        );

        employee.setEmail(
                newEmail
        );

        employee.setPhone(
                employeeDetails.getPhone()
        );

        employee.setDesignation(
                employeeDetails.getDesignation()
        );

        employee.setDepartmentId(
                employeeDetails.getDepartmentId()
        );

        employee.setExperience(
                employeeDetails.getExperience()
        );

        employee.setSalary(
                employeeDetails.getSalary()
        );

        employee.setJoiningDate(
                employeeDetails.getJoiningDate()
        );

        employee.setLocation(
                employeeDetails.getLocation()
        );

        employee.setRemark(
                employeeDetails.getRemark()
        );


        // -----------------------------------------------------
        // DO NOT UPDATE EMPLOYEE CODE
        // -----------------------------------------------------

        Employee updatedEmployee =
                employeeRepository.save(employee);


        // -----------------------------------------------------
        // UPDATE USER ACCOUNT
        // -----------------------------------------------------

        if (oldEmail != null) {

            userRepository
                    .findByEmail(
                            oldEmail
                    )
                    .ifPresent(user -> {

                        user.setFullName(
                                updatedEmployee.getName()
                        );

                        user.setEmail(
                                updatedEmployee.getEmail()
                        );

                        userRepository.save(user);
                    });
        }


        return updatedEmployee;
    }


    //update employee status

    // =========================================================
// UPDATE EMPLOYEE ACCOUNT STATUS
// =========================================================


@Transactional
public Employee updateEmployeeAccountStatus(
        Integer id,
        AccountStatus accountStatus
) {
    if (accountStatus == null) {
        throw new IllegalArgumentException(
                "Account status is required."
        );
    }

    Employee employee = employeeRepository.findById(id)
            .orElseThrow(() ->
                    new RuntimeException(
                            "Employee not found with id: " + id
                    )
            );

    String email = employee.getEmail();

    if (email == null || email.trim().isEmpty()) {
        throw new RuntimeException(
                "Employee email is missing."
        );
    }

    User user = userRepository.findByEmailIgnoreCase(email.trim())
            .orElseThrow(() ->
                    new RuntimeException(
                            "Linked employee login account not found."
                    )
            );

    if (!"EMPLOYEE".equalsIgnoreCase(user.getRole())) {
        throw new RuntimeException(
                "Linked account is not an employee account."
        );
    }

    employee.setAccountStatus(accountStatus);

    // ACTIVE enables login; INACTIVE disables login.
    user.setEnabled(accountStatus == AccountStatus.ACTIVE);

    userRepository.save(user);

    return employeeRepository.save(employee);
}


// =========================================================
// UPDATE EMPLOYEE PAGE PERMISSIONS
// =========================================================
// =========================================================
// UPDATE EMPLOYEE PAGE PERMISSIONS
// =========================================================

@Transactional
public Employee updateEmployeePermissions(
        Integer id,
        Set<String> permissions
) {
    Employee employee = employeeRepository.findById(id)
            .orElseThrow(() ->
                    new RuntimeException(
                            "Employee not found with id: " + id
                    )
            );

    employee.setPermissions(
            permissions != null
                    ? new HashSet<>(permissions)
                    : new HashSet<>()
    );

    return employeeRepository.save(employee);
}
   // =========================================================

    @Transactional
    public void deleteEmployee(Integer id) {

        Employee employee =
                employeeRepository.findById(id)
                        .orElseThrow(() ->
                                new RuntimeException(
                                        "Employee not found with id: "
                                                + id
                                )
                        );


        // -----------------------------------------------------
        // DELETE USER ACCOUNT
        // -----------------------------------------------------

        if (employee.getEmail() != null) {

            userRepository
                    .findByEmail(
                            employee.getEmail()
                    )
                    .ifPresent(user ->
                            userRepository.delete(user)
                    );
        }


        // -----------------------------------------------------
        // DELETE EMPLOYEE
        // -----------------------------------------------------

        employeeRepository.delete(employee);
    }


    // =========================================================
    // RANDOM PASSWORD GENERATOR
    // =========================================================

    private String generatePassword() {

        String characters =
                "ABCDEFGHJKLMNPQRSTUVWXYZ"
                        + "abcdefghijkmnopqrstuvwxyz"
                        + "23456789"
                        + "@#$";

        SecureRandom random =
                new SecureRandom();

        StringBuilder password =
                new StringBuilder();

        for (int i = 0; i < 10; i++) {

            password.append(
                    characters.charAt(
                            random.nextInt(
                                    characters.length()
                            )
                    )
            );
        }

        return password.toString();
    }
}