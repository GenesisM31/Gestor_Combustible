-- =====================================================================
-- 03a_generador_estaciones_personas.sql
-- Proyecto: Gestor de Combustible (Taller de Base de Datos, UMSS)
-- Requiere: 01_estructura.sql y 02_datos.sql ya ejecutados, con COMB_OWNER.
-- PARTE A: estaciones, propietarios y conductores. Despues ejecutar 03b.
-- Agrega datos SINTETICOS (inventados) sobre los datos pequenos de 02_datos.sql:
--   estaciones .... 4  + 16   = 20
--   propietarios .. 5  + 895  = 900  (cada 10 es EMPRESA)
--   conductores ... 6  + 994  = 1000
--   vehiculos ..... 6  + 1494 = 1500
-- Tambien crea asignaciones conductor-vehiculo (vigentes y algunas historicas)
-- y un cupo por vehiculo.
--
-- NO es idempotente: si se ejecuta dos veces falla por valores unicos.
-- Para repetir: ejecutar 00_reset.sql, luego 02_datos.sql y luego este script.
-- =====================================================================

SET DEFINE OFF
SET SERVEROUTPUT ON
SET SQLBLANKLINES ON

-- Semilla fija: la generacion aleatoria es repetible
EXEC DBMS_RANDOM.SEED(2026);

-- ---------------------------------------------------------------------
-- 1. Estaciones de servicio (16 nuevas, 20 en total)
-- ---------------------------------------------------------------------
INSERT INTO Estacion_servicio (codigo_anh, nombre, departamento, localidad, ubicacion_geo, latitud, longitud, estado)
SELECT e.cod, e.nom, e.dep, e.loc, e.ubi, e.lat, e.lon, 'ACTIVO'
FROM (SELECT 'ANH-CBBA-004' cod, 'Estacion Cochabamba Norte' nom, 'Cochabamba' dep, 'Cochabamba' loc, 'Av. Ayacucho y Uyuni' ubi, -17.370000 lat, -66.160000 lon FROM dual UNION ALL
      SELECT 'ANH-CBBA-005', 'Estacion Cochabamba Sur',   'Cochabamba', 'Cochabamba', 'Av. Petrolera km 3',          -17.410000, -66.150000 FROM dual UNION ALL
      SELECT 'ANH-CBBA-006', 'Estacion Tiquipaya',        'Cochabamba', 'Tiquipaya',  'Av. Principal',               -17.335000, -66.215000 FROM dual UNION ALL
      SELECT 'ANH-CBBA-007', 'Estacion Colcapirhua',      'Cochabamba', 'Colcapirhua','Av. Blanco Galindo km 9',     -17.395000, -66.230000 FROM dual UNION ALL
      SELECT 'ANH-CBBA-008', 'Estacion Vinto',            'Cochabamba', 'Vinto',      'Carretera a Oruro km 18',     -17.390000, -66.315000 FROM dual UNION ALL
      SELECT 'ANH-CBBA-009', 'Estacion Sipe Sipe',        'Cochabamba', 'Sipe Sipe',  'Carretera a Oruro km 25',     -17.445000, -66.355000 FROM dual UNION ALL
      SELECT 'ANH-CBBA-010', 'Estacion Punata',           'Cochabamba', 'Punata',     'Plaza principal',             -17.545000, -65.835000 FROM dual UNION ALL
      SELECT 'ANH-CBBA-011', 'Estacion Cliza',            'Cochabamba', 'Cliza',      'Carretera al Valle Alto',     -17.590000, -65.930000 FROM dual UNION ALL
      SELECT 'ANH-SCZ-002',  'Estacion Santa Cruz Equipetrol', 'Santa Cruz', 'Santa Cruz de la Sierra', 'Av. San Martin', -17.760000, -63.195000 FROM dual UNION ALL
      SELECT 'ANH-SCZ-003',  'Estacion Santa Cruz Plan 3000',  'Santa Cruz', 'Santa Cruz de la Sierra', 'Av. Che Guevara', -17.820000, -63.140000 FROM dual UNION ALL
      SELECT 'ANH-LPZ-001',  'Estacion La Paz Centro',    'La Paz',    'La Paz',   'Av. Mariscal Santa Cruz',     -16.500000, -68.150000 FROM dual UNION ALL
      SELECT 'ANH-LPZ-002',  'Estacion El Alto Ceja',     'La Paz',    'El Alto',  'Av. 6 de Marzo',              -16.505000, -68.163000 FROM dual UNION ALL
      SELECT 'ANH-ORU-001',  'Estacion Oruro Centro',     'Oruro',     'Oruro',    'Av. 6 de Octubre',            -17.970000, -67.115000 FROM dual UNION ALL
      SELECT 'ANH-PTS-001',  'Estacion Potosi',           'Potosi',    'Potosi',   'Av. Villazon',                -19.583000, -65.753000 FROM dual UNION ALL
      SELECT 'ANH-SRE-001',  'Estacion Sucre',            'Chuquisaca','Sucre',    'Av. Hernando Siles',          -19.048000, -65.260000 FROM dual UNION ALL
      SELECT 'ANH-TJA-001',  'Estacion Tarija',           'Tarija',    'Tarija',   'Av. La Paz',                  -21.535000, -64.730000 FROM dual) e;

