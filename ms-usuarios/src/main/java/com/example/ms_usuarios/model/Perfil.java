package com.example.ms_usuarios.model;

// Perfiles de usuario del sistema
public enum Perfil {
    ADMINISTRADOR,  // Gestiona usuarios y puede hacer todo lo del Encargado
    ENCARGADO,      // Productos, ingresos, salidas e historial
    VENDEDOR,       // Solo registra salidas por venta
    CONSULTOR       // Solo consulta disponibilidad y alertas
}