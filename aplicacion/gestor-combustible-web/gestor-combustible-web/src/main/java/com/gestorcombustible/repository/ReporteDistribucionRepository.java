
package com.gestorcombustible.repository;

import com.gestorcombustible.model.ReporteDistribucion;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class ReporteDistribucionRepository {

    private final JdbcTemplate jdbcTemplate;

    public ReporteDistribucionRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // =====================================================
    // CONSULTA BASE
    // =====================================================

    private static final String SELECT_BASE = """
        FROM COMB_OWNER.DISTRIBUCION_COMBUSTIBLE D

        JOIN COMB_OWNER.PLANTA_REFINERIA P
          ON D.ID_PLANTA = P.ID_PLANTA

        JOIN COMB_OWNER.ESTACION_SERVICIO E
          ON D.ID_ESTACION = E.ID_ESTACION

        JOIN COMB_OWNER.TIPO_COMBUSTIBLE TC
          ON D.ID_TIPO_COMBUSTIBLE = TC.ID_TIPO_COMBUSTIBLE

        WHERE 1 = 1
        """;

    // =====================================================
    // CONSTRUIR FILTROS
    // =====================================================

    private FiltroSql construirFiltros(
            LocalDate fechaDesde,
            LocalDate fechaHasta,
            String departamento,
            Long idEstacion,
            Long idTipoCombustible,
            String estado) {

        StringBuilder sql = new StringBuilder();
        List<Object> parametros = new ArrayList<>();

        if (fechaDesde != null) {
            sql.append(" AND D.FECHA_SALIDA >= ?");
            parametros.add(
                    Timestamp.valueOf(fechaDesde.atStartOfDay())
            );
        }

        if (fechaHasta != null) {
            sql.append(" AND D.FECHA_SALIDA < ?");
            parametros.add(
                    Timestamp.valueOf(
                            fechaHasta.plusDays(1).atStartOfDay()
                    )
            );
        }

        if (departamento != null && !departamento.isBlank()) {
            sql.append(" AND UPPER(E.DEPARTAMENTO) = ?");
            parametros.add(departamento.trim().toUpperCase());
        }

        if (idEstacion != null) {
            sql.append(" AND D.ID_ESTACION = ?");
            parametros.add(idEstacion);
        }

        if (idTipoCombustible != null) {
            sql.append(" AND D.ID_TIPO_COMBUSTIBLE = ?");
            parametros.add(idTipoCombustible);
        }

        if (estado != null
                && !estado.isBlank()
                && !"TODOS".equalsIgnoreCase(estado)) {

            sql.append(" AND UPPER(D.ESTADO) = ?");
            parametros.add(estado.trim().toUpperCase());
        }

        return new FiltroSql(sql.toString(), parametros);
    }

    private record FiltroSql(
            String sql,
            List<Object> parametros) {
    }

    // =====================================================
    // LISTAR DISTRIBUCIONES PAGINADAS
    // =====================================================

    public List<ReporteDistribucion> listarPaginado(
            LocalDate fechaDesde,
            LocalDate fechaHasta,
            String departamento,
            Long idEstacion,
            Long idTipoCombustible,
            String estado,
            int pagina,
            int tamanio) {

        FiltroSql filtro = construirFiltros(
                fechaDesde,
                fechaHasta,
                departamento,
                idEstacion,
                idTipoCombustible,
                estado
        );

        String sql = """
            SELECT
                D.ID_DISTRIBUCION,
                P.NOMBRE AS PLANTA,
                P.DEPARTAMENTO AS DEPARTAMENTO_PLANTA,
                E.NOMBRE AS ESTACION,
                TC.NOMBRE AS COMBUSTIBLE,
                D.FECHA_SALIDA,
                D.FECHA_LLEGADA,
                D.LITROS_ENVIADOS,
                D.ESTADO
            """ + SELECT_BASE + filtro.sql() + """
            ORDER BY D.FECHA_SALIDA DESC,
                     D.ID_DISTRIBUCION DESC
            OFFSET ? ROWS FETCH NEXT ? ROWS ONLY
            """;

        List<Object> parametros =
                new ArrayList<>(filtro.parametros());

        parametros.add((long) pagina * tamanio);
        parametros.add(tamanio);

        return jdbcTemplate.query(
                sql,
                (rs, rowNum) -> {

                    ReporteDistribucion d =
                            new ReporteDistribucion();

                    d.setIdDistribucion(
                            rs.getLong("ID_DISTRIBUCION"));

                    d.setPlanta(
                            rs.getString("PLANTA"));

                    d.setDepartamentoPlanta(
                            rs.getString("DEPARTAMENTO_PLANTA"));

                    d.setEstacion(
                            rs.getString("ESTACION"));

                    d.setCombustible(
                            rs.getString("COMBUSTIBLE"));

                    Timestamp salida =
                            rs.getTimestamp("FECHA_SALIDA");

                    if (salida != null) {
                        d.setFechaSalida(
                                salida.toLocalDateTime());
                    }

                    Timestamp llegada =
                            rs.getTimestamp("FECHA_LLEGADA");

                    if (llegada != null) {
                        d.setFechaLlegada(
                                llegada.toLocalDateTime());
                    }

                    d.setLitrosEnviados(
                            rs.getBigDecimal("LITROS_ENVIADOS"));

                    d.setEstado(
                            rs.getString("ESTADO"));

                    return d;
                },
                parametros.toArray()
        );
    }

    // =====================================================
    // CONTAR DISTRIBUCIONES FILTRADAS
    // =====================================================

    public Long contarFiltradas(
            LocalDate fechaDesde,
            LocalDate fechaHasta,
            String departamento,
            Long idEstacion,
            Long idTipoCombustible,
            String estado) {

        FiltroSql filtro = construirFiltros(
                fechaDesde,
                fechaHasta,
                departamento,
                idEstacion,
                idTipoCombustible,
                estado
        );

        String sql = """
            SELECT COUNT(*)
            """ + SELECT_BASE + filtro.sql();

        Long total = jdbcTemplate.queryForObject(
                sql,
                Long.class,
                filtro.parametros().toArray()
        );

        return total == null ? 0L : total;
    }

    // =====================================================
    // RESUMEN ESTADÍSTICO
    // =====================================================

    public Map<String, Object> obtenerResumen(
            LocalDate fechaDesde,
            LocalDate fechaHasta,
            String departamento,
            Long idEstacion,
            Long idTipoCombustible,
            String estado) {

        FiltroSql filtro = construirFiltros(
                fechaDesde,
                fechaHasta,
                departamento,
                idEstacion,
                idTipoCombustible,
                estado
        );

        String sql = """
            SELECT
                COUNT(*) AS TOTAL_DISTRIBUCIONES,

                NVL(SUM(D.LITROS_ENVIADOS), 0)
                    AS TOTAL_LITROS,

                SUM(CASE
                    WHEN UPPER(D.ESTADO) = 'ENTREGADO'
                    THEN 1 ELSE 0
                END) AS ENTREGADAS,

                SUM(CASE
                    WHEN UPPER(D.ESTADO) = 'CANCELADO'
                    THEN 1 ELSE 0
                END) AS CANCELADAS

            """ + SELECT_BASE + filtro.sql();

        return jdbcTemplate.queryForMap(
                sql,
                filtro.parametros().toArray()
        );
    }
}
