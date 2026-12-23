
package com.gestorcombustible.repository;

import com.gestorcombustible.model.Asignacion;
import java.sql.Date;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class AsignacionRepository {

    private final JdbcTemplate jdbcTemplate;

    public AsignacionRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Conductores activos
    public List<Map<String, Object>> listarConductoresActivos() {

        String sql = """
            SELECT ID_CONDUCTOR, CI_DNI, NOMBRE_COMPLETO
            FROM COMB_OWNER.CONDUCTORES
            WHERE UPPER(ESTADO) = 'ACTIVO'
            ORDER BY NOMBRE_COMPLETO
            """;

        return jdbcTemplate.queryForList(sql);
    }

    // Vehículos activos
    public List<Map<String, Object>> listarVehiculosActivos() {

        String sql = """
            SELECT ID_VEHICULO, PLACA, MARCA, MODELO
            FROM COMB_OWNER.VEHICULO
            WHERE UPPER(ESTADO) = 'ACTIVO'
            ORDER BY PLACA
            """;

        return jdbcTemplate.queryForList(sql);
    }

    // Historial de asignaciones
    public List<Asignacion> listarTodas() {

        String sql = """
            SELECT
                CV.ID_ASIGNACION,
                CV.ID_CONDUCTOR,
                C.NOMBRE_COMPLETO AS CONDUCTOR,
                CV.ID_VEHICULO,
                V.PLACA,
                CV.FECHA_ASIGNACION,
                CV.FECHA_FIN,
                CV.ESTADO_PERMISO
            FROM COMB_OWNER.CONDUCTOR_VEHICULO CV
            JOIN COMB_OWNER.CONDUCTORES C
                ON C.ID_CONDUCTOR = CV.ID_CONDUCTOR
            JOIN COMB_OWNER.VEHICULO V
                ON V.ID_VEHICULO = CV.ID_VEHICULO
            ORDER BY CV.ID_ASIGNACION DESC
            """;

        return jdbcTemplate.query(sql, (rs, rowNum) -> {

            Asignacion a = new Asignacion();

            a.setIdAsignacion(rs.getLong("ID_ASIGNACION"));
            a.setIdConductor(rs.getLong("ID_CONDUCTOR"));
            a.setNombreConductor(rs.getString("CONDUCTOR"));
            a.setIdVehiculo(rs.getLong("ID_VEHICULO"));
            a.setPlaca(rs.getString("PLACA"));

            Date inicio = rs.getDate("FECHA_ASIGNACION");
            if (inicio != null) {
                a.setFechaAsignacion(inicio.toLocalDate());
            }

            Date fin = rs.getDate("FECHA_FIN");
            if (fin != null) {
                a.setFechaFin(fin.toLocalDate());
            }

            a.setEstadoPermiso(rs.getString("ESTADO_PERMISO"));

            return a;
        });
    }

    // Comprobar que el conductor está activo
    public boolean conductorActivo(Long idConductor) {

        String sql = """
            SELECT COUNT(*)
            FROM COMB_OWNER.CONDUCTORES
            WHERE ID_CONDUCTOR = ?
              AND UPPER(ESTADO) = 'ACTIVO'
            """;

        Integer total = jdbcTemplate.queryForObject(
                sql, Integer.class, idConductor);

        return total != null && total > 0;
    }

    // Comprobar que el vehículo está activo
    public boolean vehiculoActivo(Long idVehiculo) {

        String sql = """
            SELECT COUNT(*)
            FROM COMB_OWNER.VEHICULO
            WHERE ID_VEHICULO = ?
              AND UPPER(ESTADO) = 'ACTIVO'
            """;

        Integer total = jdbcTemplate.queryForObject(
                sql, Integer.class, idVehiculo);

        return total != null && total > 0;
    }

    // Evitar duplicar la misma asignación vigente
    public boolean existeAsignacionVigente(
            Long idConductor, Long idVehiculo) {

        String sql = """
            SELECT COUNT(*)
            FROM COMB_OWNER.CONDUCTOR_VEHICULO
            WHERE ID_CONDUCTOR = ?
              AND ID_VEHICULO = ?
              AND ESTADO_PERMISO = 'VIGENTE'
              AND FECHA_ASIGNACION <= SYSDATE
              AND (
                    FECHA_FIN IS NULL
                    OR FECHA_FIN >= TRUNC(SYSDATE)
                  )
            """;

        Integer total = jdbcTemplate.queryForObject(
                sql,
                Integer.class,
                idConductor,
                idVehiculo
        );

        return total != null && total > 0;
    }

    // Registrar asignación.
    // ID_ASIGNACION es IDENTITY ALWAYS: no se inserta manualmente.
    public void guardar(Asignacion a) {

        String sql = """
            INSERT INTO COMB_OWNER.CONDUCTOR_VEHICULO (
                ID_CONDUCTOR,
                ID_VEHICULO,
                FECHA_ASIGNACION,
                FECHA_FIN,
                ESTADO_PERMISO
            )
            VALUES (?, ?, ?, ?, 'VIGENTE')
            """;

        Date fechaInicio = Date.valueOf(a.getFechaAsignacion());

        Date fechaFin = a.getFechaFin() == null
                ? null
                : Date.valueOf(a.getFechaFin());

        jdbcTemplate.update(
                sql,
                a.getIdConductor(),
                a.getIdVehiculo(),
                fechaInicio,
                fechaFin
        );
    }
}
