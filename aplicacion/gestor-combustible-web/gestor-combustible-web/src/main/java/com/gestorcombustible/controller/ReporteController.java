
package com.gestorcombustible.controller;

import com.gestorcombustible.model.EstacionServicio;
import com.gestorcombustible.service.CargaService;
import com.gestorcombustible.service.ReporteCargaService;
import com.gestorcombustible.service.ReporteDistribucionService;
import com.gestorcombustible.service.ReporteInventarioService;
import com.gestorcombustible.service.ReporteAlertaService;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/reportes")
public class ReporteController {

    private final ReporteCargaService reporteService;
    private final ReporteDistribucionService reporteDistribucionService;
    private final ReporteInventarioService reporteInventarioService;
    private final ReporteAlertaService reporteAlertaService;
    private final CargaService cargaService;

    public ReporteController(
            ReporteCargaService reporteService,
            ReporteDistribucionService reporteDistribucionService,
            ReporteInventarioService reporteInventarioService,
            ReporteAlertaService reporteAlertaService,
            CargaService cargaService) {

        this.reporteService = reporteService;
        this.reporteDistribucionService = reporteDistribucionService;
        this.reporteInventarioService = reporteInventarioService;
        this.reporteAlertaService = reporteAlertaService;
        this.cargaService = cargaService;
    }

    // =====================================================
    // PANEL PRINCIPAL DE REPORTES
    // =====================================================

