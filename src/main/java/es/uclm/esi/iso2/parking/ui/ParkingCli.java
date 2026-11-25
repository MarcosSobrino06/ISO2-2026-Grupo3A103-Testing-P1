package es.uclm.esi.iso2.parking.ui;

import es.uclm.esi.iso2.parking.domain.FeeCalculator;
import es.uclm.esi.iso2.parking.domain.InvalidTicketException;
import es.uclm.esi.iso2.parking.domain.Ticket;
import java.time.format.DateTimeParseException;
import java.util.NoSuchElementException;

public class ParkingCli {

    private final ConsoleIO io;
    private final FeeCalculator calculator;

    public ParkingCli(ConsoleIO io, FeeCalculator calculator) {
        this.io = io;
        this.calculator = calculator;
    }

    public void run() {
        try {
            Ticket ticket = new Ticket(io.readDateTime("Entry"), io.readDateTime("Exit"));
            io.show("Cost: " + calculator.calculate(ticket) + " EUR");
        } catch (InvalidTicketException e) {
            io.show("Error: " + e.getMessage());
        } catch (DateTimeParseException e) {
            io.show("Error: invalid date format, expected yyyy-MM-dd HH:mm");
        } catch (NoSuchElementException e) {
            io.show("Error: no input");
        }
    }
}
