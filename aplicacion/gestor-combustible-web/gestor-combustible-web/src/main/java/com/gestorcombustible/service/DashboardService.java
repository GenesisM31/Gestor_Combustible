
package com.gestorcombustible.service;

import com.gestorcombustible.repository.DashboardRepository;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class DashboardService {

    private final DashboardRepository dashboardRepository;

    public DashboardService(DashboardRepository dashboardRepository) {
        this.dashboardRepository = dashboardRepository;
    }

    // Obtiene los indicadores generales del dashboard
    public Map<String, Object> obtenerResumen() {
        return dashboardRepository.obtenerResumen();
    }
    // Obtiene la distribución de cargas por combustible
    public java.util.List<Map<String, Object>> obtenerCargasPorCombustible() {
        return dashboardRepository.obtenerCargasPorCombustible();
    }

}
