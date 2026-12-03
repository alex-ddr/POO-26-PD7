# PD7 – Listados de Editoriales Completadas y Saldos + MVC + BD (Sistema FILEY)

LINK DEL VIDEO : https://youtu.be/WhTqxkq2atg

---

## 1. Documentación de lo Implementado

El PD7 extiende el sistema FILEY (PD6) agregando reportes de información financiera por editorial a partir de las reservaciones y los pagos parciales registrados en la base de datos:

1. **Lista de las editoriales que ya completaron el total de la reservación:** consulta las editoriales que tienen al menos una reservación y cuya suma de `monto_pagado` cubre por completo la suma de `costo_total_acordado`.
2. **Lista del SALDO de cada editorial (`pago total - pagos parciales`):** consulta todas las editoriales registradas (incluyendo las que aún no tienen reservaciones) y calcula el monto total acordado, la suma de pagos parciales realizados y el saldo pendiente por cubrir.

### Estructura de paquetes

```
src/
├── MainFILEY.java            ← Punto de entrada (MVC + demo CRUD + listados PD7)
├── datos/
│   ├── Stand.java
│   ├── Editorial.java
│   ├── Reserva.java
│   ├── EstadoStand.java      ← enum
│   ├── Pago.java             ← Entidad de pago parcial (PD6)
│   └── SaldoEditorial.java   ← [NUEVO PD7] Resumen de pago total, pagos parciales y saldo por editorial
├── excepciones/
│   ├── FileyException.java
│   ├── ConexionException.java
│   ├── StandNoEncontradoException.java
│   ├── EditorialNoEncontradaException.java
│   ├── ReservaNoEncontradaException.java
│   ├── StandOcupadoException.java
│   ├── PagoNoEncontradoException.java
│   └── PagoExcedeLimiteException.java
├── bd/
│   ├── ConexionBD.java       ← SOLO gestión de la conexión JDBC
│   ├── StandDAO.java         ← CRUD de stands
│   ├── EditorialDAO.java     ← [ACTUALIZADO PD7] CRUD + leerCompletadas() + leerSaldos()
│   ├── ReservaDAO.java       ← CRUD de reservaciones
│   ├── PagoDAO.java          ← CRUD + consultas por mes y por editorial
│   └── FileyDAO.java         ← Lectura JDBC de las 4 entidades (legado)
├── mvc/
│   ├── FileyModelo.java      ← [ACTUALIZADO PD7] Expone obtenerEditorialesCompletadas() y obtenerSaldosEditoriales()
│   ├── FileyVista.java       ← [ACTUALIZADO PD7] Añade mostrarListaEditorialesCompletadas y mostrarListaSaldosEditoriales
│   └── FileyControlador.java ← [ACTUALIZADO PD7] Añade demoListadosPD7()
```

### Capas del sistema

| Capa | Clases | Responsabilidad |
|------|--------|-----------------|
| **Datos** | `Stand`, `Editorial`, `Reserva`, `EstadoStand`, `Pago`, `SaldoEditorial` | Representación de entidades del dominio y resumen de saldo por editorial (`SaldoEditorial`) |
| **BD – Conexión** | `ConexionBD` | Abrir/verificar conexión JDBC. No hace CRUD. |
| **BD – DAO** | `StandDAO`, `EditorialDAO`, `ReservaDAO`, `PagoDAO` | CRUD por entidad. `EditorialDAO` añade `leerCompletadas()` y `leerSaldos()`. |
| **MVC – Modelo** | `FileyModelo` | Orquesta los 4 DAO. Añade `obtenerEditorialesCompletadas()` y `obtenerSaldosEditoriales()`. |
| **MVC – Vista** | `FileyVista` | Imprime en consola. No conoce SQL. Añade `mostrarListaEditorialesCompletadas` y `mostrarListaSaldosEditoriales`. |
| **MVC – Controlador** | `FileyControlador` | Coordina el flujo. Añade `demoListadosPD7()`. |
| **Excepciones** | `excepciones.*` | Excepciones tipadas no chequeadas (`RuntimeException`). |

---

## 2. Diagrama Entidad-Relación (E-R)

