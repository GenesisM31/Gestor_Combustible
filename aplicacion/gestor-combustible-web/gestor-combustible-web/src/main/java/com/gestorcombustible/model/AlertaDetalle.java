
package com.gestorcombustible.model;

import java.time.LocalDateTime;

public class AlertaDetalle {

    // INFORMACIÓN DE LA ALERTA
    private Long idAlerta;
    private String tipoAlerta;
    private LocalDateTime fechaAlerta;
    private String nivel;
    private String estadoAtencion;
    private String descripcionAlerta;

    // INFORMACIÓN DEL INCUMPLIMIENTO
    private Long idIncumplimiento;
    private String descripcionIncumplimiento;
    private String estadoIncumplimiento;

    // INFORMACIÓN DE LA REGLA
    private String nombreRegla;
    private String descripcionRegla;

    // INFORMACIÓN DE LA TRANSACCIÓN
    private Long idTransaccion;
    private LocalDateTime fechaCarga;
    private Double litrosCargados;
    private Double montoTotal;
    private String estadoValidacion;

    // INFORMACIÓN DEL VEHÍCULO
    private String placa;
    private String marca;
    private String modelo;
    private Double capacidadTanque;

    // INFORMACIÓN DEL CONDUCTOR
    private Long idConductor;
    private String ciDni;
    private String nombreCompleto;

    // INFORMACIÓN DE LA ESTACIÓN
    private String estacion;
    private String departamento;
    private String localidad;

    public AlertaDetalle() {
    }

    public Long getIdAlerta() {
        return idAlerta;
    }

    public void setIdAlerta(Long idAlerta) {
        this.idAlerta = idAlerta;
    }

    public String getTipoAlerta() {
        return tipoAlerta;
    }

    public void setTipoAlerta(String tipoAlerta) {
        this.tipoAlerta = tipoAlerta;
    }

    public LocalDateTime getFechaAlerta() {
        return fechaAlerta;
    }

    public void setFechaAlerta(LocalDateTime fechaAlerta) {
        this.fechaAlerta = fechaAlerta;
    }

    public String getNivel() {
        return nivel;
    }

    public void setNivel(String nivel) {
        this.nivel = nivel;
    }

    public String getEstadoAtencion() {
        return estadoAtencion;
    }

    public void setEstadoAtencion(String estadoAtencion) {
        this.estadoAtencion = estadoAtencion;
    }

    public String getDescripcionAlerta() {
        return descripcionAlerta;
    }

    public void setDescripcionAlerta(String descripcionAlerta) {
        this.descripcionAlerta = descripcionAlerta;
    }

    public Long getIdIncumplimiento() {
        return idIncumplimiento;
    }

    public void setIdIncumplimiento(Long idIncumplimiento) {
        this.idIncumplimiento = idIncumplimiento;
    }

    public String getDescripcionIncumplimiento() {
        return descripcionIncumplimiento;
    }

    public void setDescripcionIncumplimiento(String descripcionIncumplimiento) {
        this.descripcionIncumplimiento = descripcionIncumplimiento;
    }

    public String getEstadoIncumplimiento() {
        return estadoIncumplimiento;
    }

    public void setEstadoIncumplimiento(String estadoIncumplimiento) {
        this.estadoIncumplimiento = estadoIncumplimiento;
    }

    public String getNombreRegla() {
        return nombreRegla;
    }

    public void setNombreRegla(String nombreRegla) {
        this.nombreRegla = nombreRegla;
    }

    public String getDescripcionRegla() {
        return descripcionRegla;
    }

    public void setDescripcionRegla(String descripcionRegla) {
        this.descripcionRegla = descripcionRegla;
    }

    public Long getIdTransaccion() {
        return idTransaccion;
    }

    public void setIdTransaccion(Long idTransaccion) {
        this.idTransaccion = idTransaccion;
    }

    public LocalDateTime getFechaCarga() {
        return fechaCarga;
    }

    public void setFechaCarga(LocalDateTime fechaCarga) {
        this.fechaCarga = fechaCarga;
    }

    public Double getLitrosCargados() {
        return litrosCargados;
    }

    public void setLitrosCargados(Double litrosCargados) {
        this.litrosCargados = litrosCargados;
    }

    public Double getMontoTotal() {
        return montoTotal;
    }

    public void setMontoTotal(Double montoTotal) {
        this.montoTotal = montoTotal;
    }

    public String getEstadoValidacion() {
        return estadoValidacion;
    }

    public void setEstadoValidacion(String estadoValidacion) {
        this.estadoValidacion = estadoValidacion;
    }

    public String getPlaca() {
        return placa;
    }

    public void setPlaca(String placa) {
        this.placa = placa;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public Double getCapacidadTanque() {
        return capacidadTanque;
    }

    public void setCapacidadTanque(Double capacidadTanque) {
        this.capacidadTanque = capacidadTanque;
    }

    public Long getIdConductor() {
        return idConductor;
    }

    public void setIdConductor(Long idConductor) {
        this.idConductor = idConductor;
    }

    public String getCiDni() {
        return ciDni;
    }

    public void setCiDni(String ciDni) {
        this.ciDni = ciDni;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    public String getEstacion() {
        return estacion;
    }

    public void setEstacion(String estacion) {
        this.estacion = estacion;
    }

    public String getDepartamento() {
        return departamento;
    }

    public void setDepartamento(String departamento) {
        this.departamento = departamento;
    }

    public String getLocalidad() {
        return localidad;
    }

    public void setLocalidad(String localidad) {
        this.localidad = localidad;
    }
}
