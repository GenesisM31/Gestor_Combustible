-- =====================================================================
-- 03c_generador_cargas.sql
-- Proyecto: Gestor de Combustible (Taller de Base de Datos, UMSS)
-- Requiere: 01b, 03a y 03b ya ejecutados, con COMB_OWNER.
-- Genera 50.000 cargas SINTETICAS en los ultimos 6 meses (180 dias), sobre
-- los 1.494 vehiculos nuevos (los 6 vehiculos de 02_datos.sql no se tocan,
-- para conservar sus casos de demostracion). Total en la base: 50.019.
--
-- Composicion de las 50.000 cargas:
--   49.430  normales (30% a 90% del tanque; el 0,4% son cargas de 1 a 3 L/m3)
--      150  anomalia RN-03: una carga mayor al tanque
--      300  anomalia RN-02: 100 eventos de 3 cargas en el dia que suman 2,4
--           veces el tanque (acumulado de 24 horas > 2 x tanque)
--      120  anomalia RN-05: 60 pares de cargas con 2 horas de diferencia,
--           una en Cochabamba y otra en otro departamento
--   Ademas, por azar, algunos vehiculos superan el limite sin proponerselo.
--
-- Despues de cargar, detecta los incumplimientos RN-02 y RN-03 y genera las
-- alertas. RN-05 queda con datos listos (la regla se programa en PL/SQL).
--
-- NO es idempotente: para repetir, ejecutar 00_reset.sql y volver a cargar.
-- =====================================================================

SET DEFINE OFF
SET SERVEROUTPUT ON
SET SQLBLANKLINES ON

EXEC DBMS_RANDOM.SEED(2026);

-- ---------------------------------------------------------------------
-- 0. Consumo esperado mensual por categoria (litros, o m3 para GNV con cupo propio)
--    Con 50.000 cargas en 6 meses cada vehiculo carga unas 5 veces al mes,
--    por eso los valores se ajustan para que el consumo normal quede cerca
--    de lo esperado y solo los casos anomalos lo superen en mas de 50%.
-- ---------------------------------------------------------------------
UPDATE Categoria_Vehiculo
   SET consumo_esperado_litros = CASE nombre_categoria
                                   WHEN 'AUTOMOVIL' THEN 130
                                   WHEN 'CAMIONETA' THEN 210
                                   WHEN 'CAMION'    THEN 620
                                   WHEN 'MOTO'      THEN 35
                                 END
 WHERE nombre_categoria IN ('AUTOMOVIL', 'CAMIONETA', 'CAMION', 'MOTO');

UPDATE Cupo c
   SET cupo_disponible_litros =
         (SELECT cat.consumo_esperado_litros
            FROM Vehiculo v JOIN Categoria_Vehiculo cat ON cat.id_categoria = v.id_categoria
           WHERE v.id_vehiculo = c.id_vehiculo)
 WHERE c.id_vehiculo IN
         (SELECT v.id_vehiculo
            FROM Vehiculo v JOIN Tipo_Combustible t ON t.id_tipo_combustible = v.id_tipo_combustible
           WHERE t.unidad_medida = 'LITROS');

COMMIT;

