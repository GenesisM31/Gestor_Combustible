
package com.gestorcombustible.service;

import com.gestorcombustible.model.EstacionServicio;
import com.gestorcombustible.repository.EstacionServicioRepository;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EstacionServicioService {

    private final EstacionServicioRepository repository;

    public EstacionServicioService(
            EstacionServicioRepository repository) {
        this.repository = repository;
    }

    // =====================================================
    // LISTAR TODAS LAS ESTACIONES
    // =====================================================

    public List<EstacionServicio> listarTodas() {
        return repository.listarTodas();
    }

    // =====================================================
    // LISTAR ESTACIONES ACTIVAS
    // =====================================================

    public List<EstacionServicio> listarActivas() {
        return repository.listarActivas();
    }

    // =====================================================
    // BUSCAR POR ID
    // =====================================================

    public EstacionServicio buscarPorId(Long id) {

        validarId(id);

        return repository.buscarPorId(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No existe la estación con ID: " + id
                ));
    }

    // =====================================================
    // REGISTRAR NUEVA ESTACIÓN
    // =====================================================

    @Transactional
    public void registrar(EstacionServicio estacion) {

        validarDatos(estacion);

        estacion.setCodigoAnh(
                estacion.getCodigoAnh().trim()
        );

        estacion.setNombre(
                estacion.getNombre().trim()
        );

        estacion.setDepartamento(
                estacion.getDepartamento().trim()
        );

        estacion.setLocalidad(
                estacion.getLocalidad().trim()
        );

        if (estacion.getUbicacionGeo() != null) {
            estacion.setUbicacionGeo(
                    estacion.getUbicacionGeo().trim()
            );
        }

        estacion.setEstado("ACTIVO");

        repository.insertar(estacion);
    }

    // =====================================================
    // ACTUALIZAR ESTACIÓN
    // =====================================================

    @Transactional
    public void actualizar(EstacionServicio estacion) {

        if (estacion == null) {
            throw new IllegalArgumentException(
                    "Los datos de la estación son obligatorios."
            );
        }

        validarId(estacion.getIdEstacion());

        buscarPorId(estacion.getIdEstacion());

        validarDatos(estacion);

        estacion.setCodigoAnh(
                estacion.getCodigoAnh().trim()
        );

        estacion.setNombre(
                estacion.getNombre().trim()
        );

        estacion.setDepartamento(
                estacion.getDepartamento().trim()
        );

        estacion.setLocalidad(
                estacion.getLocalidad().trim()
        );

        if (estacion.getUbicacionGeo() != null) {
            estacion.setUbicacionGeo(
                    estacion.getUbicacionGeo().trim()
            );
        }

        repository.actualizar(estacion);
    }

    // =====================================================
    // ACTIVAR ESTACIÓN
    // =====================================================

    @Transactional
    public void activar(Long id) {

        buscarPorId(id);

        repository.cambiarEstado(id, "ACTIVO");
    }

    // =====================================================
    // DESACTIVAR ESTACIÓN
    // =====================================================

    @Transactional
    public void desactivar(Long id) {

        buscarPorId(id);

        repository.cambiarEstado(id, "INACTIVO");
    }

    // =====================================================
    // VALIDAR DATOS
    // =====================================================

    private void validarDatos(EstacionServicio estacion) {

        if (estacion == null) {
            throw new IllegalArgumentException(
                    "Los datos de la estación son obligatorios."
            );
        }

        if (vacio(estacion.getCodigoAnh())) {
            throw new IllegalArgumentException(
                    "El código ANH es obligatorio."
            );
        }

        if (vacio(estacion.getNombre())) {
            throw new IllegalArgumentException(
                    "El nombre de la estación es obligatorio."
            );
        }

        if (vacio(estacion.getDepartamento())) {
            throw new IllegalArgumentException(
                    "El departamento es obligatorio."
            );
        }

        if (vacio(estacion.getLocalidad())) {
            throw new IllegalArgumentException(
                    "La localidad es obligatoria."
            );
        }

        validarCoordenada(
                estacion.getLatitud(),
                new BigDecimal("-90"),
                new BigDecimal("90"),
                "La latitud"
        );

        validarCoordenada(
                estacion.getLongitud(),
                new BigDecimal("-180"),
                new BigDecimal("180"),
                "La longitud"
        );
    }

    // =====================================================
    // VALIDAR COORDENADAS
    // =====================================================

    private void validarCoordenada(
            BigDecimal valor,
            BigDecimal minimo,
            BigDecimal maximo,
            String nombre) {

        if (valor != null
                && (valor.compareTo(minimo) < 0
                || valor.compareTo(maximo) > 0)) {

            throw new IllegalArgumentException(
                    nombre + " debe estar entre "
                    + minimo + " y " + maximo + "."
            );
        }
    }

    // =====================================================
    // VALIDAR ID
    // =====================================================

    private void validarId(Long id) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "El identificador de la estación no es válido."
            );
        }
    }

    // =====================================================
    // VALIDAR TEXTO VACÍO
    // =====================================================

    private boolean vacio(String valor) {
        return valor == null || valor.trim().isEmpty();
    }

    // =====================================================
    // CONTADORES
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
