package es.uclm.esi.iso2.parking.domain;

import java.math.BigDecimal;

/**
 * Strategy that computes the fee of a parking stay.
 */
@FunctionalInterface
public interface FeeCalculator {

    /**
     * Calculates the fee for the given ticket.
     *
     * @param ticket parking stay to charge
     * @return the fee, rounded to two decimals
     */
    BigDecimal calculate(Ticket ticket);
}
