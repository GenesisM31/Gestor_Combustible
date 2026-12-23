
package com.gestorcombustible.repository;

import com.gestorcombustible.model.TipoCombustible;
import com.gestorcombustible.model.CategoriaVehiculo;
import com.gestorcombustible.model.Entidad;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class CatalogoVehiculoRepository {

    private final JdbcTemplate jdbcTemplate;

    public CatalogoVehiculoRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Consultar tipos de combustible
    public List<TipoCombustible> listarCombustibles() {

        String sql = """
            SELECT ID_TIPO_COMBUSTIBLE, NOMBRE, UNIDAD_MEDIDA
            FROM COMB_OWNER.TIPO_COMBUSTIBLE
            ORDER BY NOMBRE
            """;

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            TipoCombustible tipo = new TipoCombustible();

            tipo.setIdTipoCombustible(
                rs.getLong("ID_TIPO_COMBUSTIBLE")
            );
            tipo.setNombre(rs.getString("NOMBRE"));
            tipo.setUnidadMedida(rs.getString("UNIDAD_MEDIDA"));

            return tipo;
        });
    }

    // Consultar categorías de vehículos
    public List<CategoriaVehiculo> listarCategorias() {

        String sql = """
            SELECT ID_CATEGORIA, NOMBRE_CATEGORIA,
                   CONSUMO_ESPERADO_LITROS, PERIODO_DIAS
            FROM COMB_OWNER.CATEGORIA_VEHICULO
            ORDER BY NOMBRE_CATEGORIA
            """;

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            CategoriaVehiculo categoria = new CategoriaVehiculo();

            categoria.setIdCategoria(rs.getLong("ID_CATEGORIA"));
            categoria.setNombreCategoria(
                rs.getString("NOMBRE_CATEGORIA")
            );
            categoria.setConsumoEsperadoLitros(
                rs.getBigDecimal("CONSUMO_ESPERADO_LITROS")
            );
            categoria.setPeriodoDias(rs.getInt("PERIODO_DIAS"));

            return categoria;
        });
    }

    // Consultar personas y empresas activas
    public List<Entidad> listarEntidadesActivas() {

        String sql = """
            SELECT ID_ENTIDAD, NOMBRE_ENTIDAD,
                   TIPO_ENTIDAD, CI_NIT, ESTADO
            FROM COMB_OWNER.ENTIDAD
            WHERE UPPER(ESTADO) = 'ACTIVO'
            ORDER BY NOMBRE_ENTIDAD
            """;

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Entidad entidad = new Entidad();

            entidad.setIdEntidad(rs.getLong("ID_ENTIDAD"));
            entidad.setNombreEntidad(rs.getString("NOMBRE_ENTIDAD"));
            entidad.setTipoEntidad(rs.getString("TIPO_ENTIDAD"));
            entidad.setCiNit(rs.getString("CI_NIT"));
            entidad.setEstado(rs.getString("ESTADO"));

            return entidad;
        });
    }

    // Validar si existe el tipo de combustible
    public boolean existeTipoCombustible(Long id) {

        if (id == null) {
            return false;
        }

        String sql = """
            SELECT COUNT(*)
            FROM COMB_OWNER.TIPO_COMBUSTIBLE
            WHERE ID_TIPO_COMBUSTIBLE = ?
            """;

        Integer cantidad = jdbcTemplate.queryForObject(
            sql, Integer.class, id
        );

        return cantidad != null && cantidad > 0;
    }

    // Validar si existe la categoría
    public boolean existeCategoria(Long id) {

        if (id == null) {
            return false;
        }

        String sql = """
            SELECT COUNT(*)
            FROM COMB_OWNER.CATEGORIA_VEHICULO
            WHERE ID_CATEGORIA = ?
            """;

        Integer cantidad = jdbcTemplate.queryForObject(
            sql, Integer.class, id
        );

        return cantidad != null && cantidad > 0;
    }

    // Validar si la entidad existe y está activa
    public boolean existeEntidadActiva(Long id) {

        if (id == null) {
            return false;
        }

        String sql = """
            SELECT COUNT(*)
            FROM COMB_OWNER.ENTIDAD
            WHERE ID_ENTIDAD = ?
              AND UPPER(ESTADO) = 'ACTIVO'
            """;

        Integer cantidad = jdbcTemplate.queryForObject(
            sql, Integer.class, id
        );

        return cantidad != null && cantidad > 0;
    }
}