```mermaid
erDiagram
    STANDS ||--o{ RESERVACIONES : "es reservado en"
    EDITORIALES ||--o{ RESERVACIONES : "realiza"
    RESERVACIONES ||--o{ PAGOS : "recibe abonos de"

    STANDS {
        int id PK
        varchar nombre
        double metros_cuadrados
        double precio_metro_cuadrado
        estado_stand estado
    }

    EDITORIALES {
        int id PK
        varchar nombre
        varchar correo_contacto
    }

    RESERVACIONES {
        int id PK
        int stand_id FK
        int editorial_id FK
        date fecha_reserva
        double costo_total_acordado
        double monto_pagado
        boolean descuento_pronto_pago
    }

    PAGOS {
        int id PK
        int reservacion_id FK
        numeric monto
        date fecha_pago
        varchar concepto
    }
```

---

## 3. Diagrama de Clases UML (MVC + BD + Excepciones)

```mermaid
classDiagram
    direction TB

    class MainFILEY {
        +main(String[] args) void
    }

    class FileyControlador {
        -FileyModelo modelo
        -FileyVista vista
        +ejecutarDemoCompleto() void
        -demoCRUDStands() void
        -demoCRUDEditoriales() void
        -demoCRUDReservas() void
        -demoCRUDPagos() void
        -demoListadosPD7() void
    }

    class FileyVista {
        +mostrarEstadoConexion(boolean) void
        +mostrarListaStands(List~Stand~) void
        +mostrarListaEditoriales(List~Editorial~) void
        +mostrarListaReservaciones(List~Reserva~) void
        +mostrarListaPagos(List~Pago~, String) void
        +mostrarResumenPagosMes(List~Pago~, YearMonth) void
        +mostrarListaEditorialesCompletadas(List~Editorial~) void
        +mostrarListaSaldosEditoriales(List~SaldoEditorial~) void
        +mostrarSeccion(String) void
        +mostrarMensaje(String) void
        +mostrarError(String) void
    }

    class FileyModelo {
        -StandDAO standDAO
        -EditorialDAO editorialDAO
        -ReservaDAO reservaDAO
        -PagoDAO pagoDAO
        +verificarConexionBD() boolean
        +obtenerStands() List~Stand~
        +crearStand(Stand) int
        +actualizarStand(Stand) void
        +eliminarStand(int) void
        +obtenerEditoriales() List~Editorial~
        +crearEditorial(Editorial) int
        +actualizarEditorial(Editorial) void
        +eliminarEditorial(int) void
        +obtenerEditorialesCompletadas() List~Editorial~
        +obtenerSaldosEditoriales() List~SaldoEditorial~
        +obtenerReservaciones() List~Reserva~
        +crearReserva(Reserva) int
        +actualizarReserva(Reserva) void
        +eliminarReserva(int) void
        +obtenerPagos() List~Pago~
        +registrarPago(Pago) int
        +actualizarPago(Pago) void
        +eliminarPago(int) void
        +obtenerPagosPorMes(YearMonth) List~Pago~
        +obtenerPagosPorEditorial(int) List~Pago~
        +obtenerPagosPorReservacion(int) List~Pago~
    }

    class ConexionBD {
        +obtenerConexion() Connection$
        +probarConexion() boolean$
    }

    class StandDAO {
        +insertar(Stand) int
        +leerTodos() List~Stand~
        +buscarPorId(int) Stand
        +actualizar(Stand) void
        +eliminar(int) void
        -mapear(ResultSet) Stand
    }

    class EditorialDAO {
        +insertar(Editorial) int
        +leerTodas() List~Editorial~
        +buscarPorId(int) Editorial
        +actualizar(Editorial) void
        +eliminar(int) void
        +leerCompletadas() List~Editorial~
        +leerSaldos() List~SaldoEditorial~
        -mapear(ResultSet) Editorial
    }

    class ReservaDAO {
        +insertar(Reserva) int
        +leerTodas() List~Reserva~
        +buscarPorId(int) Reserva
        +actualizar(Reserva) void
        +eliminar(int) void
        -mapear(ResultSet) Reserva
    }

    class PagoDAO {
        +insertar(Pago) int
        +leerTodos() List~Pago~
        +buscarPorId(int) Pago
        +leerPorMes(YearMonth) List~Pago~
        +leerPorEditorial(int) List~Pago~
        +leerPorReservacion(int) List~Pago~
        +actualizar(Pago) void
        +eliminar(int) void
        -mapear(ResultSet) Pago
        -buildSelectBase() String
    }

    class Stand {
        -int id
        -String nombre
        -double metrosCuadrados
        -double precioPorMetroCuadrado
        -EstadoStand estado
        +calcularPrecioTotal() double
    }

    class Editorial {
        -int id
        -String nombre
        -String correoContacto
    }

    class SaldoEditorial {
        -Editorial editorial
        -int cantidadReservaciones
        -double pagoTotal
        -double pagosParciales
        -double saldo
        +getEditorial() Editorial
        +getCantidadReservaciones() int
        +getPagoTotal() double
        +getPagosParciales() double
        +getSaldo() double
        +isCompletado() boolean
    }

    class Reserva {
        -int id
        -Stand stand
        -Editorial editorial
        -LocalDate fechaReserva
        -double costoTotalAcordado
        -double montoPagado
        -boolean descuentoProntoPagoAplicado
    }

    class Pago {
        -int id
        -Reserva reserva
        -double monto
        -LocalDate fechaPago
        -String concepto
    }

    class EstadoStand {
        <<enumeration>>
        DISPONIBLE
        RESERVADO
        OCUPADO
        BLOQUEADO
    }

    class FileyException {
        +FileyException(String)
        +FileyException(String, Throwable)
    }

    class ConexionException {
        +ConexionException(String)
        +ConexionException(String, Throwable)
    }

    class StandNoEncontradoException {
        -int idStand
        +StandNoEncontradoException(int)
        +getIdStand() int
    }

    class EditorialNoEncontradaException {
        -int idEditorial
        +EditorialNoEncontradaException(int)
        +getIdEditorial() int
    }

    class ReservaNoEncontradaException {
        -int idReserva
        +ReservaNoEncontradaException(int)
        +getIdReserva() int
    }

    class StandOcupadoException {
        -int idStand
        -String estadoActual
        +StandOcupadoException(int, String)
        +getIdStand() int
        +getEstadoActual() String
    }

    class PagoNoEncontradoException {
        -int idPago
        +PagoNoEncontradoException(int)
        +getIdPago() int
    }

    class PagoExcedeLimiteException {
        -int idReserva
        -double montoPendiente
        -double montoIntentado
        +PagoExcedeLimiteException(int, double, double)
        +getIdReserva() int
        +getMontoPendiente() double
        +getMontoIntentado() double
    }

    MainFILEY ..> FileyControlador
    MainFILEY ..> FileyModelo
    MainFILEY ..> FileyVista
    MainFILEY ..> StandDAO
    MainFILEY ..> EditorialDAO
    MainFILEY ..> ReservaDAO
    MainFILEY ..> PagoDAO

    FileyControlador --> FileyModelo
    FileyControlador --> FileyVista
    FileyModelo --> StandDAO
    FileyModelo --> EditorialDAO
    FileyModelo --> ReservaDAO
    FileyModelo --> PagoDAO
    FileyModelo ..> ConexionBD
    FileyModelo ..> SaldoEditorial
    FileyVista ..> SaldoEditorial

    StandDAO ..> ConexionBD
    EditorialDAO ..> ConexionBD
    ReservaDAO ..> ConexionBD
    PagoDAO ..> ConexionBD

    StandDAO ..> Stand
    EditorialDAO ..> Editorial
    EditorialDAO ..> SaldoEditorial
    ReservaDAO ..> Reserva
    PagoDAO ..> Pago
    PagoDAO ..> Reserva

    SaldoEditorial --> Editorial
    Reserva --> Stand
    Reserva --> Editorial
    Pago --> Reserva
    Stand --> EstadoStand

    FileyException <|-- ConexionException
    FileyException <|-- StandNoEncontradoException
    FileyException <|-- EditorialNoEncontradaException
    FileyException <|-- ReservaNoEncontradaException
    FileyException <|-- StandOcupadoException
    FileyException <|-- PagoNoEncontradoException
    FileyException <|-- PagoExcedeLimiteException

    StandDAO ..> ConexionException
    StandDAO ..> StandNoEncontradoException
    EditorialDAO ..> ConexionException
    EditorialDAO ..> EditorialNoEncontradaException
    ReservaDAO ..> ConexionException
    ReservaDAO ..> StandOcupadoException
    ReservaDAO ..> ReservaNoEncontradaException
    PagoDAO ..> ConexionException
    PagoDAO ..> PagoNoEncontradoException
    PagoDAO ..> PagoExcedeLimiteException
    ConexionBD ..> ConexionException
```

