package com.example.calculator.service;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

@Service
public class CalculatorService {

    public double add(double a, double b) {
        return a + b;
    }

    public double subtract(double a, double b) {
        return a - b;
    }

    @PreAuthorize("hasRole('ADMIN')")
    public double log(double a, double base) {
        return Math.log(a) / Math.log(base);
    }
}

