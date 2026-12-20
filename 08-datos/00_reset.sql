-- =====================================================================
-- 00_reset.sql
-- Proyecto: Gestor de Combustible (Taller de Base de Datos, UMSS)
-- Ejecutar con COMB_OWNER. BORRA TODOS LOS DATOS de las 20 tablas
-- (no borra las tablas ni los demas objetos). Despues se vuelve a cargar
-- con 02_datos.sql y los generadores 03_*.sql.
-- =====================================================================

SET SQLBLANKLINES ON

DELETE FROM Alerta;
DELETE FROM Incumplimiento;
DELETE FROM Transaccion_carga;
DELETE FROM Cupo;
DELETE FROM Formulario_Bidones;
DELETE FROM Reclamo_Calidad;
DELETE FROM Inventario_Estacion;
DELETE FROM Distribucion_combustible;
DELETE FROM Conductor_Vehiculo;
DELETE FROM Vehiculo;
DELETE FROM Entidad;
DELETE FROM Conductores;
DELETE FROM Estacion_servicio;
DELETE FROM Planta_Refineria;
DELETE FROM Regla_limite;
DELETE FROM Categoria_Vehiculo;
DELETE FROM Precio_Combustible;
DELETE FROM Tipo_Combustible;
DELETE FROM Usuario_Sistema;
DELETE FROM Auditoria_Log;
COMMIT;
