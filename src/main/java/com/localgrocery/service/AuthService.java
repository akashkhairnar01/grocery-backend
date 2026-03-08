package com.localgrocery.service;

import com.localgrocery.dto.AdminLoginRequest;
import com.localgrocery.dto.AuthResponse;
import com.localgrocery.dto.CustomerLoginRequest;
import com.localgrocery.dto.CustomerSignupRequest;
import com.localgrocery.model.UserAccount;
import com.localgrocery.repository.UserAccountRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {
    private final UserAccountRepository userAccountRepository;
    private final AuthSessionService authSessionService;
    private final PasswordEncoder passwordEncoder;

    public AuthService(
            UserAccountRepository userAccountRepository,
            AuthSessionService authSessionService,
            PasswordEncoder passwordEncoder
    ) {
        this.userAccountRepository = userAccountRepository;
        this.authSessionService = authSessionService;
        this.passwordEncoder = passwordEncoder;
    }

    public AuthResponse signupCustomer(CustomerSignupRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        if (userAccountRepository.existsByEmail(normalizedEmail)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "An account already exists for this email");
        }

        UserAccount account = new UserAccount();
        account.setFullName(request.fullName().trim());
        account.setEmail(normalizedEmail);
        account.setPassword(passwordEncoder.encode(request.password()));
        account.setRole("CUSTOMER");
        userAccountRepository.save(account);

        return createResponse(account.getRole(), account.getFullName(), account.getEmail());
    }

    public AuthResponse loginCustomer(CustomerLoginRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        UserAccount account = userAccountRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid customer email or password"));

        if (!"CUSTOMER".equals(account.getRole()) || !matchesPassword(account, request.password())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid customer email or password");
        }

        return createResponse(account.getRole(), account.getFullName(), account.getEmail());
    }

    public AuthResponse loginAdmin(AdminLoginRequest request) {
        String normalizedUser = request.username().trim().toLowerCase();
        if (!"admin".equals(normalizedUser)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid admin username or password");
        }

        UserAccount adminAccount = userAccountRepository.findByRole("ADMIN")
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Admin account is not configured"));

        if (!matchesPassword(adminAccount, request.password())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid admin username or password");
        }

        return createResponse(adminAccount.getRole(), adminAccount.getFullName(), adminAccount.getEmail());
    }

    public AuthSessionService.SessionPrincipal requireRole(String token, String role) {
        if (token == null || token.isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authentication is required");
        }

        AuthSessionService.SessionPrincipal principal = authSessionService.getSession(token);
        if (principal == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Session expired. Please login again");
        }

        if (!role.equalsIgnoreCase(principal.role())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not allowed to access this resource");
        }

        return principal;
    }

    public void logout(String token) {
        authSessionService.removeSession(token);
    }

    private boolean matchesPassword(UserAccount account, String rawPassword) {
        String storedPassword = account.getPassword();

        if (storedPassword != null && storedPassword.startsWith("$2") && passwordEncoder.matches(rawPassword, storedPassword)) {
            return true;
        }

        if (storedPassword != null && storedPassword.equals(rawPassword)) {
            account.setPassword(passwordEncoder.encode(rawPassword));
            userAccountRepository.save(account);
            return true;
        }

        return false;
    }

    private AuthResponse createResponse(String role, String name, String email) {
        String token = authSessionService.createSession(role, name, email);
        return new AuthResponse(token, role, name, email);
    }
}
