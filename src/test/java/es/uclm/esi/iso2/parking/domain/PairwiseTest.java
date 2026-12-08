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
 * <p>This class covers section 7 of the design (pairwise testing, PW01-PW14). Each pairwise
 * case has three values (entry, exit and minutes). Because the duration depends on the dates,
 * every case is checked in two parts: (a) {@code new Ticket(entry, exit)} gives the expected
 * result (a ticket with a duration or an {@link InvalidTicketException}); (b) the fee of the
 * {@code minutes} value is calculated with a ticket built from {@code entry} (or from the base
 * date when {@code entry} is null) plus those minutes, so every minutes value of the design
 * (-2, 15, 55, 1480) is also checked through the calculator.</p>
 */
class PairwiseTest {

    private static final LocalDateTime BASE = LocalDateTime.of(2026, 12, 3, 8, 0);
    private static final LocalDateTime A = LocalDateTime.of(2026, 12, 3, 8, 0);
    private static final LocalDateTime B = LocalDateTime.of(2026, 7, 19, 12, 0);
    private static final LocalDateTime E1 = LocalDateTime.of(2026, 12, 3, 13, 0);
    private static final LocalDateTime E2 = LocalDateTime.of(2026, 6, 3, 14, 0);

    @ParameterizedTest(name = "{0}")
    @MethodSource("pairwiseCases")
    void ticketAndFeeMatchThePairwiseDesign(String designId, PairwiseCase testCase) {
        // Part (a): the Ticket built from the pairwise entry and exit.
        if (testCase.expectedTicketError() != null) {
            InvalidTicketException exception = assertThrows(InvalidTicketException.class,
                    () -> new Ticket(testCase.entry(), testCase.exit()));

            assertEquals(testCase.expectedTicketError(), exception.getMessage());
        } else {
            Ticket ticket = new Ticket(testCase.entry(), testCase.exit());

            assertEquals(testCase.expectedTicketMinutes().longValue(), ticket.durationMinutes());
        }

        // Part (b): the fee of the pairwise minutes, using entry (or BASE when entry is null).
        LocalDateTime feeEntry = testCase.entry() != null ? testCase.entry() : BASE;
        LocalDateTime feeExit = feeEntry.plusMinutes(testCase.minutes());
        StandardFeeCalculator calculator = new StandardFeeCalculator();

        if (testCase.expectedFee() == null) {
            InvalidTicketException exception = assertThrows(InvalidTicketException.class,
                    () -> calculator.calculate(new Ticket(feeEntry, feeExit)));

            assertEquals("Exit must not be before entry", exception.getMessage());
        } else {
            BigDecimal fee = calculator.calculate(new Ticket(feeEntry, feeExit));

            assertEquals(testCase.expectedFee(), fee);
        }
    }

    private static Stream<Arguments> pairwiseCases() {
        String nullMessage = "Entry and exit must not be null";
        String beforeMessage = "Exit must not be before entry";

        return Stream.of(
                new PairwiseCase("PW01", null, null, -2, null, nullMessage, null),
                new PairwiseCase("PW02", null, E1, 15, null, nullMessage, new BigDecimal("0.00")),
                new PairwiseCase("PW03", null, E2, 55, null, nullMessage, new BigDecimal("1.25")),
                new PairwiseCase("PW04", null, null, 1480, null, nullMessage, new BigDecimal("22.00")),
                new PairwiseCase("PW05", A, null, 55, null, nullMessage, new BigDecimal("1.25")),
                new PairwiseCase("PW06", A, E1, 1480, 300L, null, new BigDecimal("22.00")),
                new PairwiseCase("PW07", A, E2, -2, null, beforeMessage, null),
                new PairwiseCase("PW08", A, E1, 15, 300L, null, new BigDecimal("0.00")),
                new PairwiseCase("PW09", B, null, 15, null, nullMessage, new BigDecimal("0.00")),
                new PairwiseCase("PW10", B, E1, -2, 197340L, null, null),
                new PairwiseCase("PW11", B, E2, 1480, null, beforeMessage, new BigDecimal("22.00")),
                new PairwiseCase("PW12", B, E2, 55, null, beforeMessage, new BigDecimal("1.25")),
                new PairwiseCase("PW13", A, E1, 55, 300L, null, new BigDecimal("1.25")),
                new PairwiseCase("PW14", B, E2, 15, null, beforeMessage, new BigDecimal("0.00")))
                .map(testCase -> Arguments.of(testCase.id(), testCase));
    }

    /**
     * One row of the pairwise design. Either {@code expectedTicketMinutes} or
     * {@code expectedTicketError} is set; {@code expectedFee} is null when the negative
     * duration makes the Ticket (and therefore the calculation) invalid.
     */
    private record PairwiseCase(String id, LocalDateTime entry, LocalDateTime exit, long minutes,
            Long expectedTicketMinutes, String expectedTicketError, BigDecimal expectedFee) {
    }
}
