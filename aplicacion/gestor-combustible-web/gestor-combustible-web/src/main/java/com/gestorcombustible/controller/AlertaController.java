package com.gestorcombustible.controller;

import com.gestorcombustible.service.AlertaService;
import java.time.LocalDate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.gestorcombustible.model.AlertaDetalle;

@Controller
public class AlertaController {

    private final AlertaService alertaService;

    public AlertaController(AlertaService alertaService) {
        this.alertaService = alertaService;
    }

    @GetMapping("/alertas")
    public String mostrarAlertas(
            @RequestParam(required = false) String tipo,
            @RequestParam(required = false) String nivel,
            @RequestParam(required = false) String estado,
            @RequestParam(required = false) LocalDate desde,
            @RequestParam(required = false) LocalDate hasta,
            Model model) {

        model.addAttribute(
                "alertas",
                alertaService.listar(tipo, nivel, estado, desde, hasta));

        model.addAttribute("tipos", alertaService.listarTipos());

        model.addAttribute("total", alertaService.contarTotal());
        model.addAttribute(
                "pendientes", alertaService.contarPendientes());
        model.addAttribute(
                "enAtencion", alertaService.contarEnAtencion());
        model.addAttribute(
                "resueltas", alertaService.contarResueltas());
        model.addAttribute(
                "descartadas", alertaService.contarDescartadas());
        model.addAttribute(
                "criticas", alertaService.contarCriticas());

        model.addAttribute("tipoSeleccionado", tipo);
        model.addAttribute("nivelSeleccionado", nivel);
        model.addAttribute("estadoSeleccionado", estado);
        model.addAttribute("desde", desde);
        model.addAttribute("hasta", hasta);

        return "alertas";
    }

    @PostMapping("/alertas/estado/{id}")
    public String cambiarEstado(
            @PathVariable Long id,
            @RequestParam String estado,
            RedirectAttributes redirectAttributes) {

        try {
            alertaService.cambiarEstado(id, estado);

            redirectAttributes.addFlashAttribute(
                    "mensajeExito",
                    "El estado de la alerta se actualizó correctamente.");

        } catch (IllegalArgumentException e) {

            redirectAttributes.addFlashAttribute(
                    "mensajeError", e.getMessage());
        }

        return "redirect:/alertas";
    }
    @GetMapping("/alertas/detalle/{id}")
public String verDetalle(
        @PathVariable Long id,
        Model model,
        RedirectAttributes redirectAttributes) {

    try {

        AlertaDetalle detalle =
                alertaService.buscarDetallePorId(id);

        model.addAttribute("detalle", detalle);

        return "detalle-alerta";

    } catch (IllegalArgumentException e) {

        redirectAttributes.addFlashAttribute(
                "mensajeError", e.getMessage());

        return "redirect:/alertas";
    }
}
}