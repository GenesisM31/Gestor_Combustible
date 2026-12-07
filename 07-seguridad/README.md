# 07 - Seguridad

Scripts de configuración de usuarios, roles, privilegios y políticas
de auditoría de Oracle.

## Archivos

- `01_usuarios_roles.sql`: creación de usuarios y roles.
- `02_auditoria.sql`: políticas de auditoría administrativa y de sesiones.
- `03_consultas_auditoria.sql`: consultas generales de auditoría.
- `04_permisos_tablas.sql`: permisos sobre las tablas del proyecto.
- `05_auditoria_dml_critica.sql`: auditoría de INSERT, UPDATE y DELETE
  sobre ocho tablas críticas de COMB_OWNER.

## Consideraciones

Los scripts de creación de políticas deben ejecutarse una sola vez.
No guardar contraseñas ni archivos `.env` en el repositorio.

- `06_matriz_seguridad.md`: matriz de usuarios, roles, privilegios,
  permisos por tabla y verificaciones de seguridad.
