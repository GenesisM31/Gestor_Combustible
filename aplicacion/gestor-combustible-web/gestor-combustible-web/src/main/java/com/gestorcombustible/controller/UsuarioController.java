
package com.gestorcombustible.controller;

import com.gestorcombustible.model.UsuarioSistema;
import com.gestorcombustible.repository.EstacionServicioRepository;
import com.gestorcombustible.service.UsuarioService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;
    private final EstacionServicioRepository estacionServicioRepository;

    public UsuarioController(
            UsuarioService usuarioService,
            EstacionServicioRepository estacionServicioRepository) {

        this.usuarioService = usuarioService;
        this.estacionServicioRepository = estacionServicioRepository;
    }

    // Pantalla principal
    @GetMapping
    public String listar(Model model) {

        model.addAttribute(
                "usuarios",
                usuarioService.listarTodos()
        );

        model.addAttribute(
                "usuario",
                new UsuarioSistema()
        );

        // Enviar únicamente estaciones activas al formulario.
        model.addAttribute(
                "estaciones",
                estacionServicioRepository.listarActivas()
        );

        return "usuarios";
    }

    // Registrar usuario
    @PostMapping("/registrar")
    public String registrar(
            @ModelAttribute UsuarioSistema usuario,
            @RequestParam String password,
            RedirectAttributes redirectAttributes) {

        try {
            usuarioService.registrar(usuario, password);

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "Usuario registrado correctamente."
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/usuarios";
    }

    // Actualizar usuario
    @PostMapping("/actualizar")
    public String actualizar(
            @ModelAttribute UsuarioSistema usuario,
            @RequestParam(required = false) String password,
            RedirectAttributes redirectAttributes) {

        try {
            usuarioService.actualizar(usuario, password);

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "Usuario actualizado correctamente."
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/usuarios";
    }

    // Activar o desactivar usuario
    @PostMapping("/estado/{id}")
    public String cambiarEstado(
            @PathVariable Long id,
            @RequestParam String estado,
            RedirectAttributes redirectAttributes) {

        try {
            usuarioService.cambiarEstado(id, estado);

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "Estado del usuario actualizado."
            );

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/usuarios";
    }
}
