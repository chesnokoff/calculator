package com.example.calculator.controller;

import com.example.calculator.service.CalculatorService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/calculator")
public class CalculatorController {

    private final CalculatorService calculatorService;

    public CalculatorController(CalculatorService calculatorService) {
        this.calculatorService = calculatorService;
    }

    @GetMapping
    public String showCalculator() {
        return "calculator";
    }

    @PostMapping("/calculate")
    public String calculate(@RequestParam double a,
        @RequestParam double b,
        @RequestParam String operation,
        Model model,
        @AuthenticationPrincipal UserDetails user) {

        double result = 0;

        switch (operation) {
            case "add" -> result = calculatorService.add(a, b);
            case "sub" -> result = calculatorService.subtract(a, b);
            case "log" -> {
                if (user.getAuthorities().stream().anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"))) {
                    result = calculatorService.log(a, b);
                } else {
                    model.addAttribute("error", "У вас нет прав для этой операции!");
                    return "calculator";
                }
            }
        }

        model.addAttribute("result", result);
        return "calculator";
    }
}

