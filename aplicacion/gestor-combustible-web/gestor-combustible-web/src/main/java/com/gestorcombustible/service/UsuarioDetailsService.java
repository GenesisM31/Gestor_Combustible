
package com.gestorcombustible.service;

import com.gestorcombustible.model.UsuarioSistema;
import com.gestorcombustible.security.UsuarioPrincipal;

import java.util.Optional;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class UsuarioDetailsService implements UserDetailsService {

    private final UsuarioService usuarioService;

    public UsuarioDetailsService(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        Optional<UsuarioSistema> resultado =
                usuarioService.buscarUsuario(username);

        UsuarioSistema usuario = resultado.orElseThrow(
                () -> new UsernameNotFoundException(
                        "Usuario no encontrado: " + username
                )
        );

        return new UsuarioPrincipal(
                usuario.getIdUsuario(),
                usuario.getUsername(),
                usuario.getPasswordHash(),
                usuario.getRol(),
                usuario.getIdEstacion(),
                usuario.getEstado()
        );
    }
}
