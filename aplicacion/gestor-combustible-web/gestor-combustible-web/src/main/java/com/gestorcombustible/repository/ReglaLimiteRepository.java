
package com.gestorcombustible.repository;

import com.gestorcombustible.model.ReglaLimite;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class ReglaLimiteRepository {

    private final JdbcTemplate jdbcTemplate;

    public ReglaLimiteRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // =====================================================
    // LISTAR TODAS LAS REGLAS
    // =====================================================

    public List<ReglaLimite> listarTodas() {

        String sql = """
            SELECT
                ID_REGLA,
                NOMBRE_REGLA,
                DESCRIPCION,
                VOLUMEN_MAX_LITROS,
                FRECUENCIA_CARGA_MAX,
                PERIODO_HORAS,
                ESTA_ACTIVA
            FROM COMB_OWNER.REGLA_LIMITE
            ORDER BY ID_REGLA
            """;

        return jdbcTemplate.query(
                sql,
                (rs, rowNum) -> mapearRegla(rs)
        );
    }

    // =====================================================
    // BUSCAR REGLA POR ID
    // =====================================================

    public Optional<ReglaLimite> buscarPorId(Long id) {

        validarId(id);

        String sql = """
            SELECT
                ID_REGLA,
                NOMBRE_REGLA,
                DESCRIPCION,
                VOLUMEN_MAX_LITROS,
                FRECUENCIA_CARGA_MAX,
                PERIODO_HORAS,
                ESTA_ACTIVA
            FROM COMB_OWNER.REGLA_LIMITE
            WHERE ID_REGLA = ?
            """;

        List<ReglaLimite> resultado = jdbcTemplate.query(
                sql,
                (rs, rowNum) -> mapearRegla(rs),
                id
        );

        return resultado.stream().findFirst();
    }

    // =====================================================
    // ACTUALIZAR PARÁMETROS DE UNA REGLA
    // =====================================================

    public void actualizar(ReglaLimite regla) {

        if (regla == null) {
            throw new IllegalArgumentException(
                    "Los datos de la regla son obligatorios."
            );
        }

        validarId(regla.getIdRegla());

        String sql = """
            UPDATE COMB_OWNER.REGLA_LIMITE
            SET DESCRIPCION = ?,
                VOLUMEN_MAX_LITROS = ?,
                FRECUENCIA_CARGA_MAX = ?,
                PERIODO_HORAS = ?
            WHERE ID_REGLA = ?
            """;

        int filas = jdbcTemplate.update(
                sql,
                regla.getDescripcion(),
                regla.getVolumenMaxLitros(),
                regla.getFrecuenciaCargaMax(),
                regla.getPeriodoHoras(),
                regla.getIdRegla()
        );

        if (filas == 0) {
            throw new IllegalArgumentException(
                    "No se encontró la regla seleccionada."
            );
        }
    }

    // =====================================================
    // ACTIVAR O DESACTIVAR UNA REGLA
    // =====================================================

    public void cambiarEstado(Long id, Integer estado) {

        validarId(id);

        if (estado == null || (estado != 0 && estado != 1)) {
            throw new IllegalArgumentException(
                    "El estado debe ser 1 (activa) o 0 (inactiva)."
            );
        }

        String sql = """
            UPDATE COMB_OWNER.REGLA_LIMITE
            SET ESTA_ACTIVA = ?
            WHERE ID_REGLA = ?
            """;

        int filas = jdbcTemplate.update(
                sql,
                estado,
                id
        );

        if (filas == 0) {
            throw new IllegalArgumentException(
                    "No se encontró la regla seleccionada."
            );
        }
    }

    // =====================================================
    // CONTAR TOTAL DE REGLAS
    // =====================================================

    public int contarTotal() {

        String sql = """
            SELECT COUNT(*)
            FROM COMB_OWNER.REGLA_LIMITE
            """;

        return jdbcTemplate.queryForObject(
                sql,
                Integer.class
        );
    }

    // =====================================================
    // CONTAR REGLAS ACTIVAS
    // =====================================================

    public int contarActivas() {

        String sql = """
            SELECT COUNT(*)
            FROM COMB_OWNER.REGLA_LIMITE
            WHERE ESTA_ACTIVA = 1
            """;

        return jdbcTemplate.queryForObject(
                sql,
                Integer.class
        );
    }

    // =====================================================
    // CONTAR REGLAS INACTIVAS
    // =====================================================

    public int contarInactivas() {

        String sql = """
            SELECT COUNT(*)
            FROM COMB_OWNER.REGLA_LIMITE
            WHERE ESTA_ACTIVA = 0
            """;

        return jdbcTemplate.queryForObject(
                sql,
                Integer.class
        );
    }

    // =====================================================
    // VALIDAR IDENTIFICADOR
    // =====================================================

    private void validarId(Long id) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "El identificador de la regla no es válido."
            );
        }
    }

    // =====================================================
    // MAPEAR RESULTADO DE ORACLE A OBJETO JAVA
    // =====================================================

    private ReglaLimite mapearRegla(ResultSet rs)
            throws SQLException {

        ReglaLimite regla = new ReglaLimite();

        regla.setIdRegla(rs.getLong("ID_REGLA"));

        regla.setNombreRegla(
                rs.getString("NOMBRE_REGLA")
        );

        regla.setDescripcion(
                rs.getString("DESCRIPCION")
        );

        regla.setVolumenMaxLitros(
                rs.getBigDecimal("VOLUMEN_MAX_LITROS")
        );

        int frecuencia = rs.getInt("FRECUENCIA_CARGA_MAX");

        regla.setFrecuenciaCargaMax(
                rs.wasNull() ? null : frecuencia
        );

        int periodo = rs.getInt("PERIODO_HORAS");

        regla.setPeriodoHoras(
                rs.wasNull() ? null : periodo
        );

        int estado = rs.getInt("ESTA_ACTIVA");

        regla.setEstaActiva(
                rs.wasNull() ? null : estado
        );

        return regla;
    }
}
