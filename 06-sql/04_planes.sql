-- =====================================================================
-- 04_planes.sql  Muestra el plan de ejecucion SIN indice (lectura completa)
-- y CON indice, para la misma consulta. Solo lee, no modifica nada.
-- Requiere que 04_indices.sql ya se haya ejecutado.
-- =====================================================================
SET LINESIZE 200
SET PAGESIZE 100
SET FEEDBACK OFF

PROMPT SIN INDICE: ventas de la estacion 5 en 30 dias (se fuerza lectura completa)
EXPLAIN PLAN FOR
SELECT /*+ FULL(t) */ SUM(t.litros_cargados) FROM Transaccion_carga t
 WHERE t.id_estacion = 5 AND t.fecha BETWEEN SYSTIMESTAMP - INTERVAL '30' DAY AND SYSTIMESTAMP;
SELECT * FROM TABLE(DBMS_XPLAN.DISPLAY(NULL, NULL, 'BASIC +COST'));

PROMPT CON INDICE: la misma consulta
EXPLAIN PLAN FOR
SELECT SUM(t.litros_cargados) FROM Transaccion_carga t
 WHERE t.id_estacion = 5 AND t.fecha BETWEEN SYSTIMESTAMP - INTERVAL '30' DAY AND SYSTIMESTAMP;
SELECT * FROM TABLE(DBMS_XPLAN.DISPLAY(NULL, NULL, 'BASIC +COST'));

PROMPT SIN INDICE: consumo de un vehiculo (lectura completa)
EXPLAIN PLAN FOR
SELECT /*+ FULL(t) */ SUM(t.litros_cargados) FROM Transaccion_carga t JOIN Conductor_Vehiculo cv ON cv.id_asignacion = t.id_asignacion
 WHERE cv.id_vehiculo = 1100 AND t.fecha >= SYSTIMESTAMP - INTERVAL '60' DAY;
SELECT * FROM TABLE(DBMS_XPLAN.DISPLAY(NULL, NULL, 'BASIC +COST'));

PROMPT CON INDICE: la misma consulta
EXPLAIN PLAN FOR
SELECT SUM(t.litros_cargados) FROM Transaccion_carga t JOIN Conductor_Vehiculo cv ON cv.id_asignacion = t.id_asignacion
 WHERE cv.id_vehiculo = 1100 AND t.fecha >= SYSTIMESTAMP - INTERVAL '60' DAY;
SELECT * FROM TABLE(DBMS_XPLAN.DISPLAY(NULL, NULL, 'BASIC +COST'));
SET FEEDBACK ON
