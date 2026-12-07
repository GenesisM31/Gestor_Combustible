-- Proyecto: Gestor_Combustible
-- Objetivo: consultar los eventos de auditoría DML.
-- Ejecutar como SYS o usuario con permisos de consulta de auditoría.

ALTER SESSION SET CONTAINER = FREEPDB1;

SELECT EVENT_TIMESTAMP,
       DBUSERNAME,
       ACTION_NAME,
       OBJECT_SCHEMA,
       OBJECT_NAME,
       RETURN_CODE,
       UNIFIED_AUDIT_POLICIES
FROM UNIFIED_AUDIT_TRAIL
WHERE UNIFIED_AUDIT_POLICIES LIKE '%POL_DML_CRITICO%'
ORDER BY EVENT_TIMESTAMP DESC
FETCH FIRST 50 ROWS ONLY;
