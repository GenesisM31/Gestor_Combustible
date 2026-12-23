
package com.gestorcombustible.repository;

import com.gestorcombustible.model.UsuarioSistema;
import java.sql.ResultSet;
import java.sql.Types;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class UsuarioRepository {

    private final JdbcTemplate jdbcTemplate;

    public UsuarioRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<UsuarioSistema> mapperSinPassword =
            (ResultSet rs, int rowNum) -> {
        UsuarioSistema usuario = new UsuarioSistema();

        usuario.setIdUsuario(rs.getLong("ID_USUARIO"));
        usuario.setUsername(rs.getString("USERNAME"));
        usuario.setNombreCompleto(rs.getString("NOMBRE_COMPLETO"));
        usuario.setRol(rs.getString("ROL"));
        usuario.setEstado(rs.getString("ESTADO"));

        usuario.setIdEstacion(
                rs.getObject("ID_ESTACION", Long.class)
        );

        return usuario;
    };

    // BUSCAR USUARIO POR USERNAME
    public Optional<UsuarioSistema> buscarPorUsername(String username) {

        String sql = """
            SELECT ID_USUARIO, USERNAME, PASSWORD_HASH,
                   NOMBRE_COMPLETO, ROL, ESTADO, ID_ESTACION
            FROM COMB_OWNER.USUARIO_SISTEMA
            WHERE USERNAME = ?
            """;

        List<UsuarioSistema> resultado = jdbcTemplate.query(
                sql,
                (rs, rowNum) -> {
                    UsuarioSistema u = new UsuarioSistema();

                    u.setIdUsuario(rs.getLong("ID_USUARIO"));
                    u.setUsername(rs.getString("USERNAME"));
                    u.setPasswordHash(rs.getString("PASSWORD_HASH"));
                    u.setNombreCompleto(rs.getString("NOMBRE_COMPLETO"));
                    u.setRol(rs.getString("ROL"));
                    u.setEstado(rs.getString("ESTADO"));
                    u.setIdEstacion(
                            rs.getObject("ID_ESTACION", Long.class)
                    );

                    return u;
                },
                username
        );

        return resultado.stream().findFirst();
    }

    // LISTAR TODOS LOS USUARIOS
    public List<UsuarioSistema> listarTodos() {

        String sql = """
            SELECT ID_USUARIO, USERNAME, NOMBRE_COMPLETO,
                   ROL, ESTADO, ID_ESTACION
            FROM COMB_OWNER.USUARIO_SISTEMA
            ORDER BY ID_USUARIO
            """;

        return jdbcTemplate.query(sql, mapperSinPassword);
    }

    // BUSCAR USUARIO POR ID
    public Optional<UsuarioSistema> buscarPorId(Long id) {

        String sql = """
            SELECT ID_USUARIO, USERNAME, NOMBRE_COMPLETO,
                   ROL, ESTADO, ID_ESTACION
            FROM COMB_OWNER.USUARIO_SISTEMA
            WHERE ID_USUARIO = ?
            """;

        List<UsuarioSistema> resultado =
                jdbcTemplate.query(sql, mapperSinPassword, id);

        return resultado.stream().findFirst();
    }

    // COMPROBAR USERNAME EXISTENTE
    public boolean existeUsername(String username) {

        String sql = """
            SELECT COUNT(*)
            FROM COMB_OWNER.USUARIO_SISTEMA
            WHERE UPPER(USERNAME) = UPPER(?)
            """;

        Integer cantidad = jdbcTemplate.queryForObject(
                sql, Integer.class, username);

        return cantidad != null && cantidad > 0;
    }

    // INSERTAR USUARIO
    public Long insertar(UsuarioSistema usuario) {

        String sql = """
            INSERT INTO COMB_OWNER.USUARIO_SISTEMA
            (
                USERNAME,
                PASSWORD_HASH,
                NOMBRE_COMPLETO,
                ROL,
                ESTADO,
                ID_ESTACION
            )
            VALUES (?, ?, ?, ?, ?, ?)
            """;

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {

            var ps = connection.prepareStatement(
                    sql, new String[]{"ID_USUARIO"});

            ps.setString(1, usuario.getUsername());
            ps.setString(2, usuario.getPasswordHash());
            ps.setString(3, usuario.getNombreCompleto());
            ps.setString(4, usuario.getRol());
            ps.setString(5, usuario.getEstado());

            if (usuario.getIdEstacion() != null) {
                ps.setLong(6, usuario.getIdEstacion());
            } else {
                ps.setNull(6, Types.NUMERIC);
            }

            return ps;

        }, keyHolder);

        Number key = keyHolder.getKey();

        if (key == null) {
            throw new IllegalStateException(
                    "No se pudo recuperar el ID del usuario registrado.");
        }

        return key.longValue();
    }

    // ACTUALIZAR USUARIO
    public int actualizar(UsuarioSistema usuario) {

        String sql = """
            UPDATE COMB_OWNER.USUARIO_SISTEMA
            SET NOMBRE_COMPLETO = ?,
                ROL = ?,
                ID_ESTACION = ?
            WHERE ID_USUARIO = ?
            """;

        return jdbcTemplate.update(connection -> {

            var ps = connection.prepareStatement(sql);

            ps.setString(1, usuario.getNombreCompleto());
            ps.setString(2, usuario.getRol());

            if (usuario.getIdEstacion() != null) {
                ps.setLong(3, usuario.getIdEstacion());
            } else {
                ps.setNull(3, Types.NUMERIC);
            }

            ps.setLong(4, usuario.getIdUsuario());

            return ps;
        });
    }

    // ACTUALIZAR CONTRASEÑA
    public int actualizarPassword(Long id, String passwordHash) {

        String sql = """
            UPDATE COMB_OWNER.USUARIO_SISTEMA
            SET PASSWORD_HASH = ?
            WHERE ID_USUARIO = ?
            """;

        return jdbcTemplate.update(sql, passwordHash, id);
    }

    // CAMBIAR ESTADO
    public int cambiarEstado(Long id, String estado) {

        String sql = """
            UPDATE COMB_OWNER.USUARIO_SISTEMA
            SET ESTADO = ?
            WHERE ID_USUARIO = ?
            """;

        return jdbcTemplate.update(sql, estado, id);
    }
}
