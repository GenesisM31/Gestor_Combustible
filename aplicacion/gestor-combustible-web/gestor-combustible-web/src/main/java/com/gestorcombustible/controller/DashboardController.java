/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.gestorcombustible.controller;

/**
 *
 * @author ASUS CREATOR
 */

import com.gestorcombustible.service.DashboardService;
import java.util.Map;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    // Muestra el dashboard con los datos de Oracle
    @GetMapping("/dashboard")
    public String mostrarDashboard(Model model) {

        Map<String, Object> resumen =
                dashboardService.obtenerResumen();

        model.addAttribute("resumen", resumen);
        model.addAttribute(
    "combustibles",
    dashboardService.obtenerCargasPorCombustible()
     );

        return "dashboard";
    }
}
