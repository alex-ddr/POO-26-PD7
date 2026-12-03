# PD6 – CRUD Pagos + MVC + BD (Sistema FILEY)

LINK DEL VIDEO : https://youtu.be/WhTqxkq2atg

---

## 1. Documentación de lo Implementado

El PD6 extiende el sistema FILEY (PD5) para administrar los **pagos parciales (abonos)**
asociados a cada reservación de editorial. Cada editorial tiene un costo total a cubrir antes
de una fecha límite y puede ir realizando pagos parciales; el sistema registra cada abono y
valida que no exceda el saldo pendiente.

### Estructura de paquetes

```
src/
├── MainFILEY.java            ← Punto de entrada (MVC + demo CRUD incluyendo PAGOS)
├── datos/
│   ├── Stand.java
│   ├── Editorial.java
│   ├── Reserva.java
│   ├── EstadoStand.java      ← enum
│   └── Pago.java             ← [NUEVO PD6] Entidad de pago parcial
├── excepciones/
│   ├── FileyException.java
│   ├── ConexionException.java
│   ├── StandNoEncontradoException.java
│   ├── EditorialNoEncontradaException.java
│   ├── ReservaNoEncontradaException.java
│   ├── StandOcupadoException.java
│   ├── PagoNoEncontradoException.java    ← [NUEVO PD6]
│   └── PagoExcedeLimiteException.java    ← [NUEVO PD6]
├── bd/
│   ├── ConexionBD.java       ← SOLO gestión de la conexión JDBC
│   ├── StandDAO.java         ← CRUD de stands
│   ├── EditorialDAO.java     ← CRUD de editoriales
│   ├── ReservaDAO.java       ← CRUD de reservaciones
│   ├── PagoDAO.java          ← [NUEVO PD6] CRUD + consultas por mes y por editorial
│   └── FileyDAO.java         ← Lectura JDBC de las 4 entidades (legado PD4 + PAGOS PD6)
├── mvc/
│   ├── FileyModelo.java      ← Orquesta los 4 DAO (actualizado PD6)
│   ├── FileyVista.java       ← Vista consola (actualizada PD6)
│   └── FileyControlador.java ← Demo CRUD de las 4 entidades (actualizado PD6)
```

### Capas del sistema

