
package com.gestorcombustible.repository;

import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class DashboardRepository {

    private final JdbcTemplate jdbcTemplate;

    public DashboardRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Consulta la cantidad total de cargas registradas
    public Map<String, Object> obtenerResumen() {

        String sql = """
            SELECT
                COUNT(*) AS TOTAL_CARGAS,
                NVL(SUM(LITROS_CARGADOS), 0) AS TOTAL_LITROS,
                NVL(SUM(MONTO_TOTAL), 0) AS MONTO_TOTAL
            FROM COMB_OWNER.TRANSACCION_CARGA
            """;

        return jdbcTemplate.queryForMap(sql);
    }
    // Distribución de cargas por tipo de combustible
    public java.util.List<Map<String, Object>> obtenerCargasPorCombustible() {

        String sql = """
            SELECT
                tp.NOMBRE AS TIPO_COMBUSTIBLE,
                COUNT(tc.ID_TRANSACCION) AS TOTAL_CARGAS,
                NVL(SUM(tc.LITROS_CARGADOS), 0) AS TOTAL_LITROS
            FROM COMB_OWNER.TIPO_COMBUSTIBLE tp
            LEFT JOIN COMB_OWNER.TRANSACCION_CARGA tc
                ON tp.ID_TIPO_COMBUSTIBLE = tc.ID_TIPO_COMBUSTIBLE
            GROUP BY tp.ID_TIPO_COMBUSTIBLE, tp.NOMBRE
            ORDER BY TOTAL_LITROS DESC
            """;

        return jdbcTemplate.queryForList(sql);
    }

}
