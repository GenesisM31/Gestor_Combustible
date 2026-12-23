
package com.gestorcombustible.service;

import com.gestorcombustible.repository.DashboardRepository;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class DashboardService {

    private final DashboardRepository dashboardRepository;

    public DashboardService(DashboardRepository dashboardRepository) {
        this.dashboardRepository = dashboardRepository;
    }

    // Obtiene los departamentos disponibles
    public List<String> obtenerDepartamentos() {
        return dashboardRepository.obtenerDepartamentos();
    }

    // Obtiene los indicadores según el departamento seleccionado
    public Map<String, Object> obtenerResumen(String departamento) {
        return dashboardRepository.obtenerResumen(departamento);
    }

    // Obtiene las cargas por combustible según el departamento
    public List<Map<String, Object>> obtenerCargasPorCombustible(
            String departamento) {

        return dashboardRepository.obtenerCargasPorCombustible(departamento);
    }
    // Obtiene el consumo total de combustible por departamento
public List<Map<String, Object>> obtenerConsumoPorDepartamento() {

    return dashboardRepository.obtenerConsumoPorDepartamento();
}
}
