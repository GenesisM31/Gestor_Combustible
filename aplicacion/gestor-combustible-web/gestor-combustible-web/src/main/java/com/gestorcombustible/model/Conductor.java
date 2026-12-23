
package com.gestorcombustible.model;

public class Conductor {

    private Long idConductor;
    private String ciDni;
    private String nombreCompleto;
    private String huellaHash;
    private String estado;

    public Conductor() {
    }

    public Conductor(Long idConductor, String ciDni,
                     String nombreCompleto,
                     String huellaHash, String estado) {
        this.idConductor = idConductor;
        this.ciDni = ciDni;
        this.nombreCompleto = nombreCompleto;
        this.huellaHash = huellaHash;
        this.estado = estado;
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

    public String getHuellaHash() {
        return huellaHash;
    }

    public void setHuellaHash(String huellaHash) {
        this.huellaHash = huellaHash;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}
