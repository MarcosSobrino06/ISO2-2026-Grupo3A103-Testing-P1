package es.uclm.esi.iso2.parking.ui;

import java.io.InputStream;
import java.io.PrintStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

/** Console input/output; streams are injected so it can be driven without a terminal. */
public class ConsoleIO {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final Scanner in;
    private final PrintStream out;

    public ConsoleIO(InputStream in, PrintStream out) {
        this.in = new Scanner(in);
        this.out = out;
    }

    /** Asks for a date-time as yyyy-MM-dd HH:mm; throws DateTimeParseException if malformed. */
    public LocalDateTime readDateTime(String prompt) {
        out.print(prompt + " (yyyy-MM-dd HH:mm): ");
        return LocalDateTime.parse(in.nextLine().trim(), FORMAT);
    }

    public void show(String message) {
        out.println(message);
    }
}
