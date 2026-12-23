
package com.gestorcombustible.repository;

import com.gestorcombustible.model.AuditoriaLog;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class AuditoriaRepository {

    private final JdbcTemplate jdbcTemplate;

    public AuditoriaRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<AuditoriaLog> mapper =
            (ResultSet rs, int rowNum) -> {

        AuditoriaLog log = new AuditoriaLog();

        log.setIdLog(rs.getLong("ID_LOG"));
        log.setUsuario(rs.getString("USUARIO"));

        Timestamp timestamp = rs.getTimestamp("FECHA");

        if (timestamp != null) {
            log.setFecha(timestamp.toLocalDateTime());
        }

        log.setTablaAfectada(
                rs.getString("TABLA_AFECTADA"));

        log.setOperacion(
                rs.getString("OPERACION"));

        log.setIdRegistro(
                rs.getString("ID_REGISTRO"));

        log.setDetalle(
                rs.getString("DETALLE"));

        return log;
    };

    // Registrar evento de auditoría
    public void registrar(AuditoriaLog log) {

        String sql = """
            INSERT INTO COMB_OWNER.AUDITORIA_LOG
            (
                USUARIO,
                FECHA,
                TABLA_AFECTADA,
                OPERACION,
                ID_REGISTRO,
                DETALLE
            )
            VALUES (?, SYSTIMESTAMP, ?, ?, ?, ?)
            """;

        jdbcTemplate.update(
                sql,
                log.getUsuario(),
                log.getTablaAfectada(),
                log.getOperacion(),
                log.getIdRegistro(),
                log.getDetalle()
        );
    }

    // Listar todos los registros
    public List<AuditoriaLog> listarTodos() {

        String sql = """
            SELECT
                ID_LOG,
                USUARIO,
                FECHA,
                TABLA_AFECTADA,
                OPERACION,
                ID_REGISTRO,
                DETALLE
            FROM COMB_OWNER.AUDITORIA_LOG
            ORDER BY FECHA DESC, ID_LOG DESC
            """;

        return jdbcTemplate.query(sql, mapper);
    }

    // Filtrar registros de auditoría
    public List<AuditoriaLog> buscar(
            String usuario,
            String tabla,
            String operacion) {

        StringBuilder sql = new StringBuilder("""
            SELECT
                ID_LOG,
                USUARIO,
                FECHA,
                TABLA_AFECTADA,
                OPERACION,
                ID_REGISTRO,
                DETALLE
            FROM COMB_OWNER.AUDITORIA_LOG
            WHERE 1 = 1
            """);

        List<Object> parametros = new ArrayList<>();

        if (usuario != null && !usuario.isBlank()) {
            sql.append(" AND UPPER(USUARIO) LIKE ?");
            parametros.add("%" + usuario.trim().toUpperCase() + "%");
        }

        if (tabla != null && !tabla.isBlank()) {
            sql.append(" AND UPPER(TABLA_AFECTADA) = ?");
            parametros.add(tabla.trim().toUpperCase());
        }

        if (operacion != null && !operacion.isBlank()) {
            sql.append(" AND UPPER(OPERACION) = ?");
            parametros.add(operacion.trim().toUpperCase());
        }

        sql.append(" ORDER BY FECHA DESC, ID_LOG DESC");

        return jdbcTemplate.query(
                sql.toString(),
                mapper,
                parametros.toArray()
        );
    }

    // Contar registros
    public int contarTotal() {

        String sql = """
            SELECT COUNT(*)
            FROM COMB_OWNER.AUDITORIA_LOG
            """;

        Integer total = jdbcTemplate.queryForObject(
                sql, Integer.class);

        return total == null ? 0 : total;
    }
}
