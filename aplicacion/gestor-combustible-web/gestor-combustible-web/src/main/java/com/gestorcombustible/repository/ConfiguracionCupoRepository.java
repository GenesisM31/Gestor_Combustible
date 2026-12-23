
package com.gestorcombustible.repository;

import com.gestorcombustible.model.ConfiguracionCupo;
import com.gestorcombustible.model.GrupoCategoria;
import com.gestorcombustible.model.TipoCombustible;

import java.sql.Date;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.SqlParameterValue;
import org.springframework.stereotype.Repository;

@Repository
public class ConfiguracionCupoRepository {

    private final JdbcTemplate jdbcTemplate;

    public ConfiguracionCupoRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // ==========================================
    // MAPEO DE CONFIGURACIONES
    // ==========================================

    private final RowMapper<ConfiguracionCupo> mapper = (rs, rowNum) -> {

        ConfiguracionCupo c = new ConfiguracionCupo();

        c.setIdConfiguracion(rs.getLong("ID_CONFIGURACION"));
        c.setIdGrupo(rs.getLong("ID_GRUPO"));
        c.setNombreGrupo(rs.getString("NOMBRE_GRUPO"));

        c.setIdTipoCombustible(
                rs.getLong("ID_TIPO_COMBUSTIBLE"));

        c.setNombreCombustible(
                rs.getString("NOMBRE_COMBUSTIBLE"));

        c.setUnidadMedida(
                rs.getString("UNIDAD_MEDIDA"));

        c.setCupoCantidad(
                rs.getBigDecimal("CUPO_CANTIDAD"));

        c.setModalidad(
                rs.getString("MODALIDAD"));

        Date inicio = rs.getDate("FECHA_INICIO");
        Date fin = rs.getDate("FECHA_FIN");

        c.setFechaInicio(
                inicio != null ? inicio.toLocalDate() : null);

        c.setFechaFin(
                fin != null ? fin.toLocalDate() : null);

        c.setEstado(
                rs.getString("ESTADO"));

        Timestamp creacion = rs.getTimestamp("FECHA_CREACION");
        Timestamp actualizacion = rs.getTimestamp("FECHA_ACTUALIZACION");

        c.setFechaCreacion(
                creacion != null
                        ? creacion.toLocalDateTime()
                        : null);

        c.setFechaActualizacion(
                actualizacion != null
                        ? actualizacion.toLocalDateTime()
                        : null);

        c.setSubvencionActiva(
                rs.getString("SUBVENCION_ACTIVA"));

        return c;
    };

    // ==========================================
    // LISTAR TODAS LAS CONFIGURACIONES
    // ==========================================

    public List<ConfiguracionCupo> listarTodas() {

        String sql = """
            SELECT
                c.ID_CONFIGURACION,
                c.ID_GRUPO,
                g.NOMBRE_GRUPO,
                c.ID_TIPO_COMBUSTIBLE,
                t.NOMBRE AS NOMBRE_COMBUSTIBLE,
                t.UNIDAD_MEDIDA,
                c.CUPO_CANTIDAD,
                c.MODALIDAD,
                c.FECHA_INICIO,
                c.FECHA_FIN,
                c.ESTADO,
                c.FECHA_CREACION,
                c.FECHA_ACTUALIZACION,
                c.SUBVENCION_ACTIVA
            FROM COMB_OWNER.CONFIGURACION_CUPO c
            INNER JOIN COMB_OWNER.GRUPO_CATEGORIA g
                ON g.ID_GRUPO = c.ID_GRUPO
            INNER JOIN COMB_OWNER.TIPO_COMBUSTIBLE t
                ON t.ID_TIPO_COMBUSTIBLE = c.ID_TIPO_COMBUSTIBLE
            ORDER BY c.ID_CONFIGURACION
            """;

        return jdbcTemplate.query(sql, mapper);
    }

    // ==========================================
    // BUSCAR CONFIGURACIÓN POR ID
    // ==========================================

