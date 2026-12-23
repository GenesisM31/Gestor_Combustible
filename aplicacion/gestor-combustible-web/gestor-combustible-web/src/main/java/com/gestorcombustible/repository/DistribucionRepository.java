
package com.gestorcombustible.repository;

import com.gestorcombustible.model.DistribucionCombustible;
import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class DistribucionRepository {

    private static final String TABLA =
            "COMB_OWNER.DISTRIBUCION_COMBUSTIBLE";

    private final JdbcTemplate jdbcTemplate;

    public DistribucionRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<DistribucionCombustible> listarTodos() {

        String sql = """
            SELECT ID_DISTRIBUCION, ID_PLANTA, ID_ESTACION,
                   ID_TIPO_COMBUSTIBLE, FECHA_SALIDA, FECHA_LLEGADA,
                   LITROS_ENVIADOS, ESTADO
            FROM COMB_OWNER.DISTRIBUCION_COMBUSTIBLE
            ORDER BY ID_DISTRIBUCION DESC
            """;

        return jdbcTemplate.query(sql, (rs, rowNum) -> mapear(rs));
    }

    public Optional<DistribucionCombustible> buscarPorId(Long id) {

        String sql = """
            SELECT ID_DISTRIBUCION, ID_PLANTA, ID_ESTACION,
                   ID_TIPO_COMBUSTIBLE, FECHA_SALIDA, FECHA_LLEGADA,
                   LITROS_ENVIADOS, ESTADO
            FROM COMB_OWNER.DISTRIBUCION_COMBUSTIBLE
            WHERE ID_DISTRIBUCION = ?
            """;

        List<DistribucionCombustible> resultados =
                jdbcTemplate.query(sql,
                        (rs, rowNum) -> mapear(rs), id);

        return resultados.stream().findFirst();
    }

    public void guardar(DistribucionCombustible d) {

        String sql = """
            INSERT INTO COMB_OWNER.DISTRIBUCION_COMBUSTIBLE
            (ID_PLANTA, ID_ESTACION, ID_TIPO_COMBUSTIBLE,
             FECHA_SALIDA, LITROS_ENVIADOS, ESTADO)
            VALUES (?, ?, ?, SYSTIMESTAMP, ?, 'EN_TRANSITO')
            """;

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {

            PreparedStatement ps = connection.prepareStatement(
                    sql, new String[]{"ID_DISTRIBUCION"});

            ps.setLong(1, d.getIdPlanta());
            ps.setLong(2, d.getIdEstacion());
            ps.setLong(3, d.getIdTipoCombustible());
            ps.setBigDecimal(4, d.getLitrosEnviados());

            return ps;

        }, keyHolder);

        if (keyHolder.getKey() != null) {
            d.setIdDistribucion(keyHolder.getKey().longValue());
        }
    }

    public void cambiarEstado(Long id, String estado) {

        String sql;

        if ("ENTREGADO".equals(estado)) {

            sql = """
                UPDATE COMB_OWNER.DISTRIBUCION_COMBUSTIBLE
                SET ESTADO = ?, FECHA_LLEGADA = SYSTIMESTAMP
                WHERE ID_DISTRIBUCION = ?
                """;

        } else {

            sql = """
                UPDATE COMB_OWNER.DISTRIBUCION_COMBUSTIBLE
                SET ESTADO = ?
                WHERE ID_DISTRIBUCION = ?
                """;
        }

        jdbcTemplate.update(sql, estado, id);
    }

    public int contarTotal() {

        String sql = """
            SELECT COUNT(*)
            FROM COMB_OWNER.DISTRIBUCION_COMBUSTIBLE
            """;

        return jdbcTemplate.queryForObject(sql, Integer.class);
    }

    public int contarEstado(String estado) {

        String sql = """
            SELECT COUNT(*)
            FROM COMB_OWNER.DISTRIBUCION_COMBUSTIBLE
            WHERE ESTADO = ?
            """;

        return jdbcTemplate.queryForObject(
                sql, Integer.class, estado);
    }

    private DistribucionCombustible mapear(
            java.sql.ResultSet rs) throws java.sql.SQLException {

        DistribucionCombustible d =
                new DistribucionCombustible();

        d.setIdDistribucion(
                rs.getLong("ID_DISTRIBUCION"));

        d.setIdPlanta(
                rs.getLong("ID_PLANTA"));

        d.setIdEstacion(
                rs.getLong("ID_ESTACION"));

        d.setIdTipoCombustible(
                rs.getLong("ID_TIPO_COMBUSTIBLE"));

        Timestamp salida = rs.getTimestamp("FECHA_SALIDA");

        if (salida != null) {
            d.setFechaSalida(salida.toLocalDateTime());
        }

        Timestamp llegada = rs.getTimestamp("FECHA_LLEGADA");

        if (llegada != null) {
            d.setFechaLlegada(llegada.toLocalDateTime());
        }

        d.setLitrosEnviados(
                rs.getBigDecimal("LITROS_ENVIADOS"));

        d.setEstado(rs.getString("ESTADO"));

        return d;
    }
}
