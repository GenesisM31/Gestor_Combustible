
package com.gestorcombustible.service;
import com.gestorcombustible.repository.ReglaLimiteRepository;
import com.gestorcombustible.model.*;
import com.gestorcombustible.repository.CargaRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CargaService {

  private final CargaRepository repository;
private final ReglaLimiteRepository reglaRepository;

public CargaService(
        CargaRepository repository,
        ReglaLimiteRepository reglaRepository) {

    this.repository = repository;
    this.reglaRepository = reglaRepository;
}

    // =====================================================
    // GESTIÓN DE CARGAS: LISTAR CON FILTROS Y PAGINACIÓN
    // =====================================================

    public List<TransaccionCarga> listarPaginado(
            String busqueda,
            LocalDate fechaDesde,
            LocalDate fechaHasta,
            String estado,
            int pagina,
            int tamanio) {

        validarFiltros(fechaDesde, fechaHasta);

        if (pagina < 0) {
            pagina = 0;
        }

        if (tamanio != 20 && tamanio != 50 && tamanio != 100) {
            tamanio = 20;
        }

        return repository.listarPaginado(
                busqueda,
                fechaDesde,
                fechaHasta,
                estado,
                pagina,
                tamanio
        );
    }

    // =====================================================
    // GESTIÓN DE CARGAS: CONTAR RESULTADOS
    // =====================================================

    public int contarFiltradas(
            String busqueda,
            LocalDate fechaDesde,
            LocalDate fechaHasta,
            String estado) {

        validarFiltros(fechaDesde, fechaHasta);

        return repository.contarFiltradas(
                busqueda,
                fechaDesde,
                fechaHasta,
                estado
        );
    }

    // =====================================================
    // HISTORIAL: LISTAR TRANSACCIONES PAGINADAS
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

        validarFiltros(fechaDesde, fechaHasta);

        if (pagina < 0) {
            pagina = 0;
        }

        if (tamanio != 20 && tamanio != 50 && tamanio != 100) {
            tamanio = 20;
        }

        validarIdentificador(idEstacion, "estación");
        validarIdentificador(idTipoCombustible, "combustible");

        return repository.listarHistorialPaginado(
                busqueda,
                fechaDesde,
                fechaHasta,
                estado,
                idEstacion,
                idTipoCombustible,
                pagina,
                tamanio
        );
    }

    // =====================================================
    // HISTORIAL: CONTAR TRANSACCIONES FILTRADAS
    // =====================================================

    public int contarHistorialFiltradas(
            String busqueda,
            LocalDate fechaDesde,
            LocalDate fechaHasta,
            String estado,
            Long idEstacion,
            Long idTipoCombustible) {

        validarFiltros(fechaDesde, fechaHasta);

        validarIdentificador(idEstacion, "estación");
        validarIdentificador(idTipoCombustible, "combustible");

        return repository.contarHistorialFiltradas(
                busqueda,
                fechaDesde,
                fechaHasta,
                estado,
                idEstacion,
                idTipoCombustible
        );
    }

    // =====================================================
    // VALIDAR IDENTIFICADORES OPCIONALES
    // =====================================================

    private void validarIdentificador(Long id, String campo) {

        if (id != null && id <= 0) {
            throw new IllegalArgumentException(
                    "El identificador de " + campo + " no es válido."
            );
        }
    }

    // =====================================================
    // VALIDAR FECHAS
    // =====================================================

    private void validarFiltros(
            LocalDate fechaDesde,
            LocalDate fechaHasta) {

        if (fechaDesde != null
                && fechaHasta != null
                && fechaDesde.isAfter(fechaHasta)) {

            throw new IllegalArgumentException(
                    "La fecha inicial no puede ser posterior "
                    + "a la fecha final."
            );
        }
    }

    // =====================================================
    // MÉTODOS ANTERIORES: COMPATIBILIDAD
    // =====================================================

    public List<TransaccionCarga> listarTodos() {
        return repository.listarTodos();
    }

    public List<TransaccionCarga> listarObservadas() {
        return repository.listarPorEstado("OBSERVADA");
    }

    public TransaccionCarga buscarPorId(Long id) {

        return repository.buscarPorId(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "No se encontró la carga " + id
                        )
                );
    }

    public List<AsignacionDisponible> listarAsignaciones() {
        return repository.listarAsignaciones();
    }

    public List<EstacionServicio> listarEstaciones() {
        return repository.listarEstaciones();
    }
    // =====================================================
