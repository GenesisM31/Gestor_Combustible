-- =====================================================================
-- 03d_generador_distribucion_inventario.sql
-- Proyecto: Gestor de Combustible (Taller de Base de Datos, UMSS)
-- Requiere: 03c ya ejecutado (usa las cargas como base). Usuario COMB_OWNER.
--
-- Genera, para el mismo periodo de las cargas (unos 6 meses):
--   * INVENTARIO_ESTACION: una fila por dia, estacion y combustible
--     (solo combustibles en LITROS; el GNV llega por red de gas y no se inventaria).
--     litros_vendidos = suma real de las cargas de ese dia, asi cuadra con Transaccion_carga.
--   * DISTRIBUCION_COMBUSTIBLE: despachos de planta a estacion cuando el saldo baja
--     (siempre alcanza el stock: el saldo nunca queda negativo), mas algunos CANCELADOS.
--   * RECLAMO_CALIDAD: 30 reclamos sobre lotes entregados.
--
-- Borra las 4 filas de inventario de ejemplo de 02_datos.sql (para no chocar con la
-- restriccion unica estacion+combustible+fecha). Las 4 distribuciones de ejemplo se conservan.
-- NO es idempotente: para repetir, 00_reset.sql y recargar todo.
-- =====================================================================

SET DEFINE OFF
SET SERVEROUTPUT ON

EXEC DBMS_RANDOM.SEED(2027);

DECLARE
  TYPE t_arr IS TABLE OF NUMBER INDEX BY PLS_INTEGER;
  ventas   t_arr;
  v_ini    DATE;
  v_fin    DATE;
  v_dias   NUMBER;
  id_cb    NUMBER;   -- planta Cochabamba
  id_sen   NUMBER;   -- planta Senkata (La Paz)
  v_planta NUMBER;
  v_max NUMBER; v_lote NUMBER; v_stock NUMBER; v_ini_dia NUMBER;
  v_rec NUMBER; v_ven NUMBER; v_saldo NUMBER;
  v_nentregas NUMBER := 0;
  v_ninv NUMBER := 0;
BEGIN
  SELECT TRUNC(MIN(fecha)), TRUNC(MAX(fecha)) INTO v_ini, v_fin FROM Transaccion_carga;
  v_dias := v_fin - v_ini;
  SELECT id_planta INTO id_cb  FROM Planta_Refineria WHERE nombre = 'Refineria Gualberto Villarroel';
  SELECT id_planta INTO id_sen FROM Planta_Refineria WHERE nombre = 'Planta de Almacenaje Senkata';

  DELETE FROM Inventario_Estacion;

  FOR p IN (SELECT t.id_estacion, t.id_tipo_combustible, e.departamento
              FROM Transaccion_carga t
              JOIN Estacion_servicio e ON e.id_estacion = t.id_estacion
              JOIN Tipo_Combustible c  ON c.id_tipo_combustible = t.id_tipo_combustible
             WHERE c.unidad_medida = 'LITROS'
             GROUP BY t.id_estacion, t.id_tipo_combustible, e.departamento
             ORDER BY t.id_estacion, t.id_tipo_combustible) LOOP

    -- ventas por dia de esta estacion y combustible
    ventas.DELETE;
    FOR d IN 0..v_dias LOOP ventas(d) := 0; END LOOP;
    v_max := 0;
    FOR s IN (SELECT TRUNC(fecha) - v_ini AS dia, SUM(litros_cargados) lt
                FROM Transaccion_carga
               WHERE id_estacion = p.id_estacion AND id_tipo_combustible = p.id_tipo_combustible
               GROUP BY TRUNC(fecha)) LOOP
      ventas(s.dia) := s.lt;
      IF s.lt > v_max THEN v_max := s.lt; END IF;
    END LOOP;

    v_lote  := GREATEST(CEIL(v_max * 3 / 1000) * 1000, 1000);   -- cada despacho cubre mas de 3 dias pico
    v_stock := v_lote * 2;                                        -- existencia al comenzar
    v_planta := CASE WHEN p.departamento = 'La Paz' THEN id_sen ELSE id_cb END;

    FOR d IN 0..v_dias LOOP
      v_ini_dia := v_stock;
      v_rec := 0;
      IF v_stock < v_max * 1.2 THEN                               -- stock bajo: llega un despacho
        v_rec := v_lote;
        v_nentregas := v_nentregas + 1;
        INSERT INTO Distribucion_combustible (id_planta, id_estacion, id_tipo_combustible,
                                              fecha_salida, fecha_llegada, litros_enviados, estado)
        VALUES (v_planta, p.id_estacion, p.id_tipo_combustible,
                v_ini + d + 3 / 24, v_ini + d + 3 / 24 + (2 + MOD(v_nentregas, 5)) / 24, v_lote, 'ENTREGADO');
        IF MOD(v_nentregas, 25) = 0 THEN                          -- despacho cancelado (no suma al inventario)
          INSERT INTO Distribucion_combustible (id_planta, id_estacion, id_tipo_combustible,
                                                fecha_salida, fecha_llegada, litros_enviados, estado)
          VALUES (v_planta, p.id_estacion, p.id_tipo_combustible,
                  v_ini + d + 2 / 24, NULL, v_lote, 'CANCELADO');
        END IF;
      END IF;
      v_ven   := ventas(d);
      v_saldo := v_ini_dia + v_rec - v_ven;
      INSERT INTO Inventario_Estacion (id_estacion, id_tipo_combustible, fecha,
                                       existencia_inicial, litros_recibidos, litros_vendidos, saldo)
      VALUES (p.id_estacion, p.id_tipo_combustible, v_ini + d, v_ini_dia, v_rec, v_ven, v_saldo);
      v_ninv := v_ninv + 1;
      v_stock := v_saldo;
    END LOOP;
  END LOOP;

  COMMIT;
  DBMS_OUTPUT.PUT_LINE('Despachos entregados: ' || v_nentregas || ' | filas de inventario: ' || v_ninv);
