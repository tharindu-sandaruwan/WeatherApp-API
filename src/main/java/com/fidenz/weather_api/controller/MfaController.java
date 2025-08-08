package com.fidenz.weather_api.controller;

import com.fidenz.weather_api.service.OtpService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
public class MfaController {

    private final SecurityContextRepository securityContextRepository = new HttpSessionSecurityContextRepository();

    @Autowired
    private OtpService otpService;

    @PostMapping("/verify-otp")
    public ResponseEntity<Map<String, Object>> verifyOtp(@RequestParam("otp") String otp,
                                                         HttpSession session,
                                                         HttpServletRequest request,
                                                         HttpServletResponse response) {
        Map<String, Object> responseMap = new HashMap<>();

        OAuth2User oAuth2User = (OAuth2User) session.getAttribute("unverifiedOauthUser");
        String authorizedClientRegistrationId = (String) session.getAttribute("unverifiedOauthClient");

        if (oAuth2User == null || authorizedClientRegistrationId == null) {
            responseMap.put("success", false);
            responseMap.put("message", "Your session has expired. Please log in again.");
            return ResponseEntity.badRequest().body(responseMap);
        }

        String email = oAuth2User.getAttribute("email");

        if (otpService.validateOtp(email, otp)) {
            OAuth2AuthenticationToken authentication = new OAuth2AuthenticationToken(
                    oAuth2User,
                    oAuth2User.getAuthorities(),
                    authorizedClientRegistrationId
            );

            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(authentication);
            SecurityContextHolder.setContext(context);
            securityContextRepository.saveContext(context, request, response);

            session.removeAttribute("unverifiedOauthUser");
            session.removeAttribute("unverifiedOauthClient");

            responseMap.put("success", true);
            responseMap.put("message", "OTP verified successfully");
            return ResponseEntity.ok(responseMap);
        } else {
            responseMap.put("success", false);
            responseMap.put("message", "Invalid OTP. Please try again.");
            return ResponseEntity.badRequest().body(responseMap);
        }
    }
}