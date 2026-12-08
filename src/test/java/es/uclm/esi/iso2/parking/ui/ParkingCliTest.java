package es.uclm.esi.iso2.parking.ui;

import static org.junit.jupiter.api.Assertions.assertTrue;

import es.uclm.esi.iso2.parking.domain.StandardFeeCalculator;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Step 3 of Problem 1: JUnit implementation of the test cases designed by Pair 2 in Step 2.
 * Implemented by Pair 3 (Pablo Chacón and Víctor Moreno).
 *
 * <p>This class covers the postconditions of the design (what the console shows) for TC05,
 * TC06, TC08, TC09, TC11, TC12 and TC13, driving {@link ParkingCli} with an injected
 * {@link ConsoleIO} whose input and output streams are in-memory buffers.</p>
 */
class ParkingCliTest {

    @ParameterizedTest(name = "{0} - entry {1}, exit {2}")
    @MethodSource("cliCases")
    void printsTheExpectedLineOnTheConsole(String designId, String entry, String exit, CliCase testCase) {
        ByteArrayInputStream input = new ByteArrayInputStream(
                (entry + "\n" + exit + "\n").getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        try (PrintStream out = new PrintStream(output, true, StandardCharsets.UTF_8)) {
            new ParkingCli(new ConsoleIO(input, out), new StandardFeeCalculator()).run();
        }

        String console = output.toString(StandardCharsets.UTF_8);

        assertTrue(console.contains(testCase.expectedLine()),
                () -> "Expected output to contain \"" + testCase.expectedLine() + "\" but was:\n" + console);
    }

    private static Stream<Arguments> cliCases() {
        // The design writes "Cost: 0 EUR" and "Cost: 22 EUR" without decimals; the program
        // always prints two decimals (D-003), so the tests use "Cost: 0.00 EUR" and
        // "Cost: 22.00 EUR". Null dates (TC01-TC04, TC07) cannot be typed in the console,
        // so they are only tested in TicketTest.
        return Stream.of(
                new CliCase("TC05", "2026-12-03 08:00", "2026-06-03 14:00",
                        "Error: Exit must not be before entry"),
                new CliCase("TC06", "2026-12-03 08:00", "2026-12-03 13:00", "Cost: 13.50 EUR"),
                new CliCase("TC08", "2026-07-19 12:00", "2026-12-03 13:00", "Cost: 2743.00 EUR"),
                new CliCase("TC09", "2026-07-19 12:00", "2026-06-03 14:00",
                        "Error: Exit must not be before entry"),
                new CliCase("TC11", "2026-12-03 08:00", "2026-12-03 08:15", "Cost: 0.00 EUR"),
                new CliCase("TC12", "2026-12-03 08:00", "2026-12-03 08:55", "Cost: 1.25 EUR"),
                new CliCase("TC13", "2026-12-03 08:00", "2026-12-04 08:40", "Cost: 22.00 EUR"))
                .map(testCase -> Arguments.of(testCase.id(), testCase.entry(), testCase.exit(), testCase));
    }

    /** One console postcondition: the two dates typed by the user and the expected output line. */
    private record CliCase(String id, String entry, String exit, String expectedLine) {
    }
}
