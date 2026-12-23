package com.gestorcombustible.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class TransaccionCarga {

    private Long idTransaccion;
    private Long idAsignacion;
    private Long idEstacion;
    private Long idTipoCombustible;
    private LocalDateTime fecha;
    private BigDecimal litrosCargados;
    private BigDecimal montoTotal;
    private String estadoValidacion;
    private String observacion;

    private String conductor;
    private String placa;
    private String estacion;
    private String combustible;

    public Long getIdTransaccion() { return idTransaccion; }
    public void setIdTransaccion(Long id) { this.idTransaccion = id; }

    public Long getIdAsignacion() { return idAsignacion; }
    public void setIdAsignacion(Long id) { this.idAsignacion = id; }

    public Long getIdEstacion() { return idEstacion; }
    public void setIdEstacion(Long id) { this.idEstacion = id; }

    public Long getIdTipoCombustible() { return idTipoCombustible; }
    public void setIdTipoCombustible(Long id) { this.idTipoCombustible = id; }

    public LocalDateTime getFecha() { return fecha; }
    public void setFecha(LocalDateTime fecha) { this.fecha = fecha; }

    public BigDecimal getLitrosCargados() { return litrosCargados; }
    public void setLitrosCargados(BigDecimal litros) { this.litrosCargados = litros; }

    public BigDecimal getMontoTotal() { return montoTotal; }
    public void setMontoTotal(BigDecimal monto) { this.montoTotal = monto; }

    public String getEstadoValidacion() { return estadoValidacion; }
    public void setEstadoValidacion(String estado) { this.estadoValidacion = estado; }

    public String getObservacion() { return observacion; }
    public void setObservacion(String observacion) { this.observacion = observacion; }

    public String getConductor() { return conductor; }
    public void setConductor(String conductor) { this.conductor = conductor; }

    public String getPlaca() { return placa; }
    public void setPlaca(String placa) { this.placa = placa; }

    public String getEstacion() { return estacion; }
    public void setEstacion(String estacion) { this.estacion = estacion; }

    public String getCombustible() { return combustible; }
    public void setCombustible(String combustible) { this.combustible = combustible; }
}