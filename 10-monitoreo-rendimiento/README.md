# Monitoreo de rendimiento - Gestor de Combustible

## Objetivo

Supervisar el comportamiento y rendimiento de Oracle Database mediante consultas de solo lectura.

## Script disponible

### 03_monitoreo_rendimiento.sql

Incluye cuatro áreas de supervisión:

1. **Eventos de espera:** identifica los eventos con mayor tiempo acumulado.
2. **Estadísticas generales:** muestra actividad de CPU, lecturas, escrituras, commits y rollbacks.
3. **Actividad de I/O:** muestra lecturas y escrituras de los archivos de datos.
4. **Consultas SQL:** identifica sentencias con mayor tiempo de ejecución acumulado.

## Ejecución

Desde la carpeta raíz del repositorio:

    docker exec -i oracle-free sqlplus -s / as sysdba < 10-monitoreo-rendimiento/03_monitoreo_rendimiento.sql

## Evidencias

Los resultados de ejecución se almacenan en:

    evidencias/monitoreo-rendimiento/

## Consideraciones

- Las consultas no modifican datos ni configuraciones.
- Las estadísticas son acumuladas desde el inicio de la instancia o desde su último reinicio de estadísticas.
- Un tiempo de espera elevado no significa necesariamente que exista un problema.
- Las consultas SQL mostradas pueden incluir tareas internas de Oracle.
