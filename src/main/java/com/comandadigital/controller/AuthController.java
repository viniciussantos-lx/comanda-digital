package com.comandadigital.controller;
import com.comandadigital.dto.auth.*; import com.comandadigital.dto.usuario.*;
import com.comandadigital.service.AuthService;
import jakarta.validation.Valid; import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/auth") @RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;
    @PostMapping("/register") @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse registrar(@RequestBody @Valid UsuarioRequest r) { return authService.registrar(r); }
    @PostMapping("/login")
    public LoginResponse login(@RequestBody @Valid LoginRequest r) { return authService.login(r); }
}
