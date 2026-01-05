package com.example.demo.controller;

import com.example.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

@RestController
@RequestMapping("/api/otp")
@CrossOrigin(origins = "http://localhost:3000")
public class OtpController {

    @Autowired
    private UserRepository userRepository;

    private Map<String, String> otpStorage = new HashMap<>();

    @PostMapping("/send")
    public Map<String, Object> sendOtp(@RequestParam String phone) {
        Map<String, Object> response = new HashMap<>();

        // ✅ CHECK IF PHONE ALREADY EXISTS
        if (userRepository.existsByPhone(phone)) {
            response.put("success", false);
            response.put("message", "Phone number already registered");
            return response;
        }

        // ✅ SEND OTP ONLY FOR NEW USER
        String otp = String.format("%04d", new Random().nextInt(10000));
        otpStorage.put(phone, otp);

        System.out.println("OTP for " + phone + " : " + otp);

        response.put("success", true);
        response.put("otp", otp); // remove in production
        return response;
    }

    @PostMapping("/verify")
    public Map<String, Boolean> verifyOtp(
            @RequestParam String phone,
            @RequestParam String otp
    ) {
        boolean success =
                otpStorage.containsKey(phone) &&
                otpStorage.get(phone).equals(otp);

        if (success) otpStorage.remove(phone);

        Map<String, Boolean> res = new HashMap<>();
        res.put("success", success);
        return res;
    }
}
