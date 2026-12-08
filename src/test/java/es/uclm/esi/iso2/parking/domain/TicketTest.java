package es.uclm.esi.iso2.parking.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDateTime;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Step 3 of Problem 1: JUnit implementation of the test cases designed by Pair 2 in Step 2.
 * Implemented by Pair 3 (Pablo Chacón and Víctor Moreno).
 *
 * <p>This class covers sections 5-6, 8 and 9 of the design for the {@link Ticket} constructor:
 * equivalence classes and boundary values (TC01-TC09), decision coverage (DC-T1 to DC-T3) and
 * modified condition/decision coverage (MCDC-T1 to MCDC-T4) of the two validation decisions
 * (null dates and exit before entry).</p>
 */
class TicketTest {

    private static final LocalDateTime A = LocalDateTime.of(2026, 12, 3, 8, 0);
    private static final LocalDateTime B = LocalDateTime.of(2026, 7, 19, 12, 0);
    private static final LocalDateTime E1 = LocalDateTime.of(2026, 12, 3, 13, 0);
    private static final LocalDateTime E2 = LocalDateTime.of(2026, 6, 3, 14, 0);

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidTicketCases")
    void rejectsInvalidTickets(String id, LocalDateTime entry, LocalDateTime exit, String expectedMessage) {
        InvalidTicketException exception = assertThrows(InvalidTicketException.class,
                () -> new Ticket(entry, exit));

        assertEquals(expectedMessage, exception.getMessage());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("validTicketCases")
    void createsValidTicketsWithTheExpectedDuration(String id, LocalDateTime entry, LocalDateTime exit,
            long expectedMinutes) {
        Ticket ticket = new Ticket(entry, exit);

        assertEquals(expectedMinutes, ticket.durationMinutes());
    }

    private static Stream<Arguments> invalidTicketCases() {
        String nullMessage = "Entry and exit must not be null";
        String beforeMessage = "Exit must not be before entry";

        return Stream.of(
                Arguments.of("TC01", null, null, nullMessage),
                Arguments.of("TC02", null, E1, nullMessage),
                Arguments.of("TC03", null, E2, nullMessage),
                Arguments.of("TC04", A, null, nullMessage),
                Arguments.of("TC05", A, E2, beforeMessage),
                Arguments.of("TC07", B, null, nullMessage),
                Arguments.of("TC09", B, E2, beforeMessage),
                Arguments.of("DC-T1", null, null, nullMessage),
                Arguments.of("DC-T2", B, E2, beforeMessage),
                Arguments.of("MCDC-T1", null, E1, nullMessage),
                Arguments.of("MCDC-T3", A, null, nullMessage),
                Arguments.of("MCDC-T4", A, LocalDateTime.of(2026, 12, 3, 7, 0), beforeMessage));
    }

    private static Stream<Arguments> validTicketCases() {
        return Stream.of(
                Arguments.of("TC06", A, E1, 300L),
                Arguments.of("TC08", B, E1, 197340L),
                Arguments.of("DC-T3", B, E1, 197340L),
                Arguments.of("MCDC-T2", A, E1, 300L));
    }
}
