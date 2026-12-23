
package com.gestorcombustible.repository;

import com.gestorcombustible.model.ReporteInventario;

import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class ReporteInventarioRepository {

    private final JdbcTemplate jdbcTemplate;

    public ReporteInventarioRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // =====================================================
    // CONSULTA BASE
    // =====================================================

    private static final String SELECT_BASE = """
        FROM COMB_OWNER.INVENTARIO_ESTACION I
        INNER JOIN COMB_OWNER.ESTACION_SERVICIO E
            ON I.ID_ESTACION = E.ID_ESTACION
        INNER JOIN COMB_OWNER.TIPO_COMBUSTIBLE TC
            ON I.ID_TIPO_COMBUSTIBLE = TC.ID_TIPO_COMBUSTIBLE
        WHERE 1 = 1
        """;

    // =====================================================
    // CONSTRUIR FILTROS
    // =====================================================

    private String construirFiltros(
            LocalDate fechaDesde,
            LocalDate fechaHasta,
            Long idEstacion,
            Long idTipoCombustible,
            List<Object> parametros) {

        StringBuilder sql = new StringBuilder();

        if (fechaDesde != null) {
            sql.append(" AND I.FECHA >= ?");
            parametros.add(Date.valueOf(fechaDesde));
        }

        if (fechaHasta != null) {
            sql.append(" AND I.FECHA < ?");
            parametros.add(Date.valueOf(fechaHasta.plusDays(1)));
        }

        if (idEstacion != null) {
            sql.append(" AND I.ID_ESTACION = ?");
            parametros.add(idEstacion);
        }

        if (idTipoCombustible != null) {
            sql.append(" AND I.ID_TIPO_COMBUSTIBLE = ?");
            parametros.add(idTipoCombustible);
        }

        return sql.toString();
    }

    // =====================================================
    // LISTAR INVENTARIOS PAGINADOS
    // =====================================================

    public List<ReporteInventario> listarPaginado(
            LocalDate fechaDesde,
            LocalDate fechaHasta,
            Long idEstacion,
            Long idTipoCombustible,
            int pagina,
            int tamanio) {

        List<Object> parametros = new ArrayList<>();

        StringBuilder sql = new StringBuilder();

        sql.append("""
            SELECT
                I.ID_INVENTARIO,
                I.FECHA,
                E.NOMBRE AS ESTACION,
                TC.NOMBRE AS COMBUSTIBLE,
                I.EXISTENCIA_INICIAL,
                I.LITROS_RECIBIDOS,
                I.LITROS_VENDIDOS,
                I.SALDO
            """);

        sql.append(SELECT_BASE);

        sql.append(construirFiltros(
                fechaDesde,
                fechaHasta,
                idEstacion,
                idTipoCombustible,
                parametros
        ));

        sql.append("""
            ORDER BY I.FECHA DESC, I.ID_INVENTARIO DESC
            OFFSET ? ROWS FETCH NEXT ? ROWS ONLY
            """);

        int desplazamiento = pagina * tamanio;

        parametros.add(desplazamiento);
        parametros.add(tamanio);

        return jdbcTemplate.query(
                sql.toString(),
                parametros.toArray(),
                (rs, rowNum) -> {

                    ReporteInventario inventario =
                            new ReporteInventario();

                    inventario.setIdInventario(
                            rs.getLong("ID_INVENTARIO")
                    );

                    Date fecha = rs.getDate("FECHA");

                    if (fecha != null) {
                        inventario.setFecha(fecha.toLocalDate());
                    }

                    inventario.setEstacion(
                            rs.getString("ESTACION")
                    );

                    inventario.setCombustible(
                            rs.getString("COMBUSTIBLE")
                    );

                    inventario.setExistenciaInicial(
                            rs.getBigDecimal("EXISTENCIA_INICIAL")
                    );

                    inventario.setLitrosRecibidos(
                            rs.getBigDecimal("LITROS_RECIBIDOS")
                    );

                    inventario.setLitrosVendidos(
                            rs.getBigDecimal("LITROS_VENDIDOS")
                    );

                    inventario.setSaldo(
                            rs.getBigDecimal("SALDO")
                    );

                    return inventario;
                }
        );
    }

    // =====================================================
    // CONTAR INVENTARIOS FILTRADOS
    // =====================================================

    public Long contarFiltrados(
            LocalDate fechaDesde,
            LocalDate fechaHasta,
            Long idEstacion,
            Long idTipoCombustible) {

        List<Object> parametros = new ArrayList<>();

        StringBuilder sql = new StringBuilder();

        sql.append("SELECT COUNT(*) ");

        sql.append(SELECT_BASE);

        sql.append(construirFiltros(
                fechaDesde,
                fechaHasta,
                idEstacion,
                idTipoCombustible,
                parametros
        ));

        return jdbcTemplate.queryForObject(
                sql.toString(),
                Long.class,
                parametros.toArray()
        );
    }

    // =====================================================
    // OBTENER RESUMEN DE INVENTARIOS
    // =====================================================

    public Map<String, Object> obtenerResumen(
            LocalDate fechaDesde,
            LocalDate fechaHasta,
            Long idEstacion,
            Long idTipoCombustible) {

        List<Object> parametros = new ArrayList<>();

        StringBuilder sql = new StringBuilder();

        sql.append("""
            SELECT
                NVL(SUM(I.EXISTENCIA_INICIAL), 0)
                    AS EXISTENCIA_INICIAL,

                NVL(SUM(I.LITROS_RECIBIDOS), 0)
                    AS LITROS_RECIBIDOS,

                NVL(SUM(I.LITROS_VENDIDOS), 0)
                    AS LITROS_VENDIDOS,

                NVL(SUM(I.SALDO), 0)
                    AS SALDO_DISPONIBLE
            """);

        sql.append(SELECT_BASE);

        sql.append(construirFiltros(
                fechaDesde,
                fechaHasta,
                idEstacion,
                idTipoCombustible,
                parametros
        ));

        return jdbcTemplate.queryForMap(
                sql.toString(),
                parametros.toArray()
        );
    }
}
