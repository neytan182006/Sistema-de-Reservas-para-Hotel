# Sistema de Reservas para Hotel

Sistema de reservas de habitaciones (Java + MySQL) para el curso de **Bases de Datos**. Reserva y check-out con control de disponibilidad de habitaciones en una misma transacción.

## Funcionalidades

- Listar habitaciones disponibles.
- Reservar habitación (la marca `OCUPADA` y crea la reserva en una sola transacción).
- Finalizar estancia / check-out (marca la reserva `FINALIZADA` y libera la habitación).
- Ver reservas activas.

## Estructura

```
src/
├── dao/ConexionBD.java, HabitacionDAO.java, ReservaDAO.java
└── app/Main.java
```

## Base de datos

[`database/hotel.sql`](database/hotel.sql): `HABITACIONES`, `HUESPEDES`, `RESERVAS`.

## Cómo ejecutarlo

```bash
mysql -u root -p < database/hotel.sql
javac -d bin -cp "lib/mysql-connector-j-9.5.0.jar" src/dao/*.java src/app/*.java
java -cp "bin;lib/mysql-connector-j-9.5.0.jar" app.Main
```

> Compilado y verificado con `javac` sin errores; conexión real a MySQL no probada en este entorno (sin servidor corriendo, como acordamos).

## Capturas

_Pendiente: agregar capturas en `capturas/`._

## Licencia

MIT — ver [LICENSE](LICENSE).
