
package com.gestorcombustible.controller;

import com.gestorcombustible.model.ConfiguracionCupo;
import com.gestorcombustible.service.ConfiguracionCupoService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/configuracion-cupo")
public class ConfiguracionCupoController {

    private final ConfiguracionCupoService service;

    public ConfiguracionCupoController(
            ConfiguracionCupoService service) {
        this.service = service;
    }

    // ==========================================
    // MOSTRAR PANTALLA
    // ==========================================

    @GetMapping
    public String listar(Model model) {

        model.addAttribute("configuraciones", service.listarTodas());
        model.addAttribute("grupos", service.listarGrupos());
        model.addAttribute("combustibles", service.listarCombustibles());

        model.addAttribute("total", service.contarTotal());
        model.addAttribute("activas", service.contarActivas());
        model.addAttribute("inactivas", service.contarInactivas());

        model.addAttribute("nuevaConfiguracion", new ConfiguracionCupo());

        return "configuracion-cupo";
    }

    // ==========================================
    // REGISTRAR CONFIGURACIÓN
    // ==========================================

    @PostMapping("/registrar")
    public String registrar(
            @ModelAttribute ConfiguracionCupo configuracion,
            RedirectAttributes redirect) {

        try {

            configuracion.setEstado("A");

            service.registrar(configuracion);

            redirect.addFlashAttribute(
                    "mensaje",
                    "La configuración de cupo fue registrada correctamente."
            );

        } catch (IllegalArgumentException e) {

            redirect.addFlashAttribute("error", e.getMessage());

        }

        return "redirect:/configuracion-cupo";
    }

    // ==========================================
    // ACTUALIZAR CONFIGURACIÓN
    // ==========================================

    @PostMapping("/actualizar")
    public String actualizar(
            @ModelAttribute ConfiguracionCupo configuracion,
            RedirectAttributes redirect) {

        try {

            service.actualizar(configuracion);

            redirect.addFlashAttribute(
                    "mensaje",
                    "La configuración de cupo fue actualizada correctamente."
            );

        } catch (IllegalArgumentException e) {

            redirect.addFlashAttribute("error", e.getMessage());

        }

        return "redirect:/configuracion-cupo";
    }

    // ==========================================
    // ACTIVAR / DESACTIVAR
    // ==========================================

    @PostMapping("/estado/{id}")
    public String cambiarEstado(
            @PathVariable Long id,
            @RequestParam("estado") String estado,
            RedirectAttributes redirect) {

        try {

            if (id == null || id <= 0) {
                throw new IllegalArgumentException(
                        "El identificador de configuración no es válido."
                );
            }

            if ("A".equals(estado)) {

                service.activar(id);

                redirect.addFlashAttribute(
                        "mensaje",
                        "La configuración fue activada correctamente."
                );

            } else if ("I".equals(estado)) {

                service.desactivar(id);

                redirect.addFlashAttribute(
                        "mensaje",
                        "La configuración fue desactivada correctamente."
                );

            } else {

                throw new IllegalArgumentException(
                        "El estado seleccionado no es válido."
                );
            }

        } catch (IllegalArgumentException e) {

            redirect.addFlashAttribute("error", e.getMessage());

        }

        return "redirect:/configuracion-cupo";
    }
}
