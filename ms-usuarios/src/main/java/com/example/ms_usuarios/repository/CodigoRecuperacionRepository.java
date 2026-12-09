package com.example.ms_usuarios.repository;

import com.example.ms_usuarios.model.CodigoRecuperacion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

// Acceso a la tabla codigos_recuperacion (un código vigente por correo)
public interface CodigoRecuperacionRepository extends JpaRepository<CodigoRecuperacion, Integer> {

    Optional<CodigoRecuperacion> findByCorreo(String correo);
}