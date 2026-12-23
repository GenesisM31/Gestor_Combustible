
package com.gestorcombustible.controller;

import com.gestorcombustible.model.ReglaLimite;
import com.gestorcombustible.service.ReglaLimiteService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/reglas-limite")
public class ReglaLimiteController {

    private final ReglaLimiteService service;

    public ReglaLimiteController(
            ReglaLimiteService service) {
        this.service = service;
    }

    // =====================================================
    // MOSTRAR PANTALLA DE REGLAS Y LÍMITES
    // =====================================================

    @GetMapping
    public String listar(Model model) {

        model.addAttribute(
                "reglas",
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

        return "reglas-limite";
    }

    // =====================================================
    // ACTUALIZAR PARÁMETROS DE UNA REGLA
    // =====================================================

    @PostMapping("/actualizar")
    public String actualizar(
            @ModelAttribute ReglaLimite regla,
            RedirectAttributes redirect) {

        try {

            service.actualizar(regla);

            redirect.addFlashAttribute(
                    "mensaje",
                    "Los parámetros de la regla "
                    + "se actualizaron correctamente."
            );

        } catch (IllegalArgumentException e) {

            redirect.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/reglas-limite";
    }

    // =====================================================
    // ACTIVAR O DESACTIVAR UNA REGLA
    // =====================================================

    @PostMapping("/estado/{id}")
    public String cambiarEstado(
            @PathVariable Long id,
            @RequestParam(name = "estado") Integer estado,
            RedirectAttributes redirect) {

        try {

            if (id == null || id <= 0) {
                throw new IllegalArgumentException(
                        "El identificador de la regla no es válido."
                );
            }

            if (estado == null || (estado != 0 && estado != 1)) {
                throw new IllegalArgumentException(
                        "El estado seleccionado no es válido."
                );
            }

            if (estado == 1) {

                service.activar(id);

                redirect.addFlashAttribute(
                        "mensaje",
                        "La regla fue activada correctamente."
                );

            } else {

                service.desactivar(id);

                redirect.addFlashAttribute(
                        "mensaje",
                        "La regla fue desactivada correctamente."
                );
            }

        } catch (IllegalArgumentException e) {

            redirect.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/reglas-limite";
    }
}
