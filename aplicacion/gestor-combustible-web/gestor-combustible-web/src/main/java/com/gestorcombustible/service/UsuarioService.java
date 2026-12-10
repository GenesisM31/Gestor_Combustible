
package com.gestorcombustible.service;

import com.gestorcombustible.model.UsuarioSistema;
import com.gestorcombustible.repository.UsuarioRepository;
import java.util.Optional;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    // Busca un usuario por su nombre de usuario
    public Optional<UsuarioSistema> buscarUsuario(String username) {
        return usuarioRepository.buscarPorUsername(username);
    }

    // Comprueba las credenciales y el estado de la cuenta
    public Optional<UsuarioSistema> autenticar(
            String username, String password) {

        Optional<UsuarioSistema> resultado =
                usuarioRepository.buscarPorUsername(username);

        if (resultado.isEmpty()) {
            return Optional.empty();
        }

        UsuarioSistema usuario = resultado.get();

        // Solo permite ingresar a usuarios activos
        if (!"ACTIVO".equalsIgnoreCase(usuario.getEstado())) {
            return Optional.empty();
        }

        // Compara la contraseña con el hash BCrypt de Oracle
        if (!passwordEncoder.matches(
                password, usuario.getPasswordHash())) {
            return Optional.empty();
        }

        return Optional.of(usuario);
    }
}
