
package com.gestorcombustible.controller;

import com.gestorcombustible.service.AuditoriaService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/auditoria")
public class AuditoriaController {

    private final AuditoriaService auditoriaService;

    public AuditoriaController(AuditoriaService auditoriaService) {
        this.auditoriaService = auditoriaService;
    }

    @GetMapping
    public String listar(
            @RequestParam(required = false) String usuario,
            @RequestParam(required = false) String tabla,
            @RequestParam(required = false) String operacion,
            Model model) {

        model.addAttribute(
                "registros",
                auditoriaService.buscar(usuario, tabla, operacion)
        );

        model.addAttribute(
                "total",
                auditoriaService.contarTotal()
        );

        model.addAttribute("usuarioFiltro", usuario);
        model.addAttribute("tablaFiltro", tabla);
        model.addAttribute("operacionFiltro", operacion);

        return "auditoria";
    }
    
@GetMapping("/prueba-registro")
public String pruebaRegistro(
        org.springframework.web.servlet.mvc.support.RedirectAttributes redirect) {

    try {

        System.out.println("===== INICIO PRUEBA AUDITORIA =====");

        auditoriaService.registrar(
                "USUARIO_SISTEMA",
                "INSERT",
                "21",
                "Prueba de registro desde Java y Spring Boot"
        );

        System.out.println("===== INSERT EJECUTADO CORRECTAMENTE =====");

        int total = auditoriaService.contarTotal();

        System.out.println("TOTAL REGISTROS: " + total);

        redirect.addFlashAttribute(
                "mensaje",
                "Auditoría registrada. Total de registros: " + total
        );

    } catch (Exception e) {

        e.printStackTrace();

        redirect.addFlashAttribute(
                "error",
                "Error al registrar auditoría: " + e.getMessage()
        );
    }

    return "redirect:/auditoria";
}

}
