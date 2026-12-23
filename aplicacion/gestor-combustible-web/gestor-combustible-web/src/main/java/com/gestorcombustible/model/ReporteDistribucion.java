
package com.gestorcombustible.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ReporteDistribucion {

    private Long idDistribucion;
    private String planta;
    private String departamentoPlanta;
    private String estacion;
    private String combustible;
    private LocalDateTime fechaSalida;
    private LocalDateTime fechaLlegada;
    private BigDecimal litrosEnviados;
    private String estado;

    public ReporteDistribucion() {
    }

    public Long getIdDistribucion() {
        return idDistribucion;
    }

    public void setIdDistribucion(Long idDistribucion) {
        this.idDistribucion = idDistribucion;
    }

    public String getPlanta() {
        return planta;
    }

    public void setPlanta(String planta) {
        this.planta = planta;
    }

    public String getDepartamentoPlanta() {
        return departamentoPlanta;
    }

    public void setDepartamentoPlanta(String departamentoPlanta) {
        this.departamentoPlanta = departamentoPlanta;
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

    public LocalDateTime getFechaSalida() {
        return fechaSalida;
    }

    public void setFechaSalida(LocalDateTime fechaSalida) {
        this.fechaSalida = fechaSalida;
    }

    public LocalDateTime getFechaLlegada() {
        return fechaLlegada;
    }

    public void setFechaLlegada(LocalDateTime fechaLlegada) {
        this.fechaLlegada = fechaLlegada;
    }

    public BigDecimal getLitrosEnviados() {
        return litrosEnviados;
    }

    public void setLitrosEnviados(BigDecimal litrosEnviados) {
        this.litrosEnviados = litrosEnviados;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}
