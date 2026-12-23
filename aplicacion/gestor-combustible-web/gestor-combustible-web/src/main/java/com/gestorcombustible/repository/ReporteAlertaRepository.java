
package com.gestorcombustible.repository;

import com.gestorcombustible.model.ReporteAlerta;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class ReporteAlertaRepository {

    private final JdbcTemplate jdbcTemplate;

    public ReporteAlertaRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private static final String SELECT_BASE = """
        FROM COMB_OWNER.ALERTA A
        LEFT JOIN COMB_OWNER.INCUMPLIMIENTO I
            ON A.ID_INCUMPLIMIENTO = I.ID_INCUMPLIMIENTO
        LEFT JOIN COMB_OWNER.REGLA_LIMITE R
            ON I.ID_REGLA = R.ID_REGLA
        LEFT JOIN COMB_OWNER.TRANSACCION_CARGA T
            ON I.ID_TRANSACCION = T.ID_TRANSACCION
        LEFT JOIN COMB_OWNER.ESTACION_SERVICIO E
            ON T.ID_ESTACION = E.ID_ESTACION
        LEFT JOIN COMB_OWNER.CONDUCTOR_VEHICULO CV
            ON T.ID_ASIGNACION = CV.ID_ASIGNACION
        LEFT JOIN COMB_OWNER.CONDUCTORES C
            ON CV.ID_CONDUCTOR = C.ID_CONDUCTOR
        LEFT JOIN COMB_OWNER.VEHICULO V
            ON CV.ID_VEHICULO = V.ID_VEHICULO
        """;

    private String construirFiltros(
            LocalDate fechaDesde,
            LocalDate fechaHasta,
            String tipoAlerta,
            String nivel,
            String estadoAtencion,
            Long idEstacion,
            List<Object> parametros) {

        StringBuilder sql = new StringBuilder(" WHERE 1 = 1 ");

        if (fechaDesde != null) {
            sql.append(" AND A.FECHA >= ? ");
            parametros.add(Timestamp.valueOf(fechaDesde.atStartOfDay()));
        }

        if (fechaHasta != null) {
            sql.append(" AND A.FECHA < ? ");
            parametros.add(Timestamp.valueOf(
                    fechaHasta.plusDays(1).atStartOfDay()));
        }

        if (tipoAlerta != null && !tipoAlerta.isBlank()) {
            sql.append(" AND A.TIPO_ALERTA = ? ");
            parametros.add(tipoAlerta);
        }

        if (nivel != null && !nivel.isBlank()) {
            sql.append(" AND A.NIVEL = ? ");
            parametros.add(nivel);
        }

        if (estadoAtencion != null && !estadoAtencion.isBlank()) {
            sql.append(" AND A.ESTADO_ATENCION = ? ");
            parametros.add(estadoAtencion);
        }

        if (idEstacion != null && idEstacion > 0) {
            sql.append(" AND T.ID_ESTACION = ? ");
            parametros.add(idEstacion);
        }

        return sql.toString();
    }

    public List<ReporteAlerta> listarPaginado(
            LocalDate fechaDesde,
            LocalDate fechaHasta,
            String tipoAlerta,
            String nivel,
            String estadoAtencion,
            Long idEstacion,
            int offset,
            int tamanio) {

        List<Object> parametros = new ArrayList<>();

        String filtros = construirFiltros(
                fechaDesde,
                fechaHasta,
                tipoAlerta,
                nivel,
                estadoAtencion,
                idEstacion,
                parametros
        );

        String sql = """
            SELECT
                A.ID_ALERTA,
                A.FECHA,
                A.TIPO_ALERTA,
                A.NIVEL,
                A.ESTADO_ATENCION,
                A.DESCRIPCION,
                R.NOMBRE_REGLA,
                T.LITROS_CARGADOS,
                T.ESTADO_VALIDACION,
                E.NOMBRE AS ESTACION,
                C.NOMBRE_COMPLETO AS CONDUCTOR,
                V.PLACA
            """ + SELECT_BASE + filtros + """
            ORDER BY A.FECHA DESC, A.ID_ALERTA DESC
            OFFSET ? ROWS FETCH NEXT ? ROWS ONLY
            """;

        parametros.add(offset);
        parametros.add(tamanio);

        return jdbcTemplate.query(
                sql,
                (rs, rowNum) -> {
                    ReporteAlerta alerta = new ReporteAlerta();

                    alerta.setIdAlerta(rs.getLong("ID_ALERTA"));

                    Timestamp fecha = rs.getTimestamp("FECHA");
                    if (fecha != null) {
                        alerta.setFecha(fecha.toLocalDateTime());
                    }

                    alerta.setTipoAlerta(rs.getString("TIPO_ALERTA"));
                    alerta.setNivel(rs.getString("NIVEL"));
                    alerta.setEstadoAtencion(
                            rs.getString("ESTADO_ATENCION"));
                    alerta.setDescripcion(rs.getString("DESCRIPCION"));
                    alerta.setNombreRegla(rs.getString("NOMBRE_REGLA"));
                    alerta.setLitrosCargados(
                            rs.getBigDecimal("LITROS_CARGADOS"));
                    alerta.setEstadoValidacion(
                            rs.getString("ESTADO_VALIDACION"));
                    alerta.setEstacion(rs.getString("ESTACION"));
                    alerta.setConductor(rs.getString("CONDUCTOR"));
                    alerta.setPlaca(rs.getString("PLACA"));

                    return alerta;
                },
                parametros.toArray()
        );
    }

    public int contarFiltrados(
            LocalDate fechaDesde,
            LocalDate fechaHasta,
            String tipoAlerta,
            String nivel,
            String estadoAtencion,
            Long idEstacion) {

        List<Object> parametros = new ArrayList<>();

        String filtros = construirFiltros(
                fechaDesde,
                fechaHasta,
                tipoAlerta,
                nivel,
                estadoAtencion,
                idEstacion,
                parametros
        );

        String sql = "SELECT COUNT(DISTINCT A.ID_ALERTA) "
                + SELECT_BASE + filtros;

        return jdbcTemplate.queryForObject(
                sql,
                Integer.class,
                parametros.toArray()
        );
    }

    public Map<String, Object> obtenerResumen(
            LocalDate fechaDesde,
            LocalDate fechaHasta,
            String tipoAlerta,
            String nivel,
            String estadoAtencion,
            Long idEstacion) {

        List<Object> parametros = new ArrayList<>();

        String filtros = construirFiltros(
                fechaDesde,
                fechaHasta,
                tipoAlerta,
                nivel,
                estadoAtencion,
                idEstacion,
                parametros
        );

        String sql = """
            SELECT
                COUNT(DISTINCT A.ID_ALERTA) AS TOTAL_ALERTAS,
                COUNT(DISTINCT CASE
                    WHEN A.ESTADO_ATENCION = 'PENDIENTE'
                    THEN A.ID_ALERTA END) AS PENDIENTES,
                COUNT(DISTINCT CASE
                    WHEN A.ESTADO_ATENCION = 'EN_ATENCION'
                    THEN A.ID_ALERTA END) AS EN_ATENCION,
                COUNT(DISTINCT CASE
                    WHEN A.ESTADO_ATENCION = 'RESUELTA'
                    THEN A.ID_ALERTA END) AS RESUELTAS,
                COUNT(DISTINCT CASE
                    WHEN A.NIVEL = 'CRITICO'
                    THEN A.ID_ALERTA END) AS CRITICAS
            """ + SELECT_BASE + filtros;

        return jdbcTemplate.queryForMap(
                sql,
                parametros.toArray()
        );
    }
}
