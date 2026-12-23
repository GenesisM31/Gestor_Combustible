
package com.gestorcombustible.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class EstacionInventario {

    private Long idInventario;
    private Long idEstacion;
    private String codigoAnh;
    private String nombreEstacion;
    private Long idTipoCombustible;
    private String nombreCombustible;
    private LocalDateTime fecha;
    private BigDecimal existenciaInicial;
    private BigDecimal litrosRecibidos;
    private BigDecimal litrosVendidos;
    private BigDecimal saldo;

    public Long getIdInventario() {
        return idInventario;
    }

    public void setIdInventario(Long idInventario) {
        this.idInventario = idInventario;
    }

    public Long getIdEstacion() {
        return idEstacion;
    }

    public void setIdEstacion(Long idEstacion) {
        this.idEstacion = idEstacion;
    }

    public String getCodigoAnh() {
        return codigoAnh;
    }

    public void setCodigoAnh(String codigoAnh) {
        this.codigoAnh = codigoAnh;
    }

    public String getNombreEstacion() {
        return nombreEstacion;
    }

    public void setNombreEstacion(String nombreEstacion) {
        this.nombreEstacion = nombreEstacion;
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

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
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
