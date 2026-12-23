
package com.gestorcombustible.controller;

import com.gestorcombustible.model.TransaccionCarga;
import com.gestorcombustible.service.CargaService;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/cargas")
public class CargaController {

    private final CargaService service;

    public CargaController(CargaService service) {
        this.service = service;
    }

    // =====================================================
    // RESUMEN GENERAL
    // =====================================================

    private void cargarResumen(Model model) {

        model.addAttribute("totalCargas", service.contarTotal());
        model.addAttribute("cargasValidas", service.contarValidas());
        model.addAttribute("cargasObservadas", service.contarObservadas());
        model.addAttribute("cargasRechazadas", service.contarRechazadas());
    }

    // =====================================================
    // CATÁLOGOS PARA FORMULARIOS
    // =====================================================

    private void cargarCatalogos(Model model) {

        model.addAttribute("asignaciones", service.listarAsignaciones());
        model.addAttribute("estaciones", service.listarEstaciones());
    }

    // =====================================================
    // GESTIÓN DE CARGAS
    // =====================================================

    @GetMapping
    public String listar(

            @RequestParam(required = false)
            String busqueda,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fechaDesde,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fechaHasta,

            @RequestParam(required = false, defaultValue = "TODOS")
            String estado,

            @RequestParam(defaultValue = "0")
            int pagina,

            @RequestParam(defaultValue = "20")
            int tamanio,

            Model model) {

        try {

            if (tamanio != 20 && tamanio != 50 && tamanio != 100) {
                tamanio = 20;
            }

            if (pagina < 0) {
                pagina = 0;
            }

            int totalResultados = service.contarFiltradas(
                    busqueda,
                    fechaDesde,
                    fechaHasta,
                    estado
            );

            int totalPaginas = Math.max(
                    1,
                    (int) Math.ceil((double) totalResultados / tamanio)
            );

            if (pagina >= totalPaginas) {
                pagina = totalPaginas - 1;
            }

            model.addAttribute(
                    "cargas",
                    service.listarPaginado(
                            busqueda,
                            fechaDesde,
                            fechaHasta,
                            estado,
                            pagina,
                            tamanio
                    )
            );

            model.addAttribute("paginaActual", pagina);
            model.addAttribute("totalPaginas", totalPaginas);
            model.addAttribute("totalResultados", totalResultados);
            model.addAttribute("tamanio", tamanio);

            model.addAttribute("busqueda",
                    busqueda == null ? "" : busqueda);

            model.addAttribute("fechaDesde", fechaDesde);
            model.addAttribute("fechaHasta", fechaHasta);
            model.addAttribute("estado", estado);

            model.addAttribute("hayAnterior", pagina > 0);
            model.addAttribute(
                    "haySiguiente",
                    pagina < totalPaginas - 1
            );

            cargarResumen(model);

            return "cargas";

        } catch (IllegalArgumentException e) {

            model.addAttribute("error", e.getMessage());
            model.addAttribute("cargas", List.of());

            model.addAttribute("paginaActual", 0);
            model.addAttribute("totalPaginas", 1);
            model.addAttribute("totalResultados", 0);

            model.addAttribute(
                    "tamanio",
                    tamanio == 50 || tamanio == 100 ? tamanio : 20
            );

            model.addAttribute("busqueda",
                    busqueda == null ? "" : busqueda);

            model.addAttribute("fechaDesde", fechaDesde);
            model.addAttribute("fechaHasta", fechaHasta);
            model.addAttribute(
                    "estado",
                    estado == null ? "TODOS" : estado
            );

            model.addAttribute("hayAnterior", false);
            model.addAttribute("haySiguiente", false);

            cargarResumen(model);

            return "cargas";
        }
    }

    // =====================================================
    // HISTORIAL INDEPENDIENTE DE TRANSACCIONES
    // =====================================================

