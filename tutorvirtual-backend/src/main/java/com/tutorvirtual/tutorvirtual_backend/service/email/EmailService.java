package com.tutorvirtual.tutorvirtual_backend.service.email;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String remitente;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void enviarCorreoRecuperacion(String destinatario, String token) {
        String enlaceRecuperacion = "http://localhost:4200/reset-password?token=" + token;

        SimpleMailMessage mensaje = new SimpleMailMessage();
        mensaje.setFrom(remitente);
        mensaje.setTo(destinatario);
        mensaje.setSubject("Tutor Virtual UNAMBA - Recuperación de contraseña");
        mensaje.setText(
            "Hola,\n\n" +
            "Recibimos una solicitud para restablecer tu contraseña en Tutor Virtual UNAMBA.\n\n" +
            "Haz clic en el siguiente enlace para crear una nueva contraseña (válido por 30 minutos):\n" +
            enlaceRecuperacion + "\n\n" +
            "Si no solicitaste este cambio, puedes ignorar este correo.\n\n" +
            "Saludos,\nTutor Virtual UNAMBA"
        );

        mailSender.send(mensaje);
    }
}
