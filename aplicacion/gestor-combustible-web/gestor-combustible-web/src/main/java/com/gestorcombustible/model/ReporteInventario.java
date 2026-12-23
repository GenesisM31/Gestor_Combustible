
package com.gestorcombustible.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ReporteInventario {

    private Long idInventario;
    private LocalDate fecha;
    private String estacion;
    private String combustible;
    private BigDecimal existenciaInicial;
    private BigDecimal litrosRecibidos;
    private BigDecimal litrosVendidos;
    private BigDecimal saldo;

    public ReporteInventario() {
    }

    public Long getIdInventario() {
        return idInventario;
    }

    public void setIdInventario(Long idInventario) {
        this.idInventario = idInventario;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public String getEstacion() {
        return estacion;
    }

    public void setEstacion(String estacion) {
        this.estacion = estacion;
    }

    public String getCombustible() {
        return combustible;
    }

    public void setCombustible(String combustible) {
        this.combustible = combustible;
    }

    public BigDecimal getExistenciaInicial() {
        return existenciaInicial;
    }

    public void setExistenciaInicial(BigDecimal existenciaInicial) {
        this.existenciaInicial = existenciaInicial;
    }

    public BigDecimal getLitrosRecibidos() {
        return litrosRecibidos;
    }

    public void setLitrosRecibidos(BigDecimal litrosRecibidos) {
        this.litrosRecibidos = litrosRecibidos;
    }

    public BigDecimal getLitrosVendidos() {
        return litrosVendidos;
    }

    public void setLitrosVendidos(BigDecimal litrosVendidos) {
        this.litrosVendidos = litrosVendidos;
    }

    public BigDecimal getSaldo() {
        return saldo;
    }

    public void setSaldo(BigDecimal saldo) {
        this.saldo = saldo;
    }
}
