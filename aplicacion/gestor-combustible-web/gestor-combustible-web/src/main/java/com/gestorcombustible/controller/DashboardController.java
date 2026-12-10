
package com.gestorcombustible.controller;

import com.gestorcombustible.service.DashboardService;
import java.util.Map;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    // Muestra el dashboard y aplica el filtro por departamento
    @GetMapping("/dashboard")
    public String mostrarDashboard(
            @RequestParam(required = false) String departamento,
            Model model) {

        // Obtener indicadores del departamento seleccionado
        Map<String, Object> resumen =
                dashboardService.obtenerResumen(departamento);

        // Enviar información a la página
        model.addAttribute("resumen", resumen);

        // Obtener distribución por combustible
        model.addAttribute(
                "combustibles",
                dashboardService.obtenerCargasPorCombustible(departamento)
        );

        // Obtener departamentos disponibles
        model.addAttribute(
                "departamentos",
                dashboardService.obtenerDepartamentos()
        );

        // Mantener seleccionado el departamento
        model.addAttribute("departamentoSeleccionado", departamento);

        return "dashboard";
    }
}
