-- ============================================================
-- Proyecto: Gestor_Combustible
-- Objetivo: resumir los eventos de auditoria por usuario,
--           operacion y codigo de resultado.
-- Ejecucion: SYSDBA en FREEPDB1.
-- Solo consultas: no modifica datos ni configuraciones.
-- ============================================================

ALTER SESSION SET CONTAINER = FREEPDB1;

SET LINESIZE 160
SET PAGESIZE 50

COLUMN DBUSERNAME FORMAT A22
COLUMN ACTION_NAME FORMAT A22

PROMPT ==========================================
PROMPT RESUMEN DE EVENTOS DE AUDITORIA
PROMPT ==========================================

SELECT DBUSERNAME,
       ACTION_NAME,
       RETURN_CODE,
       COUNT(*) AS TOTAL_EVENTOS,
       MIN(EVENT_TIMESTAMP) AS PRIMER_EVENTO,
       MAX(EVENT_TIMESTAMP) AS ULTIMO_EVENTO
FROM UNIFIED_AUDIT_TRAIL
WHERE UNIFIED_AUDIT_POLICIES LIKE '%POL_ADMIN%'
   OR UNIFIED_AUDIT_POLICIES LIKE '%POL_DML_CRITICO%'
   OR UNIFIED_AUDIT_POLICIES LIKE '%POL_SESIONES%'
GROUP BY DBUSERNAME, ACTION_NAME, RETURN_CODE
ORDER BY TOTAL_EVENTOS DESC;

PROMPT ==========================================
PROMPT INTERPRETACION
PROMPT RETURN_CODE = 0: operacion exitosa.
PROMPT RETURN_CODE distinto de 0: operacion con error.
PROMPT ==========================================

EXIT;
