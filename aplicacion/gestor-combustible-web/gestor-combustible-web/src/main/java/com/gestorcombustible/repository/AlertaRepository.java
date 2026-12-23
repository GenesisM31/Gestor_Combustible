package com.gestorcombustible.repository;

import com.gestorcombustible.model.Alerta;
import java.sql.Date;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import com.gestorcombustible.model.AlertaDetalle;

@Repository
public class AlertaRepository {

    private final JdbcTemplate jdbcTemplate;

    public AlertaRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<Alerta> listar(
            String tipo,
            String nivel,
            String estado,
            LocalDate desde,
            LocalDate hasta) {

        StringBuilder sql = new StringBuilder("""
            SELECT
                A.ID_ALERTA,
                A.ID_INCUMPLIMIENTO,
                A.TIPO_ALERTA,
                A.FECHA,
                A.DESCRIPCION,
                A.NIVEL,
                A.ESTADO_ATENCION,
                A.FECHA_ATENCION,
                I.ESTADO AS ESTADO_INCUMPLIMIENTO,
                I.DESCRIPCION AS DESCRIPCION_INCUMPLIMIENTO,
                R.NOMBRE_REGLA
            FROM COMB_OWNER.ALERTA A
            INNER JOIN COMB_OWNER.INCUMPLIMIENTO I
                ON I.ID_INCUMPLIMIENTO = A.ID_INCUMPLIMIENTO
            INNER JOIN COMB_OWNER.REGLA_LIMITE R
                ON R.ID_REGLA = I.ID_REGLA
            WHERE 1 = 1
            """);

        List<Object> parametros = new ArrayList<>();

        if (tipo != null && !tipo.isBlank()) {
            sql.append(" AND A.TIPO_ALERTA = ?");
            parametros.add(tipo);
        }

        if (nivel != null && !nivel.isBlank()) {
            sql.append(" AND A.NIVEL = ?");
            parametros.add(nivel);
        }

        if (estado != null && !estado.isBlank()) {
            sql.append(" AND A.ESTADO_ATENCION = ?");
            parametros.add(estado);
        }

        if (desde != null) {
            sql.append(" AND A.FECHA >= ?");
            parametros.add(Date.valueOf(desde));
        }

        if (hasta != null) {
            sql.append(" AND A.FECHA < ?");
            parametros.add(Date.valueOf(hasta.plusDays(1)));
        }

        sql.append(" ORDER BY A.FECHA DESC, A.ID_ALERTA DESC");

        return jdbcTemplate.query(
                sql.toString(),
                (rs, rowNum) -> mapearAlerta(rs),
                parametros.toArray()
        );
    }

    public Alerta buscarPorId(Long id) {
        String sql = """
            SELECT ID_ALERTA
            FROM COMB_OWNER.ALERTA
            WHERE ID_ALERTA = ?
            """;

        List<Long> resultado = jdbcTemplate.query(
                sql,
                (rs, rowNum) -> rs.getLong("ID_ALERTA"),
                id
        );

        if (resultado.isEmpty()) {
            return null;
        }

        return new Alerta();
    }

    public int actualizarEstado(Long id, String estado) {

        String sql = """
            UPDATE COMB_OWNER.ALERTA
            SET ESTADO_ATENCION = ?,
                FECHA_ATENCION =
                    CASE
                        WHEN ? IN ('RESUELTA', 'DESCARTADA')
                        THEN SYSTIMESTAMP
                        ELSE NULL
                    END
            WHERE ID_ALERTA = ?
            """;

        return jdbcTemplate.update(sql, estado, estado, id);
    }

    public int contarPorEstado(String estado) {
        String sql = """
            SELECT COUNT(*)
            FROM COMB_OWNER.ALERTA
            WHERE ESTADO_ATENCION = ?
            """;

        return jdbcTemplate.queryForObject(
                sql, Integer.class, estado);
    }

    public int contarPorNivel(String nivel) {
        String sql = """
            SELECT COUNT(*)
            FROM COMB_OWNER.ALERTA
            WHERE NIVEL = ?
            """;

        return jdbcTemplate.queryForObject(
                sql, Integer.class, nivel);
    }

    public int contarTotal() {
        String sql = """
            SELECT COUNT(*)
            FROM COMB_OWNER.ALERTA
            """;

        return jdbcTemplate.queryForObject(sql, Integer.class);
    }

    public List<String> listarTipos() {
        String sql = """
            SELECT DISTINCT TIPO_ALERTA
            FROM COMB_OWNER.ALERTA
            ORDER BY TIPO_ALERTA
            """;

        return jdbcTemplate.queryForList(sql, String.class);
    }

