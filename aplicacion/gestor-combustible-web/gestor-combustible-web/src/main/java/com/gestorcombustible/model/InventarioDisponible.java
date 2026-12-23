package com.gestorcombustible.model;

import java.math.BigDecimal;

public class InventarioDisponible {

    private Long idEstacion;
    private Long idTipoCombustible;
    private String combustible;
    private String unidadMedida;
    private BigDecimal saldo;

    public Long getIdEstacion() { return idEstacion; }
    public void setIdEstacion(Long id) { this.idEstacion = id; }

    public Long getIdTipoCombustible() { return idTipoCombustible; }
    public void setIdTipoCombustible(Long id) { this.idTipoCombustible = id; }

    public String getCombustible() { return combustible; }
    public void setCombustible(String combustible) { this.combustible = combustible; }

    public String getUnidadMedida() { return unidadMedida; }
    public void setUnidadMedida(String unidad) { this.unidadMedida = unidad; }

    public BigDecimal getSaldo() { return saldo; }
    public void setSaldo(BigDecimal saldo) { this.saldo = saldo; }
}