package com.fidenz.weather_api.service.impl;

import com.fidenz.weather_api.service.OtpService;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

@Service
public class OtpServiceImpl implements OtpService {


    private static final long OTP_VALID_DURATION = 5 * 60 * 1000;

    private final Map<String, OtpDetails> otpCache = new HashMap<>();
    private final Random random = new Random();

    @Override
    public String generateOtp(String email) {
        String otp = String.format("%06d", random.nextInt(999999));
        long expiryTime = System.currentTimeMillis() + OTP_VALID_DURATION;
        otpCache.put(email, new OtpDetails(otp, expiryTime));
        return otp;
    }

    @Override
    public boolean validateOtp(String email, String otp) {
        OtpDetails otpDetails = otpCache.get(email);
        if (otpDetails != null && otpDetails.getOtp().equals(otp)) {
            if (System.currentTimeMillis() < otpDetails.getExpiryTime()) {
                otpCache.remove(email); // OTP is valid and used, so remove it
                return true;
            }
        }
        return false;
    }
    private static class OtpDetails {
        private final String otp;
        private final long expiryTime;

        public OtpDetails(String otp, long expiryTime) {
            this.otp = otp;
            this.expiryTime = expiryTime;
        }

        public String getOtp() {
            return otp;
        }

        public long getExpiryTime() {
            return expiryTime;
        }
    }

}
