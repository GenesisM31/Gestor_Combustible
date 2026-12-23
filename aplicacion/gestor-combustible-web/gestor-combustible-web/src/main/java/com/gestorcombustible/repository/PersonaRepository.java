
package com.gestorcombustible.repository;

import com.gestorcombustible.model.Conductor;
import com.gestorcombustible.model.Entidad;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class PersonaRepository {

    private final JdbcTemplate jdbcTemplate;

    public PersonaRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // ==========================================
    // LISTAR CONDUCTORES
    // ==========================================
    public List<Conductor> listarConductores() {

        String sql =
            "SELECT ID_CONDUCTOR, CI_DNI, NOMBRE_COMPLETO, " +
            "HUELLA_HASH, ESTADO " +
            "FROM COMB_OWNER.CONDUCTORES " +
            "ORDER BY NOMBRE_COMPLETO";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Conductor c = new Conductor();
            c.setIdConductor(rs.getLong("ID_CONDUCTOR"));
            c.setCiDni(rs.getString("CI_DNI"));
            c.setNombreCompleto(rs.getString("NOMBRE_COMPLETO"));
            c.setHuellaHash(rs.getString("HUELLA_HASH"));
            c.setEstado(rs.getString("ESTADO"));
            return c;
        });
    }

    // ==========================================
    // REGISTRAR CONDUCTOR
    // ==========================================
    public int registrarConductor(Conductor conductor) {

        String sql =
            "INSERT INTO COMB_OWNER.CONDUCTORES " +
            "(CI_DNI, NOMBRE_COMPLETO, ESTADO) " +
            "VALUES (?, ?, ?)";

        return jdbcTemplate.update(
            sql,
            conductor.getCiDni().trim(),
            conductor.getNombreCompleto().trim(),
            "ACTIVO"
        );
    }

    // ==========================================
    // LISTAR PERSONAS NATURALES
    // ==========================================
    public List<Entidad> listarPersonas() {

        String sql =
            "SELECT ID_ENTIDAD, NOMBRE_ENTIDAD, TIPO_ENTIDAD, " +
            "CI_NIT, ESTADO " +
            "FROM COMB_OWNER.ENTIDAD " +
            "WHERE TIPO_ENTIDAD = 'PERSONA' " +
            "ORDER BY NOMBRE_ENTIDAD";

        return listarEntidades(sql);
    }

    // ==========================================
    // LISTAR EMPRESAS
    // ==========================================
    public List<Entidad> listarEmpresas() {

        String sql =
            "SELECT ID_ENTIDAD, NOMBRE_ENTIDAD, TIPO_ENTIDAD, " +
            "CI_NIT, ESTADO " +
            "FROM COMB_OWNER.ENTIDAD " +
            "WHERE TIPO_ENTIDAD = 'EMPRESA' " +
            "ORDER BY NOMBRE_ENTIDAD";

        return listarEntidades(sql);
    }

    // ==========================================
    // LISTAR TODOS LOS PROPIETARIOS
    // Se conserva para compatibilidad
    // ==========================================
    public List<Entidad> listarPropietarios() {

        String sql =
            "SELECT ID_ENTIDAD, NOMBRE_ENTIDAD, TIPO_ENTIDAD, " +
            "CI_NIT, ESTADO " +
            "FROM COMB_OWNER.ENTIDAD " +
            "ORDER BY NOMBRE_ENTIDAD";

        return listarEntidades(sql);
    }

    // ==========================================
    // MÉTODO AUXILIAR PARA CONSULTAR ENTIDADES
    // ==========================================
    private List<Entidad> listarEntidades(String sql) {

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Entidad e = new Entidad();
            e.setIdEntidad(rs.getLong("ID_ENTIDAD"));
            e.setNombreEntidad(rs.getString("NOMBRE_ENTIDAD"));
            e.setTipoEntidad(rs.getString("TIPO_ENTIDAD"));
            e.setCiNit(rs.getString("CI_NIT"));
            e.setEstado(rs.getString("ESTADO"));
            return e;
        });
    }

    // ==========================================
    // REGISTRAR PROPIETARIO
    // ==========================================
    public int registrarPropietario(Entidad entidad) {

        String sql =
            "INSERT INTO COMB_OWNER.ENTIDAD " +
            "(NOMBRE_ENTIDAD, TIPO_ENTIDAD, CI_NIT, ESTADO) " +
            "VALUES (?, ?, ?, ?)";

        return jdbcTemplate.update(
            sql,
            entidad.getNombreEntidad().trim(),
            entidad.getTipoEntidad(),
            entidad.getCiNit().trim(),
            "ACTIVO"
        );
    }
}
