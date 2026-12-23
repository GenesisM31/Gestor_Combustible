
package com.gestorcombustible.controller;

import com.gestorcombustible.model.EstacionServicio;
import com.gestorcombustible.service.EstacionInventarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/estaciones")
public class EstacionInventarioController {

    @Autowired
    private EstacionInventarioService inventarioService;

    /*
     * MOSTRAR INFORMACIÓN COMPLETA DE UNA ESTACIÓN.
     *
     * URL:
     * /estaciones/informacion/ANH-CBBA-001
     */
    @GetMapping("/informacion/{codigoAnh}")
    public String verInformacion(
            @PathVariable String codigoAnh,
            Model model) {

        try {

            // Datos generales de la estación.
            EstacionServicio estacion =
                    inventarioService.obtenerEstacion(codigoAnh);

            // Último saldo de cada combustible.
            model.addAttribute(
                    "inventarioActual",
                    inventarioService.obtenerInventarioActual(codigoAnh));

            // Todos los registros históricos de inventario.
            model.addAttribute(
                    "historial",
                    inventarioService.obtenerHistorial(codigoAnh));

            // Información general.
            model.addAttribute("estacion", estacion);

            return "estacion-informacion";

        } catch (IllegalArgumentException e) {

            model.addAttribute("error", e.getMessage());

            return "redirect:/estaciones";
        }
    }
}
