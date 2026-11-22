package es.uclm.esi.iso2.parking.domain;

/**
 * Raised when a {@link Ticket} is built with invalid data.
 */
public class InvalidTicketException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public InvalidTicketException(String message) {
        super(message);
    }
}