    @GetMapping
    public String mostrarReportes(

            // FILTROS DE DISTRIBUCIONES
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fechaDesde,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fechaHasta,

            @RequestParam(required = false)
            String departamento,

            @RequestParam(required = false)
            Long idEstacion,

            @RequestParam(required = false)
            Long idTipoCombustible,

            @RequestParam(defaultValue = "TODOS")
            String estado,

            @RequestParam(defaultValue = "0")
            int pagina,

            @RequestParam(defaultValue = "20")
            int tamanio,

            // PESTAÑA ACTIVA
            @RequestParam(defaultValue = "cargas")
            String panel,

            // FILTROS DE INVENTARIOS
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fechaDesdeInventario,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fechaHastaInventario,

            @RequestParam(required = false)
            Long idEstacionInventario,

            @RequestParam(required = false)
            Long idTipoCombustibleInventario,

            @RequestParam(defaultValue = "0")
            int paginaInventario,

            @RequestParam(defaultValue = "20")
            int tamanioInventario,

            // FILTROS DE ALERTAS
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fechaDesdeAlerta,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fechaHastaAlerta,

            @RequestParam(required = false)
            String tipoAlerta,

            @RequestParam(required = false)
            String nivelAlerta,

            @RequestParam(required = false)
            String estadoAlerta,

            @RequestParam(required = false)
            Long idEstacionAlerta,

            @RequestParam(defaultValue = "0")
            int paginaAlerta,

            @RequestParam(defaultValue = "20")
            int tamanioAlerta,

            // FILTROS INDEPENDIENTES DE CARGAS
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fechaDesdeCarga,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fechaHastaCarga,

            @RequestParam(required = false)
            String departamentoCarga,

            @RequestParam(required = false)
            Long idEstacionCarga,

            @RequestParam(required = false)
            Long idTipoCombustibleCarga,

            @RequestParam(defaultValue = "TODOS")
            String estadoCarga,

            @RequestParam(defaultValue = "0")
            int paginaCarga,

            @RequestParam(defaultValue = "20")
            int tamanioCarga,

            Model model) {

        // =================================================
        // DISTRIBUCIONES
        // =================================================

        if (pagina < 0) pagina = 0;

        if (tamanio != 20 && tamanio != 50 && tamanio != 100) {
            tamanio = 20;
        }

        try {

            Long totalDistribuciones =
                    reporteDistribucionService.contarFiltradas(
                            fechaDesde,
                            fechaHasta,
                            departamento,
                            idEstacion,
                            idTipoCombustible,
                            estado
                    );

            int totalPaginas = Math.max(
                    1,
                    (int) Math.ceil(
                            (double) totalDistribuciones / tamanio
                    )
            );

            if (pagina >= totalPaginas) {
                pagina = totalPaginas - 1;
            }

            model.addAttribute(
                    "distribuciones",
                    reporteDistribucionService.listarPaginado(
                            fechaDesde,
                            fechaHasta,
                            departamento,
                            idEstacion,
                            idTipoCombustible,
                            estado,
                            pagina,
                            tamanio
                    )
            );

            model.addAttribute(
                    "resumenDistribuciones",
                    reporteDistribucionService.obtenerResumen(
                            fechaDesde,
                            fechaHasta,
                            departamento,
                            idEstacion,
                            idTipoCombustible,
                            estado
                    )
            );

            model.addAttribute("totalDistribuciones", totalDistribuciones);
            model.addAttribute("totalPaginasDistribuciones", totalPaginas);
            model.addAttribute("paginaDistribuciones", pagina);
            model.addAttribute("hayAnteriorDistribuciones", pagina > 0);

            model.addAttribute(
                    "haySiguienteDistribuciones",
                    pagina < totalPaginas - 1
            );

        } catch (IllegalArgumentException e) {

            model.addAttribute("errorDistribuciones", e.getMessage());
            model.addAttribute("distribuciones", List.of());
            model.addAttribute("totalDistribuciones", 0L);
            model.addAttribute("totalPaginasDistribuciones", 1);
            model.addAttribute("paginaDistribuciones", 0);
            model.addAttribute("hayAnteriorDistribuciones", false);
            model.addAttribute("haySiguienteDistribuciones", false);
        }

        // =================================================
        // INVENTARIOS
        // =================================================

        if (paginaInventario < 0) paginaInventario = 0;

        if (tamanioInventario != 20
                && tamanioInventario != 50
                && tamanioInventario != 100) {
            tamanioInventario = 20;
        }

        try {

            Long totalInventarios =
                    reporteInventarioService.contarFiltrados(
                            fechaDesdeInventario,
                            fechaHastaInventario,
                            idEstacionInventario,
                            idTipoCombustibleInventario
                    );

            int totalPaginasInventarios = Math.max(
                    1,
                    (int) Math.ceil(
                            (double) totalInventarios / tamanioInventario
                    )
            );

            if (paginaInventario >= totalPaginasInventarios) {
                paginaInventario = totalPaginasInventarios - 1;
            }

            model.addAttribute(
                    "inventarios",
                    reporteInventarioService.listarPaginado(
                            fechaDesdeInventario,
                            fechaHastaInventario,
                            idEstacionInventario,
                            idTipoCombustibleInventario,
                            paginaInventario,
                            tamanioInventario
                    )
            );

            model.addAttribute(
                    "resumenInventarios",
                    reporteInventarioService.obtenerResumen(
                            fechaDesdeInventario,
                            fechaHastaInventario,
                            idEstacionInventario,
                            idTipoCombustibleInventario
                    )
            );

            model.addAttribute("totalInventarios", totalInventarios);
            model.addAttribute(
                    "totalPaginasInventarios",
                    totalPaginasInventarios
            );
            model.addAttribute("paginaInventarios", paginaInventario);

            model.addAttribute(
                    "hayAnteriorInventarios",
                    paginaInventario > 0
            );

            model.addAttribute(
                    "haySiguienteInventarios",
                    paginaInventario < totalPaginasInventarios - 1
            );

        } catch (IllegalArgumentException e) {

            model.addAttribute("errorInventarios", e.getMessage());
            model.addAttribute("inventarios", List.of());
            model.addAttribute("totalInventarios", 0L);
            model.addAttribute("totalPaginasInventarios", 1);
            model.addAttribute("paginaInventarios", 0);
            model.addAttribute("hayAnteriorInventarios", false);
            model.addAttribute("haySiguienteInventarios", false);
        }

        // =================================================
        // ALERTAS
        // =================================================

        if (paginaAlerta < 0) paginaAlerta = 0;

        if (tamanioAlerta != 20
                && tamanioAlerta != 50
                && tamanioAlerta != 100) {
            tamanioAlerta = 20;
        }

        try {

            int totalAlertas =
                    reporteAlertaService.contarFiltrados(
                            fechaDesdeAlerta,
                            fechaHastaAlerta,
                            tipoAlerta,
                            nivelAlerta,
                            estadoAlerta,
                            idEstacionAlerta
                    );

            int totalPaginasAlertas = Math.max(
                    1,
                    (int) Math.ceil(
                            (double) totalAlertas / tamanioAlerta
                    )
            );

            if (paginaAlerta >= totalPaginasAlertas) {
                paginaAlerta = totalPaginasAlertas - 1;
            }

            model.addAttribute(
                    "alertasReporte",
                    reporteAlertaService.listarPaginado(
                            fechaDesdeAlerta,
                            fechaHastaAlerta,
                            tipoAlerta,
                            nivelAlerta,
                            estadoAlerta,
                            idEstacionAlerta,
                            paginaAlerta + 1,
                            tamanioAlerta
                    )
            );

            model.addAttribute(
                    "resumenAlertas",
                    reporteAlertaService.obtenerResumen(
                            fechaDesdeAlerta,
                            fechaHastaAlerta,
                            tipoAlerta,
                            nivelAlerta,
                            estadoAlerta,
                            idEstacionAlerta
                    )
            );

            model.addAttribute("totalAlertasReporte", totalAlertas);
            model.addAttribute("totalPaginasAlertas", totalPaginasAlertas);
            model.addAttribute("paginaAlertas", paginaAlerta);
            model.addAttribute("hayAnteriorAlertas", paginaAlerta > 0);

            model.addAttribute(
                    "haySiguienteAlertas",
                    paginaAlerta < totalPaginasAlertas - 1
            );

        } catch (IllegalArgumentException e) {

            model.addAttribute("errorAlertas", e.getMessage());
            model.addAttribute("alertasReporte", List.of());
            model.addAttribute("resumenAlertas", Map.of());
            model.addAttribute("totalAlertasReporte", 0);
            model.addAttribute("totalPaginasAlertas", 1);
            model.addAttribute("paginaAlertas", 0);
            model.addAttribute("hayAnteriorAlertas", false);
            model.addAttribute("haySiguienteAlertas", false);
        }

        // =================================================
        // CARGAS
        // =================================================

        if (paginaCarga < 0) paginaCarga = 0;

        if (tamanioCarga != 20
                && tamanioCarga != 50
                && tamanioCarga != 100) {
            tamanioCarga = 20;
        }

        try {

            Long totalCargas =
                    reporteService.contarFiltradas(
                            fechaDesdeCarga,
                            fechaHastaCarga,
                            departamentoCarga,
                            idEstacionCarga,
                            idTipoCombustibleCarga,
                            estadoCarga
                    );

            int totalPaginasCargas = Math.max(
                    1,
                    (int) Math.ceil(
                            (double) totalCargas / tamanioCarga
                    )
            );

            if (paginaCarga >= totalPaginasCargas) {
                paginaCarga = totalPaginasCargas - 1;
            }

            model.addAttribute(
                    "cargasReporte",
                    reporteService.listarPaginado(
                            fechaDesdeCarga,
                            fechaHastaCarga,
                            departamentoCarga,
                            idEstacionCarga,
                            idTipoCombustibleCarga,
                            estadoCarga,
                            paginaCarga,
                            tamanioCarga
                    )
            );

            model.addAttribute(
                    "resumenCargas",
                    reporteService.obtenerResumen(
                            fechaDesdeCarga,
                            fechaHastaCarga,
                            departamentoCarga,
                            idEstacionCarga,
                            idTipoCombustibleCarga,
                            estadoCarga
                    )
            );

            model.addAttribute("totalCargasReporte", totalCargas);
            model.addAttribute("totalPaginasCargas", totalPaginasCargas);
            model.addAttribute("paginaCargas", paginaCarga);

            model.addAttribute(
                    "hayAnteriorCargas",
                    paginaCarga > 0
            );

            model.addAttribute(
                    "haySiguienteCargas",
                    paginaCarga < totalPaginasCargas - 1
            );

        } catch (IllegalArgumentException e) {

            model.addAttribute("errorCargas", e.getMessage());
            model.addAttribute("cargasReporte", List.of());
            model.addAttribute("resumenCargas", Map.of());
            model.addAttribute("totalCargasReporte", 0L);
            model.addAttribute("totalPaginasCargas", 1);
            model.addAttribute("paginaCargas", 0);
            model.addAttribute("hayAnteriorCargas", false);
            model.addAttribute("haySiguienteCargas", false);
        }

        // =================================================
        // CATÁLOGOS
        // =================================================

        List<EstacionServicio> estaciones =
                cargaService.listarEstaciones();

        model.addAttribute("estaciones", estaciones);

        model.addAttribute(
                "tiposCombustible",
                cargaService.listarTiposCombustible()
        );

        List<String> departamentos = estaciones.stream()
                .map(EstacionServicio::getDepartamento)
                .filter(d -> d != null && !d.isBlank())
                .distinct()
                .sorted()
                .collect(Collectors.toList());

        model.addAttribute("departamentos", departamentos);

        // =================================================
        // CONSERVAR FILTROS DE DISTRIBUCIONES
        // =================================================

        model.addAttribute("fechaDesde", fechaDesde);
        model.addAttribute("fechaHasta", fechaHasta);
        model.addAttribute(
                "departamento",
                departamento == null ? "" : departamento
        );
        model.addAttribute("idEstacion", idEstacion);
        model.addAttribute("idTipoCombustible", idTipoCombustible);
        model.addAttribute("estado", estado);
        model.addAttribute("tamanio", tamanio);

        // =================================================
        // CONSERVAR FILTROS DE INVENTARIOS
        // =================================================

        model.addAttribute("fechaDesdeInventario", fechaDesdeInventario);
        model.addAttribute("fechaHastaInventario", fechaHastaInventario);
        model.addAttribute("idEstacionInventario", idEstacionInventario);
        model.addAttribute(
                "idTipoCombustibleInventario",
                idTipoCombustibleInventario
        );
        model.addAttribute("tamanioInventario", tamanioInventario);

        // =================================================
        // CONSERVAR FILTROS DE ALERTAS
        // =================================================

        model.addAttribute("fechaDesdeAlerta", fechaDesdeAlerta);
        model.addAttribute("fechaHastaAlerta", fechaHastaAlerta);
        model.addAttribute("tipoAlerta", tipoAlerta);
        model.addAttribute("nivelAlerta", nivelAlerta);
        model.addAttribute("estadoAlerta", estadoAlerta);
        model.addAttribute("idEstacionAlerta", idEstacionAlerta);
        model.addAttribute("tamanioAlerta", tamanioAlerta);

        model.addAttribute(
                "tiposAlerta",
                List.of(
                        "ACUMULADO_24H_2X_TANQUE",
                        "CARGA_MAYOR_AL_TANQUE"
                )
        );

        model.addAttribute(
                "nivelesAlerta",
                List.of("CRITICO", "ALTO", "MEDIO", "BAJO")
        );

        model.addAttribute(
                "estadosAlerta",
                List.of("PENDIENTE", "EN_ATENCION", "RESUELTA", "DESCARTADA")
        );

        // =================================================
        // CONSERVAR FILTROS DE CARGAS
        // =================================================

        model.addAttribute("fechaDesdeCarga", fechaDesdeCarga);
        model.addAttribute("fechaHastaCarga", fechaHastaCarga);
        model.addAttribute("departamentoCarga", departamentoCarga);
        model.addAttribute("idEstacionCarga", idEstacionCarga);
        model.addAttribute(
                "idTipoCombustibleCarga",
                idTipoCombustibleCarga
        );
        model.addAttribute("estadoCarga", estadoCarga);
        model.addAttribute("tamanioCarga", tamanioCarga);

        // =================================================
        // PESTAÑA ACTIVA
        // =================================================

        if (!List.of(
                "cargas",
                "distribuciones",
                "inventarios",
                "alertas"
        ).contains(panel)) {
            panel = "cargas";
        }

        model.addAttribute("panel", panel);

        model.addAttribute(
                "titulo",
                "Panel centralizado de reportes"
        );

        return "reportes";
    }

