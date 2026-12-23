
package com.gestorcombustible.model;

public class Entidad {

    private Long idEntidad;
    private String nombreEntidad;
    private String tipoEntidad;
    private String ciNit;
    private String estado;

    // Constructor vacío
    public Entidad() {
    }

    // Getters y Setters
    public Long getIdEntidad() {
        return idEntidad;
    }

    public void setIdEntidad(Long idEntidad) {
        this.idEntidad = idEntidad;
    }

    public String getNombreEntidad() {
        return nombreEntidad;
    }

    public void setNombreEntidad(String nombreEntidad) {
        this.nombreEntidad = nombreEntidad;
    }

    public String getTipoEntidad() {
        return tipoEntidad;
    }

    public void setTipoEntidad(String tipoEntidad) {
        this.tipoEntidad = tipoEntidad;
    }

    public String getCiNit() {
        return ciNit;
    }

    public void setCiNit(String ciNit) {
        this.ciNit = ciNit;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}
