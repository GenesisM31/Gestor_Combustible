
package com.gestorcombustible.service;

import com.gestorcombustible.model.ResumenReporteCarga;
import com.gestorcombustible.model.TransaccionCarga;
import com.gestorcombustible.repository.ReporteCargaRepository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class ReporteCargaService {

    private final ReporteCargaRepository repository;

    public ReporteCargaService(
            ReporteCargaRepository repository) {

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
    // LISTAR CARGAS
    // =====================================================

    public List<TransaccionCarga> listarPaginado(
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

    public ResumenReporteCarga obtenerResumen(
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
