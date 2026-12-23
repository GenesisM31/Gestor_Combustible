
package com.gestorcombustible.model;

import java.math.BigDecimal;

public class ResumenReporteCarga {

    private Long totalCargas;
    private BigDecimal totalLitros;
    private BigDecimal montoTotal;
    private Long cargasValidas;
    private Long cargasRechazadas;
    private Long cargasObservadas;

    public ResumenReporteCarga() {
        totalCargas = 0L;
        totalLitros = BigDecimal.ZERO;
        montoTotal = BigDecimal.ZERO;
        cargasValidas = 0L;
        cargasRechazadas = 0L;
        cargasObservadas = 0L;
    }

    public Long getTotalCargas() {
        return totalCargas;
    }

    public void setTotalCargas(Long totalCargas) {
        this.totalCargas = totalCargas;
    }

    public BigDecimal getTotalLitros() {
        return totalLitros;
    }

    public void setTotalLitros(BigDecimal totalLitros) {
        this.totalLitros = totalLitros;
    }

    public BigDecimal getMontoTotal() {
        return montoTotal;
    }

    public void setMontoTotal(BigDecimal montoTotal) {
        this.montoTotal = montoTotal;
    }

    public Long getCargasValidas() {
        return cargasValidas;
    }

    public void setCargasValidas(Long cargasValidas) {
        this.cargasValidas = cargasValidas;
    }

    public Long getCargasRechazadas() {
        return cargasRechazadas;
    }

    public void setCargasRechazadas(Long cargasRechazadas) {
        this.cargasRechazadas = cargasRechazadas;
    }

    public Long getCargasObservadas() {
        return cargasObservadas;
    }

    public void setCargasObservadas(Long cargasObservadas) {
        this.cargasObservadas = cargasObservadas;
    }
}
