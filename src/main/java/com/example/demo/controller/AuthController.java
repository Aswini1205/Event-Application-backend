package com.example.demo.controller;

import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "http://localhost:3000")
public class AuthController {

    @Autowired
    private UserRepository userRepo;

    // ================= REGISTER NEW USER =================
    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody User user) {
        user.setVerified(false); // default verified

        if(userRepo.findByPhone(user.getPhone()).isPresent()) {
            return error("Phone already used", HttpStatus.BAD_REQUEST);
        }
        if(userRepo.findByEmail(user.getEmail()).isPresent()) {
            return error("Email already used", HttpStatus.BAD_REQUEST);
        }

        User savedUser = userRepo.save(user);
        return ResponseEntity.ok(savedUser);
    }

    // ================= LOGIN EXISTING USER =================
    @PostMapping("/login")
    public ResponseEntity<?> loginUser(@RequestBody Map<String, String> loginData) {
        String email = loginData.get("email");
        String password = loginData.get("password");

        Optional<User> userOpt = userRepo.findByEmail(email);
        if(userOpt.isEmpty()) {
            return error("Invalid login credentials", HttpStatus.BAD_REQUEST);
        }

        User user = userOpt.get();
        if(!user.getPassword().equals(password)) {
            return error("Invalid login credentials", HttpStatus.BAD_REQUEST);
        }

        // Return phone for frontend to store
        Map<String, String> response = new HashMap<>();
        response.put("phone", user.getPhone());
        response.put("message", "Login successful");

        return ResponseEntity.ok(response);
    }

    // ================= GET PROFILE BY PHONE =================
    @GetMapping("/profile/{phone}")
    public ResponseEntity<?> getProfile(@PathVariable String phone) {
        User user = userRepo.findByPhone(phone).orElse(null);
        if (user == null) return error("User not found", HttpStatus.NOT_FOUND);
        return ResponseEntity.ok(user);
    }

    // ================= UPDATE PROFILE =================
    @PutMapping("/users/{id}")
    public ResponseEntity<?> updateProfile(@PathVariable Long id, @RequestBody User user) {
        User existing = userRepo.findById(id).orElse(null);
        if (existing == null) return error("User not found", HttpStatus.NOT_FOUND);

        existing.setFirstName(user.getFirstName());
        existing.setLastName(user.getLastName());
        existing.setEmail(user.getEmail());
        existing.setPassword(user.getPassword());
        existing.setAddress(user.getAddress());
        existing.setCity(user.getCity());
        existing.setPincode(user.getPincode());
        existing.setCountry(user.getCountry());

        userRepo.save(existing);
        return ResponseEntity.ok(existing);
    }

    // ================= COMMON ERROR RESPONSE =================
    private ResponseEntity<Map<String, String>> error(String message, HttpStatus status) {
        Map<String, String> body = new HashMap<>();
        body.put("message", message);
        return new ResponseEntity<>(body, status);
    }
}
