package com.fidenz.weather_api.controller;

import com.fidenz.weather_api.service.OtpService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class MfaController {

    private final SecurityContextRepository securityContextRepository = new HttpSessionSecurityContextRepository();

    @Autowired
    private OtpService otpService;

    @GetMapping("/verify-otp")
    public String showOtpVerificationPage() {
        return "verify-otp";
    }

    @PostMapping("/verify-otp")
    public String verifyOtp(@RequestParam("otp") String otp, HttpSession session, RedirectAttributes redirectAttributes, HttpServletRequest request, HttpServletResponse response) {
        OAuth2User oAuth2User = (OAuth2User) session.getAttribute("unverifiedOauthUser");
        String authorizedClientRegistrationId = (String) session.getAttribute("unverifiedOauthClient");

        if (oAuth2User == null || authorizedClientRegistrationId == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Your session has expired. Please log in again.");
            return "redirect:/";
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

            return "redirect:/weather";
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Invalid OTP. Please try again.");
            return "redirect:/verify-otp";
        }
    }
}