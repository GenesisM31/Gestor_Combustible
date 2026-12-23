
package com.gestorcombustible.service;

import com.gestorcombustible.model.ReglaLimite;
import com.gestorcombustible.repository.ReglaLimiteRepository;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReglaLimiteService {

    private final ReglaLimiteRepository repository;

    public ReglaLimiteService(
            ReglaLimiteRepository repository) {
        this.repository = repository;
    }

    // =====================================================
    // LISTAR TODAS LAS REGLAS
    // =====================================================

    public List<ReglaLimite> listarTodas() {
        return repository.listarTodas();
    }

    // =====================================================
    // BUSCAR REGLA POR IDENTIFICADOR
    // =====================================================

    public ReglaLimite buscarPorId(Long id) {

        validarId(id);

        return repository.buscarPorId(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No existe la regla con ID: " + id
                ));
    }

    // =====================================================
    // ACTUALIZAR PARÁMETROS DE UNA REGLA
    // =====================================================

    @Transactional
    public void actualizar(ReglaLimite regla) {

        // Comprobar que se recibieron datos.
        if (regla == null) {
            throw new IllegalArgumentException(
                    "Los datos de la regla son obligatorios."
            );
        }

        // Validar identificador.
        validarId(regla.getIdRegla());

        // Verificar que la regla exista en Oracle.
        buscarPorId(regla.getIdRegla());

        // Validar descripción.
        if (regla.getDescripcion() == null
                || regla.getDescripcion().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "La descripción es obligatoria."
            );
        }

        // Eliminar espacios al inicio y al final.
        regla.setDescripcion(
                regla.getDescripcion().trim()
        );

        // Validar volumen máximo.
        if (regla.getVolumenMaxLitros() != null
                && regla.getVolumenMaxLitros()
                        .compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "El volumen máximo debe ser mayor que cero."
            );
        }

        // Validar frecuencia máxima.
        if (regla.getFrecuenciaCargaMax() != null
                && regla.getFrecuenciaCargaMax() <= 0) {

            throw new IllegalArgumentException(
                    "La frecuencia máxima debe ser mayor que cero."
            );
        }

        // Validar periodo en horas.
        if (regla.getPeriodoHoras() != null
                && regla.getPeriodoHoras() <= 0) {

            throw new IllegalArgumentException(
                    "El periodo debe ser mayor que cero."
            );
        }

        // Guardar los cambios en Oracle.
        repository.actualizar(regla);
    }

    // =====================================================
    // ACTIVAR UNA REGLA
    // =====================================================

    @Transactional
    public void activar(Long id) {

        // Verificar que exista.
        buscarPorId(id);

        // Estado 1 = activa.
        repository.cambiarEstado(id, 1);
    }

    // =====================================================
    // DESACTIVAR UNA REGLA
    // =====================================================

    @Transactional
    public void desactivar(Long id) {

        // Verificar que exista.
        buscarPorId(id);

        // Estado 0 = inactiva.
        repository.cambiarEstado(id, 0);
    }

    // =====================================================
    // VALIDAR IDENTIFICADOR
    // =====================================================

    private void validarId(Long id) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "El ID de la regla no es válido."
            );
        }
    }

    // =====================================================
    // CONTADORES GENERALES
    // =====================================================

    public int contarTotal() {
        return repository.contarTotal();
    }

    public int contarActivas() {
        return repository.contarActivas();
    }

    public int contarInactivas() {
        return repository.contarInactivas();
    }
}
