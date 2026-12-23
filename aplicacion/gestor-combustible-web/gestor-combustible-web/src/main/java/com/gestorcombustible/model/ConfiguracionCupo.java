
package com.gestorcombustible.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class ConfiguracionCupo {

    private Long idConfiguracion;
    private Long idGrupo;
    private String nombreGrupo;

    private Long idTipoCombustible;
    private String nombreCombustible;
    private String unidadMedida;

    private BigDecimal cupoCantidad;
    private String modalidad;

    private LocalDate fechaInicio;
    private LocalDate fechaFin;

    private String estado;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;

    private String subvencionActiva;

    public ConfiguracionCupo() {
    }

    public Long getIdConfiguracion() {
        return idConfiguracion;
    }

    public void setIdConfiguracion(Long idConfiguracion) {
        this.idConfiguracion = idConfiguracion;
    }

    public Long getIdGrupo() {
        return idGrupo;
    }

    public void setIdGrupo(Long idGrupo) {
        this.idGrupo = idGrupo;
    }

    public String getNombreGrupo() {
        return nombreGrupo;
    }

    public void setNombreGrupo(String nombreGrupo) {
        this.nombreGrupo = nombreGrupo;
    }

    public Long getIdTipoCombustible() {
        return idTipoCombustible;
    }

    public void setIdTipoCombustible(Long idTipoCombustible) {
        this.idTipoCombustible = idTipoCombustible;
    }

    public String getNombreCombustible() {
        return nombreCombustible;
    }

    public void setNombreCombustible(String nombreCombustible) {
        this.nombreCombustible = nombreCombustible;
    }

    public String getUnidadMedida() {
        return unidadMedida;
    }

    public void setUnidadMedida(String unidadMedida) {
        this.unidadMedida = unidadMedida;
    }

    public BigDecimal getCupoCantidad() {
        return cupoCantidad;
    }

    public void setCupoCantidad(BigDecimal cupoCantidad) {
        this.cupoCantidad = cupoCantidad;
    }

    public String getModalidad() {
        return modalidad;
    }

    public void setModalidad(String modalidad) {
        this.modalidad = modalidad;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public LocalDate getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(LocalDate fechaFin) {
        this.fechaFin = fechaFin;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public LocalDateTime getFechaActualizacion() {
        return fechaActualizacion;
    }

    public void setFechaActualizacion(LocalDateTime fechaActualizacion) {
        this.fechaActualizacion = fechaActualizacion;
    }

    public String getSubvencionActiva() {
        return subvencionActiva;
    }

    public void setSubvencionActiva(String subvencionActiva) {
        this.subvencionActiva = subvencionActiva;
    }
}
