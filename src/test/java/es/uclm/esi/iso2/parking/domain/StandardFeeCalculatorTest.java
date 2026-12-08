package es.uclm.esi.iso2.parking.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Step 3 of Problem 1: JUnit implementation of the test cases designed by Pair 2 in Step 2.
 * Implemented by Pair 3 (Pablo Chacón and Víctor Moreno).
 *
 * <p>This class covers sections 5-6, 8 and 9 of the design for
 * {@link StandardFeeCalculator#calculate(Ticket)}: equivalence classes and boundary values,
 * decision coverage (DC-C1 to DC-C4) and modified condition/decision coverage
 * (MCDC-C1 to MCDC-C4) of the fee rules, with the ticket duration as the design variable.
 * Every case is checked through {@code calculate(Ticket)} and through
 * {@code calculate(entry, exit)}.</p>
 */
class StandardFeeCalculatorTest {

    private static final LocalDateTime BASE = LocalDateTime.of(2026, 12, 3, 8, 0);

    @ParameterizedTest(name = "{0} (calculate(Ticket)): {1}")
    @MethodSource("feeCases")
    void calculatesTheFeeFromATicket(String id, String description, long minutes, BigDecimal expected) {
        if (expected == null) {
            InvalidTicketException exception = assertThrows(InvalidTicketException.class,
                    () -> new StandardFeeCalculator().calculate(new Ticket(BASE, BASE.plusMinutes(minutes))));

            assertEquals("Exit must not be before entry", exception.getMessage());
        } else {
            BigDecimal result = new StandardFeeCalculator()
                    .calculate(new Ticket(BASE, BASE.plusMinutes(minutes)));

            assertEquals(expected, result);
        }
    }

    @ParameterizedTest(name = "{0} (calculate(entry, exit)): {1}")
    @MethodSource("feeCases")
    void calculatesTheFeeFromEntryAndExit(String id, String description, long minutes, BigDecimal expected) {
        if (expected == null) {
            InvalidTicketException exception = assertThrows(InvalidTicketException.class,
                    () -> new StandardFeeCalculator().calculate(BASE, BASE.plusMinutes(minutes)));

            assertEquals("Exit must not be before entry", exception.getMessage());
        } else {
            BigDecimal result = new StandardFeeCalculator().calculate(BASE, BASE.plusMinutes(minutes));

            assertEquals(expected, result);
        }
    }

    private static Stream<Arguments> feeCases() {
        // TC10: the design expects "an exception due to the negative value" from calculate.
        // A negative duration cannot be built, because Ticket rejects an exit before the entry
        // first. The exception is the one of Ticket, and the branch d < 0 of calculate cannot be
        // reached from outside the class (it is defensive code).
        //
        // TC13: the design expects 22. The business rule (D-001 and the oracle table of the
        // README: 1440 min = 20.00, 1500 min = 23.00) gives 20.00 for the first 1440-minute
        // block plus 40 x 0.05 = 2.00 for the second one, that is 22.00. The program prints
        // two decimals (D-003), so the test uses 22.00.
        return Stream.of(
                Arguments.of("TC10 / DC-C1 / MCDC-C1", "-2 minutes", -2L, null),
                Arguments.of("TC11 / DC-C2 / MCDC-C2", "15 minutes", 15L, new BigDecimal("0.00")),
                Arguments.of("TC12 / DC-C3 / MCDC-C3", "55 minutes", 55L, new BigDecimal("1.25")),
                Arguments.of("TC13 / DC-C4 / MCDC-C4", "1480 minutes", 1480L, new BigDecimal("22.00")));
    }
}
