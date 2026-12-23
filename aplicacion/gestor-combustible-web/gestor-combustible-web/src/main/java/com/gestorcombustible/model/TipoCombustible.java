
package com.gestorcombustible.model;

public class TipoCombustible {

    private Long idTipoCombustible;
    private String nombre;
    private String unidadMedida;

    // ==========================================
    // CONSTRUCTOR VACÍO
    // ==========================================

    public TipoCombustible() {
    }

    // ==========================================
    // CONSTRUCTOR COMPLETO
    // ==========================================

    public TipoCombustible(
            Long idTipoCombustible,
            String nombre,
            String unidadMedida) {

        this.idTipoCombustible = idTipoCombustible;
        this.nombre = nombre;
        this.unidadMedida = unidadMedida;
    }

    // ==========================================
    // GETTERS Y SETTERS
    // ==========================================

    public Long getIdTipoCombustible() {
        return idTipoCombustible;
    }

    public void setIdTipoCombustible(Long idTipoCombustible) {
        this.idTipoCombustible = idTipoCombustible;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getUnidadMedida() {
        return unidadMedida;
    }

    public void setUnidadMedida(String unidadMedida) {
        this.unidadMedida = unidadMedida;
    }
}