    public Optional<ConfiguracionCupo> buscarPorId(Long id) {

        String sql = """
            SELECT
                c.ID_CONFIGURACION,
                c.ID_GRUPO,
                g.NOMBRE_GRUPO,
                c.ID_TIPO_COMBUSTIBLE,
                t.NOMBRE AS NOMBRE_COMBUSTIBLE,
                t.UNIDAD_MEDIDA,
                c.CUPO_CANTIDAD,
                c.MODALIDAD,
                c.FECHA_INICIO,
                c.FECHA_FIN,
                c.ESTADO,
                c.FECHA_CREACION,
                c.FECHA_ACTUALIZACION,
                c.SUBVENCION_ACTIVA
            FROM COMB_OWNER.CONFIGURACION_CUPO c
            INNER JOIN COMB_OWNER.GRUPO_CATEGORIA g
                ON g.ID_GRUPO = c.ID_GRUPO
            INNER JOIN COMB_OWNER.TIPO_COMBUSTIBLE t
                ON t.ID_TIPO_COMBUSTIBLE = c.ID_TIPO_COMBUSTIBLE
            WHERE c.ID_CONFIGURACION = ?
            """;

        List<ConfiguracionCupo> resultados =
                jdbcTemplate.query(sql, mapper, id);

        return resultados.stream().findFirst();
    }

    // ==========================================
    // LISTAR GRUPOS DE VEHÍCULOS
    // ==========================================

    public List<GrupoCategoria> listarGrupos() {

        String sql = """
            SELECT
                ID_GRUPO,
                NOMBRE_GRUPO
            FROM COMB_OWNER.GRUPO_CATEGORIA
            ORDER BY ID_GRUPO
            """;

        return jdbcTemplate.query(sql, (rs, rowNum) ->
                new GrupoCategoria(
                        rs.getLong("ID_GRUPO"),
                        rs.getString("NOMBRE_GRUPO")
                )
        );
    }

    // ==========================================
    // LISTAR TIPOS DE COMBUSTIBLE
    // ==========================================

    public List<TipoCombustible> listarCombustibles() {

        String sql = """
            SELECT
                ID_TIPO_COMBUSTIBLE,
                NOMBRE,
                UNIDAD_MEDIDA
            FROM COMB_OWNER.TIPO_COMBUSTIBLE
            ORDER BY ID_TIPO_COMBUSTIBLE
            """;

        return jdbcTemplate.query(sql, (rs, rowNum) ->
                new TipoCombustible(
                        rs.getLong("ID_TIPO_COMBUSTIBLE"),
                        rs.getString("NOMBRE"),
                        rs.getString("UNIDAD_MEDIDA")
                )
        );
    }

    // ==========================================
    // REGISTRAR CONFIGURACIÓN
    // ==========================================

    public void insertar(ConfiguracionCupo c) {

        String sql = """
            INSERT INTO COMB_OWNER.CONFIGURACION_CUPO (
                ID_GRUPO,
                ID_TIPO_COMBUSTIBLE,
                CUPO_CANTIDAD,
                MODALIDAD,
                FECHA_INICIO,
                FECHA_FIN,
                ESTADO,
                FECHA_CREACION,
                SUBVENCION_ACTIVA
            )
            VALUES (?, ?, ?, ?, ?, ?, ?, SYSTIMESTAMP, ?)
            """;

        jdbcTemplate.update(
                sql,
                c.getIdGrupo(),
                c.getIdTipoCombustible(),
                c.getCupoCantidad(),
                c.getModalidad(),
                parametroFecha(c.getFechaInicio()),
                parametroFecha(c.getFechaFin()),
                c.getEstado(),
                c.getSubvencionActiva()
        );
    }

    // ==========================================
    // ACTUALIZAR CONFIGURACIÓN
    // ==========================================

