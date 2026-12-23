
package com.gestorcombustible.model;

import java.math.BigDecimal;

public class AsignacionDisponible {

    private Long idAsignacion;
    private Long idVehiculo;
    private String conductor;
    private String placa;

    private Long idTipoCombustible;
    private String combustible;
    private String unidadMedida;

    private BigDecimal capacidadTanque;

    // Configuración del cupo
    private Long idGrupo;
    private String nombreGrupo;
    private BigDecimal cupoConfigurado;
    private String subvencionActiva;

    public Long getIdAsignacion() {
        return idAsignacion;
    }

    public void setIdAsignacion(Long idAsignacion) {
        this.idAsignacion = idAsignacion;
    }

    public Long getIdVehiculo() {
        return idVehiculo;
    }

    public void setIdVehiculo(Long idVehiculo) {
        this.idVehiculo = idVehiculo;
    }

    public String getConductor() {
        return conductor;
    }

    public void setConductor(String conductor) {
        this.conductor = conductor;
    }

    public String getPlaca() {
        return placa;
    }

    public void setPlaca(String placa) {
        this.placa = placa;
    }

    public Long getIdTipoCombustible() {
        return idTipoCombustible;
    }

    public void setIdTipoCombustible(Long idTipoCombustible) {
        this.idTipoCombustible = idTipoCombustible;
    }

    public String getCombustible() {
        return combustible;
    }

    public void setCombustible(String combustible) {
        this.combustible = combustible;
    }

    public String getUnidadMedida() {
        return unidadMedida;
    }

    public void setUnidadMedida(String unidadMedida) {
        this.unidadMedida = unidadMedida;
    }

    public BigDecimal getCapacidadTanque() {
        return capacidadTanque;
    }

    public void setCapacidadTanque(BigDecimal capacidadTanque) {
        this.capacidadTanque = capacidadTanque;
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

    public BigDecimal getCupoConfigurado() {
        return cupoConfigurado;
    }

    public void setCupoConfigurado(BigDecimal cupoConfigurado) {
        this.cupoConfigurado = cupoConfigurado;
    }

    public String getSubvencionActiva() {
        return subvencionActiva;
    }

    public void setSubvencionActiva(String subvencionActiva) {
        this.subvencionActiva = subvencionActiva;
    }
}
