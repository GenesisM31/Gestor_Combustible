-- =====================================================================
-- 04_indices.sql   Usuario COMB_OWNER
-- Indices de apoyo a las consultas de mas uso. Oracle no crea indices solo para
-- las llaves foraneas, por eso se agregan. Si un indice ya existe se omite.
-- =====================================================================
SET SERVEROUTPUT ON

DECLARE
  PROCEDURE crear(p_nombre VARCHAR2, p_tabla VARCHAR2, p_cols VARCHAR2) IS
  BEGIN
    EXECUTE IMMEDIATE 'CREATE INDEX ' || p_nombre || ' ON ' || p_tabla || ' (' || p_cols || ')';
    DBMS_OUTPUT.PUT_LINE('Creado: ' || p_nombre);
  EXCEPTION
    WHEN OTHERS THEN
      IF SQLCODE IN (-955, -1408) THEN
        DBMS_OUTPUT.PUT_LINE('Ya existia (omitido): ' || p_nombre);
      ELSE
        RAISE;
      END IF;
  END;
BEGIN
  crear('idx_trans_asig_fecha',   'Transaccion_carga',        'id_asignacion, fecha');
  crear('idx_trans_est_fecha',    'Transaccion_carga',        'id_estacion, fecha');
  crear('idx_trans_estado_fecha', 'Transaccion_carga',        'estado_validacion, fecha');
  crear('idx_cv_vehiculo',        'Conductor_Vehiculo',       'id_vehiculo');
  crear('idx_veh_entidad',        'Vehiculo',                 'id_entidad');
  crear('idx_incump_trans',       'Incumplimiento',           'id_transaccion');
  crear('idx_alerta_incump',      'Alerta',                   'id_incumplimiento');
  crear('idx_alerta_estado_nivel','Alerta',                   'estado_atencion, nivel');
  crear('idx_dist_est_llegada',   'Distribucion_combustible', 'id_estacion, fecha_llegada');
END;
/

SELECT index_name, table_name FROM user_indexes WHERE index_name LIKE 'IDX\_%' ESCAPE '\' ORDER BY table_name, index_name;
