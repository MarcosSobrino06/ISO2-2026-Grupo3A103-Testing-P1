# P1 - Parking fee calculator

ISO2 Testing Part - Grupo 3A1.03.

## Problem statement

A parking lot needs a program that calculates the fee of a stay. The user
enters the entry and exit timestamps (`yyyy-MM-dd HH:mm`), the program builds
an immutable ticket, validates it and prints the amount to pay.

## Assumptions

- The duration is measured in minutes; partial minutes are rounded up.
- Stays of **30 minutes or less are free**.
- Otherwise, the charged minutes are the total minutes minus the 30 free
  minutes, at **0.05 EUR per minute**.
- The **daily cap of 20.00 EUR** applies to every complete or started
  24-hour block counted from the entry time. The total is the sum, over all
  blocks, of the block cost capped at 20.00 EUR. The 30 free minutes apply
  only once, at the beginning of the stay.
- The result uses **scale 2** with `RoundingMode.HALF_UP`.
- Invalid data (null timestamps, exit before entry) raises
  `InvalidTicketException`.

### Fee examples

| Stay | Fee |
| --- | --- |
| 20 min | 0.00 EUR |
| 60 min | 1.50 EUR |
| 24 h | 20.00 EUR (capped) |
| 48 h | 40.00 EUR (two capped blocks) |

## Build

```bash
mvn verify
```

## Run

```bash
mvn -q exec:java
```

The CLI asks for the entry and exit timestamps and prints the calculated fee.

## Reports

```bash
mvn clean install site site:stage
```

The generated site is available at `target/staging/index.html`, and includes
the project information, Surefire and JaCoCo reports.
