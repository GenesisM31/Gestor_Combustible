-- ==========================================================
-- 02_monitoreo_oracle.sql
-- Monitoreo de Oracle - Proyecto Gestor_Combustible
-- Consultas de solo lectura
-- ==========================================================

ALTER SESSION SET CONTAINER = FREEPDB1;

SET LINESIZE 200
SET PAGESIZE 100
SET TRIMSPOOL ON

PROMPT ==========================================
PROMPT 1. ESTADO DE LA INSTANCIA
PROMPT ==========================================

SELECT INSTANCE_NAME, STATUS, DATABASE_STATUS, STARTUP_TIME
FROM V$INSTANCE;

PROMPT ==========================================
PROMPT 2. ESTADO DE LA BASE DE DATOS
PROMPT ==========================================

SELECT NAME, OPEN_MODE, DATABASE_ROLE
FROM V$DATABASE;

PROMPT ==========================================
PROMPT 3. SESIONES POR ESTADO Y TIPO
PROMPT ==========================================

SELECT STATUS, TYPE, COUNT(*) AS TOTAL
FROM V$SESSION
GROUP BY STATUS, TYPE
ORDER BY TYPE, STATUS;

PROMPT ==========================================
PROMPT 4. SESIONES POR USUARIO
PROMPT ==========================================

SELECT USERNAME, STATUS, COUNT(*) AS TOTAL
FROM V$SESSION
WHERE USERNAME IS NOT NULL
GROUP BY USERNAME, STATUS
ORDER BY USERNAME, STATUS;

PROMPT ==========================================
PROMPT 5. ESPACIO DE TABLESPACES
PROMPT ==========================================

SELECT
    D.TABLESPACE_NAME,
    ROUND(D.TOTAL_MB, 2) AS TOTAL_MB,
    ROUND(NVL(F.FREE_MB, 0), 2) AS LIBRE_MB,
    ROUND(D.TOTAL_MB - NVL(F.FREE_MB, 0), 2) AS USADO_MB,
    ROUND((D.TOTAL_MB - NVL(F.FREE_MB, 0)) / D.TOTAL_MB * 100, 2) AS PORCENTAJE_USADO
FROM
    (SELECT TABLESPACE_NAME, SUM(BYTES)/1024/1024 AS TOTAL_MB
     FROM DBA_DATA_FILES
     GROUP BY TABLESPACE_NAME) D
LEFT JOIN
    (SELECT TABLESPACE_NAME, SUM(BYTES)/1024/1024 AS FREE_MB
     FROM DBA_FREE_SPACE
     GROUP BY TABLESPACE_NAME) F
ON D.TABLESPACE_NAME = F.TABLESPACE_NAME
ORDER BY D.TABLESPACE_NAME;

PROMPT ==========================================
PROMPT 6. SESIONES ACTIVAS DE USUARIOS
PROMPT ==========================================

SELECT USERNAME, MACHINE, PROGRAM, SQL_ID, EVENT, WAIT_CLASS, LAST_CALL_ET
FROM V$SESSION
WHERE STATUS = 'ACTIVE'
AND TYPE = 'USER';

PROMPT ==========================================
PROMPT FIN DEL MONITOREO ORACLE
PROMPT ==========================================

EXIT;
