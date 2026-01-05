package com.example.demo.util;

import org.springframework.stereotype.Component;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

@Component
public class OtpService {

    private final Map<String, String> otpStorage = new HashMap<>();
    private final Random random = new Random();

    public String generateOtp(String phone) {
        String otp = String.format("%04d", random.nextInt(10000));
        otpStorage.put(phone, otp);
        System.out.println("OTP for " + phone + ": " + otp); // print in console
        return otp;
    }

    public boolean verifyOtp(String phone, String otp) {
        if (otpStorage.containsKey(phone) && otpStorage.get(phone).equals(otp)) {
            otpStorage.remove(phone);
            return true;
        }
        return false;
    }
}
