package com.ejemplo.rest.controller;

import com.ejemplo.rest.dto.RegisterRequest;
import com.ejemplo.rest.entity.AppUser;
import com.ejemplo.rest.security.JwtUtil;
import com.ejemplo.rest.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthenticationManager authManager;
    private final JwtUtil jwtUtil;
    private final AuthService authService;

    public AuthController(AuthenticationManager authManager, JwtUtil jwtUtil, AuthService authService) {
        this.authManager = authManager;
        this.jwtUtil = jwtUtil;
        this.authService = authService;
    }

    @PostMapping("/login")
    public Map<String, String> login(@RequestBody Map<String, String> credenciales) {
        Authentication auth = authManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        credenciales.get("username"),
                        credenciales.get("password")
                )
        );
        String token = jwtUtil.generarToken(auth.getName());
        return Map.of("token", token);
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, String> register(@RequestBody RegisterRequest request) {
        AppUser user = authService.register(request);
        return Map.of("mensaje", "Usuario registrado: " + user.getUsername());
    }
}
