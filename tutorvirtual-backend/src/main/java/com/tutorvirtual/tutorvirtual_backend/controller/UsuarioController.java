package com.tutorvirtual.tutorvirtual_backend.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tutorvirtual.tutorvirtual_backend.dto.ForgotPasswordRequestDTO;
import com.tutorvirtual.tutorvirtual_backend.dto.LoginRequestDTO;
import com.tutorvirtual.tutorvirtual_backend.dto.LoginResponseDTO;
import com.tutorvirtual.tutorvirtual_backend.dto.ResetPasswordRequestDTO;
import com.tutorvirtual.tutorvirtual_backend.entity.Usuario;
import com.tutorvirtual.tutorvirtual_backend.security.JwtUtil;
import com.tutorvirtual.tutorvirtual_backend.service.user.UsuarioService;

@RestController
@RequestMapping("/api/usuarios")
@CrossOrigin(origins = "*")
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final JwtUtil jwtUtil;

    // ✅ UN SOLO CONSTRUCTOR
    public UsuarioController(UsuarioService usuarioService, JwtUtil jwtUtil) {
        this.usuarioService = usuarioService;
        this.jwtUtil = jwtUtil;
    }

   @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequestDTO request) {

        System.out.println("👉 Email recibido: " + request.getEmail());
        System.out.println("👉 Contraseña recibida: " + request.getContraseña());

        Usuario user = usuarioService.login(
                request.getEmail(),  // ✅ CAMBIO
                request.getContraseña()
        );

        if (user == null) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Email o contraseña incorrectos"));
        }

        String token = jwtUtil.generateToken(user.getEmail());
        LoginResponseDTO response = new LoginResponseDTO(token, user);

        return ResponseEntity.ok(response);
    }

    // RF06: Solicitar recuperación de contraseña
    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestBody ForgotPasswordRequestDTO request) {

        if (request.getEmail() == null || request.getEmail().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Debes indicar un correo"));
        }

        try {
            usuarioService.solicitarRecuperacion(request.getEmail());
        } catch (Exception e) {
            System.err.println("❌ Error enviando correo de recuperación: " + e.getMessage());
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "No se pudo enviar el correo de recuperación. Intenta más tarde."));
        }

        // Por seguridad, siempre se responde igual exista o no el email
        return ResponseEntity.ok(Map.of(
            "mensaje", "Si el correo está registrado, recibirás un enlace para restablecer tu contraseña."
        ));
    }

    // RF06: Restablecer contraseña con token recibido por correo
    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody ResetPasswordRequestDTO request) {

        if (request.getToken() == null || request.getToken().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Token inválido"));
        }

        if (request.getNuevaContraseña() == null || !request.getNuevaContraseña().equals(request.getConfirmarContraseña())) {
            return ResponseEntity.badRequest().body(Map.of("error", "Las contraseñas no coinciden"));
        }

        try {
            usuarioService.restablecerContraseña(request.getToken(), request.getNuevaContraseña());
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }

        return ResponseEntity.ok(Map.of("mensaje", "Contraseña actualizada correctamente"));
    }

}