| Capa | Clases | Responsabilidad |
|------|--------|-----------------|
| **Datos** | `Stand`, `Editorial`, `Reserva`, `EstadoStand`, `Pago` | Representación de entidades del dominio |
| **BD – Conexión** | `ConexionBD` | Abrir/verificar conexión JDBC. No hace CRUD. |
| **BD – DAO** | `StandDAO`, `EditorialDAO`, `ReservaDAO`, `PagoDAO` | CRUD completo por entidad. `PagoDAO` añade consultas por mes y por editorial. |
| **MVC – Modelo** | `FileyModelo` | Orquesta los 4 DAO. El Controlador sólo habla con él. |
| **MVC – Vista** | `FileyVista` | Imprime en consola. No conoce SQL. Añade `mostrarListaPagos` y `mostrarResumenPagosMes`. |
| **MVC – Controlador** | `FileyControlador` | Coordina el flujo. Añade `demoCRUDPagos()`. |
| **Excepciones** | `excepciones.*` | Excepciones tipadas. PD6 añade `PagoNoEncontradoException` y `PagoExcedeLimiteException`. |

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
    }

    class FileyVista {
        +mostrarEstadoConexion(boolean) void
        +mostrarListaStands(List~Stand~) void
        +mostrarListaEditoriales(List~Editorial~) void
        +mostrarListaReservaciones(List~Reserva~) void
        +mostrarListaPagos(List~Pago~, String) void
        +mostrarResumenPagosMes(List~Pago~, YearMonth) void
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

    StandDAO ..> ConexionBD
    EditorialDAO ..> ConexionBD
    ReservaDAO ..> ConexionBD
    PagoDAO ..> ConexionBD

    StandDAO ..> Stand
    EditorialDAO ..> Editorial
    ReservaDAO ..> Reserva
    PagoDAO ..> Pago
    PagoDAO ..> Reserva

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

## 4. Estrategia CRUD — Separación de Operaciones

La estrategia central es **un DAO por entidad** donde cada DAO encapsula la totalidad
de las operaciones CRUD de su tabla. `ConexionBD` es una clase aparte que solo gestiona
la conexión; los DAO nunca la extienden.

### STANDS (`StandDAO`)

| Operación | Método | SQL |
|-----------|--------|-----|
| **C**reate | `insertar(Stand)` | `INSERT INTO stands ... RETURNING id` |
| **R**ead all | `leerTodos()` | `SELECT * FROM stands ORDER BY id` |
| **R**ead one | `buscarPorId(int)` | `SELECT * FROM stands WHERE id = ?` |
| **U**pdate | `actualizar(Stand)` | `UPDATE stands SET ... WHERE id = ?` |
| **D**elete | `eliminar(int)` | `DELETE FROM stands WHERE id = ?` |

### EDITORIALES (`EditorialDAO`)

| Operación | Método | SQL |
|-----------|--------|-----|
| **C**reate | `insertar(Editorial)` | `INSERT INTO editoriales ... RETURNING id` |
| **R**ead all | `leerTodas()` | `SELECT * FROM editoriales ORDER BY id` |
| **R**ead one | `buscarPorId(int)` | `SELECT * FROM editoriales WHERE id = ?` |
| **U**pdate | `actualizar(Editorial)` | `UPDATE editoriales SET ... WHERE id = ?` |
| **D**elete | `eliminar(int)` | `DELETE FROM editoriales WHERE id = ?` |

### RESERVACIONES (`ReservaDAO`)

| Operación | Método | SQL | Nota |
|-----------|--------|-----|------|
| **C**reate | `insertar(Reserva)` | `INSERT INTO reservaciones ... RETURNING id` | Verifica estado del stand; **transacción** para insertar y cambiar estado del stand a `RESERVADO` |
| **R**ead all | `leerTodas()` | `SELECT ... INNER JOIN stands INNER JOIN editoriales` | Reconstruye objetos completos con JOIN |
| **R**ead one | `buscarPorId(int)` | `SELECT ... INNER JOIN ... WHERE r.id = ?` | |
| **U**pdate | `actualizar(Reserva)` | `UPDATE reservaciones SET ... WHERE id = ?` | Actualiza montos y descuento |
| **D**elete | `eliminar(int)` | `DELETE FROM reservaciones WHERE id = ?` | **Transacción** para borrar y liberar el stand a `DISPONIBLE` |

### PAGOS (`PagoDAO`) — PD6

| Operación | Método | SQL | Nota |
|-----------|--------|-----|------|
| **C**reate | `insertar(Pago)` | `INSERT INTO pagos ... RETURNING id` | Verifica saldo pendiente; **transacción** para insertar pago y actualizar `monto_pagado` en la reservación. Lanza `PagoExcedeLimiteException` si el monto supera el pendiente. |
| **R**ead all | `leerTodos()` | `SELECT ... INNER JOIN reservaciones INNER JOIN stands INNER JOIN editoriales` | Reconstruye objeto `Pago` completo con sus relaciones |
| **R**ead one | `buscarPorId(int)` | Igual + `WHERE p.id = ?` | Lanza `PagoNoEncontradoException` si no existe |
| **R**ead by month | `leerPorMes(YearMonth)` | `WHERE EXTRACT(YEAR/MONTH FROM fecha_pago)` | Requerimiento PD6 |
| **R**ead by editorial | `leerPorEditorial(int)` | `WHERE r.editorial_id = ?` | Requerimiento PD6 |
| **R**ead by reservación | `leerPorReservacion(int)` | `WHERE p.reservacion_id = ?` | |
| **U**pdate | `actualizar(Pago)` | `UPDATE pagos SET concepto = ? WHERE id = ?` | Solo actualiza concepto; el monto no se modifica para mantener consistencia con `monto_pagado`. |
| **D**elete | `eliminar(int)` | `DELETE FROM pagos WHERE id = ?` | **Transacción** para borrar y decrementar `monto_pagado` en la reservación |

### Cambios en relaciones respecto al PD5

> **Nueva tabla y relación:** `pagos` → `reservaciones` (N:1).  
> `reservaciones.monto_pagado` se mantiene sincronizado automáticamente:
> - **+monto** en cada `PagoDAO.insertar()`
> - **-monto** en cada `PagoDAO.eliminar()`
>
> No se crearon nuevas columnas en `stands`, `editoriales` ni `reservaciones`.
> La única modificación al modelo relacional existente es agregar la tabla `pagos`.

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
            ├── PagoNoEncontradoException        ← [NUEVO PD6]
            └── PagoExcedeLimiteException         ← [NUEVO PD6]
```

**Dónde se capturan:** en `FileyControlador`, dentro de cada bloque `demoCRUD*()`,
usando `catch (FileyException ex)` para capturar cualquier excepción del sistema
sin acoplar el controlador a tipos de BD específicos.

---

## 6. JDBC — Implementación de Lecturas

Se usa JDBC con `PreparedStatement` y `ResultSet` en los cuatro DAO.
El patrón de lectura es consistente en los cuatro DAO con un método privado `mapear(ResultSet)`.

```java
// Ejemplo: PagoDAO.leerPorMes(YearMonth ym)
String sql = buildSelectBase()
    + " WHERE EXTRACT(YEAR  FROM p.fecha_pago) = ?"
    + "   AND EXTRACT(MONTH FROM p.fecha_pago) = ?"
    + " ORDER BY p.fecha_pago, p.id";

try (Connection conn = ConexionBD.obtenerConexion();
     PreparedStatement stmt = conn.prepareStatement(sql)) {
    stmt.setInt(1, ym.getYear());
    stmt.setInt(2, ym.getMonthValue());
    return mapearLista(stmt.executeQuery()); // reconstruye Pago → Reserva → Stand + Editorial
} catch (SQLException e) {
    throw new ConexionException("Error leyendo pagos del mes " + ym + ": " + e.getMessage(), e);
}
```

Para `PagoDAO` se usa un `INNER JOIN` de 4 tablas para reconstruir el grafo completo
de objetos (`Pago` → `Reserva` → `Stand` + `Editorial`) en una sola consulta.

`FileyDAO` (legado) también incluye el método `leerPagos()` con JDBC puro para satisfacer
el requerimiento de "lectura JDBC de las 4 entidades".

---

## 7. Compilación y Ejecución

```bash
# 1. Compilar
javac -encoding UTF-8 -cp "lib/*" -d out `
    src/datos/*.java `
    src/excepciones/*.java `
    src/bd/*.java `
    src/mvc/*.java `
    src/MainFILEY.java

# 2. Ejecutar demo completo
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

========== CRUD: STANDS ==========
--- STANDS (READ: leerTodos) ---   ...

========== CRUD: EDITORIALES ==========   ...

========== CRUD: RESERVACIONES ==========   ...

========== CRUD: PAGOS (PD6) ==========
--- PAGOS (READ: leerTodos) ---
  (sin registros)

  >> Usando Reserva #1 (Editorial: Fondo de Cultura Económica, Costo: $22500.0, Ya pagado: $4000.0)
  >> CREATE -> Pago #1 registrado con ID: 1 ($500.00)
  >> CREATE -> Pago #2 registrado con ID: 2 ($300.00)
  [READ por ID=1] Pago #1 | Reserva #1 ... | Monto: $500.00 | Fecha: 2026-11-27 | ...
--- PAGOS del mes 2026-11 ---
  * Pago #1 | ...
  * Pago #2 | ...
  >> Total pagado en 2026-11: $800.00 (2 pagos)
--- PAGOS de Editorial #101 (Fondo de Cultura Económica) ---   ...
--- PAGOS de Reservacion #1 ---   ...
  [UPDATE concepto verificado] Pago #1 | ... Concepto: Primer abono PD6 - CONCEPTO ACTUALIZADO
  >> Demo excepcion PagoExcedeLimiteException (monto=$999999):
  [!] EXCEPCION CAPTURADA: [PAGO] El monto $999999.00 excede el saldo pendiente ($17700.00) de la reserva #1.
  >> Demo excepcion PagoNoEncontradoException (ID=99999):
  [!] EXCEPCION CAPTURADA: [PAGO] No se encontró el pago con ID: 99999
  >> DELETE -> Pago ID 1 eliminado correctamente.
  >> DELETE -> Pago ID 2 eliminado correctamente.
```
