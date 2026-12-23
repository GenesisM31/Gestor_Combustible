
package com.gestorcombustible.controller;

import com.gestorcombustible.service.VehiculoService;
import com.gestorcombustible.model.Vehiculo;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;

import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/vehiculos")
public class VehiculoController {

    private final VehiculoService vehiculoService;

    public VehiculoController(VehiculoService vehiculoService) {
        this.vehiculoService = vehiculoService;
    }

    // Cargar los catálogos del formulario
    private void cargarCatalogos(Model model) {

        model.addAttribute("combustibles",
                vehiculoService.listarCombustibles());

        model.addAttribute("categorias",
                vehiculoService.listarCategorias());

        model.addAttribute("entidades",
                vehiculoService.listarEntidadesActivas());
    }

    // Cargar los contadores de vehículos
    private void cargarResumen(Model model) {

        model.addAttribute("totalVehiculos",
                vehiculoService.contarTotal());

        model.addAttribute("vehiculosActivos",
                vehiculoService.contarActivos());

        model.addAttribute("vehiculosInactivos",
                vehiculoService.contarInactivos());
    }

    // Filtrar vehículos por estado
    private List<Vehiculo> filtrarPorEstado(
            List<Vehiculo> vehiculos, String estado) {

        if (estado == null
                || estado.trim().isEmpty()
                || estado.equalsIgnoreCase("TODOS")) {
            return vehiculos;
        }

        return vehiculos.stream()
                .filter(v -> estado.equalsIgnoreCase(v.getEstado()))
                .toList();
    }

    // Mostrar vehículos y aplicar filtro
    @GetMapping
    public String listar(
            @RequestParam(required = false) String estado,
            Model model) {

        List<Vehiculo> vehiculos =
                vehiculoService.listarTodos();

        model.addAttribute("vehiculos",
                filtrarPorEstado(vehiculos, estado));

        model.addAttribute("estadoSeleccionado",
                estado == null ? "TODOS" : estado);

        cargarResumen(model);

        return "vehiculos";
    }

    // Buscar por placa y filtrar por estado
    @GetMapping("/buscar")
    public String buscar(
            @RequestParam(required = false) String placa,
            @RequestParam(required = false) String estado,
            Model model) {

        List<Vehiculo> vehiculos;

        if (placa == null || placa.trim().isEmpty()) {
            vehiculos = vehiculoService.listarTodos();
        } else {
            vehiculos = vehiculoService.buscarPorPlaca(placa);
        }

        model.addAttribute("vehiculos",
                filtrarPorEstado(vehiculos, estado));

        model.addAttribute("placaBuscada", placa);

        model.addAttribute("estadoSeleccionado",
                estado == null ? "TODOS" : estado);

        cargarResumen(model);

        return "vehiculos";
    }

    // Mostrar formulario de registro
    @GetMapping("/nuevo")
    public String nuevo(Model model) {

        model.addAttribute("vehiculo", new Vehiculo());

        cargarCatalogos(model);

        return "vehiculo-formulario";
    }

    // Mostrar formulario para editar
    @GetMapping("/editar/{id}")
    public String editar(
            @PathVariable Long id,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {

            model.addAttribute("vehiculo",
                    vehiculoService.buscarPorId(id));

            cargarCatalogos(model);

            return "vehiculo-formulario";

        } catch (Exception e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "No se pudo encontrar el vehículo: "
                    + e.getMessage()
            );

            return "redirect:/vehiculos";
        }
    }

    // Guardar vehículo en Oracle
    @PostMapping("/guardar")
    public String guardar(
            Vehiculo vehiculo,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {

            vehiculoService.guardar(vehiculo);

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "Vehículo registrado correctamente."
            );

            return "redirect:/vehiculos";

        } catch (Exception e) {

            model.addAttribute("vehiculo", vehiculo);

            model.addAttribute(
                    "error",
                    "No se pudo registrar el vehículo: "
                    + e.getMessage()
            );

            cargarCatalogos(model);

            return "vehiculo-formulario";
        }
    }

    // Actualizar vehículo en Oracle
    @PostMapping("/actualizar")
    public String actualizar(
            Vehiculo vehiculo,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {

            vehiculoService.actualizar(vehiculo);

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "Vehículo actualizado correctamente."
            );

            return "redirect:/vehiculos";

        } catch (Exception e) {

            model.addAttribute("vehiculo", vehiculo);

            model.addAttribute(
                    "error",
                    "No se pudo actualizar el vehículo: "
                    + e.getMessage()
            );

            cargarCatalogos(model);

            return "vehiculo-formulario";
        }
    }

    // Dar de baja un vehículo
    @PostMapping("/dar-baja/{id}")
    public String darDeBaja(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {

            vehiculoService.darDeBaja(id);

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "Vehículo dado de baja correctamente."
            );

        } catch (Exception e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "No se pudo dar de baja el vehículo: "
                    + e.getMessage()
            );
        }

        return "redirect:/vehiculos";
    }

    // Reactivar un vehículo
    @PostMapping("/reactivar/{id}")
    public String reactivar(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {

            vehiculoService.reactivar(id);

            redirectAttributes.addFlashAttribute(
                    "mensaje",
                    "Vehículo reactivado correctamente."
            );

        } catch (Exception e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    "No se pudo reactivar el vehículo: "
                    + e.getMessage()
            );
        }

        return "redirect:/vehiculos";
    }
}
