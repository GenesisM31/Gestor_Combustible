-- =====================================================================
-- 05b_vista_cobro_subsidio.sql   Usuario COMB_OWNER   (requiere 01c, 03c y 05)
-- Regla: cada vehiculo tiene un cupo MENSUAL a precio subvencionado. Los litros
-- cargados dentro del cupo del mes se cobran al precio subvencionado; los que
-- lo superan, al precio internacional.
-- NOTA: los precios son de REFERENCIA (sinteticos). Cambiarlos por los oficiales si se tienen.
-- =====================================================================
SET DEFINE OFF

-- 1) Precios de referencia (Bs por litro; GNV Bs por m3), vigentes desde el inicio del periodo
INSERT INTO Precio_Combustible (id_tipo_combustible, tipo_precio, precio_litro, vigente_desde)
SELECT t.id_tipo_combustible, p.tipo, p.precio, DATE '2026-01-01'
  FROM (SELECT 'GASOLINA ESPECIAL' n, 'SUBVENCIONADO' tipo, 3.74 precio FROM dual UNION ALL
        SELECT 'GASOLINA ESPECIAL', 'INTERNACIONAL', 8.50 FROM dual UNION ALL
        SELECT 'DIESEL',            'SUBVENCIONADO', 3.72 FROM dual UNION ALL
        SELECT 'DIESEL',            'INTERNACIONAL', 9.00 FROM dual UNION ALL
        SELECT 'GASOLINA PREMIUM',  'SUBVENCIONADO', 6.50 FROM dual UNION ALL
        SELECT 'GASOLINA PREMIUM',  'INTERNACIONAL', 8.90 FROM dual UNION ALL
        SELECT 'GNV',               'SUBVENCIONADO', 1.66 FROM dual UNION ALL
        SELECT 'GNV',               'INTERNACIONAL', 3.20 FROM dual) p
  JOIN Tipo_Combustible t ON t.nombre = p.n
 WHERE NOT EXISTS (SELECT 1 FROM Precio_Combustible x
                    WHERE x.id_tipo_combustible = t.id_tipo_combustible
                      AND x.tipo_precio = p.tipo AND x.vigente_desde = DATE '2026-01-01');

-- 2) Cupo mensual subvencionado = 150% del consumo esperado de la categoria (vehiculos en litros)
UPDATE Cupo c
   SET cupo_disponible_litros =
         (SELECT ROUND(cat.consumo_esperado_litros * 1.5, 2)
            FROM Vehiculo v JOIN Categoria_Vehiculo cat ON cat.id_categoria = v.id_categoria
           WHERE v.id_vehiculo = c.id_vehiculo),
       fecha_actualizada = SYSTIMESTAMP
 WHERE c.id_vehiculo IN (SELECT v.id_vehiculo FROM Vehiculo v
                           JOIN Tipo_Combustible t ON t.id_tipo_combustible = v.id_tipo_combustible
                          WHERE t.unidad_medida = 'LITROS');
COMMIT;

