# PD7 - Quick Explanation of What I Did

So basically, for this new step of the project (PD7), the goal was to build on top of the previous exercise with the partial payments and generate two new information lists from the database:

1. A list of the editorials that already completed the total payment of their reservation.
2. A list of the balance ("saldo") of each editorial, which is basically total cost minus partial payments.

Here is quickly what I changed in the code, keeping the same MVC and DAO structure:

- **New data class (`SaldoEditorial.java`)**: I created a small class in `datos` to store the result for each editorial: the `Editorial` object, how many reservations it have, the total agreed cost, the partial payments already dones, and the remaining saldo (`pagoTotal - pagosParciales`). There is also an `isCompletado()` method to check easily if the reservation is fully paid.

- **New SQL queries in `EditorialDAO.java`**: Instead of doing all the filtering in Java, I wrote two SQL queries directly in `EditorialDAO`:
  - `leerCompletadas()`: It does an `INNER JOIN` between `editoriales` and `reservaciones`, groups by editorial, and uses `HAVING` to keep only the ones that have at least one reservation and where the difference between `costo_total_acordado` and `monto_pagado` is zero (I put `<= 0.000001` to avoid float rounding problems).
  - `leerSaldos()`: Here I used a `LEFT JOIN` with `reservaciones` because I wanted every editorial to appear on the list, even the ones that didn't book any stand yet (like Ediciones UADY). With `COALESCE(SUM(...), 0)`, it computes the total cost and partial payments cleanly without returning nulls.

- **MVC updates (`FileyModelo`, `FileyVista`, `FileyControlador`)**:
  - In `FileyModelo`, I just added two methods (`obtenerEditorialesCompletadas()` and `obtenerSaldosEditoriales()`) that call the DAO, so the controller never talks directly to the database.
  - In `FileyVista`, I added two print methods to show both lists nicely in the console, and for the saldo list it also shows the global totals at the bottom.
  - In `FileyControlador`, I added `demoListadosPD7()` at the end of `ejecutarDemoCompleto()`. Since in the current Neon database no editorial had finished paying yet, I made a small simulation inside the demo: first it prints the real lists from the DB, then if nobody completed yet, it registers a temporary payment for the remaining $18,500 on Reserva #1, prints both lists again so we can see Fondo de Cultura Economica appearing as completed with $0.00 saldo, and right after in a `finally` block it deletes that temporary payment so the database stay clean like before.

That's pretty much it! Everything compiles and run fine against the PostgreSQL database on Neon.
Here's the final output for this `demoListadosPD7()`:

![alt text](output-pd7.png)
