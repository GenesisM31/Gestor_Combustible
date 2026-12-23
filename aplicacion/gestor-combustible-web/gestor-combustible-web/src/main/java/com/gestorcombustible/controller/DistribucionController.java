
package com.gestorcombustible.controller;

import com.gestorcombustible.model.DistribucionCombustible;
import com.gestorcombustible.repository.CargaRepository;
import com.gestorcombustible.service.DistribucionService;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/distribuciones")
public class DistribucionController {

    private final DistribucionService distribucionService;
    private final JdbcTemplate jdbcTemplate;
    private final CargaRepository cargaRepository;

    public DistribucionController(
            DistribucionService distribucionService,
            JdbcTemplate jdbcTemplate,
            CargaRepository cargaRepository) {

        this.distribucionService = distribucionService;
        this.jdbcTemplate = jdbcTemplate;
        this.cargaRepository = cargaRepository;
    }

    @GetMapping
    public String listar(Model model) {

        model.addAttribute("distribuciones",
                distribucionService.listarTodos());

        model.addAttribute("total",
                distribucionService.contarTotal());

        model.addAttribute("enTransito",
                distribucionService.contarEstado("EN_TRANSITO"));

        model.addAttribute("entregadas",
                distribucionService.contarEstado("ENTREGADO"));

        model.addAttribute("canceladas",
                distribucionService.contarEstado("CANCELADO"));

        return "distribuciones/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {

        model.addAttribute("distribucion",
                new DistribucionCombustible());

        cargarListas(model);

        return "distribuciones/formulario";
    }

    @PostMapping("/guardar")
    public String guardar(
            @ModelAttribute DistribucionCombustible distribucion,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {
            distribucionService.registrar(distribucion);

            redirectAttributes.addFlashAttribute(
                    "exito",
                    "Distribución registrada correctamente."
            );

            return "redirect:/distribuciones";

        } catch (Exception e) {

            model.addAttribute("error", e.getMessage());
            model.addAttribute("distribucion", distribucion);

            cargarListas(model);

            return "distribuciones/formulario";
        }
    }

    @PostMapping("/entregar/{id}")
    public String entregar(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {
            distribucionService.entregar(id);

            redirectAttributes.addFlashAttribute(
                    "exito",
                    "Distribución marcada como entregada."
            );

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/distribuciones";
    }

    @PostMapping("/cancelar/{id}")
    public String cancelar(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        try {
            distribucionService.cancelar(id);

            redirectAttributes.addFlashAttribute(
                    "exito",
                    "Distribución cancelada correctamente."
            );

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/distribuciones";
    }

    private void cargarListas(Model model) {

        String sqlPlantas = """
            SELECT ID_PLANTA, NOMBRE
            FROM COMB_OWNER.PLANTA_REFINERIA
            ORDER BY NOMBRE
            """;

        String sqlEstaciones = """
            SELECT ID_ESTACION, NOMBRE
            FROM COMB_OWNER.ESTACION_SERVICIO
            ORDER BY NOMBRE
            """;

        List<Map<String, Object>> plantas =
                jdbcTemplate.queryForList(sqlPlantas);

        List<Map<String, Object>> estaciones =
                jdbcTemplate.queryForList(sqlEstaciones);

        model.addAttribute("plantas", plantas);
        model.addAttribute("estaciones", estaciones);

        model.addAttribute(
                "tiposCombustible",
                cargaRepository.listarTiposCombustible()
        );
    }
}
