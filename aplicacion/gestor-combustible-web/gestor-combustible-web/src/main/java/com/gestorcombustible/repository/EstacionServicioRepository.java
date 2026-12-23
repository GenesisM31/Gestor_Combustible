
package com.gestorcombustible.repository;

import com.gestorcombustible.model.EstacionServicio;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class EstacionServicioRepository {

    private final JdbcTemplate jdbcTemplate;

    public EstacionServicioRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // =====================================================
    // LISTAR TODAS LAS ESTACIONES
    // =====================================================

    public List<EstacionServicio> listarTodas() {

        String sql = """
            SELECT
                ID_ESTACION,
                CODIGO_ANH,
                NOMBRE,
                DEPARTAMENTO,
                LOCALIDAD,
                UBICACION_GEO,
                LATITUD,
                LONGITUD,
                ESTADO
            FROM COMB_OWNER.ESTACION_SERVICIO
            ORDER BY ID_ESTACION
            """;

        return jdbcTemplate.query(
                sql,
                (rs, rowNum) -> mapearEstacion(rs)
        );
    }

    // =====================================================
    // LISTAR ESTACIONES ACTIVAS
    // =====================================================

    public List<EstacionServicio> listarActivas() {

        String sql = """
            SELECT
                ID_ESTACION,
                CODIGO_ANH,
                NOMBRE,
                DEPARTAMENTO,
                LOCALIDAD,
                UBICACION_GEO,
                LATITUD,
                LONGITUD,
                ESTADO
            FROM COMB_OWNER.ESTACION_SERVICIO
            WHERE ESTADO = 'ACTIVO'
            ORDER BY NOMBRE
            """;

        return jdbcTemplate.query(
                sql,
                (rs, rowNum) -> mapearEstacion(rs)
        );
    }

    // =====================================================
    // BUSCAR ESTACION POR ID
    // =====================================================

    public Optional<EstacionServicio> buscarPorId(Long id) {

        String sql = """
            SELECT
                ID_ESTACION,
                CODIGO_ANH,
                NOMBRE,
                DEPARTAMENTO,
                LOCALIDAD,
                UBICACION_GEO,
                LATITUD,
                LONGITUD,
                ESTADO
            FROM COMB_OWNER.ESTACION_SERVICIO
            WHERE ID_ESTACION = ?
            """;

        List<EstacionServicio> resultado = jdbcTemplate.query(
                sql,
                (rs, rowNum) -> mapearEstacion(rs),
                id
        );

        return resultado.stream().findFirst();
    }

    // =====================================================
    // INSERTAR NUEVA ESTACION
    // =====================================================

    public void insertar(EstacionServicio estacion) {

        String sql = """
            INSERT INTO COMB_OWNER.ESTACION_SERVICIO (
                CODIGO_ANH,
                NOMBRE,
                DEPARTAMENTO,
                LOCALIDAD,
                UBICACION_GEO,
                LATITUD,
                LONGITUD,
                ESTADO
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;

        jdbcTemplate.update(
                sql,
                estacion.getCodigoAnh(),
                estacion.getNombre(),
                estacion.getDepartamento(),
                estacion.getLocalidad(),
                estacion.getUbicacionGeo(),
                estacion.getLatitud(),
                estacion.getLongitud(),
                estacion.getEstado()
        );
    }

    // =====================================================
    // ACTUALIZAR ESTACION
    // =====================================================

    public void actualizar(EstacionServicio estacion) {

        String sql = """
            UPDATE COMB_OWNER.ESTACION_SERVICIO
            SET CODIGO_ANH = ?,
                NOMBRE = ?,
                DEPARTAMENTO = ?,
                LOCALIDAD = ?,
                UBICACION_GEO = ?,
                LATITUD = ?,
                LONGITUD = ?
            WHERE ID_ESTACION = ?
            """;

        int filas = jdbcTemplate.update(
                sql,
                estacion.getCodigoAnh(),
                estacion.getNombre(),
                estacion.getDepartamento(),
                estacion.getLocalidad(),
                estacion.getUbicacionGeo(),
                estacion.getLatitud(),
                estacion.getLongitud(),
                estacion.getIdEstacion()
        );

        if (filas == 0) {
            throw new IllegalArgumentException(
                    "No se encontró la estación seleccionada."
            );
        }
    }

    // =====================================================
    // ACTIVAR O DESACTIVAR ESTACION
    // =====================================================

    public void cambiarEstado(Long id, String estado) {

        String sql = """
            UPDATE COMB_OWNER.ESTACION_SERVICIO
            SET ESTADO = ?
            WHERE ID_ESTACION = ?
            """;

        int filas = jdbcTemplate.update(sql, estado, id);

        if (filas == 0) {
            throw new IllegalArgumentException(
                    "No se encontró la estación seleccionada."
            );
        }
    }

    // =====================================================
    // CONTAR ESTACIONES
    // =====================================================

    public int contarTotal() {

        String sql = """
            SELECT COUNT(*)
            FROM COMB_OWNER.ESTACION_SERVICIO
            """;

        return jdbcTemplate.queryForObject(sql, Integer.class);
    }

    // =====================================================
    // CONTAR ESTACIONES ACTIVAS
    // =====================================================

    public int contarActivas() {

        String sql = """
            SELECT COUNT(*)
            FROM COMB_OWNER.ESTACION_SERVICIO
            WHERE ESTADO = 'ACTIVO'
            """;

        return jdbcTemplate.queryForObject(sql, Integer.class);
    }

    // =====================================================
    // CONTAR ESTACIONES INACTIVAS
    // =====================================================

    public int contarInactivas() {

        String sql = """
            SELECT COUNT(*)
            FROM COMB_OWNER.ESTACION_SERVICIO
            WHERE ESTADO = 'INACTIVO'
            """;

        return jdbcTemplate.queryForObject(sql, Integer.class);
    }

    // =====================================================
    // MAPEAR RESULTADO DE ORACLE
    // =====================================================

    private EstacionServicio mapearEstacion(ResultSet rs)
            throws SQLException {

        EstacionServicio estacion = new EstacionServicio();

        estacion.setIdEstacion(
                rs.getLong("ID_ESTACION")
        );

        estacion.setCodigoAnh(
                rs.getString("CODIGO_ANH")
        );

        estacion.setNombre(
                rs.getString("NOMBRE")
        );

        estacion.setDepartamento(
                rs.getString("DEPARTAMENTO")
        );

        estacion.setLocalidad(
                rs.getString("LOCALIDAD")
        );

        estacion.setUbicacionGeo(
                rs.getString("UBICACION_GEO")
        );

        estacion.setLatitud(
                rs.getBigDecimal("LATITUD")
        );

        estacion.setLongitud(
                rs.getBigDecimal("LONGITUD")
        );

        estacion.setEstado(
                rs.getString("ESTADO")
        );

        return estacion;
    }
}
