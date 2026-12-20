-- ==========================================================
-- 03_monitoreo_rendimiento.sql
-- Monitoreo de rendimiento de Oracle
-- Consultas de solo lectura
-- ==========================================================

ALTER SESSION SET CONTAINER = FREEPDB1;

SET LINESIZE 220
SET PAGESIZE 50
SET TRIMSPOOL ON

COLUMN EVENT FORMAT A40
COLUMN WAIT_CLASS FORMAT A20
COLUMN SQL_TEXT FORMAT A65
COLUMN NAME FORMAT A35
COLUMN FILE_NAME FORMAT A65

PROMPT ==========================================
PROMPT 1. EVENTOS DE ESPERA DE ORACLE
PROMPT ==========================================

SELECT EVENT, WAIT_CLASS, TOTAL_WAITS,
       ROUND(TIME_WAITED_MICRO, 2) AS TIME_WAITED_MICRO
FROM V$SYSTEM_EVENT
WHERE WAIT_CLASS <> 'Idle'
ORDER BY TIME_WAITED_MICRO DESC
FETCH FIRST 10 ROWS ONLY;

PROMPT ==========================================
PROMPT 2. ESTADISTICAS GENERALES DE ACTIVIDAD
PROMPT ==========================================

SELECT NAME, VALUE
FROM V$SYSSTAT
WHERE NAME IN (
    'CPU used by this session',
    'user commits',
    'user rollbacks',
    'physical reads',
    'physical writes',
    'session logical reads'
)
ORDER BY NAME;

PROMPT ==========================================
PROMPT 3. ARCHIVOS CON MAYOR ACTIVIDAD DE I/O
PROMPT ==========================================

SELECT D.FILE_NAME,
       F.PHYRDS AS LECTURAS_FISICAS,
       F.PHYWRTS AS ESCRITURAS_FISICAS,
       F.READTIM AS TIEMPO_LECTURA,
       F.WRITETIM AS TIEMPO_ESCRITURA
FROM V$FILESTAT F
JOIN DBA_DATA_FILES D
ON F.FILE# = D.FILE_ID
ORDER BY F.PHYRDS + F.PHYWRTS DESC
FETCH FIRST 10 ROWS ONLY;

PROMPT ==========================================
PROMPT 4. CONSULTAS SQL CON MAYOR TIEMPO ACUMULADO
PROMPT ==========================================

SELECT *
FROM (
    SELECT SQL_ID,
           EXECUTIONS,
           ROUND(ELAPSED_TIME / 1000000, 2) AS SEGUNDOS,
           ROUND(CPU_TIME / 1000000, 2) AS CPU_SEGUNDOS,
           BUFFER_GETS,
           DISK_READS,
           SUBSTR(SQL_TEXT, 1, 65) AS SQL_TEXT
    FROM V$SQLSTATS
    WHERE EXECUTIONS > 0
    ORDER BY ELAPSED_TIME DESC
)
WHERE ROWNUM <= 10;

PROMPT ==========================================
PROMPT FIN DEL MONITOREO DE RENDIMIENTO
PROMPT ==========================================

EXIT;
