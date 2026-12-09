package com.example.ms_usuarios.controller;

import com.example.ms_usuarios.dto.LoginRequest;
import com.example.ms_usuarios.dto.RecuperacionResponse;
import com.example.ms_usuarios.dto.RecuperarRequest;
import com.example.ms_usuarios.dto.RegistroRequest;
import com.example.ms_usuarios.dto.RestablecerRequest;
import com.example.ms_usuarios.dto.UsuarioResponse;
import com.example.ms_usuarios.service.RecuperacionService;
import com.example.ms_usuarios.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

// Inicio de sesión, registro y recuperación de contraseña
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UsuarioService servicio;
    private final RecuperacionService recuperacion;

    public AuthController(UsuarioService servicio, RecuperacionService recuperacion) {
        this.servicio = servicio;
        this.recuperacion = recuperacion;
    }

    @PostMapping("/login")
    public UsuarioResponse login(@Valid @RequestBody LoginRequest request) {
        return UsuarioResponse.de(servicio.login(request));
    }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse registro(@Valid @RequestBody RegistroRequest request) {
        return UsuarioResponse.de(servicio.registrar(request));
    }

    @PostMapping("/recuperar")
    public RecuperacionResponse recuperar(@Valid @RequestBody RecuperarRequest request) {
        return recuperacion.solicitar(request);
    }

    @PostMapping("/restablecer")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void restablecer(@Valid @RequestBody RestablecerRequest request) {
        recuperacion.restablecer(request);
    }
}