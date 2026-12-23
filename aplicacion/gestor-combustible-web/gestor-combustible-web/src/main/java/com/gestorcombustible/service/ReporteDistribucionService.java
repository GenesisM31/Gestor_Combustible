
package com.gestorcombustible.service;

import com.gestorcombustible.model.ReporteDistribucion;
import com.gestorcombustible.repository.ReporteDistribucionRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

@Service
public class ReporteDistribucionService {

    private final ReporteDistribucionRepository repository;

    public ReporteDistribucionService(
            ReporteDistribucionRepository repository) {

        this.repository = repository;
    }

    // =====================================================
    // VALIDAR FILTROS
    // =====================================================

    private void validarFiltros(
            LocalDate fechaDesde,
            LocalDate fechaHasta,
            Long idEstacion,
            Long idTipoCombustible) {

        if (fechaDesde != null
                && fechaHasta != null
                && fechaDesde.isAfter(fechaHasta)) {

            throw new IllegalArgumentException(
                    "La fecha inicial no puede ser posterior "
                    + "a la fecha final."
            );
        }

        if (idEstacion != null && idEstacion <= 0) {
            throw new IllegalArgumentException(
                    "El identificador de estación no es válido."
            );
        }

        if (idTipoCombustible != null
                && idTipoCombustible <= 0) {

            throw new IllegalArgumentException(
                    "El identificador de combustible no es válido."
            );
        }
    }

    // =====================================================
    // LISTAR DISTRIBUCIONES
    // =====================================================

    public List<ReporteDistribucion> listarPaginado(
            LocalDate fechaDesde,
            LocalDate fechaHasta,
            String departamento,
            Long idEstacion,
            Long idTipoCombustible,
            String estado,
            int pagina,
            int tamanio) {

        validarFiltros(
                fechaDesde,
                fechaHasta,
                idEstacion,
                idTipoCombustible
        );

        if (pagina < 0) {
            pagina = 0;
        }

        if (tamanio != 20
                && tamanio != 50
                && tamanio != 100) {

            tamanio = 20;
        }

        return repository.listarPaginado(
                fechaDesde,
                fechaHasta,
                departamento,
                idEstacion,
                idTipoCombustible,
                estado,
                pagina,
                tamanio
        );
    }

    // =====================================================
    // CONTAR RESULTADOS
    // =====================================================

    public Long contarFiltradas(
            LocalDate fechaDesde,
            LocalDate fechaHasta,
            String departamento,
            Long idEstacion,
            Long idTipoCombustible,
            String estado) {

        validarFiltros(
                fechaDesde,
                fechaHasta,
                idEstacion,
                idTipoCombustible
        );

        return repository.contarFiltradas(
                fechaDesde,
                fechaHasta,
                departamento,
                idEstacion,
                idTipoCombustible,
                estado
        );
    }

    // =====================================================
    // OBTENER RESUMEN
    // =====================================================

    public Map<String, Object> obtenerResumen(
            LocalDate fechaDesde,
            LocalDate fechaHasta,
            String departamento,
            Long idEstacion,
            Long idTipoCombustible,
            String estado) {

        validarFiltros(
                fechaDesde,
                fechaHasta,
                idEstacion,
                idTipoCombustible
        );

        return repository.obtenerResumen(
                fechaDesde,
                fechaHasta,
                departamento,
                idEstacion,
                idTipoCombustible,
                estado
        );
    }
}
