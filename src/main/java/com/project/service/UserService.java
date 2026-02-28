package com.project.service;

import com.project.dto.UserRegisterRequest;
import com.project.dto.UserResponse;
import com.project.entities.User;
import com.project.exception.ResourceNotFoundException;
import com.project.repository.UserRepository;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    @Autowired 
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;

    // For create new user 
    public UserResponse registerUser(UserRegisterRequest request) {
        // 1. DTO se Entity convert 
        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
     // Password ko save karne se pehle BCrypt se encrypt 
        user.setPassword(passwordEncoder.encode(request.getPassword())); 
        user.setRole(request.getRole());

        // 2. Database mein save 
        User savedUser = userRepository.save(user);

        // 3. Entity se wapas Response DTO 
        return new UserResponse(
                savedUser.getId(),
                savedUser.getName(),
                savedUser.getEmail(),
                savedUser.getRole()
        );
    }
    
 // Get All Users (Returns List of DTOs)
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(user -> new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getRole()))
                .collect(Collectors.toList());
    }
    
 // Get User By ID
    public UserResponse getUserById(Long id) {
        // FindById check karega, agar nahi mila toh humari custom exception throw kar dega
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getRole());
    }
    
 // 4. Update User Profile
    public UserResponse updateUser(Long id, UserRegisterRequest request) {
       
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

     
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPassword(request.getPassword());
        user.setRole(request.getRole());

        // Update kiya hua user database mein save 
        User updatedUser = userRepository.save(user);

        // Entity se DTO banakar return
        return new UserResponse(
                updatedUser.getId(),
                updatedUser.getName(),
                updatedUser.getEmail(),
                updatedUser.getRole()
        );
    }

    // 5. Delete User Account
    public void deleteUser(Long id) {
        
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        userRepository.delete(user);
    }
}