package com.gestorcombustible.controller;

import com.gestorcombustible.model.PrecioCombustible;
import com.gestorcombustible.service.PrecioCombustibleService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/precios")
public class PrecioCombustibleController {

    private final PrecioCombustibleService service;

    public PrecioCombustibleController(
            PrecioCombustibleService service) {
        this.service = service;
    }

    @GetMapping
    public String listar(Model model) {

        model.addAttribute(
                "precios",
                service.listarTodos()
        );

        model.addAttribute(
                "combustibles",
                service.listarCombustibles()
        );

        model.addAttribute(
                "nuevoPrecio",
                new PrecioCombustible()
        );

        return "precios";
    }

    @PostMapping("/registrar")
    public String registrar(
            @ModelAttribute PrecioCombustible precio,
            RedirectAttributes redirectAttributes) {

        try {
            service.registrar(precio);

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "Precio registrado correctamente."
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );

        }

        return "redirect:/precios";
    }

    @PostMapping("/actualizar")
    public String actualizar(
            @ModelAttribute PrecioCombustible precio,
            RedirectAttributes redirectAttributes) {

        try {
            service.actualizar(precio);

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "Precio actualizado correctamente."
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );

        }

        return "redirect:/precios";
    }
}