    public void actualizar(ConfiguracionCupo c) {

        String sql = """
            UPDATE COMB_OWNER.CONFIGURACION_CUPO
            SET
                ID_GRUPO = ?,
                ID_TIPO_COMBUSTIBLE = ?,
                CUPO_CANTIDAD = ?,
                MODALIDAD = ?,
                FECHA_INICIO = ?,
                FECHA_FIN = ?,
                SUBVENCION_ACTIVA = ?,
                FECHA_ACTUALIZACION = SYSTIMESTAMP
            WHERE ID_CONFIGURACION = ?
            """;

        jdbcTemplate.update(
                sql,
                c.getIdGrupo(),
                c.getIdTipoCombustible(),
                c.getCupoCantidad(),
                c.getModalidad(),
                parametroFecha(c.getFechaInicio()),
                parametroFecha(c.getFechaFin()),
                c.getSubvencionActiva(),
                c.getIdConfiguracion()
        );
    }

    // ==========================================
    // CONVERTIR FECHAS PARA JDBC
    // ==========================================

    private SqlParameterValue parametroFecha(
            java.time.LocalDate fecha) {

        if (fecha == null) {
            return new SqlParameterValue(Types.DATE, null);
        }

        return new SqlParameterValue(
                Types.DATE,
                Date.valueOf(fecha)
        );
    }

    // ==========================================
    // CAMBIAR ESTADO
    // ==========================================

    public void cambiarEstado(Long id, String estado) {

        String sql = """
            UPDATE COMB_OWNER.CONFIGURACION_CUPO
            SET
                ESTADO = ?,
                FECHA_ACTUALIZACION = SYSTIMESTAMP
            WHERE ID_CONFIGURACION = ?
            """;

        jdbcTemplate.update(sql, estado, id);
    }

    // ==========================================
    // CONTAR CONFIGURACIONES
    // ==========================================

    public int contarTotal() {

        String sql = """
            SELECT COUNT(*)
            FROM COMB_OWNER.CONFIGURACION_CUPO
            """;

        return jdbcTemplate.queryForObject(sql, Integer.class);
    }

    public int contarActivas() {

        String sql = """
            SELECT COUNT(*)
            FROM COMB_OWNER.CONFIGURACION_CUPO
            WHERE ESTADO = 'A'
            """;

        return jdbcTemplate.queryForObject(sql, Integer.class);
    }

    public int contarInactivas() {

        String sql = """
            SELECT COUNT(*)
            FROM COMB_OWNER.CONFIGURACION_CUPO
            WHERE ESTADO = 'I'
            """;

        return jdbcTemplate.queryForObject(sql, Integer.class);
    }

    // ==========================================
    // COMPROBAR CONFIGURACIÓN MENSUAL DUPLICADA
    // ==========================================

    public boolean existeMensualActivo(
            Long idGrupo,
            Long idCombustible,
            Long idExcluir) {

        String sql;

        Integer cantidad;

        if (idExcluir == null) {

            sql = """
                SELECT COUNT(*)
                FROM COMB_OWNER.CONFIGURACION_CUPO
                WHERE ID_GRUPO = ?
                  AND ID_TIPO_COMBUSTIBLE = ?
                  AND MODALIDAD = 'MENSUAL'
                  AND ESTADO = 'A'
                """;

            cantidad = jdbcTemplate.queryForObject(
                    sql,
                    Integer.class,
                    idGrupo,
                    idCombustible
            );

        } else {

            sql = """
                SELECT COUNT(*)
                FROM COMB_OWNER.CONFIGURACION_CUPO
                WHERE ID_GRUPO = ?
                  AND ID_TIPO_COMBUSTIBLE = ?
                  AND MODALIDAD = 'MENSUAL'
                  AND ESTADO = 'A'
                  AND ID_CONFIGURACION <> ?
                """;

            cantidad = jdbcTemplate.queryForObject(
                    sql,
                    Integer.class,
                    idGrupo,
                    idCombustible,
                    idExcluir
            );
        }

        return cantidad != null && cantidad > 0;
    }
}