-- ---------------------------------------------------------------------
-- 1. Generacion de las 50.000 cargas
-- ---------------------------------------------------------------------
DECLARE
  TYPE t_num IS TABLE OF NUMBER;
  v_asig   t_num;
  v_tanque t_num;
  v_comb   t_num;
  v_est    t_num;
  v_est_cb t_num;
  v_est_le t_num;
  id_gas NUMBER; id_die NUMBER; id_gnv NUMBER;
  -- precios de referencia SINTETICOS por litro (GNV por m3); ajustar si se desea
  p_gas NUMBER := 3.74;
  p_die NUMBER := 3.72;
  p_gnv NUMBER := 1.66;
  v_nv NUMBER; v_ne NUMBER; v_ncb NUMBER; v_nle NUMBER;
  v_ini DATE := TRUNC(SYSDATE) - 180;
  v_k NUMBER; v_l NUMBER; v_d DATE;

  PROCEDURE carga(p_asig NUMBER, p_est NUMBER, p_comb NUMBER, p_fecha DATE, p_litros NUMBER) IS
    v_precio NUMBER;
  BEGIN
    IF p_comb = id_die THEN
      v_precio := p_die;
    ELSIF p_comb = id_gnv THEN
      v_precio := p_gnv;
    ELSE
      v_precio := p_gas;
    END IF;
    INSERT INTO Transaccion_carga (id_asignacion, id_estacion, id_tipo_combustible, fecha,
                                   litros_cargados, monto_total, estado_validacion, observacion)
    VALUES (p_asig, p_est, p_comb, p_fecha, p_litros, ROUND(p_litros * v_precio, 2), 'VALIDA', NULL);
  END carga;

BEGIN
  SELECT id_tipo_combustible INTO id_gas FROM Tipo_Combustible WHERE nombre = 'GASOLINA ESPECIAL';
  SELECT id_tipo_combustible INTO id_die FROM Tipo_Combustible WHERE nombre = 'DIESEL';
  SELECT id_tipo_combustible INTO id_gnv FROM Tipo_Combustible WHERE nombre = 'GNV';

  SELECT cv.id_asignacion, v.capacidad_tanque, v.id_tipo_combustible
    BULK COLLECT INTO v_asig, v_tanque, v_comb
    FROM Conductor_Vehiculo cv JOIN Vehiculo v ON v.id_vehiculo = cv.id_vehiculo
   WHERE cv.estado_permiso = 'VIGENTE' AND v.vin >= 'VIN0000000001000'
   ORDER BY cv.id_asignacion;
  SELECT id_estacion BULK COLLECT INTO v_est    FROM Estacion_servicio ORDER BY id_estacion;
  SELECT id_estacion BULK COLLECT INTO v_est_cb FROM Estacion_servicio WHERE departamento = 'Cochabamba' ORDER BY id_estacion;
  SELECT id_estacion BULK COLLECT INTO v_est_le FROM Estacion_servicio WHERE departamento <> 'Cochabamba' ORDER BY id_estacion;
  v_nv := v_asig.COUNT; v_ne := v_est.COUNT; v_ncb := v_est_cb.COUNT; v_nle := v_est_le.COUNT;

  -- 1) cargas normales (49.430)
  FOR n IN 1..49430 LOOP
    v_k := TRUNC(DBMS_RANDOM.VALUE(1, v_nv + 1));
    IF DBMS_RANDOM.VALUE(0, 1) < 0.004 THEN
      v_l := ROUND(DBMS_RANDOM.VALUE(1, 3), 2);              -- carga muy pequena, valida
    ELSE
      v_l := ROUND(v_tanque(v_k) * DBMS_RANDOM.VALUE(0.3, 0.9), 2);
    END IF;
    carga(v_asig(v_k), v_est(TRUNC(DBMS_RANDOM.VALUE(1, v_ne + 1))), v_comb(v_k),
          v_ini + TRUNC(DBMS_RANDOM.VALUE(0, 180)) + DBMS_RANDOM.VALUE(6, 22) / 24, v_l);
  END LOOP;

  -- 2) anomalia RN-03: carga mayor al tanque (150)
  FOR n IN 1..150 LOOP
    v_k := TRUNC(DBMS_RANDOM.VALUE(1, v_nv + 1));
    carga(v_asig(v_k), v_est(TRUNC(DBMS_RANDOM.VALUE(1, v_ne + 1))), v_comb(v_k),
          v_ini + TRUNC(DBMS_RANDOM.VALUE(0, 180)) + DBMS_RANDOM.VALUE(6, 22) / 24,
          ROUND(v_tanque(v_k) * DBMS_RANDOM.VALUE(1.2, 1.8), 2));
  END LOOP;

  -- 3) anomalia RN-02: 3 cargas en el dia que suman 2,4 veces el tanque (100 x 3 = 300)
  FOR n IN 1..100 LOOP
    v_k := TRUNC(DBMS_RANDOM.VALUE(1, v_nv + 1));
    v_d := v_ini + TRUNC(DBMS_RANDOM.VALUE(0, 179)) + DBMS_RANDOM.VALUE(6, 12) / 24;
    FOR j IN 0..2 LOOP
      carga(v_asig(v_k), v_est(TRUNC(DBMS_RANDOM.VALUE(1, v_ne + 1))), v_comb(v_k),
            v_d + (j * 3) / 24, ROUND(v_tanque(v_k) * 0.8, 2));
    END LOOP;
  END LOOP;

  -- 4) anomalia RN-05: abastecimiento cruzado, Cochabamba y otro departamento a 2 horas (60 x 2 = 120)
  FOR n IN 1..60 LOOP
    v_k := TRUNC(DBMS_RANDOM.VALUE(1, v_nv + 1));
    v_d := v_ini + TRUNC(DBMS_RANDOM.VALUE(0, 179)) + DBMS_RANDOM.VALUE(7, 18) / 24;
    carga(v_asig(v_k), v_est_cb(TRUNC(DBMS_RANDOM.VALUE(1, v_ncb + 1))), v_comb(v_k),
          v_d, ROUND(v_tanque(v_k) * 0.5, 2));
    carga(v_asig(v_k), v_est_le(TRUNC(DBMS_RANDOM.VALUE(1, v_nle + 1))), v_comb(v_k),
          v_d + 2 / 24, ROUND(v_tanque(v_k) * 0.5, 2));
  END LOOP;

  COMMIT;
  DBMS_OUTPUT.PUT_LINE('50.000 cargas generadas.');
