package com.fidenz.weather_api.service;

public interface OtpService {

    String generateOtp(String email);

    boolean validateOtp(String email, String otp);

}
