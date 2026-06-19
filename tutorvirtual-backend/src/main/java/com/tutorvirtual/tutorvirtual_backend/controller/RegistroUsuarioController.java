package com.tutorvirtual.tutorvirtual_backend.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.tutorvirtual.tutorvirtual_backend.dto.RegistroRequestDTO;
import com.tutorvirtual.tutorvirtual_backend.entity.RegistroUsuario;
import com.tutorvirtual.tutorvirtual_backend.entity.Usuario;
import com.tutorvirtual.tutorvirtual_backend.service.registro.RegistroUsuarioService;
import com.tutorvirtual.tutorvirtual_backend.service.user.UsuarioService;

@RestController
@RequestMapping("/api/usuarios/register")
@CrossOrigin(origins = "*")
public class RegistroUsuarioController {

    private final RegistroUsuarioService registroService;
    private final UsuarioService usuarioService;

    public RegistroUsuarioController(
            RegistroUsuarioService registroService,
            UsuarioService usuarioService) {
        this.registroService = registroService;
        this.usuarioService = usuarioService;
    }

    @PostMapping
    public ResponseEntity<?> registrar(@RequestBody RegistroRequestDTO dto) {

        // 1️⃣ Validar contraseñas
        if (!dto.getContraseña().equals(dto.getConfirmarContraseña())) {
            return ResponseEntity
                    .badRequest()
                    .body("Las contraseñas no coinciden");
        }

        // 2️⃣ Guardar en registro_usuarios
        RegistroUsuario registro = new RegistroUsuario();
        registro.setApellidosNombres(dto.getApellidosNombres());
        registro.setNombreUsuario(dto.getNombreUsuario());
        registro.setCorreo(dto.getCorreo());
        registro.setContraseña(dto.getContraseña());

        registroService.registrar(registro);

        // 3️⃣ Crear usuario para login
        Usuario usuario = new Usuario();
        usuario.setNombreUsuario(dto.getNombreUsuario());
        usuario.setContraseña(dto.getContraseña());

        usuarioService.registrar(usuario);

        return ResponseEntity.ok(
    Map.of("mensaje", "Usuario registrado correctamente")
);

    }
}