    @GetMapping("/historial")
    public String historial(

            @RequestParam(required = false)
            String busqueda,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fechaDesde,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate fechaHasta,

            @RequestParam(required = false, defaultValue = "TODOS")
            String estado,

            @RequestParam(required = false)
            Long idEstacion,

            @RequestParam(required = false)
            Long idTipoCombustible,

            @RequestParam(defaultValue = "0")
            int pagina,

            @RequestParam(defaultValue = "20")
            int tamanio,

            Model model) {

        try {

            // Validar tamaño de página.
            if (tamanio != 20 && tamanio != 50 && tamanio != 100) {
                tamanio = 20;
            }

            if (pagina < 0) {
                pagina = 0;
            }

            // Contar resultados con todos los filtros.
            int totalResultados = service.contarHistorialFiltradas(
                    busqueda,
                    fechaDesde,
                    fechaHasta,
                    estado,
                    idEstacion,
                    idTipoCombustible
            );

            // Calcular páginas disponibles.
            int totalPaginas = Math.max(
                    1,
                    (int) Math.ceil((double) totalResultados / tamanio)
            );

            if (pagina >= totalPaginas) {
                pagina = totalPaginas - 1;
            }

            // Consultar transacciones.
            model.addAttribute(
                    "cargas",
                    service.listarHistorialPaginado(
                            busqueda,
                            fechaDesde,
                            fechaHasta,
                            estado,
                            idEstacion,
                            idTipoCombustible,
                            pagina,
                            tamanio
                    )
            );

            // Cargar catálogos para los filtros.
            model.addAttribute(
                    "estaciones",
                    service.listarEstaciones()
            );

            model.addAttribute(
                    "tiposCombustible",
                    service.listarTiposCombustible()
            );

            // Mantener filtros seleccionados.
            model.addAttribute(
                    "busqueda",
                    busqueda == null ? "" : busqueda
            );

            model.addAttribute("fechaDesde", fechaDesde);
            model.addAttribute("fechaHasta", fechaHasta);
            model.addAttribute("estado", estado);
            model.addAttribute("idEstacion", idEstacion);
            model.addAttribute("idTipoCombustible", idTipoCombustible);

            // Datos de paginación.
            model.addAttribute("paginaActual", pagina);
            model.addAttribute("totalPaginas", totalPaginas);
            model.addAttribute("totalResultados", totalResultados);
            model.addAttribute("tamanio", tamanio);

            model.addAttribute("hayAnterior", pagina > 0);
            model.addAttribute(
                    "haySiguiente",
                    pagina < totalPaginas - 1
            );

            return "cargas-historial";

        } catch (IllegalArgumentException e) {

            model.addAttribute("error", e.getMessage());
            model.addAttribute("cargas", List.of());

            // Cargar catálogos también cuando hay errores.
            model.addAttribute(
                    "estaciones",
                    service.listarEstaciones()
            );

            model.addAttribute(
                    "tiposCombustible",
                    service.listarTiposCombustible()
            );

            model.addAttribute(
                    "busqueda",
                    busqueda == null ? "" : busqueda
            );

            model.addAttribute("fechaDesde", fechaDesde);
            model.addAttribute("fechaHasta", fechaHasta);

            model.addAttribute(
                    "estado",
                    estado == null ? "TODOS" : estado
            );

            model.addAttribute("idEstacion", idEstacion);
            model.addAttribute("idTipoCombustible", idTipoCombustible);

            model.addAttribute("paginaActual", 0);
            model.addAttribute("totalPaginas", 1);
            model.addAttribute("totalResultados", 0);

            model.addAttribute(
                    "tamanio",
                    tamanio == 50 || tamanio == 100 ? tamanio : 20
            );

            model.addAttribute("hayAnterior", false);
            model.addAttribute("haySiguiente", false);

            return "cargas-historial";
        }
    }

    // =====================================================
    // NUEVA CARGA
    // =====================================================

    @GetMapping("/nuevo")
    public String nuevo(Model model) {

        model.addAttribute("carga", new TransaccionCarga());

        cargarCatalogos(model);

        return "carga-formulario";
    }

    // =====================================================
    // CONSULTAR INVENTARIO
    // =====================================================

    @GetMapping("/inventario/{idEstacion}")
    @ResponseBody
    public Object inventario(@PathVariable Long idEstacion) {

        return service.listarInventario(idEstacion);
    }

    // =====================================================
    // GUARDAR CARGA
    // =====================================================

    @PostMapping("/guardar")
    public String guardar(
            @ModelAttribute TransaccionCarga carga,
            Model model,
            RedirectAttributes redirect) {

        try {

            service.registrar(carga);

            // El servicio guarda el estado real de la transacción.
            // El controlador debe informar según ese estado.
            String estado = carga.getEstadoValidacion();

            if ("RECHAZADA".equalsIgnoreCase(estado)) {
                String motivo = carga.getObservacion();
                redirect.addFlashAttribute(
                        "error",
                        motivo != null && !motivo.isBlank()
                                ? motivo
                                : "La carga fue rechazada por las reglas de validación."
                );
            } else if ("VALIDA".equalsIgnoreCase(estado)) {
                redirect.addFlashAttribute(
                        "mensaje",
                        "Carga registrada y validada correctamente."
                );
            } else if ("OBSERVADA".equalsIgnoreCase(estado)) {
                redirect.addFlashAttribute(
                        "mensaje",
                        "Carga registrada y enviada a revisión."
                );
            } else {
                redirect.addFlashAttribute(
                        "error",
                        "La carga se procesó, pero no se pudo determinar su estado."
                );
            }

            return "redirect:/cargas";

        } catch (Exception e) {

            model.addAttribute("carga", carga);

            cargarCatalogos(model);

            model.addAttribute("error", e.getMessage());

            return "carga-formulario";
        }
    }

    // =====================================================
    // DETALLE DE CARGA
    // =====================================================

    @GetMapping("/detalle/{id}")
    public String detalle(
            @PathVariable Long id,
            Model model,
            RedirectAttributes redirect) {

        try {

            model.addAttribute(
                    "carga",
                    service.buscarPorId(id)
            );

            return "carga-detalle";

        } catch (Exception e) {

            redirect.addFlashAttribute("error", e.getMessage());

            return "redirect:/cargas";
        }
    }

    // =====================================================
    // REVISIÓN DE CARGAS OBSERVADAS
    // =====================================================

    @GetMapping("/revision")
    public String revision(Model model) {

        model.addAttribute(
                "cargas",
                service.listarObservadas()
        );

        return "cargas-revision";
    }

    // =====================================================
    // APROBAR CARGA
    // =====================================================

    @PostMapping("/aprobar/{id}")
    public String aprobar(
            @PathVariable Long id,
            RedirectAttributes redirect) {

        try {

            service.aprobar(id);

            redirect.addFlashAttribute(
                    "mensaje",
                    "Carga aprobada. Inventario actualizado por Oracle."
            );

        } catch (Exception e) {

            redirect.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/cargas/revision";
    }

    // =====================================================
    // RECHAZAR CARGA
    // =====================================================

    @PostMapping("/rechazar/{id}")
    public String rechazar(
            @PathVariable Long id,
            @RequestParam String motivo,
            RedirectAttributes redirect) {

        try {

            service.rechazar(id, motivo);

            redirect.addFlashAttribute(
                    "mensaje",
                    "Carga rechazada."
            );

        } catch (Exception e) {

            redirect.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/cargas/revision";
    }
}
