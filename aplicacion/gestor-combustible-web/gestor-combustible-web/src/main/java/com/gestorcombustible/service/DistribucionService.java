
package com.gestorcombustible.service;

import com.gestorcombustible.model.DistribucionCombustible;
import com.gestorcombustible.repository.DistribucionRepository;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DistribucionService {

    private final DistribucionRepository repository;

    public DistribucionService(DistribucionRepository repository) {
        this.repository = repository;
    }

    // ==========================================
    // LISTAR DISTRIBUCIONES
    // ==========================================

    public List<DistribucionCombustible> listarTodos() {
        return repository.listarTodos();
    }

    // ==========================================
    // BUSCAR POR ID
    // ==========================================

    public DistribucionCombustible buscarPorId(Long id) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "El identificador de distribución no es válido.");
        }

        return repository.buscarPorId(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No se encontró la distribución."));
    }

    // ==========================================
    // REGISTRAR DISTRIBUCION
    // ==========================================

    @Transactional
public void registrar(DistribucionCombustible distribucion) {

    validarDistribucion(distribucion);

    distribucion.setEstado("EN_TRANSITO");

    repository.guardar(distribucion);
}

    // ==========================================
    // CONFIRMAR ENTREGA
    // ==========================================

    @Transactional
    public void entregar(Long id) {

        DistribucionCombustible distribucion = buscarPorId(id);

        if (!"EN_TRANSITO".equalsIgnoreCase(
                distribucion.getEstado())) {

            throw new IllegalArgumentException(
                    "Solo se pueden entregar distribuciones en tránsito.");
        }

        // Oracle actualizará el inventario mediante su trigger.
        repository.cambiarEstado(id, "ENTREGADO");
    }

    // ==========================================
    // CANCELAR DISTRIBUCION
    // ==========================================

    @Transactional
    public void cancelar(Long id) {

        DistribucionCombustible distribucion = buscarPorId(id);

        if (!"EN_TRANSITO".equalsIgnoreCase(
                distribucion.getEstado())) {

            throw new IllegalArgumentException(
                    "Solo se pueden cancelar distribuciones en tránsito.");
        }

        repository.cambiarEstado(id, "CANCELADO");
    }

    // ==========================================
    // CONTADORES
    // ==========================================

    public int contarTotal() {
        return repository.contarTotal();
    }

    public int contarEstado(String estado) {
        return repository.contarEstado(estado);
    }

    // ==========================================
    // VALIDAR DATOS
    // ==========================================

    private void validarDistribucion(
            DistribucionCombustible d) {

        if (d == null) {
            throw new IllegalArgumentException(
                    "Debes proporcionar los datos de la distribución.");
        }

        if (d.getIdPlanta() == null || d.getIdPlanta() <= 0
                || d.getIdEstacion() == null || d.getIdEstacion() <= 0
                || d.getIdTipoCombustible() == null
                || d.getIdTipoCombustible() <= 0) {

            throw new IllegalArgumentException(
                    "Debes seleccionar planta, estación y combustible.");
        }

        if (d.getLitrosEnviados() == null
                || d.getLitrosEnviados()
                        .compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Los litros enviados deben ser mayores que cero.");
        }
    }
}
