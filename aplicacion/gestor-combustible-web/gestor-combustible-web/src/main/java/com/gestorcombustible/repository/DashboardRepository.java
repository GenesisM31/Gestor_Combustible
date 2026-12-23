
package com.gestorcombustible.repository;

import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class DashboardRepository {

    private final JdbcTemplate jdbcTemplate;

    public DashboardRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Obtener los departamentos registrados
    public List<String> obtenerDepartamentos() {
        

        String sql = """
            SELECT DISTINCT DEPARTAMENTO
            FROM COMB_OWNER.ESTACION_SERVICIO
            WHERE DEPARTAMENTO IS NOT NULL
            ORDER BY DEPARTAMENTO
            """;

        return jdbcTemplate.queryForList(sql, String.class);
    }
    // Obtener consumo total de combustible por departamento
public List<Map<String, Object>> obtenerConsumoPorDepartamento() {

    String sql = """
        SELECT
            es.DEPARTAMENTO,
            NVL(SUM(tc.LITROS_CARGADOS), 0) AS TOTAL_LITROS
        FROM COMB_OWNER.ESTACION_SERVICIO es
        LEFT JOIN COMB_OWNER.TRANSACCION_CARGA tc
            ON es.ID_ESTACION = tc.ID_ESTACION
        WHERE es.DEPARTAMENTO IS NOT NULL
        GROUP BY es.DEPARTAMENTO
        ORDER BY TOTAL_LITROS DESC
        """;

    return jdbcTemplate.queryForList(sql);
}

    // Obtener indicadores generales
    public Map<String, Object> obtenerResumen(String departamento) {

        String sql = """
            SELECT
                COUNT(*) AS TOTAL_CARGAS,
                NVL(SUM(tc.LITROS_CARGADOS), 0) AS TOTAL_LITROS,
                NVL(SUM(tc.MONTO_TOTAL), 0) AS MONTO_TOTAL
            FROM COMB_OWNER.TRANSACCION_CARGA tc
            INNER JOIN COMB_OWNER.ESTACION_SERVICIO es
                ON tc.ID_ESTACION = es.ID_ESTACION
            """;

        // Si se seleccionó un departamento, aplicar el filtro
        if (departamento != null && !departamento.isBlank()) {

            sql += """
                WHERE UPPER(es.DEPARTAMENTO) = UPPER(?)
                """;

            return jdbcTemplate.queryForMap(sql, departamento);
        }

        // Si no hay departamento, mostrar todos
        return jdbcTemplate.queryForMap(sql);
    }

    // Obtener distribución por tipo de combustible
    public List<Map<String, Object>> obtenerCargasPorCombustible(
            String departamento) {

        String sql = """
            SELECT
                tp.NOMBRE AS TIPO_COMBUSTIBLE,
                COUNT(tc.ID_TRANSACCION) AS TOTAL_CARGAS,
                NVL(SUM(tc.LITROS_CARGADOS), 0) AS TOTAL_LITROS
            FROM COMB_OWNER.TIPO_COMBUSTIBLE tp
            LEFT JOIN COMB_OWNER.TRANSACCION_CARGA tc
                ON tp.ID_TIPO_COMBUSTIBLE = tc.ID_TIPO_COMBUSTIBLE
            """;

        // Aplicar filtro sin perder los combustibles que tienen cero cargas
        if (departamento != null && !departamento.isBlank()) {

            sql += """
                AND tc.ID_ESTACION IN (
                    SELECT es.ID_ESTACION
                    FROM COMB_OWNER.ESTACION_SERVICIO es
                    WHERE UPPER(es.DEPARTAMENTO) = UPPER(?)
                )
                """;
            
            sql += """
                GROUP BY tp.ID_TIPO_COMBUSTIBLE, tp.NOMBRE
                ORDER BY TOTAL_LITROS DESC
                """;

            return jdbcTemplate.queryForList(sql, departamento);
        }

        // Mostrar todos los combustibles
        sql += """
            GROUP BY tp.ID_TIPO_COMBUSTIBLE, tp.NOMBRE
            ORDER BY TOTAL_LITROS DESC
            """;

        return jdbcTemplate.queryForList(sql);
    }
}