---

## 4. Estrategia CRUD y Listados PD7 — Separación de Operaciones

La estrategia central es **un DAO por entidad** donde cada DAO encapsula las operaciones CRUD y consultas de su dominio. `ConexionBD` es una clase aparte que solo gestiona la conexión; los DAO nunca la extienden.

### STANDS (`StandDAO`)

| Operación | Método | SQL |
|-----------|--------|-----|
| **C**reate | `insertar(Stand)` | `INSERT INTO stands ... RETURNING id` |
| **R**ead all | `leerTodos()` | `SELECT * FROM stands ORDER BY id` |
| **R**ead one | `buscarPorId(int)` | `SELECT * FROM stands WHERE id = ?` |
| **U**pdate | `actualizar(Stand)` | `UPDATE stands SET ... WHERE id = ?` |
| **D**elete | `eliminar(int)` | `DELETE FROM stands WHERE id = ?` |

### EDITORIALES (`EditorialDAO`) — Actualizado PD7

| Operación | Método | SQL | Nota |
|-----------|--------|-----|------|
| **C**reate | `insertar(Editorial)` | `INSERT INTO editoriales ... RETURNING id` | |
| **R**ead all | `leerTodas()` | `SELECT * FROM editoriales ORDER BY id` | |
| **R**ead one | `buscarPorId(int)` | `SELECT * FROM editoriales WHERE id = ?` | |
| **R**ead completadas | `leerCompletadas()` | `INNER JOIN reservaciones` + `GROUP BY` + `HAVING COUNT(r.id) > 0 AND SUM(r.costo_total_acordado - r.monto_pagado) <= 0.000001` | **Requerimiento PD7**: editoriales que cubrieron el total de sus reservaciones |
| **R**ead saldos | `leerSaldos()` | `LEFT JOIN reservaciones` + `COALESCE(SUM(r.costo_total_acordado), 0)` y `COALESCE(SUM(r.monto_pagado), 0)` | **Requerimiento PD7**: saldo de cada editorial (`pago total - pagos parciales`) |
| **U**pdate | `actualizar(Editorial)` | `UPDATE editoriales SET ... WHERE id = ?` | |
| **D**elete | `eliminar(int)` | `DELETE FROM editoriales WHERE id = ?` | |

