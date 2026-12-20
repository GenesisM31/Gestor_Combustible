-- =====================================================================
-- 03b_generador_vehiculos.sql
-- Proyecto: Gestor de Combustible (Taller de Base de Datos, UMSS)
-- Requiere: 01_estructura.sql y 02_datos.sql ya ejecutados, con COMB_OWNER.
-- PARTE B: vehiculos, asignaciones y cupos. Requiere 03a y 01b ya ejecutados.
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
-- 3. Vehiculos (1494), asignaciones y cupos
--    Categorias: 55% automovil, 20% camioneta, 15% moto, 10% camion.
--    El 12% de los vehiculos se asigna a 8 empresas "flota" (propietarios
--    con muchos vehiculos, para la regla RN-06). Cada vehiculo tiene una
--    asignacion vigente y el 10% tiene ademas una historica vencida.
-- ---------------------------------------------------------------------
DECLARE
  TYPE t_str IS VARRAY(10) OF VARCHAR2(40);
  TYPE t_num IS TABLE OF NUMBER;
  m_auto t_str := t_str('Toyota Corolla','Suzuki Swift','Nissan Sentra','Hyundai Accent','Kia Rio','Chevrolet Sail');
  m_cam  t_str := t_str('Toyota Hilux','Nissan Frontier','Mitsubishi L200','Ford Ranger');
  m_cion t_str := t_str('Hino 500','Isuzu NPR','Volvo FH','Scania R');
  m_moto t_str := t_str('Honda XR150','Yamaha FZ','Suzuki GN125','Bajaj Pulsar');
  v_ent  t_num;
  v_emp  t_num;
  v_cond t_num;
  id_auto NUMBER; id_cam NUMBER; id_cion NUMBER; id_moto NUMBER;
  c_auto  NUMBER; c_cam  NUMBER; c_cion  NUMBER; c_moto  NUMBER;
  id_gas  NUMBER; id_die NUMBER; id_gnv  NUMBER;
  v_cat NUMBER; v_comb NUMBER; v_cons NUMBER; v_tanque NUMBER; v_cc NUMBER;
  v_mm VARCHAR2(40); v_prop NUMBER; v_idv NUMBER; v_r NUMBER;
  v_idc NUMBER; v_nc NUMBER;
