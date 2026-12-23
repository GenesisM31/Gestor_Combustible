
package com.gestorcombustible.controller;

import com.gestorcombustible.model.EstacionServicio;
import com.gestorcombustible.service.EstacionServicioService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/estaciones")
public class EstacionServicioController {

    private final EstacionServicioService service;

    public EstacionServicioController(
            EstacionServicioService service) {
        this.service = service;
    }

    // =====================================================
    // MOSTRAR LISTADO DE ESTACIONES
    // =====================================================

    @GetMapping
    public String listar(Model model) {

        model.addAttribute(
                "estaciones",
                service.listarTodas()
        );

        model.addAttribute(
                "total",
                service.contarTotal()
        );

        model.addAttribute(
                "activas",
                service.contarActivas()
        );

        model.addAttribute(
                "inactivas",
                service.contarInactivas()
        );

        return "estaciones";
    }

    // =====================================================
    // MOSTRAR FORMULARIO DE REGISTRO
    // =====================================================

    @GetMapping("/nueva")
    public String nueva(Model model) {

        model.addAttribute(
                "estacion",
                new EstacionServicio()
        );

        model.addAttribute(
                "titulo",
                "Registrar estación de servicio"
        );

        return "estacion-formulario";
    }

    // =====================================================
    // GUARDAR NUEVA ESTACIÓN
    // =====================================================

    @PostMapping("/guardar")
    public String guardar(
            @ModelAttribute("estacion") EstacionServicio estacion,
            RedirectAttributes redirect) {

        try {

            service.registrar(estacion);

            redirect.addFlashAttribute(
                    "mensaje",
                    "La estación fue registrada correctamente."
            );

        } catch (IllegalArgumentException e) {

            redirect.addFlashAttribute(
                    "error",
                    e.getMessage()
            );

        }

        return "redirect:/estaciones";
    }

    // =====================================================
    // MOSTRAR FORMULARIO DE EDICIÓN
    // =====================================================

    @GetMapping("/editar/{id}")
    public String editar(
            @PathVariable Long id,
            Model model,
            RedirectAttributes redirect) {

        try {

            model.addAttribute(
                    "estacion",
                    service.buscarPorId(id)
            );

            model.addAttribute(
                    "titulo",
                    "Editar estación de servicio"
            );

            return "estacion-formulario";

        } catch (IllegalArgumentException e) {

            redirect.addFlashAttribute(
                    "error",
                    e.getMessage()
            );

            return "redirect:/estaciones";
        }
    }

    // =====================================================
    // ACTUALIZAR ESTACIÓN
    // =====================================================

    @PostMapping("/actualizar")
    public String actualizar(
            @ModelAttribute("estacion") EstacionServicio estacion,
            RedirectAttributes redirect) {

        try {

            service.actualizar(estacion);

            redirect.addFlashAttribute(
                    "mensaje",
                    "La estación fue actualizada correctamente."
            );

        } catch (IllegalArgumentException e) {

            redirect.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/estaciones";
    }

    // =====================================================
    // ACTIVAR O DESACTIVAR ESTACIÓN
    // =====================================================

    @PostMapping("/estado/{id}")
    public String cambiarEstado(
            @PathVariable Long id,
            @RequestParam("estado") String estado,
            RedirectAttributes redirect) {

        try {

            if (!"ACTIVO".equals(estado)
                    && !"INACTIVO".equals(estado)) {

                throw new IllegalArgumentException(
                        "El estado seleccionado no es válido."
                );
            }

            if ("ACTIVO".equals(estado)) {

                service.activar(id);

                redirect.addFlashAttribute(
                        "mensaje",
                        "La estación fue activada correctamente."
                );

            } else {

                service.desactivar(id);

                redirect.addFlashAttribute(
                        "mensaje",
                        "La estación fue desactivada correctamente."
                );
            }

        } catch (IllegalArgumentException e) {

            redirect.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/estaciones";
    }
}
