
package com.gestorcombustible;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ConexionController {

    private final JdbcTemplate jdbcTemplate;

    // Recibe la conexión administrada por Spring
    public ConexionController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Prueba una consulta directamente en Oracle
    @GetMapping("/prueba-oracle")
    public String probarConexion() {

        return jdbcTemplate.queryForObject(
            "SELECT 'CONEXION EXITOSA CON ORACLE' FROM dual",
            String.class
        );
    }
}
