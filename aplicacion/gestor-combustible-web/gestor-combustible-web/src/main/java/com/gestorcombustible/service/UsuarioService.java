
package com.gestorcombustible.service;

import com.gestorcombustible.model.EstacionServicio;
import com.gestorcombustible.model.UsuarioSistema;
import com.gestorcombustible.repository.EstacionServicioRepository;
import com.gestorcombustible.repository.UsuarioRepository;

import java.util.List;
import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final EstacionServicioRepository estacionServicioRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditoriaService auditoriaService;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            EstacionServicioRepository estacionServicioRepository,
            PasswordEncoder passwordEncoder,
            AuditoriaService auditoriaService) {

        this.usuarioRepository = usuarioRepository;
        this.estacionServicioRepository = estacionServicioRepository;
        this.passwordEncoder = passwordEncoder;
        this.auditoriaService = auditoriaService;
    }

    public Optional<UsuarioSistema> buscarUsuario(String username) {
        return usuarioRepository.buscarPorUsername(username);
    }

    public Optional<UsuarioSistema> autenticar(
            String username, String password) {

        Optional<UsuarioSistema> resultado =
                usuarioRepository.buscarPorUsername(username);

        if (resultado.isEmpty()) {
            return Optional.empty();
        }

        UsuarioSistema usuario = resultado.get();

        if (!"ACTIVO".equalsIgnoreCase(usuario.getEstado())) {
            return Optional.empty();
        }

        if (!passwordEncoder.matches(
                password, usuario.getPasswordHash())) {
            return Optional.empty();
        }

        return Optional.of(usuario);
    }

    public List<UsuarioSistema> listarTodos() {
        return usuarioRepository.listarTodos();
    }

    public Optional<UsuarioSistema> buscarPorId(Long id) {
        return usuarioRepository.buscarPorId(id);
    }

    // REGISTRAR USUARIO
    @Transactional
    public void registrar(UsuarioSistema usuario, String password) {

        validarDatos(usuario);
        validarEstacion(usuario);

        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException(
                    "La contraseña es obligatoria.");
        }

        if (password.length() < 8) {
            throw new IllegalArgumentException(
                    "La contraseña debe tener al menos 8 caracteres.");
        }

        usuario.setUsername(usuario.getUsername().trim());

        if (usuarioRepository.existeUsername(usuario.getUsername())) {
            throw new IllegalArgumentException(
                    "El nombre de usuario ya está registrado.");
        }

        usuario.setNombreCompleto(usuario.getNombreCompleto().trim());
        usuario.setPasswordHash(passwordEncoder.encode(password));
        usuario.setEstado("ACTIVO");

        Long idGenerado = usuarioRepository.insertar(usuario);
        usuario.setIdUsuario(idGenerado);

        String detalle = "Registro de usuario: "
                + usuario.getUsername()
                + ", rol: " + usuario.getRol();

        if (usuario.getIdEstacion() != null) {
            detalle += ", estación asignada: "
                    + obtenerNombreEstacion(usuario.getIdEstacion());
        }

        auditoriaService.registrar(
                "USUARIO_SISTEMA",
                "INSERT",
                String.valueOf(idGenerado),
                detalle
        );
    }

    // ACTUALIZAR USUARIO
    @Transactional
    public void actualizar(UsuarioSistema usuario, String password) {

        validarDatos(usuario);
        validarEstacion(usuario);

        UsuarioSistema anterior = usuario.getIdUsuario() == null
                ? null
                : usuarioRepository.buscarPorId(
                        usuario.getIdUsuario()).orElse(null);

        if (anterior == null) {
            throw new IllegalArgumentException("Usuario no encontrado.");
        }

        // Validar contraseña antes de actualizar cualquier dato.
        if (password != null && !password.isBlank()
                && password.length() < 8) {
            throw new IllegalArgumentException(
                    "La nueva contraseña debe tener al menos 8 caracteres.");
        }

        usuario.setNombreCompleto(usuario.getNombreCompleto().trim());

        int filas = usuarioRepository.actualizar(usuario);

        if (filas > 0) {

            String detalle = "Actualización de usuario: "
                    + anterior.getUsername()
                    + ". Nombre anterior: "
                    + anterior.getNombreCompleto()
                    + ". Nuevo nombre: "
                    + usuario.getNombreCompleto()
                    + ". Rol anterior: "
                    + anterior.getRol()
                    + ". Nuevo rol: "
                    + usuario.getRol();

            if (!java.util.Objects.equals(
                    anterior.getIdEstacion(),
                    usuario.getIdEstacion())) {

                detalle += ". Estación anterior: "
                        + obtenerNombreEstacion(
                                anterior.getIdEstacion())
                        + ". Nueva estación: "
                        + obtenerNombreEstacion(
                                usuario.getIdEstacion());
            }

            auditoriaService.registrar(
                    "USUARIO_SISTEMA",
                    "UPDATE",
                    String.valueOf(usuario.getIdUsuario()),
                    detalle
            );
        }

        // Actualizar contraseña solamente si se escribió una nueva.
        if (password != null && !password.isBlank()) {

            int filasPassword = usuarioRepository.actualizarPassword(
                    usuario.getIdUsuario(),
                    passwordEncoder.encode(password)
            );

            if (filasPassword > 0) {
                auditoriaService.registrar(
                        "USUARIO_SISTEMA",
                        "UPDATE",
                        String.valueOf(usuario.getIdUsuario()),
                        "Actualización de contraseña del usuario: "
                        + anterior.getUsername()
                        + ". No se almacena la contraseña en auditoría."
                );
            }
        }
    }

    // CAMBIAR ESTADO
    @Transactional
    public void cambiarEstado(Long id, String estado) {

        if (!"ACTIVO".equals(estado) && !"INACTIVO".equals(estado)) {
            throw new IllegalArgumentException("Estado no válido.");
        }

        UsuarioSistema usuario = usuarioRepository.buscarPorId(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Usuario no encontrado."));

        if (estado.equalsIgnoreCase(usuario.getEstado())) {
            return;
        }

        int filas = usuarioRepository.cambiarEstado(id, estado);

        if (filas > 0) {

            String accion = "ACTIVO".equals(estado)
                    ? "Activación" : "Desactivación";

            auditoriaService.registrar(
                    "USUARIO_SISTEMA",
                    "UPDATE",
                    String.valueOf(id),
                    accion + " del usuario " + usuario.getUsername()
                    + ". Estado anterior: " + usuario.getEstado()
                    + ". Estado nuevo: " + estado
            );
        }
    }

    // VALIDAR DATOS GENERALES
    private void validarDatos(UsuarioSistema usuario) {

        if (usuario.getUsername() == null
                || usuario.getUsername().isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre de usuario es obligatorio.");
        }

        if (usuario.getNombreCompleto() == null
                || usuario.getNombreCompleto().isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre completo es obligatorio.");
        }

        if (usuario.getRol() == null
                || !List.of(
                        "ADMINISTRADOR",
                        "OPERADOR",
                        "AUDITOR",
                        "SOLO_LECTURA"
                ).contains(usuario.getRol())) {
            throw new IllegalArgumentException(
                    "El rol seleccionado no es válido.");
        }
    }

    // VALIDAR ASIGNACIÓN DE ESTACIÓN
    private void validarEstacion(UsuarioSistema usuario) {

        if ("OPERADOR".equals(usuario.getRol())) {

            if (usuario.getIdEstacion() == null) {
                throw new IllegalArgumentException(
                        "Debe asignar una estación al usuario operador.");
            }

            EstacionServicio estacion =
                    estacionServicioRepository.buscarPorId(
                            usuario.getIdEstacion())
                            .orElseThrow(() ->
                                    new IllegalArgumentException(
                                            "La estación seleccionada no existe."));

            if (!"ACTIVO".equalsIgnoreCase(estacion.getEstado())) {
                throw new IllegalArgumentException(
                        "No se puede asignar una estación inactiva.");
            }

        } else {
            // Los demás roles no tienen estación asignada.
            usuario.setIdEstacion(null);
        }
    }

    // OBTENER NOMBRE DE ESTACIÓN PARA AUDITORÍA
    private String obtenerNombreEstacion(Long idEstacion) {

        if (idEstacion == null) {
            return "Sin estación";
        }

        return estacionServicioRepository.buscarPorId(idEstacion)
                .map(EstacionServicio::getNombre)
                .orElse("Estación no encontrada");
    }
}
