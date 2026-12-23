package com.gestorcombustible.repository;

import com.gestorcombustible.model.PrecioCombustible;
import java.sql.Date;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.SqlParameterValue;
import org.springframework.stereotype.Repository;

@Repository
public class PrecioCombustibleRepository {

    private final JdbcTemplate jdbcTemplate;

    public PrecioCombustibleRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<PrecioCombustible> mapper = (rs, rowNum) -> {
        PrecioCombustible p = new PrecioCombustible();

        p.setIdPrecio(rs.getLong("ID_PRECIO"));
        p.setIdTipoCombustible(rs.getLong("ID_TIPO_COMBUSTIBLE"));
        p.setNombreCombustible(rs.getString("NOMBRE_COMBUSTIBLE"));
        p.setUnidadMedida(rs.getString("UNIDAD_MEDIDA"));
        p.setTipoPrecio(rs.getString("TIPO_PRECIO"));
        p.setPrecioLitro(rs.getBigDecimal("PRECIO_LITRO"));

        Date desde = rs.getDate("VIGENTE_DESDE");
        Date hasta = rs.getDate("VIGENTE_HASTA");

        p.setVigenteDesde(desde != null ? desde.toLocalDate() : null);
        p.setVigenteHasta(hasta != null ? hasta.toLocalDate() : null);

        return p;
    };

    private SqlParameterValue fecha(LocalDate valor) {
        if (valor == null) {
            return new SqlParameterValue(Types.DATE, null);
        }

        return new SqlParameterValue(Types.DATE, Date.valueOf(valor));
    }

    public List<PrecioCombustible> listarTodos() {
        String sql = """
            SELECT p.ID_PRECIO,
                   p.ID_TIPO_COMBUSTIBLE,
                   t.NOMBRE AS NOMBRE_COMBUSTIBLE,
                   t.UNIDAD_MEDIDA,
                   p.TIPO_PRECIO,
                   p.PRECIO_LITRO,
                   p.VIGENTE_DESDE,
                   p.VIGENTE_HASTA
            FROM COMB_OWNER.PRECIO_COMBUSTIBLE p
            INNER JOIN COMB_OWNER.TIPO_COMBUSTIBLE t
                ON t.ID_TIPO_COMBUSTIBLE = p.ID_TIPO_COMBUSTIBLE
            ORDER BY t.NOMBRE, p.TIPO_PRECIO, p.VIGENTE_DESDE DESC
            """;

        return jdbcTemplate.query(sql, mapper);
    }

