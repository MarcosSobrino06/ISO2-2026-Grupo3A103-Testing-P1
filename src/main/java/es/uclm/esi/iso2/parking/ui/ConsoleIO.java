package es.uclm.esi.iso2.parking.ui;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;

/**
 * Console abstraction: the only class that touches {@code System.in} and
 * {@code System.out}.
 */
public class ConsoleIO {

    private final BufferedReader reader;
    private final PrintWriter writer;

    public ConsoleIO() {
        this.reader = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        this.writer = new PrintWriter(System.out, true, StandardCharsets.UTF_8);
    }

    public String readLine(String prompt) {
        writer.print(prompt);
        writer.flush();
        try {
            String line = reader.readLine();
            return line == null ? "" : line;
        } catch (java.io.IOException e) {
            throw new IllegalStateException("Could not read from the console", e);
        }
    }

    public void printLine(String message) {
        writer.println(message);
    }
}
