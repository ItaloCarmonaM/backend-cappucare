package com.example.ms_usuarios.service;

import com.example.ms_usuarios.dto.RecuperacionResponse;
import com.example.ms_usuarios.dto.RecuperarRequest;
import com.example.ms_usuarios.dto.RestablecerRequest;
import com.example.ms_usuarios.exception.ApiException;
import com.example.ms_usuarios.model.CodigoRecuperacion;
import com.example.ms_usuarios.model.Usuario;
import com.example.ms_usuarios.repository.CodigoRecuperacionRepository;
import com.example.ms_usuarios.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;

// Recuperación de contraseña con código temporal.
// Sin @Transactional a propósito: si el código es incorrecto se lanza una excepción
// y un rollback desharía el aumento del contador de intentos
@Service
public class RecuperacionService {

    private static final long VIGENCIA_MS = 10 * 60 * 1000L; // 10 minutos
    private static final int MAX_INTENTOS = 5;

    private final UsuarioRepository usuarios;
    private final CodigoRecuperacionRepository codigos;
    private final PasswordEncoder encoder;
    private final SecureRandom azar = new SecureRandom();

    public RecuperacionService(UsuarioRepository usuarios, CodigoRecuperacionRepository codigos,
                               PasswordEncoder encoder) {
        this.usuarios = usuarios;
        this.codigos = codigos;
        this.encoder = encoder;
    }

    // Paso 1: genera un código de 6 dígitos (reemplaza al anterior, si había)
    public RecuperacionResponse solicitar(RecuperarRequest request) {
        String correo = request.correo().trim();
        if (!usuarios.existsByCorreo(correo)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "No existe una cuenta con ese correo");
        }
        codigos.findByCorreo(correo).ifPresent(codigos::delete);

        String codigo = String.format("%06d", azar.nextInt(1_000_000));
        CodigoRecuperacion registro = new CodigoRecuperacion();
        registro.setCorreo(correo);
        registro.setCodigo(codigo);
        registro.setExpiraEn(System.currentTimeMillis() + VIGENCIA_MS);
        codigos.save(registro);

        // Simulación del correo: en producción solo se enviaría por email
        System.out.println("[Simulación de correo] Código de recuperación para " + correo + ": " + codigo);
        return new RecuperacionResponse("Código generado (envío por correo simulado)", codigo);
    }

    // Paso 2: valida el código y cambia la contraseña
    public void restablecer(RestablecerRequest request) {
        String correo = request.correo().trim();
        CodigoRecuperacion registro = codigos.findByCorreo(correo).orElseThrow(this::codigoInvalido);

        if (registro.getExpiraEn() < System.currentTimeMillis()) {
            codigos.delete(registro);
            throw codigoInvalido();
        }
        if (!registro.getCodigo().equals(request.codigo().trim())) {
            registro.setIntentos(registro.getIntentos() + 1);
            if (registro.getIntentos() >= MAX_INTENTOS) {
                codigos.delete(registro);
            } else {
                codigos.save(registro);
            }
            throw codigoInvalido();
        }

        Usuario usuario = usuarios.findByCorreo(correo).orElseThrow(this::codigoInvalido);
        usuario.setClave(encoder.encode(request.claveNueva()));
        usuarios.save(usuario);
        codigos.delete(registro); // el código sirve una sola vez
    }

    private ApiException codigoInvalido() {
        return new ApiException(HttpStatus.BAD_REQUEST, "Código inválido o expirado");
    }
}