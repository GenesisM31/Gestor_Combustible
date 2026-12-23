
package com.gestorcombustible.service;

import com.gestorcombustible.model.ReporteInventario;
import com.gestorcombustible.repository.ReporteInventarioRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

@Service
public class ReporteInventarioService {

    private final ReporteInventarioRepository repository;

    public ReporteInventarioService(
            ReporteInventarioRepository repository) {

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
                    "La fecha inicial no puede ser posterior a la fecha final."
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
    // LISTAR INVENTARIOS PAGINADOS
    // =====================================================

    public List<ReporteInventario> listarPaginado(
            LocalDate fechaDesde,
            LocalDate fechaHasta,
            Long idEstacion,
            Long idTipoCombustible,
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
                idEstacion,
                idTipoCombustible,
                pagina,
                tamanio
        );
    }

    // =====================================================
    // CONTAR INVENTARIOS
    // =====================================================

    public Long contarFiltrados(
            LocalDate fechaDesde,
            LocalDate fechaHasta,
            Long idEstacion,
            Long idTipoCombustible) {

        validarFiltros(
                fechaDesde,
                fechaHasta,
                idEstacion,
                idTipoCombustible
        );

        return repository.contarFiltrados(
                fechaDesde,
                fechaHasta,
                idEstacion,
                idTipoCombustible
        );
    }

    // =====================================================
    // OBTENER RESUMEN
    // =====================================================

    public Map<String, Object> obtenerResumen(
            LocalDate fechaDesde,
            LocalDate fechaHasta,
            Long idEstacion,
            Long idTipoCombustible) {

        validarFiltros(
                fechaDesde,
                fechaHasta,
                idEstacion,
                idTipoCombustible
        );

        return repository.obtenerResumen(
                fechaDesde,
                fechaHasta,
                idEstacion,
                idTipoCombustible
        );
    }
}
