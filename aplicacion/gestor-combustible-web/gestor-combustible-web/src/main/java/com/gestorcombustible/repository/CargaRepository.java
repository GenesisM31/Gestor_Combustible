
package com.gestorcombustible.repository;

import com.gestorcombustible.model.*;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class CargaRepository {

    private final JdbcTemplate jdbcTemplate;

    public CargaRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // =====================================================
    // CONSULTA BASE DE CARGAS
    // =====================================================

    private static final String SELECT_CARGAS = """
        SELECT T.ID_TRANSACCION,
               T.ID_ASIGNACION,
               T.ID_ESTACION,
               T.ID_TIPO_COMBUSTIBLE,
               T.FECHA,
               T.LITROS_CARGADOS,
               T.MONTO_TOTAL,
               T.ESTADO_VALIDACION,
               T.OBSERVACION,
               C.NOMBRE_COMPLETO AS CONDUCTOR,
               V.PLACA,
               E.NOMBRE AS ESTACION,
               TC.NOMBRE AS COMBUSTIBLE
        FROM COMB_OWNER.TRANSACCION_CARGA T
        JOIN COMB_OWNER.CONDUCTOR_VEHICULO CV
          ON T.ID_ASIGNACION = CV.ID_ASIGNACION
        JOIN COMB_OWNER.CONDUCTORES C
          ON CV.ID_CONDUCTOR = C.ID_CONDUCTOR
        JOIN COMB_OWNER.VEHICULO V
          ON CV.ID_VEHICULO = V.ID_VEHICULO
        JOIN COMB_OWNER.ESTACION_SERVICIO E
          ON T.ID_ESTACION = E.ID_ESTACION
        JOIN COMB_OWNER.TIPO_COMBUSTIBLE TC
          ON T.ID_TIPO_COMBUSTIBLE = TC.ID_TIPO_COMBUSTIBLE
        """;

    // =====================================================
    // MAPEAR RESULTADO
    // =====================================================

    private TransaccionCarga mapear(java.sql.ResultSet rs)
            throws java.sql.SQLException {

        TransaccionCarga t = new TransaccionCarga();

        t.setIdTransaccion(rs.getLong("ID_TRANSACCION"));
        t.setIdAsignacion(rs.getLong("ID_ASIGNACION"));
        t.setIdEstacion(rs.getLong("ID_ESTACION"));
        t.setIdTipoCombustible(rs.getLong("ID_TIPO_COMBUSTIBLE"));

        Timestamp fecha = rs.getTimestamp("FECHA");
        if (fecha != null) {
            t.setFecha(fecha.toLocalDateTime());
        }

        t.setLitrosCargados(rs.getBigDecimal("LITROS_CARGADOS"));
        t.setMontoTotal(rs.getBigDecimal("MONTO_TOTAL"));
        t.setEstadoValidacion(rs.getString("ESTADO_VALIDACION"));
        t.setObservacion(rs.getString("OBSERVACION"));
        t.setConductor(rs.getString("CONDUCTOR"));
        t.setPlaca(rs.getString("PLACA"));
        t.setEstacion(rs.getString("ESTACION"));
        t.setCombustible(rs.getString("COMBUSTIBLE"));

        return t;
    }

    // =====================================================
    // FILTROS DINÁMICOS
    // =====================================================

    private FiltroSql construirFiltros(
            String busqueda,
            LocalDate fechaDesde,
            LocalDate fechaHasta,
            String estado) {

        StringBuilder sql = new StringBuilder();
        List<Object> parametros = new ArrayList<>();

        if (busqueda != null && !busqueda.isBlank()) {
            sql.append("""
                AND (
                    UPPER(C.NOMBRE_COMPLETO) LIKE ?
                    OR UPPER(V.PLACA) LIKE ?
                )
                """);

            String valor = "%" + busqueda.trim().toUpperCase() + "%";
            parametros.add(valor);
            parametros.add(valor);
        }

        if (fechaDesde != null) {
            sql.append(" AND T.FECHA >= ?");
            parametros.add(Timestamp.valueOf(fechaDesde.atStartOfDay()));
        }

        if (fechaHasta != null) {
            sql.append(" AND T.FECHA < ?");
            parametros.add(Timestamp.valueOf(
                    fechaHasta.plusDays(1).atStartOfDay()));
        }

        if (estado != null && !estado.isBlank()
                && !"TODOS".equalsIgnoreCase(estado)) {
            sql.append(" AND UPPER(T.ESTADO_VALIDACION) = ?");
            parametros.add(estado.trim().toUpperCase());
        }

        return new FiltroSql(sql.toString(), parametros);
    }

    private FiltroSql construirFiltrosHistorial(
            String busqueda,
            LocalDate fechaDesde,
            LocalDate fechaHasta,
            String estado,
            Long idEstacion,
            Long idTipoCombustible) {

        FiltroSql base = construirFiltros(
                busqueda, fechaDesde, fechaHasta, estado);

        StringBuilder sql = new StringBuilder(base.sql());
        List<Object> parametros = new ArrayList<>(base.parametros());

        if (idEstacion != null) {
            sql.append(" AND T.ID_ESTACION = ?");
            parametros.add(idEstacion);
        }

        if (idTipoCombustible != null) {
            sql.append(" AND T.ID_TIPO_COMBUSTIBLE = ?");
            parametros.add(idTipoCombustible);
        }

        return new FiltroSql(sql.toString(), parametros);
    }

    private record FiltroSql(String sql, List<Object> parametros) {}

    // =====================================================
    // GESTIÓN DE CARGAS: LISTADO PAGINADO EXISTENTE
    // =====================================================

    public List<TransaccionCarga> listarPaginado(
            String busqueda,
            LocalDate fechaDesde,
            LocalDate fechaHasta,
            String estado,
            int pagina,
            int tamanio) {

        if (pagina < 0) pagina = 0;
        if (tamanio != 20 && tamanio != 50 && tamanio != 100) {
            tamanio = 20;
        }

        FiltroSql filtro = construirFiltros(
                busqueda, fechaDesde, fechaHasta, estado);

        String sql = SELECT_CARGAS + """
            WHERE 1 = 1
            """ + filtro.sql() + """
            ORDER BY T.FECHA DESC, T.ID_TRANSACCION DESC
            OFFSET ? ROWS FETCH NEXT ? ROWS ONLY
            """;

        List<Object> parametros = new ArrayList<>(filtro.parametros());
        parametros.add((long) pagina * tamanio);
        parametros.add(tamanio);

        return jdbcTemplate.query(
                sql, (rs, n) -> mapear(rs), parametros.toArray());
    }

    public int contarFiltradas(
            String busqueda,
            LocalDate fechaDesde,
            LocalDate fechaHasta,
            String estado) {

        FiltroSql filtro = construirFiltros(
                busqueda, fechaDesde, fechaHasta, estado);

        String sql = """
            SELECT COUNT(*)
            FROM COMB_OWNER.TRANSACCION_CARGA T
            JOIN COMB_OWNER.CONDUCTOR_VEHICULO CV
              ON T.ID_ASIGNACION = CV.ID_ASIGNACION
            JOIN COMB_OWNER.CONDUCTORES C
              ON CV.ID_CONDUCTOR = C.ID_CONDUCTOR
            JOIN COMB_OWNER.VEHICULO V
              ON CV.ID_VEHICULO = V.ID_VEHICULO
            WHERE 1 = 1
            """ + filtro.sql();

        return jdbcTemplate.queryForObject(
                sql, Integer.class, filtro.parametros().toArray());
    }

    // =====================================================
    // HISTORIAL DE TRANSACCIONES: LISTADO PAGINADO
    // =====================================================

    public List<TransaccionCarga> listarHistorialPaginado(
            String busqueda,
            LocalDate fechaDesde,
            LocalDate fechaHasta,
            String estado,
            Long idEstacion,
            Long idTipoCombustible,
            int pagina,
            int tamanio) {

        if (pagina < 0) pagina = 0;
        if (tamanio != 20 && tamanio != 50 && tamanio != 100) {
            tamanio = 20;
        }

        FiltroSql filtro = construirFiltrosHistorial(
                busqueda, fechaDesde, fechaHasta, estado,
                idEstacion, idTipoCombustible);

        String sql = SELECT_CARGAS + """
            WHERE 1 = 1
            """ + filtro.sql() + """
            ORDER BY T.FECHA DESC, T.ID_TRANSACCION DESC
            OFFSET ? ROWS FETCH NEXT ? ROWS ONLY
            """;

        List<Object> parametros = new ArrayList<>(filtro.parametros());
        parametros.add((long) pagina * tamanio);
        parametros.add(tamanio);

        return jdbcTemplate.query(
                sql, (rs, n) -> mapear(rs), parametros.toArray());
    }

    // =====================================================
    // HISTORIAL: CONTAR RESULTADOS FILTRADOS
    // =====================================================

    public int contarHistorialFiltradas(
            String busqueda,
            LocalDate fechaDesde,
            LocalDate fechaHasta,
            String estado,
            Long idEstacion,
            Long idTipoCombustible) {

        FiltroSql filtro = construirFiltrosHistorial(
                busqueda, fechaDesde, fechaHasta, estado,
                idEstacion, idTipoCombustible);

        String sql = """
            SELECT COUNT(*)
            FROM COMB_OWNER.TRANSACCION_CARGA T
            JOIN COMB_OWNER.CONDUCTOR_VEHICULO CV
              ON T.ID_ASIGNACION = CV.ID_ASIGNACION
            JOIN COMB_OWNER.CONDUCTORES C
              ON CV.ID_CONDUCTOR = C.ID_CONDUCTOR
            JOIN COMB_OWNER.VEHICULO V
              ON CV.ID_VEHICULO = V.ID_VEHICULO
            WHERE 1 = 1
            """ + filtro.sql();

        return jdbcTemplate.queryForObject(
                sql, Integer.class, filtro.parametros().toArray());
    }

    // =====================================================
    // LISTAR ÚLTIMAS 100 CARGAS
    // =====================================================

    public List<TransaccionCarga> listarTodos() {

        String sql = SELECT_CARGAS + """
            ORDER BY T.FECHA DESC, T.ID_TRANSACCION DESC
            FETCH FIRST 100 ROWS ONLY
            """;

        return jdbcTemplate.query(sql, (rs, n) -> mapear(rs));
    }

    // =====================================================
    // LISTAR CARGAS POR ESTADO
    // =====================================================

    public List<TransaccionCarga> listarPorEstado(String estado) {

        String sql = SELECT_CARGAS + """
            WHERE T.ESTADO_VALIDACION = ?
            ORDER BY T.FECHA DESC, T.ID_TRANSACCION DESC
            FETCH FIRST 100 ROWS ONLY
            """;

        return jdbcTemplate.query(
                sql, (rs, n) -> mapear(rs), estado);
    }

    // =====================================================
    // BUSCAR CARGA POR ID
    // =====================================================

    public Optional<TransaccionCarga> buscarPorId(Long id) {

        String sql = SELECT_CARGAS + """
            WHERE T.ID_TRANSACCION = ?
            """;

        List<TransaccionCarga> resultado = jdbcTemplate.query(
                sql, (rs, n) -> mapear(rs), id);

        return resultado.stream().findFirst();
    }

    
    // =====================================================
    // LISTAR ASIGNACIONES VIGENTES
    // =====================================================

   
public List<AsignacionDisponible> listarAsignaciones() {

    String sql = """
        SELECT CV.ID_ASIGNACION,
               V.ID_VEHICULO,
               C.NOMBRE_COMPLETO AS CONDUCTOR,
               V.PLACA,
               V.ID_TIPO_COMBUSTIBLE,
               TC.NOMBRE AS COMBUSTIBLE,
               TC.UNIDAD_MEDIDA,
               V.CAPACIDAD_TANQUE,
               G.ID_GRUPO,
               G.NOMBRE_GRUPO,
               CFG.CUPO_CANTIDAD,
               CFG.SUBVENCION_ACTIVA

        FROM COMB_OWNER.CONDUCTOR_VEHICULO CV

        JOIN COMB_OWNER.CONDUCTORES C
          ON CV.ID_CONDUCTOR = C.ID_CONDUCTOR

        JOIN COMB_OWNER.VEHICULO V
          ON CV.ID_VEHICULO = V.ID_VEHICULO

        JOIN COMB_OWNER.CATEGORIA_VEHICULO CAT
          ON CAT.ID_CATEGORIA = V.ID_CATEGORIA

        JOIN COMB_OWNER.GRUPO_CATEGORIA G
          ON G.ID_GRUPO = CAT.ID_GRUPO

        JOIN COMB_OWNER.TIPO_COMBUSTIBLE TC
          ON TC.ID_TIPO_COMBUSTIBLE = V.ID_TIPO_COMBUSTIBLE

        LEFT JOIN COMB_OWNER.CONFIGURACION_CUPO CFG
          ON CFG.ID_GRUPO = G.ID_GRUPO
         AND CFG.ID_TIPO_COMBUSTIBLE = V.ID_TIPO_COMBUSTIBLE
         AND CFG.MODALIDAD = 'MENSUAL'
         AND CFG.ESTADO = 'A'

        WHERE UPPER(CV.ESTADO_PERMISO) = 'VIGENTE'
          AND UPPER(C.ESTADO) = 'ACTIVO'
          AND UPPER(V.ESTADO) = 'ACTIVO'
          AND CV.FECHA_ASIGNACION <= SYSDATE
          AND (
              CV.FECHA_FIN IS NULL
              OR CV.FECHA_FIN >= TRUNC(SYSDATE)
          )

        ORDER BY C.NOMBRE_COMPLETO
        """;

    return jdbcTemplate.query(sql, (rs, n) -> {

        AsignacionDisponible a = new AsignacionDisponible();

        a.setIdAsignacion(rs.getLong("ID_ASIGNACION"));
        a.setIdVehiculo(rs.getLong("ID_VEHICULO"));
        a.setConductor(rs.getString("CONDUCTOR"));
        a.setPlaca(rs.getString("PLACA"));

        a.setIdTipoCombustible(
                rs.getLong("ID_TIPO_COMBUSTIBLE"));

        a.setCombustible(rs.getString("COMBUSTIBLE"));
        a.setUnidadMedida(rs.getString("UNIDAD_MEDIDA"));

        a.setCapacidadTanque(
                rs.getBigDecimal("CAPACIDAD_TANQUE"));

        a.setIdGrupo(rs.getLong("ID_GRUPO"));
        a.setNombreGrupo(rs.getString("NOMBRE_GRUPO"));

        a.setCupoConfigurado(
                rs.getBigDecimal("CUPO_CANTIDAD"));

        a.setSubvencionActiva(
                rs.getString("SUBVENCION_ACTIVA"));

        return a;
    });
}

    
    // =====================================================
    // OBTENER CUPO MENSUAL ASIGNADO AL VEHICULO
    // =====================================================

    public BigDecimal obtenerCupoMensual(Long idVehiculo) {

        String sql = """
            SELECT CUPO_DISPONIBLE_LITROS
            FROM COMB_OWNER.CUPO
            WHERE ID_VEHICULO = ?
            """;

        List<BigDecimal> resultado = jdbcTemplate.query(
                sql,
                (rs, n) -> rs.getBigDecimal("CUPO_DISPONIBLE_LITROS"),
                idVehiculo
        );

        if (resultado.isEmpty()) {
            throw new IllegalArgumentException(
                    "El vehículo no tiene un cupo mensual asignado."
            );
        }

        return resultado.get(0);
    }

    
    // =====================================================
    // OBTENER VOLUMEN VALIDO ACUMULADO EN UN PERIODO
    // =====================================================

    public BigDecimal obtenerAcumuladoHoras(
            Long idVehiculo,
            Integer periodoHoras) {

        String sql = """
            SELECT NVL(SUM(T.LITROS_CARGADOS), 0)
            FROM COMB_OWNER.TRANSACCION_CARGA T
            JOIN COMB_OWNER.CONDUCTOR_VEHICULO CV
              ON T.ID_ASIGNACION = CV.ID_ASIGNACION
            WHERE CV.ID_VEHICULO = ?
              AND T.ESTADO_VALIDACION = 'VALIDA'
              AND T.FECHA >= SYSDATE - (? / 24)
              AND T.FECHA <= SYSDATE
            """;

        return jdbcTemplate.queryForObject(
                sql,
                BigDecimal.class,
                idVehiculo,
                periodoHoras
        );
    }

    // =====================================================
    // CONTAR CARGAS VALIDAS EN UN PERIODO
    // =====================================================

    public int contarCargasValidasHoras(
            Long idVehiculo,
            Integer periodoHoras) {

        String sql = """
            SELECT COUNT(*)
            FROM COMB_OWNER.TRANSACCION_CARGA T
            JOIN COMB_OWNER.CONDUCTOR_VEHICULO CV
              ON T.ID_ASIGNACION = CV.ID_ASIGNACION
            WHERE CV.ID_VEHICULO = ?
              AND T.ESTADO_VALIDACION = 'VALIDA'
              AND T.FECHA >= SYSDATE - (? / 24)
              AND T.FECHA <= SYSDATE
            """;

        Integer cantidad = jdbcTemplate.queryForObject(
                sql,
                Integer.class,
                idVehiculo,
                periodoHoras
        );

        return cantidad == null ? 0 : cantidad;
    }

    
    // =====================================================
    // OBTENER CONSUMO MENSUAL VALIDO DEL VEHICULO
    // =====================================================

    public BigDecimal obtenerConsumoMensualValido(Long idVehiculo) {

        String sql = """
            SELECT NVL(SUM(T.LITROS_CARGADOS), 0)
            FROM COMB_OWNER.TRANSACCION_CARGA T
            JOIN COMB_OWNER.CONDUCTOR_VEHICULO CV
              ON T.ID_ASIGNACION = CV.ID_ASIGNACION
            WHERE CV.ID_VEHICULO = ?
              AND T.ESTADO_VALIDACION = 'VALIDA'
              AND T.FECHA >= TRUNC(SYSDATE, 'MM')
              AND T.FECHA < ADD_MONTHS(TRUNC(SYSDATE, 'MM'), 1)
            """;

        return jdbcTemplate.queryForObject(
                sql,
                BigDecimal.class,
                idVehiculo
        );
    }

    // =====================================================
    // LISTAR ESTACIONES ACTIVAS
    // =====================================================

    public List<EstacionServicio> listarEstaciones() {

        String sql = """
            SELECT ID_ESTACION,
                   CODIGO_ANH,
                   NOMBRE,
                   DEPARTAMENTO,
                   LOCALIDAD
            FROM COMB_OWNER.ESTACION_SERVICIO
            WHERE UPPER(ESTADO) = 'ACTIVO'
            ORDER BY NOMBRE
            """;

        return jdbcTemplate.query(sql, (rs, n) -> {
            EstacionServicio e = new EstacionServicio();

            e.setIdEstacion(rs.getLong("ID_ESTACION"));
            e.setCodigoAnh(rs.getString("CODIGO_ANH"));
            e.setNombre(rs.getString("NOMBRE"));
            e.setDepartamento(rs.getString("DEPARTAMENTO"));
            e.setLocalidad(rs.getString("LOCALIDAD"));

            return e;
        });
    }
    // =====================================================
// LISTAR TIPOS DE COMBUSTIBLE
// =====================================================

public List<TipoCombustible> listarTiposCombustible() {

    String sql = """
        SELECT ID_TIPO_COMBUSTIBLE,
               NOMBRE,
               UNIDAD_MEDIDA
        FROM COMB_OWNER.TIPO_COMBUSTIBLE
        ORDER BY NOMBRE
        """;

    return jdbcTemplate.query(sql, (rs, n) -> {

        TipoCombustible t = new TipoCombustible();

        t.setIdTipoCombustible(
                rs.getLong("ID_TIPO_COMBUSTIBLE"));

        t.setNombre(rs.getString("NOMBRE"));

        t.setUnidadMedida(rs.getString("UNIDAD_MEDIDA"));

        return t;
    });
}

    // =====================================================
    // LISTAR INVENTARIO DEL DÍA POR ESTACIÓN
    // =====================================================

    public List<InventarioDisponible> listarInventarioHoy(
            Long estacion) {

        String sql = """
            SELECT I.ID_ESTACION,
                   I.ID_TIPO_COMBUSTIBLE,
                   TC.NOMBRE AS COMBUSTIBLE,
                   TC.UNIDAD_MEDIDA,
                   I.SALDO
            FROM COMB_OWNER.INVENTARIO_ESTACION I
            JOIN COMB_OWNER.TIPO_COMBUSTIBLE TC
              ON I.ID_TIPO_COMBUSTIBLE =
                 TC.ID_TIPO_COMBUSTIBLE
            WHERE I.ID_ESTACION = ?
              AND TRUNC(I.FECHA) = TRUNC(SYSDATE)
            ORDER BY TC.NOMBRE
            """;

        return jdbcTemplate.query(sql, (rs, n) -> {
            InventarioDisponible i = new InventarioDisponible();

            i.setIdEstacion(rs.getLong("ID_ESTACION"));
            i.setIdTipoCombustible(
                    rs.getLong("ID_TIPO_COMBUSTIBLE"));
            i.setCombustible(rs.getString("COMBUSTIBLE"));
            i.setUnidadMedida(rs.getString("UNIDAD_MEDIDA"));
            i.setSaldo(rs.getBigDecimal("SALDO"));

            return i;
        }, estacion);
    }

    // =====================================================
    // OBTENER PRECIO VIGENTE POR TIPO DE COMBUSTIBLE Y TARIFA
    // =====================================================

    public BigDecimal obtenerPrecioLitro(
            Long idTipoCombustible,
            String tipoPrecio) {

        String sql = """
            SELECT PRECIO_LITRO
            FROM COMB_OWNER.PRECIO_COMBUSTIBLE
            WHERE ID_TIPO_COMBUSTIBLE = ?
              AND UPPER(TIPO_PRECIO) = UPPER(?)
              AND VIGENTE_DESDE <= SYSDATE
              AND (VIGENTE_HASTA IS NULL OR VIGENTE_HASTA >= TRUNC(SYSDATE))
            ORDER BY VIGENTE_DESDE DESC
            FETCH FIRST 1 ROWS ONLY
            """;

        List<BigDecimal> resultado = jdbcTemplate.query(
                sql,
                (rs, n) -> rs.getBigDecimal("PRECIO_LITRO"),
                idTipoCombustible,
                tipoPrecio
        );

        if (resultado.isEmpty()) {
            throw new IllegalArgumentException(
                    "No existe un precio vigente de tipo " + tipoPrecio
                    + " para el combustible seleccionado."
            );
        }

        return resultado.get(0);
    }

    // =====================================================
    // OBTENER SALDO DE INVENTARIO
    // =====================================================

    public BigDecimal obtenerSaldo(
            Long estacion,
            Long combustible) {

        String sql = """
            SELECT SALDO
            FROM COMB_OWNER.INVENTARIO_ESTACION
            WHERE ID_ESTACION = ?
              AND ID_TIPO_COMBUSTIBLE = ?
              AND TRUNC(FECHA) = TRUNC(SYSDATE)
            """;

        List<BigDecimal> resultado = jdbcTemplate.query(
                sql,
                (rs, n) -> rs.getBigDecimal("SALDO"),
                estacion,
                combustible);

        return resultado.isEmpty() ? null : resultado.get(0);
    }

    // =====================================================
    // REGISTRAR NUEVA CARGA
    // =====================================================

    public void guardar(TransaccionCarga t) {

        String sql = """
            INSERT INTO COMB_OWNER.TRANSACCION_CARGA
            (
                ID_ASIGNACION,
                ID_ESTACION,
                ID_TIPO_COMBUSTIBLE,
                FECHA,
                LITROS_CARGADOS,
                MONTO_TOTAL,
                ESTADO_VALIDACION,
                OBSERVACION
            )
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;

        KeyHolder holder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            var ps = connection.prepareStatement(
                    sql, new String[]{"ID_TRANSACCION"});

            ps.setLong(1, t.getIdAsignacion());
            ps.setLong(2, t.getIdEstacion());
            ps.setLong(3, t.getIdTipoCombustible());
            ps.setTimestamp(4, Timestamp.valueOf(t.getFecha()));
            ps.setBigDecimal(5, t.getLitrosCargados());

            if (t.getMontoTotal() == null) {
                ps.setNull(6, Types.NUMERIC);
            } else {
                ps.setBigDecimal(6, t.getMontoTotal());
            }

            ps.setString(7, t.getEstadoValidacion());
            ps.setString(8, t.getObservacion());

            return ps;
        }, holder);

        if (holder.getKey() == null) {
            throw new IllegalStateException(
                    "Oracle no devolvió el ID de la carga registrada.");
        }
    }

    // =====================================================
// CAMBIAR ESTADO Y MONTO DE UNA CARGA
// =====================================================

public void cambiarEstado(
        Long id,
        String estado,
        String observacion,
        BigDecimal montoTotal) {

    String sql = """
        UPDATE COMB_OWNER.TRANSACCION_CARGA
        SET ESTADO_VALIDACION = ?,
            OBSERVACION = ?,
            MONTO_TOTAL = ?
        WHERE ID_TRANSACCION = ?
        """;

    int filas = jdbcTemplate.update(
            sql,
            estado,
            observacion,
            montoTotal,
            id
    );

    if (filas == 0) {
        throw new IllegalArgumentException(
                "No se encontró la carga."
        );
    }
}

    // =====================================================
    // CONTAR TODAS LAS CARGAS
    // =====================================================

    public int contarTotal() {

        String sql = """
            SELECT COUNT(*)
            FROM COMB_OWNER.TRANSACCION_CARGA
            """;

        return jdbcTemplate.queryForObject(sql, Integer.class);
    }

    // =====================================================
    // CONTAR CARGAS POR ESTADO
    // =====================================================

    public int contarEstado(String estado) {

        String sql = """
            SELECT COUNT(*)
            FROM COMB_OWNER.TRANSACCION_CARGA
            WHERE ESTADO_VALIDACION = ?
            """;

        return jdbcTemplate.queryForObject(
                sql, Integer.class, estado);
    }
}
