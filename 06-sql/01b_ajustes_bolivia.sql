-- =====================================================================
-- 01b_ajustes_bolivia.sql
-- Proyecto: Gestor de Combustible (Taller de Base de Datos, UMSS)
-- Ejecutar con COMB_OWNER, DESPUES de 01_estructura.sql y ANTES de los
-- generadores 03_*.sql. Adapta el modelo a Bolivia:
--   1) La placa boliviana tiene 7 caracteres: 4 numeros + 3 letras (1234ABC).
--   2) El GNV se vende en metros cubicos (m3), no en litros.
-- Cambia solo columnas y restricciones: no se crean ni borran tablas.
-- =====================================================================

SET SQLBLANKLINES ON

-- 1) Placa: 7 caracteres, formato 4 digitos + 3 letras
ALTER TABLE Vehiculo MODIFY (placa VARCHAR2(7));
ALTER TABLE Vehiculo ADD CONSTRAINT ck_vehiculo_placa
  CHECK (REGEXP_LIKE(placa, '^[0-9]{4}[A-Z]{3}$'));

-- 2) Unidad de medida del combustible (LITROS o M3)
ALTER TABLE Tipo_Combustible ADD (unidad_medida VARCHAR2(10) DEFAULT 'LITROS' NOT NULL);
ALTER TABLE Tipo_Combustible ADD CONSTRAINT ck_tipo_unidad
  CHECK (unidad_medida IN ('LITROS','M3'));
UPDATE Tipo_Combustible SET unidad_medida = 'M3' WHERE nombre = 'GNV';
COMMIT;

-- Documentar que las cantidades usan la unidad de cada combustible
COMMENT ON COLUMN Transaccion_carga.litros_cargados IS 'Cantidad cargada en la unidad del combustible: litros, o m3 si es GNV';
COMMENT ON COLUMN Vehiculo.capacidad_tanque IS 'Capacidad del tanque en la unidad del combustible: litros, o m3 si es GNV';
COMMENT ON COLUMN Cupo.cupo_disponible_litros IS 'Cupo disponible en la unidad del combustible: litros, o m3 si es GNV';

-- Verificacion
SELECT nombre, unidad_medida FROM Tipo_Combustible ORDER BY nombre;
SELECT constraint_name, search_condition_vc FROM user_constraints WHERE constraint_name = 'CK_VEHICULO_PLACA';
