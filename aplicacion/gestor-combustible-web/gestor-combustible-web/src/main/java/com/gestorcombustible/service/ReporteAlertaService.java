
package com.gestorcombustible.service;

import com.gestorcombustible.model.ReporteAlerta;
import com.gestorcombustible.repository.ReporteAlertaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class ReporteAlertaService {

    private final ReporteAlertaRepository repository;

    public ReporteAlertaService(ReporteAlertaRepository repository) {
        this.repository = repository;
    }

    private void validarFechas(
            LocalDate fechaDesde,
            LocalDate fechaHasta) {

        if (fechaDesde != null && fechaHasta != null
                && fechaDesde.isAfter(fechaHasta)) {
            throw new IllegalArgumentException(
                    "La fecha inicial no puede ser posterior a la fecha final."
            );
        }
    }

    private void validarEstacion(Long idEstacion) {
        if (idEstacion != null && idEstacion <= 0) {
            throw new IllegalArgumentException(
                    "El identificador de estación no es válido."
            );
        }
    }

    public List<ReporteAlerta> listarPaginado(
            LocalDate fechaDesde,
            LocalDate fechaHasta,
            String tipoAlerta,
            String nivel,
            String estadoAtencion,
            Long idEstacion,
            int pagina,
            int tamanio) {

        validarFechas(fechaDesde, fechaHasta);
        validarEstacion(idEstacion);

        if (pagina < 1) {
            pagina = 1;
        }

        if (tamanio < 1) {
            tamanio = 10;
        }

        int offset = (pagina - 1) * tamanio;

        return repository.listarPaginado(
                fechaDesde,
                fechaHasta,
                tipoAlerta,
                nivel,
                estadoAtencion,
                idEstacion,
                offset,
                tamanio
        );
    }

    public int contarFiltrados(
            LocalDate fechaDesde,
            LocalDate fechaHasta,
            String tipoAlerta,
            String nivel,
            String estadoAtencion,
            Long idEstacion) {

        validarFechas(fechaDesde, fechaHasta);
        validarEstacion(idEstacion);

        return repository.contarFiltrados(
                fechaDesde,
                fechaHasta,
                tipoAlerta,
                nivel,
                estadoAtencion,
                idEstacion
        );
    }

    public Map<String, Object> obtenerResumen(
            LocalDate fechaDesde,
            LocalDate fechaHasta,
            String tipoAlerta,
            String nivel,
            String estadoAtencion,
            Long idEstacion) {

        validarFechas(fechaDesde, fechaHasta);
        validarEstacion(idEstacion);

        return repository.obtenerResumen(
                fechaDesde,
                fechaHasta,
                tipoAlerta,
                nivel,
                estadoAtencion,
                idEstacion
        );
    }
}