### RESERVACIONES (`ReservaDAO`)

| Operación | Método | SQL | Nota |
|-----------|--------|-----|------|
| **C**reate | `insertar(Reserva)` | `INSERT INTO reservaciones ... RETURNING id` | Verifica estado del stand; **transacción** para insertar y cambiar estado del stand a `RESERVADO` |
| **R**ead all | `leerTodas()` | `SELECT ... INNER JOIN stands INNER JOIN editoriales` | Reconstruye objetos completos con JOIN |
| **R**ead one | `buscarPorId(int)` | `SELECT ... INNER JOIN ... WHERE r.id = ?` | |
| **U**pdate | `actualizar(Reserva)` | `UPDATE reservaciones SET ... WHERE id = ?` | Actualiza montos y descuento |
| **D**elete | `eliminar(int)` | `DELETE FROM reservaciones WHERE id = ?` | **Transacción** para borrar y liberar el stand a `DISPONIBLE` |

### PAGOS (`PagoDAO`)

| Operación | Método | SQL | Nota |
|-----------|--------|-----|------|
| **C**reate | `insertar(Pago)` | `INSERT INTO pagos ... RETURNING id` | Verifica saldo pendiente; **transacción** para insertar pago y actualizar `monto_pagado` en la reservación. Lanza `PagoExcedeLimiteException` si el monto supera el pendiente. |
| **R**ead all | `leerTodos()` | `SELECT ... INNER JOIN reservaciones INNER JOIN stands INNER JOIN editoriales` | Reconstruye objeto `Pago` completo con sus relaciones |
| **R**ead one | `buscarPorId(int)` | Igual + `WHERE p.id = ?` | Lanza `PagoNoEncontradoException` si no existe |
| **R**ead by month | `leerPorMes(YearMonth)` | `WHERE EXTRACT(YEAR/MONTH FROM fecha_pago)` | |
| **R**ead by editorial | `leerPorEditorial(int)` | `WHERE r.editorial_id = ?` | |
| **R**ead by reservación | `leerPorReservacion(int)` | `WHERE p.reservacion_id = ?` | |
| **U**pdate | `actualizar(Pago)` | `UPDATE pagos SET concepto = ? WHERE id = ?` | Solo actualiza concepto; el monto no se modifica para mantener consistencia con `monto_pagado`. |
| **D**elete | `eliminar(int)` | `DELETE FROM pagos WHERE id = ?` | **Transacción** para borrar y decrementar `monto_pagado` en la reservación |

