package com.project.backend.user.controller;

import com.project.backend.user.Service.AuthService;
import com.project.backend.user.dtos.LoginDto;
import com.project.backend.user.dtos.RegisterDto;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public String register(
            @RequestBody RegisterDto request) {

        return authService.registerUser(request);
    }

    @PostMapping("/login")
    public String login(
            @RequestBody LoginDto request) {

        return authService.loginUser(request);
    }
}