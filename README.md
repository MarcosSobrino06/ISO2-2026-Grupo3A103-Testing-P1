# ISO2-2026-Grupo3A103-Testing-P1: Parking (ET.02.02)

Cálculo del coste de una estancia en un aparcamiento a partir de la hora de entrada y de salida, con interfaz de consola. Proyecto Maven (Java 21) pensado para practicar diseño de pruebas, JUnit y cobertura con JaCoCo.

> La versión anterior se conserva en el tag `v0.1.0-legacy` y se sustituye por esta.

## Requisitos

- Entrada y salida son `LocalDateTime`. Si alguna es `null` o la salida es anterior a la entrada se lanza `InvalidTicketException` (validado en el constructor de `Ticket`).
- `m` = minutos completos entre entrada y salida (truncado, `Duration.toMinutes()`).
- Los primeros 30 minutos de la estancia son gratis (una sola vez).
- Precio: 0,05 EUR por minuto cobrable.
- Tope diario: 20,00 EUR por cada bloque de 1440 minutos contados desde la entrada. Coste de cada bloque = `min(minutosCobrablesDelBloque * 0,05; 20,00)`; total = suma de bloques.
- Dinero en `BigDecimal`, escala 2, `HALF_UP`.

| Minutos | Coste (EUR) |
|--------:|------------:|
| 0       | 0,00  |
| 30      | 0,00  |
| 31      | 0,05  |
| 430     | 20,00 |
| 1440    | 20,00 |
| 1441    | 20,05 |
| 1500    | 23,00 |
| 2880    | 40,00 |
| 2881    | 40,05 |
| 2910    | 41,50 |

## Diseño

Paquete base `es.uclm.esi.iso2.parking`:

- `domain/Ticket`: inmutable (entrada, salida); valida en el constructor; `durationMinutes()`.
- `domain/InvalidTicketException`: excepción no comprobada para tickets inválidos.
- `domain/FeeCalculator`: interfaz con `BigDecimal calculate(LocalDateTime entry, LocalDateTime exit)` (método por defecto, firma del enunciado) y `BigDecimal calculate(Ticket)`.
- `domain/StandardFeeCalculator`: implementación sin estado con la regla anterior.
- `ui/ConsoleIO`: entrada/salida por consola; recibe `InputStream` y `PrintStream` por constructor (inyectable).
- `ui/ParkingCli`: pide entrada y salida, muestra el coste o el error (captura `InvalidTicketException` y errores de formato).
- `Main`: crea las piezas y ejecuta la CLI.

El dominio no depende de la UI: solo `ui` conoce `domain`. Las excepciones controlan el flujo de error.

## Cómo compilar y ejecutar

```
mvn -B verify          # compila, ejecuta tests y comprueba JaCoCo (>= 80 % líneas y ramas)
mvn -q exec:java       # ejecuta la CLI
mvn surefire-report:report   # informe de tests (target/site/surefire-report.html)
```

Informe de cobertura JaCoCo: `target/site/jacoco/index.html`.

Formato de fecha-hora en la CLI: `yyyy-MM-dd HH:mm`.

## Reparto

| Paso | Tarea | Responsables |
|------|-------|--------------|
| 1 | Implementación | Pareja 1: Luis Dueñas, Hamdi Al-Naqeeb |
| 2 | Diseño de tests | Pareja 2: Álvaro Desdentado, Marcos Sobrino |
| 3 | Tests JUnit en rama `hotfix` creada desde `develop` | Pareja 3: Pablo Chacón, Víctor Moreno |

## Flujo de ramas

- `feature/*` -> PR a `develop` (código de la Pareja 1).
- `hotfix`, creada desde `develop`, para los tests JUnit de la Pareja 3.
- `main` recibe la versión final.

Wiki del repositorio principal: https://github.com/MarcosSobrino06/ISO26-ISO2-3A1.03/wiki/Testing-Part
