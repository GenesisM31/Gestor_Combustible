#!/bin/bash

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
EVIDENCE_DIR="$ROOT_DIR/evidencias/monitoreo"

mkdir -p "$EVIDENCE_DIR"

REPORT="$EVIDENCE_DIR/monitoreo_vm_$(date +%Y%m%d_%H%M%S).log"

{
    echo "========================================"
    echo "REPORTE DE MONITOREO DE LA VM"
    echo "Proyecto: Gestor_Combustible"
    echo "Fecha: $(date)"
    echo "========================================"

    echo
    echo "===== CARGA DEL SISTEMA ====="
    uptime

    echo
    echo "===== CPU ====="
    lscpu | grep -E 'CPU\(s\)|Model name|Thread'

    echo
    echo "===== MEMORIA RAM Y SWAP ====="
    free -h

    echo
    echo "===== ESPACIO EN DISCO ====="
    df -h

    echo
    echo "===== USO DE DOCKER ====="
    docker stats --no-stream

    echo
    echo "===== ESTADO DE ORACLE ====="
    docker ps --filter name=oracle-free

    echo
    echo "===== ESTADISTICAS DEL SISTEMA ====="
    vmstat 1 3

    echo
    echo "===== FIN DEL REPORTE ====="

} 2>&1 | tee "$REPORT"

echo
echo "Reporte guardado en: $REPORT"