// LISTAR TIPOS DE COMBUSTIBLE
// =====================================================

public List<TipoCombustible> listarTiposCombustible() {
    return repository.listarTiposCombustible();
}

    public List<InventarioDisponible> listarInventario(Long estacion) {
        return repository.listarInventarioHoy(estacion);
    }

    // =====================================================
    // CONTADORES GENERALES
    // =====================================================

    public int contarTotal() {
        return repository.contarTotal();
    }

    public int contarValidas() {
        return repository.contarEstado("VALIDA");
    }

    public int contarObservadas() {
        return repository.contarEstado("OBSERVADA");
    }

    public int contarRechazadas() {
        return repository.contarEstado("RECHAZADA");
    }
    
    // =====================================================
    // BUSCAR REGLA ACTIVA POR NOMBRE
    // =====================================================

    private ReglaLimite obtenerReglaActiva(String nombre) {

        return reglaRepository.listarTodas()
                .stream()
                .filter(r -> nombre.equalsIgnoreCase(
                        r.getNombreRegla()))
                .filter(r -> Integer.valueOf(1).equals(
                        r.getEstaActiva()))
                .findFirst()
                .orElse(null);
    }

    // =====================================================
    // VALIDAR REGLAS CONFIGURADAS EN ORACLE
    // =====================================================

    private String validarReglasConfiguradas(
            Long idVehiculo,
            BigDecimal capacidad,
            BigDecimal cantidadSolicitada) {

        // -------------------------------------------------
        // REGLA 1: CARGA MAYOR AL TANQUE
        // -------------------------------------------------

        ReglaLimite reglaTanque = obtenerReglaActiva(
                "CARGA_MAYOR_AL_TANQUE");

        if (reglaTanque != null) {

            BigDecimal limiteTanque = capacidad;

            // Si se configuró un volumen máximo menor,
            // se respeta el límite más restrictivo.
            if (reglaTanque.getVolumenMaxLitros() != null
                    && reglaTanque.getVolumenMaxLitros()
                            .compareTo(limiteTanque) < 0) {

                limiteTanque = reglaTanque.getVolumenMaxLitros();
            }

            if (cantidadSolicitada.compareTo(limiteTanque) > 0) {

                return "Carga rechazada: supera el volumen máximo "
                        + "permitido para el vehículo ("
                        + limiteTanque + " L).";
            }
        }

        // -------------------------------------------------
        // REGLA 2: ACUMULADO POR PERIODO
        // -------------------------------------------------

        ReglaLimite reglaAcumulado = obtenerReglaActiva(
                "ACUMULADO_24H_2X_TANQUE");

        if (reglaAcumulado != null) {

            Integer periodo = reglaAcumulado.getPeriodoHoras();

            if (periodo == null || periodo <= 0) {
                throw new IllegalStateException(
                        "La regla de acumulado está activa, "
                        + "pero no tiene un periodo válido configurado."
                );
            }

            // Obtener las cargas válidas anteriores.
            BigDecimal acumulado = repository.obtenerAcumuladoHoras(
                    idVehiculo,
                    periodo
            );

            BigDecimal totalSolicitado = acumulado.add(
                    cantidadSolicitada
            );

            // Por defecto se mantiene el límite original:
            // dos veces la capacidad del tanque.
            BigDecimal limiteAcumulado = capacidad.multiply(
                    new BigDecimal("2")
            );

            // Si el administrador configura un volumen máximo,
            // ese valor sustituye el límite calculado.
            if (reglaAcumulado.getVolumenMaxLitros() != null) {

                limiteAcumulado =
                        reglaAcumulado.getVolumenMaxLitros();
            }

            if (totalSolicitado.compareTo(limiteAcumulado) > 0) {

                return "Carga rechazada: el acumulado de las últimas "
                        + periodo + " horas supera el límite permitido ("
                        + limiteAcumulado + " L).";
            }

            // -------------------------------------------------
            // FRECUENCIA MÁXIMA DE CARGAS
            // -------------------------------------------------

            Integer frecuencia =
                    reglaAcumulado.getFrecuenciaCargaMax();

            if (frecuencia != null) {

                int cargasAnteriores =
                        repository.contarCargasValidasHoras(
                                idVehiculo,
                                periodo
                        );

                if (cargasAnteriores + 1 > frecuencia) {

                    return "Carga rechazada: se supera la frecuencia "
                            + "máxima de " + frecuencia
                            + " cargas en " + periodo + " horas.";
                }
            }
        }

        return null;
    }


    // =====================================================
    // REGISTRAR NUEVA CARGA
    // =====================================================

    @Transactional
    public void registrar(TransaccionCarga carga) {

        validarObligatorios(carga);
        carga.setFecha(LocalDateTime.now());

        // Buscar la asignación vigente seleccionada.
        AsignacionDisponible asignacion = repository.listarAsignaciones()
                .stream()
                .filter(a -> a.getIdAsignacion() != null
                        && a.getIdAsignacion().equals(carga.getIdAsignacion()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "La asignación seleccionada no está vigente."));

        // Verificar que el combustible corresponda a la asignación.
        if (!asignacion.getIdTipoCombustible().equals(
                carga.getIdTipoCombustible())) {
            throw new IllegalArgumentException(
                    "El combustible no corresponde al vehículo asignado.");
        }

        BigDecimal capacidad = asignacion.getCapacidadTanque();
        if (asignacion.getIdVehiculo() == null || capacidad == null
                || capacidad.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "No se pudo determinar la capacidad del tanque del vehículo.");
        }

        
        // =================================================
        // APLICAR REGLAS CONFIGURADAS EN ORACLE
        // =================================================

        String motivoRechazo = validarReglasConfiguradas(
                asignacion.getIdVehiculo(),
                capacidad,
                carga.getLitrosCargados()
        );

        // Si alguna regla está incumplida, guardar rechazada.
        if (motivoRechazo != null) {
            carga.setEstadoValidacion("RECHAZADA");
            carga.setObservacion(motivoRechazo);
            carga.setMontoTotal(BigDecimal.ZERO.setScale(2));
            repository.guardar(carga);
            return;
        }

        // Comprobar que la estación esté activa.
        boolean estacionActiva = repository.listarEstaciones()
                .stream()
                .anyMatch(e -> e.getIdEstacion().equals(carga.getIdEstacion()));

        if (!estacionActiva) {
            throw new IllegalArgumentException(
                    "La estación seleccionada no está activa.");
        }

        // Verificar inventario. El trigger de Oracle lo descontará al insertar VALIDA.
        BigDecimal saldo = repository.obtenerSaldo(
                carga.getIdEstacion(), carga.getIdTipoCombustible());

        if (saldo == null) {
            throw new IllegalArgumentException(
                    "No existe inventario para ese combustible en la estación seleccionada.");
        }
        if (saldo.compareTo(carga.getLitrosCargados()) < 0) {
            throw new IllegalArgumentException(
                    "Saldo insuficiente. Disponible: " + saldo + " L.");
        }

        // Calcular el importe usando CONFIGURACION_CUPO.
        BigDecimal montoTotal = calcularMonto(carga, asignacion);

        carga.setMontoTotal(montoTotal);
        carga.setEstadoValidacion("VALIDA");

        // No descontar inventario desde Java: lo hace TRG_CONTROL_INVENTARIO_CARGA.
        repository.guardar(carga);
    }

    // =====================================================
    // =====================================================
    // CALCULAR MONTO SEGÚN CONFIGURACIÓN DE CUPO
    // =====================================================

    private BigDecimal calcularMonto(
            TransaccionCarga carga,
            AsignacionDisponible asignacion) {

        BigDecimal cantidad = carga.getLitrosCargados();
        if (cantidad == null || cantidad.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "La cantidad cargada debe ser mayor que cero.");
        }

        String subvencion = asignacion.getSubvencionActiva();
        BigDecimal cupoConfigurado = asignacion.getCupoConfigurado();
        BigDecimal cantidadSubvencionada = BigDecimal.ZERO;

        if ("S".equalsIgnoreCase(subvencion)
                && cupoConfigurado != null
                && cupoConfigurado.compareTo(BigDecimal.ZERO) > 0) {

            BigDecimal consumoMensual =
                    repository.obtenerConsumoMensualValido(
                            asignacion.getIdVehiculo());

            if (consumoMensual == null) {
                consumoMensual = BigDecimal.ZERO;
            }

            BigDecimal cupoRestante = cupoConfigurado
                    .subtract(consumoMensual)
                    .max(BigDecimal.ZERO);

            cantidadSubvencionada = cantidad.min(cupoRestante);
        }

        BigDecimal cantidadInternacional =
                cantidad.subtract(cantidadSubvencionada);
        BigDecimal monto = BigDecimal.ZERO;

        if (cantidadSubvencionada.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal precioSubvencionado =
                    repository.obtenerPrecioLitro(
                            carga.getIdTipoCombustible(),
                            "SUBVENCIONADO");
            monto = monto.add(
                    cantidadSubvencionada.multiply(precioSubvencionado));
        }

        if (cantidadInternacional.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal precioInternacional =
                    repository.obtenerPrecioLitro(
                            carga.getIdTipoCombustible(),
                            "INTERNACIONAL");
            monto = monto.add(
                    cantidadInternacional.multiply(precioInternacional));
        }

        return monto.setScale(2, java.math.RoundingMode.HALF_UP);
    }

    // APROBAR CARGA
    // =====================================================

    @Transactional
    public void aprobar(Long id) {

        TransaccionCarga carga = buscarPorId(id);

        if (!"OBSERVADA".equalsIgnoreCase(
                carga.getEstadoValidacion())) {

            throw new IllegalArgumentException(
                    "Solo se pueden aprobar cargas observadas."
            );
        }

        if (carga.getFecha() == null
                || !carga.getFecha().toLocalDate()
                        .equals(LocalDate.now())) {

            throw new IllegalArgumentException(
                    "La carga no corresponde al inventario "
                    + "del día actual."
            );
        }

        BigDecimal saldo = repository.obtenerSaldo(
                carga.getIdEstacion(),
                carga.getIdTipoCombustible()
        );

        if (saldo == null
                || saldo.compareTo(carga.getLitrosCargados()) < 0) {

            throw new IllegalArgumentException(
                    "No existe saldo suficiente para aprobar esta carga."
            );
        }

        AsignacionDisponible asignacion = repository.listarAsignaciones()
                .stream()
                .filter(a -> a.getIdAsignacion() != null
                        && a.getIdAsignacion().equals(carga.getIdAsignacion()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "La asignación del vehículo ya no está vigente."));

        // Recalcular con el cupo disponible al momento de aprobar.
        BigDecimal nuevoMonto = calcularMonto(carga, asignacion);

        // El trigger de Oracle descuenta inventario al cambiar a VALIDA.
        repository.cambiarEstado(
                id,
                "VALIDA",
                carga.getObservacion(),
                nuevoMonto
        );
    }

    // =====================================================