END;
/

-- Reclamos de calidad sobre lotes entregados (30)
INSERT INTO Reclamo_Calidad (id_estacion, id_distribucion, fecha, descripcion, estado)
SELECT x.id_estacion, x.id_distribucion, x.fecha_llegada + INTERVAL '1' DAY,
       CASE MOD(x.id_distribucion, 4)
         WHEN 0 THEN 'Posible presencia de agua en el combustible'
         WHEN 1 THEN 'Color o olor distinto al habitual'
         WHEN 2 THEN 'Clientes reportan falla de motor tras cargar'
         ELSE 'Diferencia entre litros recibidos y litros facturados'
       END,
       CASE MOD(x.id_distribucion, 3) WHEN 0 THEN 'CERRADO' WHEN 1 THEN 'EN_REVISION' ELSE 'ABIERTO' END
  FROM (SELECT id_estacion, id_distribucion, fecha_llegada
          FROM Distribucion_combustible
         WHERE estado = 'ENTREGADO' AND fecha_llegada < SYSTIMESTAMP - INTERVAL '2' DAY
         ORDER BY DBMS_RANDOM.VALUE) x
 WHERE ROWNUM <= 30;
COMMIT;

-- ---------------------------------------------------------------------
-- Verificacion
-- ---------------------------------------------------------------------
SELECT estado, COUNT(*) despachos, SUM(litros_enviados) litros FROM Distribucion_combustible GROUP BY estado;

SELECT COUNT(*) filas_inventario, MIN(fecha) desde, MAX(fecha) hasta, MIN(saldo) saldo_minimo,
       COUNT(DISTINCT id_estacion) estaciones, COUNT(DISTINCT id_tipo_combustible) combustibles
FROM Inventario_Estacion;

-- Debe dar 0: lo vendido en inventario coincide con las cargas (sin GNV)
SELECT (SELECT SUM(litros_vendidos) FROM Inventario_Estacion)
     - (SELECT SUM(t.litros_cargados) FROM Transaccion_carga t
          JOIN Tipo_Combustible c ON c.id_tipo_combustible = t.id_tipo_combustible
         WHERE c.unidad_medida = 'LITROS') AS diferencia
FROM dual;

SELECT estado, COUNT(*) reclamos FROM Reclamo_Calidad GROUP BY estado;
