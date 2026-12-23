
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

    // Mostrar dashboard y aplicar filtro por departamento
    @GetMapping("/dashboard")
    public String mostrarDashboard(
            @RequestParam(required = false) String departamento,
            Model model) {

        // Indicadores generales
        Map<String, Object> resumen =
                dashboardService.obtenerResumen(departamento);

        model.addAttribute("resumen", resumen);

        // Consumo por departamento: ejecutar una sola vez
        var datos =
                dashboardService.obtenerConsumoPorDepartamento();

        model.addAttribute("consumoDepartamentos", datos);

        // Distribución por combustible
        model.addAttribute(
                "combustibles",
                dashboardService.obtenerCargasPorCombustible(departamento)
        );

        // Departamentos disponibles
        model.addAttribute(
                "departamentos",
                dashboardService.obtenerDepartamentos()
        );

        // Mantener departamento seleccionado
        model.addAttribute(
                "departamentoSeleccionado",
                departamento
        );

        return "dashboard";
    }
}
