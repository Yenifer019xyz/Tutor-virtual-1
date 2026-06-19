package com.tutorvirtual.tutorvirtual_backend.service.user;
import java.util.Optional;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.tutorvirtual.tutorvirtual_backend.entity.Usuario;
import com.tutorvirtual.tutorvirtual_backend.repository.UsuarioRepository;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final BCryptPasswordEncoder passwordEncoder =
        new BCryptPasswordEncoder();


    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

   public Usuario login(String nombreUsuario, String contraseña) {

    Optional<Usuario> userOptional =
            usuarioRepository.findByNombreUsuario(nombreUsuario);

    if (userOptional.isEmpty()) {
        return null;
    }

    Usuario user = userOptional.get();

   if (passwordEncoder.matches(contraseña, user.getContraseña())) {
    return user;
}


    return null;
}
  // 🆕 REGISTRO
    public Usuario registrar(Usuario usuario) {

        // Validar duplicado
        if (usuarioRepository.findByNombreUsuario(
                usuario.getNombreUsuario()).isPresent()) {
            throw new RuntimeException("Usuario ya existe");
        }

        // Encriptar contraseña
        usuario.setContraseña(
                passwordEncoder.encode(usuario.getContraseña())
        );

        return usuarioRepository.save(usuario);
    }

}

