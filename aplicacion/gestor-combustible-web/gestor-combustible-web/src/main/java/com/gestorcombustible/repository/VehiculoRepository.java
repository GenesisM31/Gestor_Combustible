
package com.gestorcombustible.repository;

import com.gestorcombustible.model.Vehiculo;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class VehiculoRepository {

    private final JdbcTemplate jdbcTemplate;

    public VehiculoRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Listar todos los vehículos
    public List<Vehiculo> listarTodos() {

        String sql = """
            SELECT
                V.ID_VEHICULO,
                V.PLACA,
                V.VIN,
                V.MARCA,
                V.MODELO,
                V.ANIO,
                V.CILINDRADA_CC,
                V.CAPACIDAD_TANQUE,
                V.ID_TIPO_COMBUSTIBLE,
                TC.NOMBRE AS NOMBRE_COMBUSTIBLE,
                V.ID_CATEGORIA,
                V.ID_ENTIDAD,
                V.ESTADO
            FROM COMB_OWNER.VEHICULO V
            INNER JOIN COMB_OWNER.TIPO_COMBUSTIBLE TC
                ON V.ID_TIPO_COMBUSTIBLE =
                   TC.ID_TIPO_COMBUSTIBLE
            ORDER BY V.ID_VEHICULO
            """;

        return jdbcTemplate.query(
            sql, (rs, rowNum) -> mapearVehiculo(rs)
        );
    }

    // Buscar vehículos por placa
    public List<Vehiculo> buscarPorPlaca(String placa) {

        String sql = """
            SELECT
                V.ID_VEHICULO,
                V.PLACA,
                V.VIN,
                V.MARCA,
                V.MODELO,
                V.ANIO,
                V.CILINDRADA_CC,
                V.CAPACIDAD_TANQUE,
                V.ID_TIPO_COMBUSTIBLE,
                TC.NOMBRE AS NOMBRE_COMBUSTIBLE,
                V.ID_CATEGORIA,
                V.ID_ENTIDAD,
                V.ESTADO
            FROM COMB_OWNER.VEHICULO V
            INNER JOIN COMB_OWNER.TIPO_COMBUSTIBLE TC
                ON V.ID_TIPO_COMBUSTIBLE =
                   TC.ID_TIPO_COMBUSTIBLE
            WHERE UPPER(V.PLACA) LIKE UPPER(?)
            ORDER BY V.PLACA
            """;

        return jdbcTemplate.query(
            sql,
            (rs, rowNum) -> mapearVehiculo(rs),
            "%" + placa.trim() + "%"
        );
    }

    // Buscar vehículo por ID
    public Optional<Vehiculo> buscarPorId(Long id) {

        String sql = """
            SELECT
                V.ID_VEHICULO,
                V.PLACA,
                V.VIN,
                V.MARCA,
                V.MODELO,
                V.ANIO,
                V.CILINDRADA_CC,
                V.CAPACIDAD_TANQUE,
                V.ID_TIPO_COMBUSTIBLE,
                TC.NOMBRE AS NOMBRE_COMBUSTIBLE,
                V.ID_CATEGORIA,
                V.ID_ENTIDAD,
                V.ESTADO
            FROM COMB_OWNER.VEHICULO V
            INNER JOIN COMB_OWNER.TIPO_COMBUSTIBLE TC
                ON V.ID_TIPO_COMBUSTIBLE =
                   TC.ID_TIPO_COMBUSTIBLE
            WHERE V.ID_VEHICULO = ?
            """;

        List<Vehiculo> resultado = jdbcTemplate.query(
            sql,
            (rs, rowNum) -> mapearVehiculo(rs),
            id
        );

        return resultado.stream().findFirst();
    }

    // Verificar si una placa ya está registrada
    public boolean existePorPlaca(String placa) {

        String sql = """
            SELECT COUNT(*)
            FROM COMB_OWNER.VEHICULO
            WHERE UPPER(PLACA) = UPPER(?)
            """;

        Integer cantidad = jdbcTemplate.queryForObject(
            sql,
            Integer.class,
            placa.trim()
        );

        return cantidad != null && cantidad > 0;
    }

    // Verificar si una placa pertenece a otro vehículo
    public boolean existePorPlacaYDistintoId(
            String placa, Long idVehiculo) {

        String sql = """
            SELECT COUNT(*)
            FROM COMB_OWNER.VEHICULO
            WHERE UPPER(PLACA) = UPPER(?)
              AND ID_VEHICULO <> ?
            """;

        Integer cantidad = jdbcTemplate.queryForObject(
            sql,
            Integer.class,
            placa.trim(),
            idVehiculo
        );

        return cantidad != null && cantidad > 0;
    }

    // Verificar si un VIN ya está registrado
    public boolean existePorVin(String vin) {

        if (vin == null || vin.trim().isEmpty()) {
            return false;
        }

        String sql = """
            SELECT COUNT(*)
            FROM COMB_OWNER.VEHICULO
            WHERE UPPER(VIN) = UPPER(?)
            """;

        Integer cantidad = jdbcTemplate.queryForObject(
            sql,
            Integer.class,
            vin.trim()
        );

        return cantidad != null && cantidad > 0;
    }

    // Verificar si un VIN pertenece a otro vehículo
    public boolean existePorVinYDistintoId(
            String vin, Long idVehiculo) {

        if (vin == null || vin.trim().isEmpty()) {
            return false;
        }

        String sql = """
            SELECT COUNT(*)
            FROM COMB_OWNER.VEHICULO
            WHERE UPPER(VIN) = UPPER(?)
              AND ID_VEHICULO <> ?
            """;

        Integer cantidad = jdbcTemplate.queryForObject(
            sql,
            Integer.class,
            vin.trim(),
            idVehiculo
        );

        return cantidad != null && cantidad > 0;
    }
     
    // Contar todos los vehículos
    public int contarTotal() {

        String sql = """
            SELECT COUNT(*)
            FROM COMB_OWNER.VEHICULO
            """;

        return jdbcTemplate.queryForObject(sql, Integer.class);
    }

    // Contar vehículos activos
    public int contarActivos() {

        String sql = """
            SELECT COUNT(*)
            FROM COMB_OWNER.VEHICULO
            WHERE UPPER(ESTADO) = 'ACTIVO'
            """;

        return jdbcTemplate.queryForObject(sql, Integer.class);
    }

    // Contar vehículos dados de baja
    public int contarInactivos() {

        String sql = """
            SELECT COUNT(*)
            FROM COMB_OWNER.VEHICULO
            WHERE UPPER(ESTADO) = 'INACTIVO'
            """;

        return jdbcTemplate.queryForObject(sql, Integer.class);
    }

    // Cambiar estado de un vehículo
    public void cambiarEstado(Long id, String estado) {

        String sql = """
            UPDATE COMB_OWNER.VEHICULO
            SET ESTADO = ?
            WHERE ID_VEHICULO = ?
            """;

        int filas = jdbcTemplate.update(sql, estado, id);

        if (filas == 0) {
            throw new IllegalArgumentException(
                "No se encontró el vehículo seleccionado."
            );
        }
    }

    // Registrar un nuevo vehículo
    public void guardar(Vehiculo v) {

        String sql = """
            INSERT INTO COMB_OWNER.VEHICULO (
                PLACA, VIN, MARCA, MODELO, ANIO,
                CILINDRADA_CC, CAPACIDAD_TANQUE,
                ID_TIPO_COMBUSTIBLE, ID_CATEGORIA,
                ID_ENTIDAD, ESTADO
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

        jdbcTemplate.update(
            sql,
            v.getPlaca(),
            v.getVin(),
            v.getMarca(),
            v.getModelo(),
            v.getAnio(),
            v.getCilindradaCc(),
            v.getCapacidadTanque(),
            v.getIdTipoCombustible(),
            v.getIdCategoria(),
            v.getIdEntidad(),
            v.getEstado()
        );
    }

    // Actualizar vehículo existente
    public void actualizar(Vehiculo v) {

        String sql = """
            UPDATE COMB_OWNER.VEHICULO
            SET PLACA = ?,
                VIN = ?,
                MARCA = ?,
                MODELO = ?,
                ANIO = ?,
                CILINDRADA_CC = ?,
                CAPACIDAD_TANQUE = ?,
                ID_TIPO_COMBUSTIBLE = ?,
                ID_CATEGORIA = ?,
                ID_ENTIDAD = ?,
                ESTADO = ?
            WHERE ID_VEHICULO = ?
            """;

        int filas = jdbcTemplate.update(
            sql,
            v.getPlaca(),
            v.getVin(),
            v.getMarca(),
            v.getModelo(),
            v.getAnio(),
            v.getCilindradaCc(),
            v.getCapacidadTanque(),
            v.getIdTipoCombustible(),
            v.getIdCategoria(),
            v.getIdEntidad(),
            v.getEstado(),
            v.getIdVehiculo()
        );

        if (filas == 0) {
            throw new IllegalArgumentException(
                "No se encontró el vehículo que deseas actualizar."
            );
        }
    }

    // Convertir resultado SQL en objeto Vehiculo
    private Vehiculo mapearVehiculo(ResultSet rs)
            throws SQLException {

        Vehiculo v = new Vehiculo();

        v.setIdVehiculo(rs.getLong("ID_VEHICULO"));
        v.setPlaca(rs.getString("PLACA"));
        v.setVin(rs.getString("VIN"));
        v.setMarca(rs.getString("MARCA"));
        v.setModelo(rs.getString("MODELO"));

        int anio = rs.getInt("ANIO");
        v.setAnio(rs.wasNull() ? null : anio);

        v.setCilindradaCc(
            rs.getBigDecimal("CILINDRADA_CC")
        );

        v.setCapacidadTanque(
            rs.getBigDecimal("CAPACIDAD_TANQUE")
        );

        v.setIdTipoCombustible(
            rs.getLong("ID_TIPO_COMBUSTIBLE")
        );

        v.setNombreCombustible(
            rs.getString("NOMBRE_COMBUSTIBLE")
        );

        v.setIdCategoria(rs.getLong("ID_CATEGORIA"));
        v.setIdEntidad(rs.getLong("ID_ENTIDAD"));
        v.setEstado(rs.getString("ESTADO"));

        return v;
    }
}