    private Alerta mapearAlerta(ResultSet rs) throws SQLException {

        Alerta alerta = new Alerta();

        alerta.setIdAlerta(rs.getLong("ID_ALERTA"));
        alerta.setIdIncumplimiento(
                rs.getLong("ID_INCUMPLIMIENTO"));

        alerta.setTipoAlerta(rs.getString("TIPO_ALERTA"));

        if (rs.getTimestamp("FECHA") != null) {
            alerta.setFecha(
                    rs.getTimestamp("FECHA").toLocalDateTime());
        }

        alerta.setDescripcion(rs.getString("DESCRIPCION"));
        alerta.setNivel(rs.getString("NIVEL"));
        alerta.setEstadoAtencion(
                rs.getString("ESTADO_ATENCION"));

        if (rs.getTimestamp("FECHA_ATENCION") != null) {
            alerta.setFechaAtencion(
                    rs.getTimestamp("FECHA_ATENCION")
                            .toLocalDateTime());
        }

        alerta.setEstadoIncumplimiento(
                rs.getString("ESTADO_INCUMPLIMIENTO"));

        alerta.setDescripcionIncumplimiento(
                rs.getString("DESCRIPCION_INCUMPLIMIENTO"));

        alerta.setNombreRegla(rs.getString("NOMBRE_REGLA"));

        return alerta;
    }
    
public AlertaDetalle buscarDetallePorId(Long id) {

    String sql = """
        SELECT
            A.ID_ALERTA,
            A.TIPO_ALERTA,
            A.FECHA AS FECHA_ALERTA,
            A.NIVEL,
            A.ESTADO_ATENCION,
            A.DESCRIPCION AS DESCRIPCION_ALERTA,

            I.ID_INCUMPLIMIENTO,
            I.DESCRIPCION AS DESCRIPCION_INCUMPLIMIENTO,
            I.ESTADO AS ESTADO_INCUMPLIMIENTO,

            R.NOMBRE_REGLA,
            R.DESCRIPCION AS DESCRIPCION_REGLA,

            T.ID_TRANSACCION,
            T.FECHA AS FECHA_CARGA,
            T.LITROS_CARGADOS,
            T.MONTO_TOTAL,
            T.ESTADO_VALIDACION,

            V.PLACA,
            V.MARCA,
            V.MODELO,
            V.CAPACIDAD_TANQUE,

            C.ID_CONDUCTOR,
            C.CI_DNI,
            C.NOMBRE_COMPLETO,

            E.NOMBRE AS ESTACION,
            E.DEPARTAMENTO,
            E.LOCALIDAD

        FROM COMB_OWNER.ALERTA A

        INNER JOIN COMB_OWNER.INCUMPLIMIENTO I
            ON A.ID_INCUMPLIMIENTO = I.ID_INCUMPLIMIENTO

        INNER JOIN COMB_OWNER.REGLA_LIMITE R
            ON I.ID_REGLA = R.ID_REGLA

        INNER JOIN COMB_OWNER.TRANSACCION_CARGA T
            ON I.ID_TRANSACCION = T.ID_TRANSACCION

        INNER JOIN COMB_OWNER.CONDUCTOR_VEHICULO CV
            ON T.ID_ASIGNACION = CV.ID_ASIGNACION

        INNER JOIN COMB_OWNER.VEHICULO V
            ON CV.ID_VEHICULO = V.ID_VEHICULO

        INNER JOIN COMB_OWNER.CONDUCTORES C
            ON CV.ID_CONDUCTOR = C.ID_CONDUCTOR

        INNER JOIN COMB_OWNER.ESTACION_SERVICIO E
            ON T.ID_ESTACION = E.ID_ESTACION

        WHERE A.ID_ALERTA = ?
        """;

    List<AlertaDetalle> resultado = jdbcTemplate.query(
            sql,
            (rs, rowNum) -> {

                AlertaDetalle detalle = new AlertaDetalle();

                detalle.setIdAlerta(rs.getLong("ID_ALERTA"));
                detalle.setTipoAlerta(rs.getString("TIPO_ALERTA"));

                if (rs.getTimestamp("FECHA_ALERTA") != null) {
                    detalle.setFechaAlerta(
                            rs.getTimestamp("FECHA_ALERTA")
                                    .toLocalDateTime());
                }

                detalle.setNivel(rs.getString("NIVEL"));
                detalle.setEstadoAtencion(
                        rs.getString("ESTADO_ATENCION"));

                detalle.setDescripcionAlerta(
                        rs.getString("DESCRIPCION_ALERTA"));

                detalle.setIdIncumplimiento(
                        rs.getLong("ID_INCUMPLIMIENTO"));

                detalle.setDescripcionIncumplimiento(
                        rs.getString("DESCRIPCION_INCUMPLIMIENTO"));

                detalle.setEstadoIncumplimiento(
                        rs.getString("ESTADO_INCUMPLIMIENTO"));

                detalle.setNombreRegla(
                        rs.getString("NOMBRE_REGLA"));

                detalle.setDescripcionRegla(
                        rs.getString("DESCRIPCION_REGLA"));

                detalle.setIdTransaccion(
                        rs.getLong("ID_TRANSACCION"));

                if (rs.getTimestamp("FECHA_CARGA") != null) {
                    detalle.setFechaCarga(
                            rs.getTimestamp("FECHA_CARGA")
                                    .toLocalDateTime());
                }

                detalle.setLitrosCargados(
                        rs.getDouble("LITROS_CARGADOS"));

                detalle.setMontoTotal(
                        rs.getDouble("MONTO_TOTAL"));

                detalle.setEstadoValidacion(
                        rs.getString("ESTADO_VALIDACION"));

                detalle.setPlaca(rs.getString("PLACA"));
                detalle.setMarca(rs.getString("MARCA"));
                detalle.setModelo(rs.getString("MODELO"));

                detalle.setCapacidadTanque(
                        rs.getDouble("CAPACIDAD_TANQUE"));

                detalle.setIdConductor(
                        rs.getLong("ID_CONDUCTOR"));

                detalle.setCiDni(rs.getString("CI_DNI"));

                detalle.setNombreCompleto(
                        rs.getString("NOMBRE_COMPLETO"));

                detalle.setEstacion(rs.getString("ESTACION"));
                detalle.setDepartamento(
                        rs.getString("DEPARTAMENTO"));

                detalle.setLocalidad(rs.getString("LOCALIDAD"));

                return detalle;
            },
            id
    );

    return resultado.isEmpty() ? null : resultado.get(0);
}

}