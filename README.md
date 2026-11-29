# CrediYa

Programa de consola para gestionar empleados, clientes, préstamos y pagos. Java 17, JDBC, MySQL y Maven.
Todos los datos de ejemplo son ficticios.

## Funciones

- **Cliente:** solicita préstamos y consulta los suyos, con saldo y estado.
- **Administrador:** gestiona empleados y clientes, decide préstamos, registra abonos y ve reportes.

## Reglas

- El préstamo nuevo queda `pendiente`. Interés total del 5 % y tope de 5 veces los ingresos.
- Vence una cuota cada 30 días. Es **moroso** quien no ha pagado lo que ya venció. La última cuota absorbe el redondeo.
- Solo se abonan préstamos aprobados, sin superar el saldo. Al llegar a cero quedan `pagado`.
- Un préstamo con abonos no puede cambiar de estado.

## Estructura

| Paquete | Qué hace |
|---|---|
| `consola` | Menús, entrada y salida |
| `servicio` | Reglas del negocio y transacciones |
| `repositorio` | Consultas SQL con `PreparedStatement` |
| `modelo` | Datos del sistema |
| `seguridad` | Hash de claves con PBKDF2 y sal |
| `config` | Conexión a MySQL |

## Cómo ejecutarlo

Necesitas Java 17 o superior, MySQL Server y Maven (NetBeans lo incluye).

1. En MySQL Workbench o en el cliente `mysql`, crea una base **nueva** y carga los scripts:

   ```sql
   CREATE DATABASE crediya_db;
   USE crediya_db;
   SOURCE sql/schema.sql;
   SOURCE sql/datos.sql;
   ```

   `SOURCE` funciona en el cliente `mysql`. En Workbench, abre y ejecuta cada archivo.

   Si tenías la versión anterior, la estructura cambió: usa una base nueva.

2. Define las variables de entorno `DB_URL`, `DB_USER` y `DB_PASSWORD` (mira `.env.example`).
   Sin ellas se usa `crediya_db` en `localhost`, con el usuario `root` y sin contraseña.
   Nunca escribas tu contraseña en el código.

3. Ejecuta:

   ```
   mvn compile exec:java
   ```

## Usuarios de ejemplo

| Rol | Documento | Clave |
|---|---|---|
| Administrador | 1001 | admin123 |
| Cliente | 2001 | carlos123 |
| Cliente | 2002 | ana12345 |
| Cliente | 2003 | pedro123 |

Son solo para pruebas locales.

## Pruebas

```
mvn test
```

Las pruebas de reglas y claves no necesitan base de datos. Las de integración con MySQL se omiten
salvo que definas `CREDIYA_TEST_DB_URL`, por ejemplo `jdbc:mysql://localhost:3306/crediya_pruebas`
(crea antes esa base vacía). **Borran y recrean sus tablas**, y solo aceptan bases terminadas en `_pruebas`.

## Limitaciones

La clave se ve al escribirla en la consola y no hay límite de intentos de inicio de sesión.