### Cambios respecto al PD6

> No se modificó el esquema de la base de datos: los reportes de PD7 aprovechan directamente `reservaciones.costo_total_acordado` (pago total) y `reservaciones.monto_pagado` (pagos parciales acumulados y sincronizados por `PagoDAO`).
> Se agregó la clase de dominio `SaldoEditorial` en `datos/` y los métodos de consulta agregada `leerCompletadas()` y `leerSaldos()` en `EditorialDAO`, expuestos mediante `FileyModelo`, `FileyVista` y `FileyControlador`.

---

## 5. Excepciones del Paquete `excepciones`

Todas las excepciones son **no chequeadas** (`RuntimeException`) para evitar que SQL
se filtre hacia las capas superiores del MVC.

| Clase | Dónde se lanza | Argumento(s) clave |
|-------|---------------|---------------------|
| `FileyException` | Clase base. No se lanza directamente. | `String mensaje`, `Throwable causa` |
| `ConexionException` | `ConexionBD.obtenerConexion()`, cualquier `catch (SQLException)` en los DAO | `String mensaje` + causa original |
| `StandNoEncontradoException` | `StandDAO.buscarPorId()`, `actualizar()`, `eliminar()` cuando 0 filas | `int idStand` |
| `EditorialNoEncontradaException` | `EditorialDAO.buscarPorId()`, `actualizar()`, `eliminar()` cuando 0 filas | `int idEditorial` |
| `ReservaNoEncontradaException` | `ReservaDAO.buscarPorId()`, `actualizar()`, `eliminar()` cuando 0 filas | `int idReserva` |
| `StandOcupadoException` | `ReservaDAO.insertar()` cuando el stand no está `DISPONIBLE` | `int idStand`, `String estadoActual` |
| `PagoNoEncontradoException` | `PagoDAO.buscarPorId()`, `actualizar()`, `eliminar()` cuando 0 filas | `int idPago` |
| `PagoExcedeLimiteException` | `PagoDAO.insertar()` cuando el monto supera el saldo pendiente de la reservación | `int idReserva`, `double montoPendiente`, `double montoIntentado` |

**Jerarquía:**
```
RuntimeException
    └── FileyException
            ├── ConexionException
            ├── StandNoEncontradoException
            ├── EditorialNoEncontradaException
            ├── ReservaNoEncontradaException
            ├── StandOcupadoException
            ├── PagoNoEncontradoException
            └── PagoExcedeLimiteException
```

---

## 6. JDBC — Implementación de Consultas PD7

Para los dos listados del PD7 en `EditorialDAO` se usan consultas SQL con funciones de agregación (`SUM`, `COUNT`, `COALESCE`) y agrupación por editorial:

```java
String sqlCompletadas = "SELECT e.id, e.nombre, e.correo_contacto "
    + "FROM editoriales e "
    + "INNER JOIN reservaciones r ON e.id = r.editorial_id "
    + "GROUP BY e.id, e.nombre, e.correo_contacto "
    + "HAVING COUNT(r.id) > 0 "
    + "   AND SUM(r.costo_total_acordado - r.monto_pagado) <= 0.000001 "
    + "ORDER BY e.id";
```