END;
/

-- ---------------------------------------------------------------------
-- 2. Deteccion de incumplimientos (RN-03 y RN-02) y generacion de alertas
--    No duplica los incumplimientos que ya existian de 02_datos.sql.
-- ---------------------------------------------------------------------
DECLARE
  v_prev NUMBER;
BEGIN
  -- RN-03: una sola carga mayor a la capacidad del tanque
  INSERT INTO Incumplimiento (id_regla, id_transaccion, fecha, descripcion, estado)
  SELECT r.id_regla, t.id_transaccion, t.fecha,
         'Carga de ' || TO_CHAR(t.litros_cargados, 'FM999990.00') || ' supera el tanque de '
                     || TO_CHAR(v.capacidad_tanque, 'FM999990.00'),
         'DETECTADO'
    FROM Transaccion_carga t
    JOIN Conductor_Vehiculo cv ON cv.id_asignacion = t.id_asignacion
    JOIN Vehiculo v            ON v.id_vehiculo = cv.id_vehiculo
    CROSS JOIN Regla_limite r
   WHERE r.nombre_regla = 'CARGA_MAYOR_AL_TANQUE' AND r.esta_activa = 1
     AND t.litros_cargados > v.capacidad_tanque
     AND NOT EXISTS (SELECT 1 FROM Incumplimiento i
                      WHERE i.id_transaccion = t.id_transaccion AND i.id_regla = r.id_regla);
  DBMS_OUTPUT.PUT_LINE('Incumplimientos RN-03: ' || SQL%ROWCOUNT);

  -- RN-02: acumulado de 24 horas mayor a 2 veces el tanque
  INSERT INTO Incumplimiento (id_regla, id_transaccion, fecha, descripcion, estado)
  SELECT r.id_regla, a.id_transaccion, a.fecha,
         'Acumulado de 24 horas: ' || TO_CHAR(a.total24, 'FM999990.00') || ' (tanque '
                                   || TO_CHAR(a.capacidad_tanque, 'FM999990.00') || ')',
         'DETECTADO'
    FROM (SELECT t.id_transaccion, t.fecha, v.capacidad_tanque,
                 SUM(t.litros_cargados) OVER (PARTITION BY cv.id_vehiculo ORDER BY t.fecha
                      RANGE BETWEEN INTERVAL '1' DAY PRECEDING AND CURRENT ROW) total24
            FROM Transaccion_carga t
            JOIN Conductor_Vehiculo cv ON cv.id_asignacion = t.id_asignacion
            JOIN Vehiculo v            ON v.id_vehiculo = cv.id_vehiculo) a
    CROSS JOIN Regla_limite r
   WHERE r.nombre_regla = 'ACUMULADO_24H_2X_TANQUE' AND r.esta_activa = 1
     AND a.total24 > 2 * a.capacidad_tanque
     AND NOT EXISTS (SELECT 1 FROM Incumplimiento i
                      WHERE i.id_transaccion = a.id_transaccion AND i.id_regla = r.id_regla);
  DBMS_OUTPUT.PUT_LINE('Incumplimientos RN-02: ' || SQL%ROWCOUNT);

  -- alertas: una por incumplimiento que aun no la tenga
  SELECT NVL(MAX(id_alerta), 0) INTO v_prev FROM Alerta;
  INSERT INTO Alerta (id_incumplimiento, tipo_alerta, fecha, descripcion, nivel, estado_atencion)
  SELECT i.id_incumplimiento, r.nombre_regla, i.fecha, i.descripcion,
         CASE r.nombre_regla WHEN 'ACUMULADO_24H_2X_TANQUE' THEN 'CRITICO' ELSE 'ALTO' END,
         'PENDIENTE'
    FROM Incumplimiento i JOIN Regla_limite r ON r.id_regla = i.id_regla
   WHERE NOT EXISTS (SELECT 1 FROM Alerta a WHERE a.id_incumplimiento = i.id_incumplimiento);
  DBMS_OUTPUT.PUT_LINE('Alertas creadas: ' || SQL%ROWCOUNT);

  -- estados de atencion variados (solo en las alertas nuevas): 25% resueltas, 25% en atencion
  UPDATE Alerta
     SET estado_atencion = CASE MOD(id_alerta, 4) WHEN 0 THEN 'RESUELTA' WHEN 1 THEN 'EN_ATENCION' ELSE 'PENDIENTE' END,
         fecha_atencion  = CASE WHEN MOD(id_alerta, 4) = 0 THEN fecha + INTERVAL '1' DAY END
   WHERE id_alerta > v_prev;

  -- las cargas con incumplimiento quedan observadas
  UPDATE Transaccion_carga SET estado_validacion = 'OBSERVADA'
   WHERE estado_validacion = 'VALIDA'
     AND id_transaccion IN (SELECT id_transaccion FROM Incumplimiento);

  COMMIT;
END;
/

-- ---------------------------------------------------------------------
-- 3. Verificacion
-- ---------------------------------------------------------------------
SELECT COUNT(*) total_cargas, MIN(fecha) primera, MAX(fecha) ultima FROM Transaccion_carga;

SELECT TO_CHAR(fecha, 'YYYY-MM') mes, COUNT(*) cargas FROM Transaccion_carga GROUP BY TO_CHAR(fecha, 'YYYY-MM') ORDER BY mes;

SELECT r.nombre_regla, COUNT(*) incumplimientos
FROM Incumplimiento i JOIN Regla_limite r ON r.id_regla = i.id_regla
GROUP BY r.nombre_regla;

SELECT nivel, estado_atencion, COUNT(*) alertas FROM Alerta GROUP BY nivel, estado_atencion ORDER BY nivel, estado_atencion;

SELECT estado_validacion, COUNT(*) cargas FROM Transaccion_carga GROUP BY estado_validacion;
