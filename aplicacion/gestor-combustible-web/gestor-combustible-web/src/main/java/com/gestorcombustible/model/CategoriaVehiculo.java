
package com.gestorcombustible.model;

import java.math.BigDecimal;

public class CategoriaVehiculo {

    private Long idCategoria;
    private String nombreCategoria;
    private BigDecimal consumoEsperadoLitros;
    private Integer periodoDias;

    // Constructor vacío
    public CategoriaVehiculo() {
    }

    // Getters y Setters
    public Long getIdCategoria() {
        return idCategoria;
    }

    public void setIdCategoria(Long idCategoria) {
        this.idCategoria = idCategoria;
    }

    public String getNombreCategoria() {
        return nombreCategoria;
    }

    public void setNombreCategoria(String nombreCategoria) {
        this.nombreCategoria = nombreCategoria;
    }

    public BigDecimal getConsumoEsperadoLitros() {
        return consumoEsperadoLitros;
    }

    public void setConsumoEsperadoLitros(BigDecimal consumoEsperadoLitros) {
        this.consumoEsperadoLitros = consumoEsperadoLitros;
    }

    public Integer getPeriodoDias() {
        return periodoDias;
    }

    public void setPeriodoDias(Integer periodoDias) {
        this.periodoDias = periodoDias;
    }
}