```java
String sqlSaldos = "SELECT e.id, e.nombre, e.correo_contacto, "
    + "COUNT(r.id) AS cantidad_reservaciones, "
    + "COALESCE(SUM(r.costo_total_acordado), 0) AS pago_total, "
    + "COALESCE(SUM(r.monto_pagado), 0) AS pagos_parciales "
    + "FROM editoriales e "
    + "LEFT JOIN reservaciones r ON e.id = r.editorial_id "
    + "GROUP BY e.id, e.nombre, e.correo_contacto "
    + "ORDER BY e.id";
```

El uso de `LEFT JOIN` en `leerSaldos()` asegura que todas las editoriales aparezcan en el listado de saldos, incluso aquellas que todavía no tienen reservaciones registradas (`Pago Total: $0.00 | Pagos Parciales: $0.00 | Saldo: $0.00`).

---

## 7. Compilación y Ejecución

```powershell
# 1. Compilar
javac -encoding UTF-8 -cp "lib/*" -d out `
    src/datos/*.java `
    src/excepciones/*.java `
    src/bd/*.java `
    src/mvc/*.java `
    src/MainFILEY.java

# 2. Ejecutar demo completo (Windows)
java -cp "out;lib/*" MainFILEY
```

> **Requisito:** archivo `.env` en la raíz del proyecto con:
> ```
> DATABASE_URL="jdbc:postgresql://...neon.tech/filey?sslmode=require"
> ```

---

## 8. Salida esperada del main()

```
========== PRUEBA DE CONEXION A LA BASE DE DATOS ==========
 [CONEXION EXITOSA] Conectado a la BD en la nube (JDBC/PostgreSQL - Neon).

========== CRUD: STANDS ==========   ...
========== CRUD: EDITORIALES ==========   ...
========== CRUD: RESERVACIONES ==========   ...
========== CRUD: PAGOS (PD6) ==========   ...

========== LISTADOS DE EDITORIALES Y SALDOS (PD7) ==========
--- EDITORIALES CON RESERVACION COMPLETADA ---
  (ninguna editorial ha completado el total)

--- SALDO POR EDITORIAL (PAGO TOTAL - PAGOS PARCIALES) ---
  * Editorial ID: 101 | Fondo de Cultura Económica | Reservas: 1 | Pago Total: $22500,00 | Pagos Parciales: $4000,00 | Saldo: $18500,00 [PENDIENTE]
  * Editorial ID: 102 | Editorial Planeta | Reservas: 1 | Pago Total: $48000,00 | Pagos Parciales: $0,00 | Saldo: $48000,00 [PENDIENTE]
  * Editorial ID: 103 | Ediciones UADY | Reservas: 0 | Pago Total: $0,00 | Pagos Parciales: $0,00 | Saldo: $0,00 [Sin reservaciones]
  >> Totales generales -> Pago Total: $70500,00 | Pagos Parciales: $4000,00 | Saldo Pendiente: $66500,00

  >> Simulando liquidacion de Reserva #1 (Fondo de Cultura Económica) con abono de $18500,00...
--- EDITORIALES CON RESERVACION COMPLETADA ---
  * Editorial ID: 101 | Nombre: Fondo de Cultura Económica | Correo: contacto@fce.com.mx

--- SALDO POR EDITORIAL (PAGO TOTAL - PAGOS PARCIALES) ---
  * Editorial ID: 101 | Fondo de Cultura Económica | Reservas: 1 | Pago Total: $22500,00 | Pagos Parciales: $22500,00 | Saldo: $0,00 [COMPLETADO]
  * Editorial ID: 102 | Editorial Planeta | Reservas: 1 | Pago Total: $48000,00 | Pagos Parciales: $0,00 | Saldo: $48000,00 [PENDIENTE]
  * Editorial ID: 103 | Ediciones UADY | Reservas: 0 | Pago Total: $0,00 | Pagos Parciales: $0,00 | Saldo: $0,00 [Sin reservaciones]
  >> Totales generales -> Pago Total: $70500,00 | Pagos Parciales: $22500,00 | Saldo Pendiente: $48000,00

  >> Pago temporal de liquidacion ID 11 revertido para mantener BD limpia.
```