    public List<PrecioCombustible> listarCombustibles() {
        String sql = """
            SELECT ID_TIPO_COMBUSTIBLE,
                   NOMBRE AS NOMBRE_COMBUSTIBLE,
                   UNIDAD_MEDIDA
            FROM COMB_OWNER.TIPO_COMBUSTIBLE
            ORDER BY NOMBRE
            """;

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            PrecioCombustible p = new PrecioCombustible();
            p.setIdTipoCombustible(rs.getLong("ID_TIPO_COMBUSTIBLE"));
            p.setNombreCombustible(rs.getString("NOMBRE_COMBUSTIBLE"));
            p.setUnidadMedida(rs.getString("UNIDAD_MEDIDA"));
            return p;
        });
    }

    public Optional<PrecioCombustible> buscarPorId(Long id) {
        String sql = """
            SELECT p.ID_PRECIO,
                   p.ID_TIPO_COMBUSTIBLE,
                   t.NOMBRE AS NOMBRE_COMBUSTIBLE,
                   t.UNIDAD_MEDIDA,
                   p.TIPO_PRECIO,
                   p.PRECIO_LITRO,
                   p.VIGENTE_DESDE,
                   p.VIGENTE_HASTA
            FROM COMB_OWNER.PRECIO_COMBUSTIBLE p
            INNER JOIN COMB_OWNER.TIPO_COMBUSTIBLE t
                ON t.ID_TIPO_COMBUSTIBLE = p.ID_TIPO_COMBUSTIBLE
            WHERE p.ID_PRECIO = ?
            """;

        List<PrecioCombustible> resultados =
                jdbcTemplate.query(sql, mapper, id);

        return resultados.stream().findFirst();
    }

    public boolean existeMismaFecha(
            Long idTipoCombustible,
            String tipoPrecio,
            LocalDate vigenteDesde,
            Long idExcluir) {

        String sql;

        if (idExcluir == null) {
            sql = """
                SELECT COUNT(*)
                FROM COMB_OWNER.PRECIO_COMBUSTIBLE
                WHERE ID_TIPO_COMBUSTIBLE = ?
                  AND TIPO_PRECIO = ?
                  AND VIGENTE_DESDE = ?
                """;

            Integer cantidad = jdbcTemplate.queryForObject(
                    sql,
                    Integer.class,
                    idTipoCombustible,
                    tipoPrecio,
                    Date.valueOf(vigenteDesde)
            );

            return cantidad != null && cantidad > 0;
        }

        sql = """
            SELECT COUNT(*)
            FROM COMB_OWNER.PRECIO_COMBUSTIBLE
            WHERE ID_TIPO_COMBUSTIBLE = ?
              AND TIPO_PRECIO = ?
              AND VIGENTE_DESDE = ?
              AND ID_PRECIO <> ?
            """;

        Integer cantidad = jdbcTemplate.queryForObject(
                sql,
                Integer.class,
                idTipoCombustible,
                tipoPrecio,
                Date.valueOf(vigenteDesde),
                idExcluir
        );

        return cantidad != null && cantidad > 0;
    }

    public boolean existePrecioPosterior(
            Long idTipoCombustible,
            String tipoPrecio,
            LocalDate vigenteDesde) {

        String sql = """
            SELECT COUNT(*)
            FROM COMB_OWNER.PRECIO_COMBUSTIBLE
            WHERE ID_TIPO_COMBUSTIBLE = ?
              AND TIPO_PRECIO = ?
              AND VIGENTE_DESDE > ?
            """;

        Integer cantidad = jdbcTemplate.queryForObject(
                sql,
                Integer.class,
                idTipoCombustible,
                tipoPrecio,
                Date.valueOf(vigenteDesde)
        );

        return cantidad != null && cantidad > 0;
    }

    public void cerrarVigenciasAnteriores(
            Long idTipoCombustible,
            String tipoPrecio,
            LocalDate nuevaFecha) {

        LocalDate fechaAnterior = nuevaFecha.minusDays(1);

        String sql = """
            UPDATE COMB_OWNER.PRECIO_COMBUSTIBLE
            SET VIGENTE_HASTA = ?
            WHERE ID_TIPO_COMBUSTIBLE = ?
              AND TIPO_PRECIO = ?
              AND VIGENTE_DESDE < ?
              AND (VIGENTE_HASTA IS NULL OR VIGENTE_HASTA >= ?)
            """;

        jdbcTemplate.update(
                sql,
                Date.valueOf(fechaAnterior),
                idTipoCombustible,
                tipoPrecio,
                Date.valueOf(nuevaFecha),
                Date.valueOf(nuevaFecha)
        );
    }

    public void insertar(PrecioCombustible precio) {
        String sql = """
            INSERT INTO COMB_OWNER.PRECIO_COMBUSTIBLE (
                ID_TIPO_COMBUSTIBLE,
                TIPO_PRECIO,
                PRECIO_LITRO,
                VIGENTE_DESDE,
                VIGENTE_HASTA
            ) VALUES (?, ?, ?, ?, ?)
            """;

        jdbcTemplate.update(
                sql,
                precio.getIdTipoCombustible(),
                precio.getTipoPrecio(),
                precio.getPrecioLitro(),
                fecha(precio.getVigenteDesde()),
                fecha(precio.getVigenteHasta())
        );
    }

    public void actualizar(PrecioCombustible precio) {
        String sql = """
            UPDATE COMB_OWNER.PRECIO_COMBUSTIBLE
            SET ID_TIPO_COMBUSTIBLE = ?,
                TIPO_PRECIO = ?,
                PRECIO_LITRO = ?,
                VIGENTE_DESDE = ?,
                VIGENTE_HASTA = ?
            WHERE ID_PRECIO = ?
            """;

        jdbcTemplate.update(
                sql,
                precio.getIdTipoCombustible(),
                precio.getTipoPrecio(),
                precio.getPrecioLitro(),
                fecha(precio.getVigenteDesde()),
                fecha(precio.getVigenteHasta()),
                precio.getIdPrecio()
        );
    }
}