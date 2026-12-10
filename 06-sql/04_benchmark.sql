-- =====================================================================
-- 04_benchmark.sql  (prueba de rendimiento)   Uso:  @/tmp/04_benchmark.sql ANTES
--                                                   @/tmp/04_benchmark.sql DESPUES
-- Mide 3 consultas tipicas del sistema repetidas muchas veces y muestra el plan
-- de ejecucion de dos de ellas. Solo lee datos, no modifica nada.
-- =====================================================================
SET SERVEROUTPUT ON
SET LINESIZE 200
SET PAGESIZE 100
SET FEEDBACK OFF

PROMPT ===== Prueba de rendimiento: &1 =====

EXEC DBMS_STATS.GATHER_TABLE_STATS(USER, 'TRANSACCION_CARGA');
EXEC DBMS_STATS.GATHER_TABLE_STATS(USER, 'CONDUCTOR_VEHICULO');
EXEC DBMS_STATS.GATHER_TABLE_STATS(USER, 'ALERTA');

DECLARE
  t0 NUMBER; v NUMBER; n NUMBER := 300;
BEGIN
  -- C1: litros que cargo un vehiculo en los ultimos 60 dias
  t0 := DBMS_UTILITY.GET_TIME;
  FOR i IN 1..n LOOP
    SELECT NVL(SUM(t.litros_cargados), 0) INTO v
      FROM Transaccion_carga t JOIN Conductor_Vehiculo cv ON cv.id_asignacion = t.id_asignacion
     WHERE cv.id_vehiculo = 1000 + i AND t.fecha >= SYSTIMESTAMP - INTERVAL '60' DAY;
  END LOOP;
  DBMS_OUTPUT.PUT_LINE('&1 | C1 consumo de un vehiculo (x' || n || '): ' || (DBMS_UTILITY.GET_TIME - t0) / 100 || ' segundos');

  -- C2: ventas de una estacion en un rango de fechas
  t0 := DBMS_UTILITY.GET_TIME;
  FOR i IN 1..n LOOP
    SELECT NVL(SUM(t.litros_cargados), 0) INTO v
      FROM Transaccion_carga t
     WHERE t.id_estacion = MOD(i, 20) + 1
       AND t.fecha BETWEEN SYSTIMESTAMP - INTERVAL '30' DAY AND SYSTIMESTAMP;
  END LOOP;
  DBMS_OUTPUT.PUT_LINE('&1 | C2 ventas de una estacion (x' || n || '): ' || (DBMS_UTILITY.GET_TIME - t0) / 100 || ' segundos');

  -- C3: cargas observadas en los ultimos dias (panel de auditoria)
  t0 := DBMS_UTILITY.GET_TIME;
  FOR i IN 1..n LOOP
    SELECT COUNT(*) INTO v
      FROM Transaccion_carga t
     WHERE t.estado_validacion = 'OBSERVADA' AND t.fecha >= SYSTIMESTAMP - NUMTODSINTERVAL(i, 'DAY');
  END LOOP;
  DBMS_OUTPUT.PUT_LINE('&1 | C3 cargas observadas (x' || n || '): ' || (DBMS_UTILITY.GET_TIME - t0) / 100 || ' segundos');
END;
/

PROMPT --- Plan de C1 (consumo de un vehiculo) ---
EXPLAIN PLAN FOR
SELECT SUM(t.litros_cargados) FROM Transaccion_carga t JOIN Conductor_Vehiculo cv ON cv.id_asignacion = t.id_asignacion
 WHERE cv.id_vehiculo = 1100 AND t.fecha >= SYSTIMESTAMP - INTERVAL '60' DAY;
SELECT * FROM TABLE(DBMS_XPLAN.DISPLAY(NULL, NULL, 'BASIC +COST'));

PROMPT --- Plan de C2 (ventas de una estacion) ---
EXPLAIN PLAN FOR
SELECT SUM(t.litros_cargados) FROM Transaccion_carga t
 WHERE t.id_estacion = 5 AND t.fecha BETWEEN SYSTIMESTAMP - INTERVAL '30' DAY AND SYSTIMESTAMP;
SELECT * FROM TABLE(DBMS_XPLAN.DISPLAY(NULL, NULL, 'BASIC +COST'));
SET FEEDBACK ON
