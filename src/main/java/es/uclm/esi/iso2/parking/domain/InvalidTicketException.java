package es.uclm.esi.iso2.parking.domain;

/** Thrown when a ticket is built with null dates or an exit before the entry. */
public class InvalidTicketException extends RuntimeException {

    public InvalidTicketException(String message) {
        super(message);
    }
}
