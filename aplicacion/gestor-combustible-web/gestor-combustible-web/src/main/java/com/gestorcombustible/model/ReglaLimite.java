
package com.gestorcombustible.model;

import java.math.BigDecimal;

public class ReglaLimite {

    private Long idRegla;
    private String nombreRegla;
    private String descripcion;
    private BigDecimal volumenMaxLitros;
    private Integer frecuenciaCargaMax;
    private Integer periodoHoras;
    private Integer estaActiva;

    // Constructor vacío
    public ReglaLimite() {
    }

    // Constructor completo
    public ReglaLimite(
            Long idRegla,
            String nombreRegla,
            String descripcion,
            BigDecimal volumenMaxLitros,
            Integer frecuenciaCargaMax,
            Integer periodoHoras,
            Integer estaActiva) {

        this.idRegla = idRegla;
        this.nombreRegla = nombreRegla;
        this.descripcion = descripcion;
        this.volumenMaxLitros = volumenMaxLitros;
        this.frecuenciaCargaMax = frecuenciaCargaMax;
        this.periodoHoras = periodoHoras;
        setEstaActiva(estaActiva);
    }

    public Long getIdRegla() {
        return idRegla;
    }

    public void setIdRegla(Long idRegla) {
        this.idRegla = idRegla;
    }

    public String getNombreRegla() {
        return nombreRegla;
    }

    public void setNombreRegla(String nombreRegla) {
        this.nombreRegla = nombreRegla;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public BigDecimal getVolumenMaxLitros() {
        return volumenMaxLitros;
    }

    public void setVolumenMaxLitros(BigDecimal volumenMaxLitros) {
        this.volumenMaxLitros = volumenMaxLitros;
    }

    public Integer getFrecuenciaCargaMax() {
        return frecuenciaCargaMax;
    }

    public void setFrecuenciaCargaMax(Integer frecuenciaCargaMax) {
        this.frecuenciaCargaMax = frecuenciaCargaMax;
    }

    public Integer getPeriodoHoras() {
        return periodoHoras;
    }

    public void setPeriodoHoras(Integer periodoHoras) {
        this.periodoHoras = periodoHoras;
    }

    public Integer getEstaActiva() {
        return estaActiva;
    }

    public void setEstaActiva(Integer estaActiva) {
        if (estaActiva != null
                && estaActiva != 0
                && estaActiva != 1) {
            throw new IllegalArgumentException(
                    "El estado de la regla debe ser 1 (activa) o 0 (inactiva)."
            );
        }

        this.estaActiva = estaActiva;
    }

    // Comprobar si la regla está activa
    public boolean isActiva() {
        return Integer.valueOf(1).equals(estaActiva);
    }
}
