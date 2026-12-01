package com.reusehub.controller;

import com.reusehub.dto.RegisterRequest;
import com.reusehub.entity.AppUser;
import com.reusehub.service.AppUserService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AppUserService userService;

    public AuthController(AppUserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(
            @Valid @RequestBody RegisterRequest request) {

        try {
            AppUser user = userService.registerUser(request);

            return ResponseEntity.ok(
                    "Registration successful for " + user.getEmail()
            );

        } catch (IllegalArgumentException e) {

            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}