BEGIN
  SELECT id_categoria, consumo_esperado_litros INTO id_auto, c_auto FROM Categoria_Vehiculo WHERE nombre_categoria = 'AUTOMOVIL';
  SELECT id_categoria, consumo_esperado_litros INTO id_cam,  c_cam  FROM Categoria_Vehiculo WHERE nombre_categoria = 'CAMIONETA';
  SELECT id_categoria, consumo_esperado_litros INTO id_cion, c_cion FROM Categoria_Vehiculo WHERE nombre_categoria = 'CAMION';
  SELECT id_categoria, consumo_esperado_litros INTO id_moto, c_moto FROM Categoria_Vehiculo WHERE nombre_categoria = 'MOTO';
  SELECT id_tipo_combustible INTO id_gas FROM Tipo_Combustible WHERE nombre = 'GASOLINA ESPECIAL';
  SELECT id_tipo_combustible INTO id_die FROM Tipo_Combustible WHERE nombre = 'DIESEL';
  SELECT id_tipo_combustible INTO id_gnv FROM Tipo_Combustible WHERE nombre = 'GNV';

  SELECT id_entidad BULK COLLECT INTO v_ent FROM Entidad ORDER BY id_entidad;
  SELECT id_entidad BULK COLLECT INTO v_emp
    FROM (SELECT id_entidad FROM Entidad WHERE tipo_entidad = 'EMPRESA' ORDER BY id_entidad)
   WHERE ROWNUM <= 8;
  SELECT id_conductor BULK COLLECT INTO v_cond FROM Conductores WHERE LENGTH(ci_dni) = 8 ORDER BY id_conductor;

  v_nc := v_cond.COUNT;

  FOR i IN 1..1494 LOOP
    v_r := DBMS_RANDOM.VALUE(0, 1);
    IF v_r < 0.55 THEN
      v_cat := id_auto; v_cons := c_auto;
      v_mm := m_auto(TRUNC(DBMS_RANDOM.VALUE(1, m_auto.COUNT + 1)));
      v_tanque := ROUND(DBMS_RANDOM.VALUE(35, 60));
      v_cc := ROUND(DBMS_RANDOM.VALUE(1100, 2000));
      IF DBMS_RANDOM.VALUE(0, 1) < 0.9 THEN v_comb := id_gas; ELSE v_comb := id_gnv; END IF;
      -- El GNV se mide en metros cubicos (m3), no en litros: capacidad y cupo en m3
      IF v_comb = id_gnv THEN
        v_tanque := ROUND(DBMS_RANDOM.VALUE(10, 20));
        v_cons := 100;
      END IF;
    ELSIF v_r < 0.75 THEN
      v_cat := id_cam; v_cons := c_cam;
      v_mm := m_cam(TRUNC(DBMS_RANDOM.VALUE(1, m_cam.COUNT + 1)));
      v_tanque := ROUND(DBMS_RANDOM.VALUE(60, 90));
      v_cc := ROUND(DBMS_RANDOM.VALUE(2400, 3200));
      v_comb := id_die;
    ELSIF v_r < 0.90 THEN
      v_cat := id_moto; v_cons := c_moto;
      v_mm := m_moto(TRUNC(DBMS_RANDOM.VALUE(1, m_moto.COUNT + 1)));
      v_tanque := ROUND(DBMS_RANDOM.VALUE(8, 15));
      v_cc := ROUND(DBMS_RANDOM.VALUE(110, 250));
      v_comb := id_gas;
    ELSE
      v_cat := id_cion; v_cons := c_cion;
      v_mm := m_cion(TRUNC(DBMS_RANDOM.VALUE(1, m_cion.COUNT + 1)));
      v_tanque := ROUND(DBMS_RANDOM.VALUE(150, 300));
      v_cc := ROUND(DBMS_RANDOM.VALUE(5000, 12000));
      v_comb := id_die;
    END IF;

    IF DBMS_RANDOM.VALUE(0, 1) < 0.12 THEN
      v_prop := v_emp(TRUNC(DBMS_RANDOM.VALUE(1, v_emp.COUNT + 1)));
    ELSE
      v_prop := v_ent(TRUNC(DBMS_RANDOM.VALUE(1, v_ent.COUNT + 1)));
    END IF;

    INSERT INTO Vehiculo (placa, vin, marca, modelo, anio, cilindrada_cc, capacidad_tanque,
                          id_tipo_combustible, id_categoria, id_entidad, estado)
    VALUES (TO_CHAR(1000 + MOD(i * 37, 9000)) || CHR(65 + MOD(TRUNC(i / 676), 26)) || CHR(65 + MOD(TRUNC(i / 26), 26)) || CHR(65 + MOD(i, 26)),
            'VIN' || LPAD(TO_CHAR(i + 1000), 13, '0'),
            SUBSTR(v_mm, 1, INSTR(v_mm, ' ') - 1),
            SUBSTR(v_mm, INSTR(v_mm, ' ') + 1),
            ROUND(DBMS_RANDOM.VALUE(2008, 2024)), v_cc, v_tanque,
            v_comb, v_cat, v_prop, 'ACTIVO')
    RETURNING id_vehiculo INTO v_idv;

    -- asignacion vigente
    v_idc := v_cond(MOD(i - 1, v_nc) + 1);
    INSERT INTO Conductor_Vehiculo (id_conductor, id_vehiculo, fecha_asignacion, fecha_fin, estado_permiso)
    VALUES (v_idc, v_idv, DATE '2026-01-01', NULL, 'VIGENTE');

    -- asignacion historica (10% de los vehiculos)
    IF MOD(i, 10) = 0 THEN
      v_idc := v_cond(MOD(i + 499, v_nc) + 1);
      INSERT INTO Conductor_Vehiculo (id_conductor, id_vehiculo, fecha_asignacion, fecha_fin, estado_permiso)
      VALUES (v_idc, v_idv, DATE '2025-01-01', DATE '2025-12-31', 'VENCIDO');
    END IF;

    -- cupo mensual = consumo esperado de la categoria
    INSERT INTO Cupo (id_vehiculo, cupo_disponible_litros, fecha_actualizada)
    VALUES (v_idv, v_cons, SYSTIMESTAMP);
  END LOOP;

  COMMIT;
  DBMS_OUTPUT.PUT_LINE('Vehiculos, asignaciones y cupos generados.');
END;
/

-- ---------------------------------------------------------------------
-- 4. Verificacion (esperado: 20, 900, 1000, 1500, 1649, 1500)
-- ---------------------------------------------------------------------
SELECT 'ESTACIONES' tabla, COUNT(*) filas FROM Estacion_servicio
UNION ALL SELECT 'ENTIDADES',    COUNT(*) FROM Entidad
UNION ALL SELECT 'CONDUCTORES',  COUNT(*) FROM Conductores
UNION ALL SELECT 'VEHICULOS',    COUNT(*) FROM Vehiculo
UNION ALL SELECT 'ASIGNACIONES', COUNT(*) FROM Conductor_Vehiculo
UNION ALL SELECT 'CUPOS',        COUNT(*) FROM Cupo;

SELECT c.nombre_categoria, COUNT(*) vehiculos
FROM Vehiculo v JOIN Categoria_Vehiculo c ON c.id_categoria = v.id_categoria
GROUP BY c.nombre_categoria ORDER BY vehiculos DESC;
