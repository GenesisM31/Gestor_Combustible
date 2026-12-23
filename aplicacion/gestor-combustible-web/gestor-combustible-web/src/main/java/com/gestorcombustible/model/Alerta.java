package com.gestorcombustible.model;

import java.time.LocalDateTime;

public class Alerta {

    private Long idAlerta;
    private Long idIncumplimiento;
    private String tipoAlerta;
    private LocalDateTime fecha;
    private String descripcion;
    private String nivel;
    private String estadoAtencion;
    private LocalDateTime fechaAtencion;

    private String estadoIncumplimiento;
    private String descripcionIncumplimiento;
    private String nombreRegla;

    public Alerta() {
    }

    public Long getIdAlerta() {
        return idAlerta;
    }

    public void setIdAlerta(Long idAlerta) {
        this.idAlerta = idAlerta;
    }

    public Long getIdIncumplimiento() {
        return idIncumplimiento;
    }

    public void setIdIncumplimiento(Long idIncumplimiento) {
        this.idIncumplimiento = idIncumplimiento;
    }

    public String getTipoAlerta() {
        return tipoAlerta;
    }

    public void setTipoAlerta(String tipoAlerta) {
        this.tipoAlerta = tipoAlerta;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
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

    public LocalDateTime getFechaAtencion() {
        return fechaAtencion;
    }

    public void setFechaAtencion(LocalDateTime fechaAtencion) {
        this.fechaAtencion = fechaAtencion;
    }

    public String getEstadoIncumplimiento() {
        return estadoIncumplimiento;
    }

    public void setEstadoIncumplimiento(String estadoIncumplimiento) {
        this.estadoIncumplimiento = estadoIncumplimiento;
    }

    public String getDescripcionIncumplimiento() {
        return descripcionIncumplimiento;
    }

    public void setDescripcionIncumplimiento(
            String descripcionIncumplimiento) {
        this.descripcionIncumplimiento = descripcionIncumplimiento;
    }

    public String getNombreRegla() {
        return nombreRegla;
    }

    public void setNombreRegla(String nombreRegla) {
        this.nombreRegla = nombreRegla;
    }
}
