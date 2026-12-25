package com.certed.trainerbackend.service;

import com.certed.trainerbackend.entity.User;
import com.certed.trainerbackend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class UserService {


    @Autowired
    private UserRepository userRepository;


    @Autowired
    private PasswordEncoder passwordEncoder;



    // Register User

    public User registerUser(User user) {


        if(userRepository.existsByEmail(user.getEmail())) {

            throw new RuntimeException("Email already registered");

        }


        // Encrypt Password
        user.setPassword(
                passwordEncoder.encode(user.getPassword())
        );


        // Default Role
        if(user.getRole()==null || user.getRole().isEmpty()) {

            user.setRole("USER");

        }


        return userRepository.save(user);
    }



    // Find User By Email (Login ke liye)

   public User findByEmail(String email){

    User user = userRepository.findByEmail(email)
            .orElseThrow(
                    () -> new RuntimeException("User not found")
            );

    if (Boolean.FALSE.equals(user.getEnabled())) {
        throw new RuntimeException("Your account is disabled. Please contact administrator.");
    }

    return user;
}

    // Login Password Check

    public boolean checkPassword(String rawPassword, String encodedPassword){

        return passwordEncoder.matches(
                rawPassword,
                encodedPassword
        );

    }


    // Get All Users

public List<User> getAllUsers(){

    return userRepository.findAll();

}


}