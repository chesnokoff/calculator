package com.example.calculator.controller;

import com.example.calculator.repository.UserRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/superadmin")
@PreAuthorize("hasRole('SUPERADMIN')")
public class SuperAdminController {

    private final UserRepository userRepository;

    public SuperAdminController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/users")
    public String listUsers(Model model) {
        model.addAttribute("users", userRepository.findAll());
        return "superadmin-users";
    }

    @PostMapping("/make-admin")
    public String makeAdmin(@RequestParam Long userId, @AuthenticationPrincipal UserDetails currentUser) {
        userRepository.findById(userId).ifPresent(user -> {
            if (!user.getUsername().equals(currentUser.getUsername())) {
                user.setRole("ROLE_ADMIN");
                userRepository.save(user);
            }
        });
        return "redirect:/superadmin/users";
    }

    @PostMapping("/revoke-admin")
    public String revokeAdmin(@RequestParam Long userId, @AuthenticationPrincipal UserDetails currentUser) {
        userRepository.findById(userId).ifPresent(user -> {
            if (!user.getUsername().equals(currentUser.getUsername())) {
                user.setRole("ROLE_USER");
                userRepository.save(user);
            }
        });
        return "redirect:/superadmin/users";
    }
}

