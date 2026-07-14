package com.tutorvirtual.tutorvirtual_backend.service.user;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.tutorvirtual.tutorvirtual_backend.entity.Usuario;
import com.tutorvirtual.tutorvirtual_backend.repository.UsuarioRepository;
import com.tutorvirtual.tutorvirtual_backend.service.email.EmailService;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final EmailService emailService;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    // RF06: tiempo de validez del token de recuperación, en minutos
    private static final long MINUTOS_VALIDEZ_TOKEN = 30;

    public UsuarioService(UsuarioRepository usuarioRepository, EmailService emailService) {
        this.usuarioRepository = usuarioRepository;
        this.emailService = emailService;
    }

    // ✅ Login con EMAIL
    public Usuario login(String email, String contraseña) {
        
        Optional<Usuario> userOptional = usuarioRepository.findByEmail(email);

        if (userOptional.isEmpty()) {
            return null;
        }

        Usuario user = userOptional.get();

        if (passwordEncoder.matches(contraseña, user.getContraseña())) {
            return user;
        }

        return null;
    }

    // ✅ Registro con validación de email
    public Usuario registrar(Usuario usuario) {

        // Validar email duplicado
        if (usuarioRepository.findByEmail(usuario.getEmail()).isPresent()) {
            throw new RuntimeException("El email ya está registrado");
        }

        // Validar formato de email
        if (!isValidEmail(usuario.getEmail())) {
            throw new RuntimeException("Email inválido");
        }

        
        // Encriptar contraseña
        usuario.setContraseña(passwordEncoder.encode(usuario.getContraseña()));

        return usuarioRepository.save(usuario);
    }

    // Validación de formato de email
    private boolean isValidEmail(String email) {
        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        return email.matches(emailRegex);
    }

    // RF06: Generar token de recuperación y enviar correo
    // Por seguridad, no revela si el email existe o no en el sistema.
    public void solicitarRecuperacion(String email) {
        Optional<Usuario> userOptional = usuarioRepository.findByEmail(email);

        if (userOptional.isEmpty()) {
            System.out.println("⚠️ Solicitud de recuperación para email no registrado: " + email);
            return;
        }

        Usuario usuario = userOptional.get();
        String token = UUID.randomUUID().toString();

        usuario.setResetToken(token);
        usuario.setResetTokenExpira(LocalDateTime.now().plusMinutes(MINUTOS_VALIDEZ_TOKEN));
        usuarioRepository.save(usuario);

        emailService.enviarCorreoRecuperacion(usuario.getEmail(), token);
        System.out.println("✅ Correo de recuperación enviado a: " + email);
    }

    // RF06: Validar token y actualizar contraseña
    public void restablecerContraseña(String token, String nuevaContraseña) {
        Usuario usuario = usuarioRepository.findByResetToken(token)
                .orElseThrow(() -> new RuntimeException("Token de recuperación inválido"));

        if (usuario.getResetTokenExpira() == null || usuario.getResetTokenExpira().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("El enlace de recuperación ha expirado. Solicita uno nuevo.");
        }

        usuario.setContraseña(passwordEncoder.encode(nuevaContraseña));
        usuario.setResetToken(null);
        usuario.setResetTokenExpira(null);

        usuarioRepository.save(usuario);
    }
}