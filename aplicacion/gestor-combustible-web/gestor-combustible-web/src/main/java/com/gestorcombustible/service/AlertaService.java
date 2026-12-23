package com.gestorcombustible.service;

import com.gestorcombustible.model.Alerta;
import com.gestorcombustible.repository.AlertaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.gestorcombustible.model.AlertaDetalle;

@Service
public class AlertaService {

    private static final Set<String> ESTADOS_VALIDOS = Set.of(
            "PENDIENTE",
            "EN_ATENCION",
            "RESUELTA",
            "DESCARTADA"
    );

    private final AlertaRepository alertaRepository;

    public AlertaService(AlertaRepository alertaRepository) {
        this.alertaRepository = alertaRepository;
    }

    public List<Alerta> listar(
            String tipo,
            String nivel,
            String estado,
            LocalDate desde,
            LocalDate hasta) {

        if (desde != null && hasta != null && desde.isAfter(hasta)) {
            throw new IllegalArgumentException(
                    "La fecha inicial no puede ser posterior a la fecha final.");
        }

        return alertaRepository.listar(
                tipo, nivel, estado, desde, hasta);
    }

    public List<String> listarTipos() {
        return alertaRepository.listarTipos();
    }

    public int contarTotal() {
        return alertaRepository.contarTotal();
    }

    public int contarPendientes() {
        return alertaRepository.contarPorEstado("PENDIENTE");
    }

    public int contarEnAtencion() {
        return alertaRepository.contarPorEstado("EN_ATENCION");
    }

    public int contarResueltas() {
        return alertaRepository.contarPorEstado("RESUELTA");
    }

    public int contarDescartadas() {
        return alertaRepository.contarPorEstado("DESCARTADA");
    }

    public int contarCriticas() {
        return alertaRepository.contarPorNivel("CRITICO");
    }

    @Transactional
    public void cambiarEstado(Long id, String estado) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "El identificador de la alerta no es válido.");
        }

        if (estado == null || !ESTADOS_VALIDOS.contains(estado)) {
            throw new IllegalArgumentException(
                    "El estado de atención seleccionado no es válido.");
        }

        int filas = alertaRepository.actualizarEstado(id, estado);

        if (filas == 0) {
            throw new IllegalArgumentException(
                    "No se encontró la alerta seleccionada.");
        }
    }
    public AlertaDetalle buscarDetallePorId(Long id) {

    if (id == null || id <= 0) {
        throw new IllegalArgumentException(
                "El identificador de la alerta no es válido.");
    }

    AlertaDetalle detalle =
            alertaRepository.buscarDetallePorId(id);

    if (detalle == null) {
        throw new IllegalArgumentException(
                "No se encontró la alerta seleccionada.");
    }

    return detalle;
}
}