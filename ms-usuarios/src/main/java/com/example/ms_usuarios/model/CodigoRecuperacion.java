package com.example.ms_usuarios.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Código temporal para restablecer la contraseña (tabla codigos_recuperacion)
@Entity
@Table(name = "codigos_recuperacion")
@Getter
@Setter
@NoArgsConstructor
public class CodigoRecuperacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String correo;

    @Column(nullable = false)
    private String codigo;

    // Momento de expiración, en milisegundos
    @Column(nullable = false)
    private Long expiraEn;

    // Intentos fallidos: al llegar al máximo el código se elimina
    @Column(nullable = false)
    private Integer intentos = 0;
}