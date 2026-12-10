
    
package com.gestorcombustible.repository;

import com.gestorcombustible.model.UsuarioSistema;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class UsuarioRepository {

    private final JdbcTemplate jdbcTemplate;

    public UsuarioRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Busca un usuario por su nombre de usuario
    public Optional<UsuarioSistema> buscarPorUsername(String username) {

        String sql = """
            SELECT
                ID_USUARIO,
                USERNAME,
                PASSWORD_HASH,
                NOMBRE_COMPLETO,
                ROL,
                ESTADO
            FROM COMB_OWNER.USUARIO_SISTEMA
            WHERE USERNAME = ?
            """;

        RowMapper<UsuarioSistema> mapper = (ResultSet rs, int rowNum) -> {

            UsuarioSistema usuario = new UsuarioSistema();

            usuario.setIdUsuario(rs.getLong("ID_USUARIO"));
            usuario.setUsername(rs.getString("USERNAME"));
            usuario.setPasswordHash(rs.getString("PASSWORD_HASH"));
            usuario.setNombreCompleto(rs.getString("NOMBRE_COMPLETO"));
            usuario.setRol(rs.getString("ROL"));
            usuario.setEstado(rs.getString("ESTADO"));

            return usuario;
        };

        return jdbcTemplate.query(sql, mapper, username)
                .stream()
                .findFirst();
    }
}
