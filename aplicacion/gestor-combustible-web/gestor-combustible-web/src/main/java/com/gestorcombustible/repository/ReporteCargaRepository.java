
package com.gestorcombustible.repository;

import com.gestorcombustible.model.ResumenReporteCarga;
import com.gestorcombustible.model.TransaccionCarga;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class ReporteCargaRepository {

    private final JdbcTemplate jdbcTemplate;

    public ReporteCargaRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // =====================================================
    // CONSULTA BASE
    // =====================================================

    private static final String SELECT_BASE = """
        FROM COMB_OWNER.TRANSACCION_CARGA T

        JOIN COMB_OWNER.ESTACION_SERVICIO E
          ON T.ID_ESTACION = E.ID_ESTACION

        JOIN COMB_OWNER.TIPO_COMBUSTIBLE TC
          ON T.ID_TIPO_COMBUSTIBLE = TC.ID_TIPO_COMBUSTIBLE

        JOIN COMB_OWNER.CONDUCTOR_VEHICULO CV
          ON T.ID_ASIGNACION = CV.ID_ASIGNACION

        JOIN COMB_OWNER.CONDUCTORES C
          ON CV.ID_CONDUCTOR = C.ID_CONDUCTOR

        JOIN COMB_OWNER.VEHICULO V
          ON CV.ID_VEHICULO = V.ID_VEHICULO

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
            sql.append(" AND T.FECHA >= ?");
            parametros.add(
                    Timestamp.valueOf(fechaDesde.atStartOfDay())
            );
        }

        if (fechaHasta != null) {
            sql.append(" AND T.FECHA < ?");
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
            sql.append(" AND T.ID_ESTACION = ?");
            parametros.add(idEstacion);
        }

        if (idTipoCombustible != null) {
            sql.append(" AND T.ID_TIPO_COMBUSTIBLE = ?");
            parametros.add(idTipoCombustible);
        }

        if (estado != null
                && !estado.isBlank()
                && !"TODOS".equalsIgnoreCase(estado)) {

            sql.append(" AND UPPER(T.ESTADO_VALIDACION) = ?");
            parametros.add(estado.trim().toUpperCase());
        }

        return new FiltroSql(sql.toString(), parametros);
    }

    private record FiltroSql(
            String sql,
            List<Object> parametros) {
    }

    // =====================================================
    // LISTAR CARGAS PAGINADAS
    // =====================================================

    public List<TransaccionCarga> listarPaginado(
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
                T.ID_TRANSACCION,
                T.ID_ASIGNACION,
                T.ID_ESTACION,
                T.ID_TIPO_COMBUSTIBLE,
                T.FECHA,
                T.LITROS_CARGADOS,
                T.MONTO_TOTAL,
                T.ESTADO_VALIDACION,
                T.OBSERVACION,
                C.NOMBRE_COMPLETO AS CONDUCTOR,
                V.PLACA,
                E.NOMBRE AS ESTACION,
                TC.NOMBRE AS COMBUSTIBLE
            """ + SELECT_BASE + filtro.sql() + """
            ORDER BY T.FECHA DESC, T.ID_TRANSACCION DESC
            OFFSET ? ROWS FETCH NEXT ? ROWS ONLY
            """;

        List<Object> parametros =
                new ArrayList<>(filtro.parametros());

        parametros.add((long) pagina * tamanio);
        parametros.add(tamanio);

        return jdbcTemplate.query(
                sql,
                (rs, rowNum) -> {

                    TransaccionCarga t = new TransaccionCarga();

                    t.setIdTransaccion(
                            rs.getLong("ID_TRANSACCION"));

                    t.setIdAsignacion(
                            rs.getLong("ID_ASIGNACION"));

                    t.setIdEstacion(
                            rs.getLong("ID_ESTACION"));

                    t.setIdTipoCombustible(
                            rs.getLong("ID_TIPO_COMBUSTIBLE"));

                    Timestamp fecha = rs.getTimestamp("FECHA");

                    if (fecha != null) {
                        t.setFecha(fecha.toLocalDateTime());
                    }

                    t.setLitrosCargados(
                            rs.getBigDecimal("LITROS_CARGADOS"));

                    t.setMontoTotal(
                            rs.getBigDecimal("MONTO_TOTAL"));

                    t.setEstadoValidacion(
                            rs.getString("ESTADO_VALIDACION"));

                    t.setObservacion(
                            rs.getString("OBSERVACION"));

                    t.setConductor(
                            rs.getString("CONDUCTOR"));

                    t.setPlaca(
                            rs.getString("PLACA"));

                    t.setEstacion(
                            rs.getString("ESTACION"));

                    t.setCombustible(
                            rs.getString("COMBUSTIBLE"));

                    return t;
                },
                parametros.toArray()
        );
    }

    // =====================================================
    // CONTAR CARGAS FILTRADAS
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
    // OBTENER RESUMEN ESTADÍSTICO
    // =====================================================

    public ResumenReporteCarga obtenerResumen(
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
                COUNT(*) AS TOTAL_CARGAS,

                NVL(SUM(T.LITROS_CARGADOS), 0)
                    AS TOTAL_LITROS,

                NVL(SUM(T.MONTO_TOTAL), 0)
                    AS MONTO_TOTAL,

                SUM(CASE
                    WHEN UPPER(T.ESTADO_VALIDACION) = 'VALIDA'
                    THEN 1 ELSE 0
                END) AS CARGAS_VALIDAS,

                SUM(CASE
                    WHEN UPPER(T.ESTADO_VALIDACION) = 'RECHAZADA'
                    THEN 1 ELSE 0
                END) AS CARGAS_RECHAZADAS,

                SUM(CASE
                    WHEN UPPER(T.ESTADO_VALIDACION) = 'OBSERVADA'
                    THEN 1 ELSE 0
                END) AS CARGAS_OBSERVADAS

            """ + SELECT_BASE + filtro.sql();

        return jdbcTemplate.queryForObject(
                sql,
                (rs, rowNum) -> {

                    ResumenReporteCarga resumen =
                            new ResumenReporteCarga();

                    resumen.setTotalCargas(
                            rs.getLong("TOTAL_CARGAS"));

                    resumen.setTotalLitros(
                            rs.getBigDecimal("TOTAL_LITROS"));

                    resumen.setMontoTotal(
                            rs.getBigDecimal("MONTO_TOTAL"));

                    resumen.setCargasValidas(
                            rs.getLong("CARGAS_VALIDAS"));

                    resumen.setCargasRechazadas(
                            rs.getLong("CARGAS_RECHAZADAS"));

                    resumen.setCargasObservadas(
                            rs.getLong("CARGAS_OBSERVADAS"));

                    return resumen;
                },
                filtro.parametros().toArray()
        );
    }
}
