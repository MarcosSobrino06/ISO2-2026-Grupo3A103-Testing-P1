package es.uclm.esi.iso2.parking.domain;

import java.time.Duration;
import java.time.LocalDateTime;

/** Immutable parking ticket; validated on construction. */
public final class Ticket {

    private final LocalDateTime entry;
    private final LocalDateTime exit;

    public Ticket(LocalDateTime entry, LocalDateTime exit) {
        if (entry == null || exit == null) {
            throw new InvalidTicketException("Entry and exit must not be null");
        }
        if (exit.isBefore(entry)) {
            throw new InvalidTicketException("Exit must not be before entry");
        }
        this.entry = entry;
        this.exit = exit;
    }

    /** Whole minutes between entry and exit (truncated). */
    public long durationMinutes() {
        return Duration.between(entry, exit).toMinutes();
    }
}
