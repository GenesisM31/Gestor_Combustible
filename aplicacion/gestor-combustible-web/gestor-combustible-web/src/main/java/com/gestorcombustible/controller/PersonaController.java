
package com.gestorcombustible.controller;

import com.gestorcombustible.model.Conductor;
import com.gestorcombustible.model.Entidad;
import com.gestorcombustible.service.PersonaService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/personas")
public class PersonaController {

    private final PersonaService personaService;

    public PersonaController(PersonaService personaService) {
        this.personaService = personaService;
    }

    // ==========================================
    // PANTALLA PRINCIPAL
    // ==========================================
    @GetMapping
    public String listarPersonas(Model model) {

        model.addAttribute("personas",
                personaService.listarPersonas());

        model.addAttribute("empresas",
                personaService.listarEmpresas());

        model.addAttribute("conductores",
                personaService.listarConductores());

        model.addAttribute("propietarios",
                personaService.listarPropietarios());

        return "personas/index";
    }

    // ==========================================
    // FORMULARIO NUEVA PERSONA
    // ==========================================
    @GetMapping("/nueva-persona")
    public String nuevaPersona(Model model) {

        Entidad entidad = new Entidad();
        entidad.setTipoEntidad("PERSONA");

        model.addAttribute("entidad", entidad);

        return "personas/nueva-persona";
    }

    // ==========================================
    // FORMULARIO NUEVA EMPRESA
    // ==========================================
    @GetMapping("/nueva-empresa")
    public String nuevaEmpresa(Model model) {

        Entidad entidad = new Entidad();
        entidad.setTipoEntidad("EMPRESA");

        model.addAttribute("entidad", entidad);

        return "personas/nueva-empresa";
    }

    // ==========================================
    // GUARDAR PERSONA
    // ==========================================
    @PostMapping("/guardar-persona")
    public String guardarPersona(
            @ModelAttribute("entidad") Entidad entidad,
            RedirectAttributes redirectAttributes) {

        try {

            entidad.setTipoEntidad("PERSONA");
            personaService.registrarPropietario(entidad);

            redirectAttributes.addFlashAttribute(
                "mensajeExito",
                "La persona se registró correctamente."
            );

            return "redirect:/personas";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                "mensajeError", e.getMessage()
            );

            return "redirect:/personas/nueva-persona";

        } catch (org.springframework.dao.DuplicateKeyException e) {

            redirectAttributes.addFlashAttribute(
                "mensajeError",
                "Ya existe una persona registrada con ese CI."
            );

            return "redirect:/personas/nueva-persona";
        }
    }

    // ==========================================
    // GUARDAR EMPRESA
    // ==========================================
    @PostMapping("/guardar-empresa")
    public String guardarEmpresa(
            @ModelAttribute("entidad") Entidad entidad,
            RedirectAttributes redirectAttributes) {

        try {

            entidad.setTipoEntidad("EMPRESA");
            personaService.registrarPropietario(entidad);

            redirectAttributes.addFlashAttribute(
                "mensajeExito",
                "La empresa se registró correctamente."
            );

            return "redirect:/personas";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                "mensajeError", e.getMessage()
            );

            return "redirect:/personas/nueva-empresa";

        } catch (org.springframework.dao.DuplicateKeyException e) {

            redirectAttributes.addFlashAttribute(
                "mensajeError",
                "Ya existe una empresa registrada con ese NIT."
            );

            return "redirect:/personas/nueva-empresa";
        }
    }

    // ==========================================
    // FORMULARIO NUEVO CONDUCTOR
    // ==========================================
    @GetMapping("/nuevo-conductor")
    public String nuevoConductor(Model model) {

        model.addAttribute("conductor", new Conductor());

        return "personas/nuevo-conductor";
    }

    // ==========================================
    // GUARDAR CONDUCTOR
    // ==========================================
    @PostMapping("/guardar-conductor")
    public String guardarConductor(
            @ModelAttribute("conductor") Conductor conductor,
            RedirectAttributes redirectAttributes) {

        try {

            personaService.registrarConductor(conductor);

            redirectAttributes.addFlashAttribute(
                "mensajeExito",
                "El conductor se registró correctamente."
            );

            return "redirect:/personas";

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                "mensajeError", e.getMessage()
            );

            return "redirect:/personas/nuevo-conductor";

        } catch (org.springframework.dao.DuplicateKeyException e) {

            redirectAttributes.addFlashAttribute(
                "mensajeError",
                "Ya existe un conductor registrado con ese CI/DNI."
            );

            return "redirect:/personas/nuevo-conductor";
        }
    }
}
