
package com.gestorcombustible.model;

import java.math.BigDecimal;

public class Vehiculo {

    private Long idVehiculo;
    private String placa;
    private String vin;
    private String marca;
    private String modelo;
    private Integer anio;
    private BigDecimal cilindradaCc;
    private BigDecimal capacidadTanque;
    private Long idTipoCombustible;
    private String nombreCombustible;
    private Long idCategoria;
    private Long idEntidad;
    private String estado;

    // Constructor vacío
    public Vehiculo() {
    }

    // Getters y Setters
    public Long getIdVehiculo() {
        return idVehiculo;
    }

    public void setIdVehiculo(Long idVehiculo) {
        this.idVehiculo = idVehiculo;
    }

    public String getPlaca() {
        return placa;
    }

    public void setPlaca(String placa) {
        this.placa = placa;
    }

    public String getVin() {
        return vin;
    }

    public void setVin(String vin) {
        this.vin = vin;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = modelo;
    }

    public Integer getAnio() {
        return anio;
    }

    public void setAnio(Integer anio) {
        this.anio = anio;
    }

    public BigDecimal getCilindradaCc() {
        return cilindradaCc;
    }

    public void setCilindradaCc(BigDecimal cilindradaCc) {
        this.cilindradaCc = cilindradaCc;
    }

    public BigDecimal getCapacidadTanque() {
        return capacidadTanque;
    }

    public void setCapacidadTanque(BigDecimal capacidadTanque) {
        this.capacidadTanque = capacidadTanque;
    }

    public Long getIdTipoCombustible() {
        return idTipoCombustible;
    }

    public void setIdTipoCombustible(Long idTipoCombustible) {
        this.idTipoCombustible = idTipoCombustible;
    }

    // Nombre del combustible
    public String getNombreCombustible() {
        return nombreCombustible;
    }

    public void setNombreCombustible(String nombreCombustible) {
        this.nombreCombustible = nombreCombustible;
    }

    public Long getIdCategoria() {
        return idCategoria;
    }

    public void setIdCategoria(Long idCategoria) {
        this.idCategoria = idCategoria;
    }

    public Long getIdEntidad() {
        return idEntidad;
    }

    public void setIdEntidad(Long idEntidad) {
        this.idEntidad = idEntidad;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}
