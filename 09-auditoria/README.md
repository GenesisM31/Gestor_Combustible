# 09 - Auditoría

Consultas para revisar los eventos registrados por Oracle Unified Auditing.

## Archivos

- `01_verificar_registros_auditoria.sql`: consulta eventos asociados
  a la política POL_DML_CRITICO.

## Verificación

La política POL_DML_CRITICO fue creada y habilitada en FREEPDB1.
Se realizó una operación UPDATE controlada sobre COMB_OWNER.VEHICULO
y se verificó su registro en UNIFIED_AUDIT_TRAIL.

La evidencia confirma:
- Usuario: SYS
- Operación: UPDATE
- Esquema: COMB_OWNER
- Tabla: VEHICULO
- Política: POL_DML_CRITICO

También se verificaron operaciones INSERT y DELETE controladas
sobre COMB_OWNER.VEHICULO. Los tres eventos fueron encontrados
en UNIFIED_AUDIT_TRAIL asociados a POL_DML_CRITICO.
La fila temporal de prueba fue eliminada después de la verificación.