    // =====================================================
    // REPORTE DE CARGAS ORIGINAL
    // SE CONSERVA SIN MODIFICACIONES
    // =====================================================

    @GetMapping("/cargas")
    public String reporteCargas(

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fechaDesde,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fechaHasta,

            @RequestParam(required = false)
            String departamento,

            @RequestParam(required = false)
            Long idEstacion,

            @RequestParam(required = false)
            Long idTipoCombustible,

            @RequestParam(defaultValue = "TODOS")
            String estado,

            @RequestParam(defaultValue = "0")
            int pagina,

            @RequestParam(defaultValue = "20")
            int tamanio,

            Model model) {

        if (pagina < 0) pagina = 0;

        if (tamanio != 20 && tamanio != 50 && tamanio != 100) {
            tamanio = 20;
        }

        try {

            Long totalResultados =
                    reporteService.contarFiltradas(
                            fechaDesde,
                            fechaHasta,
                            departamento,
                            idEstacion,
                            idTipoCombustible,
                            estado
                    );

            int totalPaginas = Math.max(
                    1,
                    (int) Math.ceil(
                            (double) totalResultados / tamanio
                    )
            );

            if (pagina >= totalPaginas) {
                pagina = totalPaginas - 1;
            }

            model.addAttribute(
                    "cargas",
                    reporteService.listarPaginado(
                            fechaDesde,
                            fechaHasta,
                            departamento,
                            idEstacion,
                            idTipoCombustible,
                            estado,
                            pagina,
                            tamanio
                    )
            );

            model.addAttribute(
                    "resumen",
                    reporteService.obtenerResumen(
                            fechaDesde,
                            fechaHasta,
                            departamento,
                            idEstacion,
                            idTipoCombustible,
                            estado
                    )
            );

            model.addAttribute("totalResultados", totalResultados);
            model.addAttribute("totalPaginas", totalPaginas);
            model.addAttribute("paginaActual", pagina);
            model.addAttribute("hayAnterior", pagina > 0);

            model.addAttribute(
                    "haySiguiente",
                    pagina < totalPaginas - 1
            );

        } catch (IllegalArgumentException e) {

            model.addAttribute("error", e.getMessage());
            model.addAttribute("cargas", List.of());
            model.addAttribute("totalResultados", 0L);
            model.addAttribute("totalPaginas", 1);
            model.addAttribute("paginaActual", 0);
            model.addAttribute("hayAnterior", false);
            model.addAttribute("haySiguiente", false);
        }

        List<EstacionServicio> estaciones =
                cargaService.listarEstaciones();

        model.addAttribute("estaciones", estaciones);

        model.addAttribute(
                "tiposCombustible",
                cargaService.listarTiposCombustible()
        );

        List<String> departamentos = estaciones.stream()
                .map(EstacionServicio::getDepartamento)
                .filter(d -> d != null && !d.isBlank())
                .distinct()
                .sorted()
                .collect(Collectors.toList());

        model.addAttribute("departamentos", departamentos);

        model.addAttribute("fechaDesde", fechaDesde);
        model.addAttribute("fechaHasta", fechaHasta);
        model.addAttribute(
                "departamento",
                departamento == null ? "" : departamento
        );
        model.addAttribute("idEstacion", idEstacion);
        model.addAttribute("idTipoCombustible", idTipoCombustible);
        model.addAttribute("estado", estado);
        model.addAttribute("tamanio", tamanio);

        model.addAttribute(
                "titulo",
                "Reporte de cargas de combustible"
        );

        return "reporte-cargas";
    }
}