COMMIT;

-- ---------------------------------------------------------------------
-- 2. Propietarios (895) y conductores (994)
--    Los CI/NIT son inventados y no coinciden con los de 02_datos.sql.
-- ---------------------------------------------------------------------
DECLARE
  TYPE t_str IS VARRAY(20) OF VARCHAR2(30);
  v_nom t_str := t_str('Juan','Maria','Carlos','Ana','Luis','Rosa','Pedro','Carmen','Jorge','Elena',
                       'Miguel','Julia','Roberto','Sofia','Fernando','Patricia','Diego','Laura','Marco','Silvia');
  v_ape t_str := t_str('Perez','Rojas','Mamani','Quispe','Flores','Choque','Vargas','Gutierrez','Condori','Torrez',
                       'Salazar','Ticona','Arce','Mendoza','Cruz','Camacho','Rios','Villca','Lopez','Paz');
  v_ci  VARCHAR2(20);
BEGIN
  FOR i IN 1..895 LOOP
    IF MOD(i, 10) = 0 THEN
      INSERT INTO Entidad (nombre_entidad, tipo_entidad, ci_nit, estado)
      VALUES ('Transportes ' || v_ape(MOD(i, 20) + 1) || ' ' || i || ' SRL',
              'EMPRESA', '3' || LPAD(i, 9, '0'), 'ACTIVO');
    ELSE
      INSERT INTO Entidad (nombre_entidad, tipo_entidad, ci_nit, estado)
      VALUES (v_nom(MOD(i, 20) + 1) || ' ' || v_ape(MOD(TRUNC(i / 20), 20) + 1) || ' ' || v_ape(MOD(i * 7, 20) + 1),
              'PERSONA', '2' || LPAD(i, 7, '0'), 'ACTIVO');
    END IF;
  END LOOP;

  FOR i IN 1..994 LOOP
    v_ci := '1' || LPAD(i, 7, '0');
    INSERT INTO Conductores (ci_dni, nombre_completo, huella_hash, estado)
    VALUES (v_ci,
            v_nom(MOD(i * 3, 20) + 1) || ' ' || v_ape(MOD(TRUNC(i / 20) + 5, 20) + 1) || ' ' || v_ape(MOD(i * 11, 20) + 1),
            RAWTOHEX(STANDARD_HASH(v_ci, 'SHA256')),   -- hash sintetico, nunca biometria real
            'ACTIVO');
  END LOOP;

  COMMIT;
  DBMS_OUTPUT.PUT_LINE('Propietarios y conductores generados.');
END;
/