// RECHAZAR CARGA
// =====================================================

@Transactional
public void rechazar(Long id, String motivo) {

    if (motivo == null || motivo.trim().isEmpty()) {
        throw new IllegalArgumentException(
                "Debes indicar el motivo del rechazo."
        );
    }

    TransaccionCarga carga = buscarPorId(id);

    if (!"OBSERVADA".equalsIgnoreCase(
            carga.getEstadoValidacion())) {

        throw new IllegalArgumentException(
                "Solo se pueden rechazar cargas observadas."
        );
    }

    repository.cambiarEstado(
            id,
            "RECHAZADA",
            motivo.trim(),
            carga.getMontoTotal()
    );
}

    // =====================================================
    // VALIDAR CAMPOS OBLIGATORIOS
    // =====================================================

    private void validarObligatorios(TransaccionCarga c){

        if (c == null) {
            throw new IllegalArgumentException(
                    "Los datos de la carga son obligatorios."
            );
        }

        if (c.getIdAsignacion() == null
                || c.getIdAsignacion() <= 0
                || c.getIdEstacion() == null
                || c.getIdEstacion() <= 0
                || c.getIdTipoCombustible() == null
                || c.getIdTipoCombustible() <= 0) {

            throw new IllegalArgumentException(
                    "Debes seleccionar conductor, vehículo, estación "
                    + "y combustible."
            );
        }

        if (c.getLitrosCargados() == null
                || c.getLitrosCargados()
                        .compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Los litros cargados deben ser mayores que cero."
            );
        }

        if (c.getMontoTotal() != null
                && c.getMontoTotal()
                        .compareTo(BigDecimal.ZERO) < 0) {

            throw new IllegalArgumentException(
                    "El monto no puede ser negativo."
            );
        }
    }
}
