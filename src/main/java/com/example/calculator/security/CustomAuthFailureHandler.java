package com.example.calculator.security;

import java.io.IOException;
import com.example.calculator.repository.UserRepository;
import com.example.calculator.service.UserService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

@Component
public class CustomAuthFailureHandler implements AuthenticationFailureHandler {

    private final UserService userService;
    private final UserRepository userRepository;

    public CustomAuthFailureHandler(UserService userService, UserRepository userRepository) {
        this.userService = userService;
        this.userRepository = userRepository;
    }

    @Override
    public void onAuthenticationFailure(HttpServletRequest request,
        HttpServletResponse response,
        AuthenticationException exception) throws IOException {
        String username = request.getParameter("username");

        userRepository.findByUsername(username).ifPresent(userService::increaseFailedAttempts);

        int attemptsLeft = userService.getRemainingAttempts(username);
        int timeoutMinutes = userService.getTimeoutMinutes(username);

        String redirectUrl = "/login?error" +
            "&attemptsLeft=" + attemptsLeft +
            "&timeoutMinutes=" + timeoutMinutes;

        response.sendRedirect(redirectUrl);
    }

}
