
package com.gestorcombustible.service;

import com.gestorcombustible.model.AuditoriaLog;
import com.gestorcombustible.repository.AuditoriaRepository;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditoriaService {

    private final AuditoriaRepository repository;

    public AuditoriaService(AuditoriaRepository repository) {
        this.repository = repository;
    }

    // Obtener usuario que inició sesión
    private String obtenerUsuarioActual() {

        Authentication authentication =
                SecurityContextHolder.getContext()
                        .getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(
                        authentication.getPrincipal())) {

            return "SISTEMA";
        }

        return authentication.getName();
    }

    // Registrar evento
    @Transactional
    public void registrar(
            String tabla,
            String operacion,
            String idRegistro,
            String detalle) {

        if (tabla == null || tabla.isBlank()) {
            throw new IllegalArgumentException(
                    "La tabla afectada es obligatoria.");
        }

        if (operacion == null || operacion.isBlank()) {
            throw new IllegalArgumentException(
                    "La operación es obligatoria.");
        }

        if (tabla.length() > 50) {
            throw new IllegalArgumentException(
                    "El nombre de tabla supera 50 caracteres.");
        }

        if (operacion.length() > 10) {
            throw new IllegalArgumentException(
                    "La operación supera 10 caracteres.");
        }

        if (idRegistro != null && idRegistro.length() > 50) {
            throw new IllegalArgumentException(
                    "El identificador supera 50 caracteres.");
        }

        if (detalle != null && detalle.length() > 500) {
            throw new IllegalArgumentException(
                    "El detalle supera 500 caracteres.");
        }

        AuditoriaLog log = new AuditoriaLog();

        log.setUsuario(obtenerUsuarioActual());
        log.setTablaAfectada(tabla.trim().toUpperCase());
        log.setOperacion(operacion.trim().toUpperCase());
        log.setIdRegistro(idRegistro);
        log.setDetalle(detalle);

        repository.registrar(log);
    }

    // Consultar todo
    public List<AuditoriaLog> listarTodos() {
        return repository.listarTodos();
    }

    // Buscar con filtros
    public List<AuditoriaLog> buscar(
            String usuario,
            String tabla,
            String operacion) {

        return repository.buscar(usuario, tabla, operacion);
    }

    // Total de registros
    public int contarTotal() {
        return repository.contarTotal();
    }
}
