# Matriz de seguridad y privilegios
## Proyecto Gestor_Combustible

### 1. Objetivo

Documentar los usuarios, roles, privilegios y restricciones
de acceso configurados en Oracle para la base de datos
del proyecto Gestor_Combustible.

Se aplica el principio de mínimo privilegio.

### 2. Usuarios de base de datos

| Usuario | Función | Rol o privilegio principal |
|---|---|---|
| COMB_OWNER | Propietario del esquema | Creación y administración de objetos propios |
| ADMIN_COMB | Administrador de usuarios y roles | ROL_ADMIN_COMB |
| APP_COMB | Usuario de la aplicación | ROL_APP_COMB |
| AUDITOR_COMB | Auditor de la base de datos | AUDIT_VIEWER y lectura de AUDITORIA_LOG |
| LECTURA_COMB | Consulta de información | ROL_LECTURA_COMB |

### 3. Matriz de roles

| Rol | Privilegios |
|---|---|
| ROL_ADMIN_COMB | CREATE SESSION, CREATE USER, ALTER USER, DROP USER, CREATE ROLE, CREATE PROFILE y ALTER PROFILE |
| ROL_APP_COMB | CREATE SESSION y permisos DML específicos sobre tablas del proyecto |
| ROL_LECTURA_COMB | CREATE SESSION y SELECT sobre tablas autorizadas |

COMB_OWNER tiene privilegios para crear y administrar los objetos
de su propio esquema, incluyendo tablas, vistas, secuencias,
procedimientos, funciones, triggers y sinónimos.

### 4. Matriz de permisos sobre tablas

| Tipo de tabla | APP_COMB | LECTURA_COMB | AUDITOR_COMB |
|---|---|---|---|
| Tablas operativas generales | SELECT, INSERT, UPDATE | SELECT | Sin acceso directo |
| TIPO_COMBUSTIBLE | SELECT | SELECT | Sin acceso directo |
| CATEGORIA_VEHICULO | SELECT | SELECT | Sin acceso directo |
| REGLA_LIMITE | SELECT | SELECT | Sin acceso directo |
| PLANTA_REFINERIA | SELECT | SELECT | Sin acceso directo |
| USUARIO_SISTEMA | SELECT, UPDATE | Sin acceso | Sin acceso directo |
| AUDITORIA_LOG | Sin acceso directo | Sin acceso | SELECT |

### 5. Restricciones de seguridad

- APP_COMB no tiene permiso DELETE sobre las tablas.
- LECTURA_COMB tiene permisos de consulta, sin modificación.
- LECTURA_COMB no puede consultar USUARIO_SISTEMA ni AUDITORIA_LOG.
- APP_COMB no puede modificar los catálogos protegidos.
- AUDITORIA_LOG no recibe permisos DML para la aplicación;
  sus registros son generados mediante un trigger.
- AUDITOR_COMB puede consultar la bitácora y cuenta con
  el privilegio de consulta de auditoría AUDIT_VIEWER.
- ADMIN_COMB administra usuarios, roles y perfiles según
  los privilegios concedidos; no es un usuario DBA.

### 6. Política de contraseñas

Perfil: PERFIL_COMBUSTIBLE

| Parámetro | Configuración |
|---|---:|
| FAILED_LOGIN_ATTEMPTS | 5 intentos |
| PASSWORD_LOCK_TIME | 1/24 (una hora) |
| PASSWORD_LIFE_TIME | 90 días |
| PASSWORD_REUSE_MAX | 5 |
| PASSWORD_GRACE_TIME | 7 días |
| IDLE_TIME | 30 minutos |

### 7. Archivos relacionados

- 01_usuarios_roles.sql
- 04_permisos_tablas.sql
- 05_auditoria_dml_critica.sql
- 06_matriz_seguridad.md

### 8. Verificación

Las verificaciones se realizaron en Oracle, dentro de FREEPDB1,
mediante las vistas DBA_USERS, DBA_ROLE_PRIVS, DBA_SYS_PRIVS,
DBA_TAB_PRIVS y DBA_PROFILES.

Se comprobó que APP_COMB no tiene el privilegio DELETE y que
LECTURA_COMB no tiene acceso a las tablas restringidas.


## Verificación de la configuración

Verificaciones realizadas en Oracle, dentro de FREEPDB1:

- Los cinco usuarios del proyecto tienen asignado PERFIL_COMBUSTIBLE
  y se encuentran en estado OPEN.
- COMB_OWNER tiene los privilegios directos necesarios para crear
  tablas, vistas, secuencias, procedimientos, triggers y sinónimos,
  además de CREATE SESSION y CREATE MATERIALIZED VIEW.
- ROL_ADMIN_COMB tiene los privilegios administrativos verificados:
  CREATE SESSION, CREATE USER, ALTER USER, DROP USER, CREATE ROLE,
  CREATE PROFILE y ALTER PROFILE.
- Se verificaron los permisos sobre las tablas mediante DBA_TAB_PRIVS.
- ROL_APP_COMB no tiene concedido el privilegio DELETE.
- Se verificaron los límites de seguridad de PERFIL_COMBUSTIBLE:
  5 intentos fallidos, 30 minutos de inactividad y vigencia de
  contraseña de 90 días, entre otros parámetros.

Resultado: configuración de usuarios, roles, privilegios y perfil
de seguridad verificada en la base de datos.
