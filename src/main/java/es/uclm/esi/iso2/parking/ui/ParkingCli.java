package es.uclm.esi.iso2.parking.ui;

import es.uclm.esi.iso2.parking.domain.FeeCalculator;
import es.uclm.esi.iso2.parking.domain.InvalidTicketException;
import es.uclm.esi.iso2.parking.domain.Ticket;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Command line interface of the parking fee calculator.
 */
public class ParkingCli {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final ConsoleIO console;
    private final FeeCalculator calculator;

    public ParkingCli(ConsoleIO console, FeeCalculator calculator) {
        this.console = console;
        this.calculator = calculator;
    }

    public void run() {
        try {
            LocalDateTime entry = readDateTime("Entry (yyyy-MM-dd HH:mm): ");
            LocalDateTime exit = readDateTime("Exit (yyyy-MM-dd HH:mm): ");

            Ticket ticket = new Ticket(entry, exit);
            BigDecimal fee = calculator.calculate(ticket);

            console.printLine("Fee: " + fee.setScale(2) + " EUR");
        } catch (InvalidTicketException | DateTimeParseException e) {
            console.printLine("Error: " + e.getMessage());
        }
    }

    private LocalDateTime readDateTime(String prompt) {
        String value = console.readLine(prompt).trim();
        return LocalDateTime.parse(value, FORMATTER);
    }
}
