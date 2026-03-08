package com.localgrocery.controller;

import com.localgrocery.dto.AdminLoginRequest;
import com.localgrocery.dto.AuthResponse;
import com.localgrocery.dto.CustomerLoginRequest;
import com.localgrocery.dto.CustomerSignupRequest;
import com.localgrocery.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:4200")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/customer/signup")
    public AuthResponse signupCustomer(@Valid @RequestBody CustomerSignupRequest request) {
        return authService.signupCustomer(request);
    }

    @PostMapping("/customer/login")
    public AuthResponse loginCustomer(@Valid @RequestBody CustomerLoginRequest request) {
        return authService.loginCustomer(request);
    }

    @PostMapping("/admin/login")
    public AuthResponse loginAdmin(@Valid @RequestBody AdminLoginRequest request) {
        return authService.loginAdmin(request);
    }

    @PostMapping("/logout")
    public void logout(@RequestHeader(value = "X-Auth-Token", required = false) String token) {
        authService.logout(token);
    }
}
