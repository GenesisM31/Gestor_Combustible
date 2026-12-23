
package com.gestorcombustible.controller;
import java.time.LocalDate;
import com.gestorcombustible.model.Asignacion;
import com.gestorcombustible.service.AsignacionService;
import java.time.LocalDate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/asignaciones")
public class AsignacionController {

    private final AsignacionService service;

    public AsignacionController(AsignacionService service) {
        this.service = service;
    }

    @GetMapping
    public String index(Model model) {

        Asignacion nueva = new Asignacion();
nueva.setFechaAsignacion(LocalDate.now());

model.addAttribute("asignacion", nueva);
        model.addAttribute(
                "conductores", service.listarConductoresActivos());
        model.addAttribute(
                "vehiculos", service.listarVehiculosActivos());
        model.addAttribute(
                "asignaciones", service.listarTodas());

        model.addAttribute("fechaHoy", LocalDate.now());

        return "asignaciones/index";
    }

    @PostMapping("/guardar")
    public String guardar(
            @ModelAttribute("asignacion") Asignacion asignacion,
            RedirectAttributes redirectAttributes) {

        try {

            service.guardar(asignacion);

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "Asignación registrada correctamente.");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());

        } catch (Exception e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "No se pudo registrar la asignación. "
                    + "Verifica los datos e inténtalo nuevamente.");
        }

        return "redirect:/asignaciones";
    }
}