-- 3) Vista: cobro de cada carga segun el cupo mensual del vehiculo
CREATE OR REPLACE VIEW vw_cobro_carga AS
SELECT x.id_transaccion, x.id_vehiculo, x.fecha, x.mes, x.combustible, x.unidad,
       x.litros_cargados, x.cupo_mensual, x.acumulado_previo,
       x.litros_subvencionados,
       x.litros_cargados - x.litros_subvencionados AS litros_internacional,
       x.precio_sub, x.precio_int,
       ROUND(x.litros_subvencionados * x.precio_sub, 2) AS monto_subvencionado,
       ROUND((x.litros_cargados - x.litros_subvencionados) * x.precio_int, 2) AS monto_internacional,
       ROUND(x.litros_subvencionados * x.precio_sub
             + (x.litros_cargados - x.litros_subvencionados) * x.precio_int, 2) AS monto_a_cobrar
  FROM (SELECT t.id_transaccion, cv.id_vehiculo, t.fecha, TRUNC(t.fecha, 'MM') AS mes,
               c.nombre AS combustible, c.unidad_medida AS unidad,
               t.litros_cargados, cu.cupo_disponible_litros AS cupo_mensual,
               NVL(SUM(t.litros_cargados) OVER (PARTITION BY cv.id_vehiculo, TRUNC(t.fecha, 'MM')
                        ORDER BY t.fecha, t.id_transaccion
                        ROWS BETWEEN UNBOUNDED PRECEDING AND 1 PRECEDING), 0) AS acumulado_previo,
               GREATEST(0, LEAST(t.litros_cargados,
                    cu.cupo_disponible_litros - NVL(SUM(t.litros_cargados) OVER (
                        PARTITION BY cv.id_vehiculo, TRUNC(t.fecha, 'MM')
                        ORDER BY t.fecha, t.id_transaccion
                        ROWS BETWEEN UNBOUNDED PRECEDING AND 1 PRECEDING), 0))) AS litros_subvencionados,
               psub.precio_litro AS precio_sub, pint.precio_litro AS precio_int
          FROM Transaccion_carga t
          JOIN Conductor_Vehiculo cv ON cv.id_asignacion = t.id_asignacion
          JOIN Tipo_Combustible c    ON c.id_tipo_combustible = t.id_tipo_combustible
          JOIN Cupo cu               ON cu.id_vehiculo = cv.id_vehiculo
          JOIN Precio_Combustible psub ON psub.id_tipo_combustible = t.id_tipo_combustible
               AND psub.tipo_precio = 'SUBVENCIONADO'
               AND TRUNC(t.fecha) BETWEEN psub.vigente_desde AND NVL(psub.vigente_hasta, DATE '2999-12-31')
          JOIN Precio_Combustible pint ON pint.id_tipo_combustible = t.id_tipo_combustible
               AND pint.tipo_precio = 'INTERNACIONAL'
               AND TRUNC(t.fecha) BETWEEN pint.vigente_desde AND NVL(pint.vigente_hasta, DATE '2999-12-31')) x;

-- 4) Vista resumen por mes (para el dashboard)
CREATE OR REPLACE VIEW vw_subsidio_resumen_mensual AS
SELECT mes, unidad,
       COUNT(*)                          AS cargas,
       SUM(litros_subvencionados)        AS litros_subvencionados,
       SUM(litros_internacional)         AS litros_internacional,
       ROUND(100 * SUM(litros_internacional) / SUM(litros_cargados), 2) AS pct_a_precio_internacional,
       SUM(monto_subvencionado)          AS monto_subvencionado,
       SUM(monto_internacional)          AS monto_internacional,
       SUM(monto_a_cobrar)               AS monto_total
  FROM vw_cobro_carga
 GROUP BY mes, unidad;

GRANT SELECT ON Precio_Combustible          TO APP_COMB, LECTURA_COMB, AUDITOR_COMB;
GRANT SELECT ON vw_cobro_carga              TO APP_COMB, LECTURA_COMB, AUDITOR_COMB;
GRANT SELECT ON vw_subsidio_resumen_mensual TO APP_COMB, LECTURA_COMB, AUDITOR_COMB;

-- 5) Verificacion
SELECT tipo_precio, COUNT(*) filas FROM Precio_Combustible GROUP BY tipo_precio;
SELECT * FROM vw_subsidio_resumen_mensual WHERE unidad = 'LITROS' ORDER BY mes;
-- Porcentaje de vehiculos-mes que superan su cupo (deberia ser una minoria)
SELECT COUNT(*) vehiculos_mes,
       SUM(CASE WHEN exceso > 0 THEN 1 ELSE 0 END) con_exceso,
       ROUND(100 * SUM(CASE WHEN exceso > 0 THEN 1 ELSE 0 END) / COUNT(*), 1) pct_con_exceso
  FROM (SELECT id_vehiculo, mes, SUM(litros_internacional) exceso FROM vw_cobro_carga GROUP BY id_vehiculo, mes);
