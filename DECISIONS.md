# Decisiones de diseño

## D-001: Tope diario por bloques de 24 h desde la entrada
- **Decisión:** la estancia se divide en bloques de 1440 minutos contados desde la entrada; cada bloque cuesta como máximo 20,00 EUR. Los 30 minutos gratis se descuentan una sola vez, del primer bloque.
- **Alternativas descartadas:**
  - *Día natural:* el coste dependería de la hora de entrada (la misma estancia costaría distinto según cruce o no medianoche) y el enunciado no la menciona.
  - *`min(total, 20 · días iniciados)`:* para 1441 min daría 40,00 EUR, es decir, un minuto extra se penaliza con 20 EUR. Con bloques el resultado es 20,05 EUR.
  - *30 minutos gratis en cada bloque de 24 h:* el enunciado dice "los primeros 30 minutos", que son únicos en la estancia; repetirlos por bloque daría p. ej. 1500 min = 20,00 EUR en lugar de 23,00 EUR.

## D-002: Minutos completos truncados
Se usa `Duration.toMinutes()`: los segundos sobrantes no se cobran. Simple y determinista.

## D-003: BigDecimal con escala 2 y HALF_UP
Se evita el error de representación de `double` con importes. Resultado final con `setScale(2, RoundingMode.HALF_UP)`.

## D-004: Java 21, JUnit Jupiter y JaCoCo al 80 %
Java 21 (`maven.compiler.release`), JUnit Jupiter para las pruebas y JaCoCo con mínimo 80 % de líneas y de ramas; la regla se comprueba en `verify` y bloquea el build si no se cumple. `Main` se excluye de la cobertura.

## D-005: La Pareja 1 no escribe tests
Para mantener la independencia entre implementación y pruebas (Tabla 1 del enunciado), la Pareja 1 solo implementa; los tests los diseña la Pareja 2 y los codifica la Pareja 3 en la rama `hotfix`.


## D-006: Dos métodos `calculate` en `FeeCalculator`
La interfaz ofrece `calculate(entry, exit)`, tal como pide el enunciado, y `calculate(Ticket)`, que encapsula la validación de las fechas en el constructor de `Ticket`. El primero delega en el segundo, así `null` o salida anterior a la entrada siguen lanzando `InvalidTicketException`.
