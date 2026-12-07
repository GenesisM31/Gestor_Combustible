-- =====================================================================
-- 02_poblacion_bd.sql  (se construye por bloques)
-- BLOQUE 1: catalogos (Tipo_Combustible, Categoria_Vehiculo)
-- Se puede ejecutar mas de una vez: usa MERGE por nombre.
-- =====================================================================
MERGE INTO Tipo_Combustible t
USING (SELECT 'GASOLINA ESPECIAL' n FROM dual UNION ALL
       SELECT 'DIESEL' FROM dual UNION ALL
       SELECT 'GASOLINA PREMIUM' FROM dual) s
ON (t.nombre = s.n)
WHEN NOT MATCHED THEN INSERT (nombre) VALUES (s.n);

MERGE INTO Categoria_Vehiculo c
USING (SELECT 'MOTOCICLETA' n, 15 l FROM dual UNION ALL
       SELECT 'AUTOMOVIL PEQUENO', 60 FROM dual UNION ALL
       SELECT 'AUTOMOVIL MEDIANO', 90 FROM dual UNION ALL
       SELECT 'CAMIONETA SUV', 130 FROM dual UNION ALL
       SELECT 'MINIBUS', 220 FROM dual UNION ALL
       SELECT 'CAMION LIVIANO', 300 FROM dual UNION ALL
       SELECT 'CAMION PESADO', 600 FROM dual) s
ON (c.nombre_categoria = s.n)
WHEN NOT MATCHED THEN INSERT (nombre_categoria, consumo_esperado_litros, periodo_dias)
VALUES (s.n, s.l, 30);

COMMIT;
