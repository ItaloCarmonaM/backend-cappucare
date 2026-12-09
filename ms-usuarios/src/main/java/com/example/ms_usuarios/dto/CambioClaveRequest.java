package com.example.ms_usuarios.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// Cuerpo para cambiar la contraseña
public record CambioClaveRequest(
        @NotBlank(message = "Ingresa tu contraseña actual")
        String claveActual,

        @NotBlank(message = "La contraseña nueva es obligatoria")
        @Size(min = 6, message = "La contraseña debe tener al menos 6 caracteres")
        String claveNueva
) {
}