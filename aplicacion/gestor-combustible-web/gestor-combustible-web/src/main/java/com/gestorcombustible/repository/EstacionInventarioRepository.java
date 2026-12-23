
package com.gestorcombustible.repository;

import com.gestorcombustible.model.EstacionInventario;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class EstacionInventarioRepository {

    private final JdbcTemplate jdbcTemplate;

    public EstacionInventarioRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // =====================================================
    // INVENTARIO ACTUAL: ULTIMO REGISTRO POR COMBUSTIBLE
    // =====================================================

    public List<EstacionInventario> listarInventarioActual(
            String codigoAnh) {

        String sql =
            "WITH INVENTARIO_ORDENADO AS ( " +
            "    SELECT " +
            "        I.ID_INVENTARIO, " +
            "        I.ID_ESTACION, " +
            "        E.CODIGO_ANH, " +
            "        E.NOMBRE AS ESTACION, " +
            "        I.ID_TIPO_COMBUSTIBLE, " +
            "        T.NOMBRE AS COMBUSTIBLE, " +
            "        I.FECHA, " +
            "        I.EXISTENCIA_INICIAL, " +
            "        I.LITROS_RECIBIDOS, " +
            "        I.LITROS_VENDIDOS, " +
            "        I.SALDO, " +
            "        ROW_NUMBER() OVER ( " +
            "            PARTITION BY I.ID_ESTACION, " +
            "                         I.ID_TIPO_COMBUSTIBLE " +
            "            ORDER BY I.FECHA DESC, " +
            "                     I.ID_INVENTARIO DESC " +
            "        ) AS RN " +
            "    FROM COMB_OWNER.INVENTARIO_ESTACION I " +
            "    INNER JOIN COMB_OWNER.ESTACION_SERVICIO E " +
            "        ON E.ID_ESTACION = I.ID_ESTACION " +
            "    INNER JOIN COMB_OWNER.TIPO_COMBUSTIBLE T " +
            "        ON T.ID_TIPO_COMBUSTIBLE = I.ID_TIPO_COMBUSTIBLE " +
            "    WHERE E.CODIGO_ANH = ? " +
            ") " +
            "SELECT " +
            "    ID_INVENTARIO, " +
            "    ID_ESTACION, " +
            "    CODIGO_ANH, " +
            "    ESTACION, " +
            "    ID_TIPO_COMBUSTIBLE, " +
            "    COMBUSTIBLE, " +
            "    FECHA, " +
            "    EXISTENCIA_INICIAL, " +
            "    LITROS_RECIBIDOS, " +
            "    LITROS_VENDIDOS, " +
            "    SALDO " +
            "FROM INVENTARIO_ORDENADO " +
            "WHERE RN = 1 " +
            "ORDER BY COMBUSTIBLE";

        return jdbcTemplate.query(
                sql,
                mapperInventario(),
                codigoAnh.trim()
        );
    }

    // =====================================================
    // HISTORIAL COMPLETO DE INVENTARIO
    // =====================================================

    public List<EstacionInventario> listarHistorial(
            String codigoAnh) {

        String sql =
            "SELECT " +
            "    I.ID_INVENTARIO, " +
            "    I.ID_ESTACION, " +
            "    E.CODIGO_ANH, " +
            "    E.NOMBRE AS ESTACION, " +
            "    I.ID_TIPO_COMBUSTIBLE, " +
            "    T.NOMBRE AS COMBUSTIBLE, " +
            "    I.FECHA, " +
            "    I.EXISTENCIA_INICIAL, " +
            "    I.LITROS_RECIBIDOS, " +
            "    I.LITROS_VENDIDOS, " +
            "    I.SALDO " +
            "FROM COMB_OWNER.INVENTARIO_ESTACION I " +
            "INNER JOIN COMB_OWNER.ESTACION_SERVICIO E " +
            "    ON E.ID_ESTACION = I.ID_ESTACION " +
            "INNER JOIN COMB_OWNER.TIPO_COMBUSTIBLE T " +
            "    ON T.ID_TIPO_COMBUSTIBLE = I.ID_TIPO_COMBUSTIBLE " +
            "WHERE E.CODIGO_ANH = ? " +
            "ORDER BY I.FECHA DESC, I.ID_INVENTARIO DESC";

        return jdbcTemplate.query(
                sql,
                mapperInventario(),
                codigoAnh.trim()
        );
    }

    // =====================================================
    // MAPEO DE RESULTADOS ORACLE A JAVA
    // =====================================================

    private RowMapper<EstacionInventario> mapperInventario() {

        return new RowMapper<EstacionInventario>() {

            @Override
            public EstacionInventario mapRow(
                    ResultSet rs,
                    int rowNum) throws SQLException {

                EstacionInventario inventario =
                        new EstacionInventario();

                inventario.setIdInventario(
                        rs.getLong("ID_INVENTARIO"));

                inventario.setIdEstacion(
                        rs.getLong("ID_ESTACION"));

                inventario.setCodigoAnh(
                        rs.getString("CODIGO_ANH"));

                inventario.setNombreEstacion(
                        rs.getString("ESTACION"));

                inventario.setIdTipoCombustible(
                        rs.getLong("ID_TIPO_COMBUSTIBLE"));

                inventario.setNombreCombustible(
                        rs.getString("COMBUSTIBLE"));

                Timestamp fecha = rs.getTimestamp("FECHA");

                if (fecha != null) {
                    inventario.setFecha(
                            fecha.toLocalDateTime());
                }

                inventario.setExistenciaInicial(
                        rs.getBigDecimal("EXISTENCIA_INICIAL"));

                inventario.setLitrosRecibidos(
                        rs.getBigDecimal("LITROS_RECIBIDOS"));

                inventario.setLitrosVendidos(
                        rs.getBigDecimal("LITROS_VENDIDOS"));

                inventario.setSaldo(
                        rs.getBigDecimal("SALDO"));

                return inventario;
            }
        };
    }
}
