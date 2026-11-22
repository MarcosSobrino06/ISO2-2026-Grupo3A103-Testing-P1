package es.uclm.esi.iso2.parking.domain;

import java.time.LocalDateTime;

/**
 * Immutable parking stay, defined by its entry and exit timestamps.
 */
public final class Ticket {

    private final LocalDateTime entry;
    private final LocalDateTime exit;

    public Ticket(LocalDateTime entry, LocalDateTime exit) {
        validateNotNull(entry, "Entry time");
        validateNotNull(exit, "Exit time");
        validateOrder(entry, exit);
        this.entry = entry;
        this.exit = exit;
    }

    public LocalDateTime getEntry() {
        return entry;
    }

    public LocalDateTime getExit() {
        return exit;
    }

    private static void validateNotNull(LocalDateTime value, String field) {
        if (value == null) {
            throw new InvalidTicketException(field + " must not be null");
        }
    }

    private static void validateOrder(LocalDateTime entry, LocalDateTime exit) {
        if (exit.isBefore(entry)) {
            throw new InvalidTicketException("Exit time must not be before entry time");
        }
    }
}
