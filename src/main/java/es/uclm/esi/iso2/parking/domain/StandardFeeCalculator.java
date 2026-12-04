package es.uclm.esi.iso2.parking.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 24-hour blocks counted from the entry; the first 30 minutes of the stay are free
 * (once), each block costs 0.05 EUR/min capped at 20.00 EUR.
 */
public class StandardFeeCalculator implements FeeCalculator {

    static final long FREE_MINUTES = 30;
    static final BigDecimal PRICE_PER_MINUTE = new BigDecimal("0.05");
    static final BigDecimal DAILY_CAP = new BigDecimal("20.00");
    static final long MINUTES_PER_DAY = 1440;

    @Override
    public BigDecimal calculate(Ticket ticket) {
        long d = ticket.durationMinutes();
        if (d < 0) {
            throw new InvalidTicketException("Duration must not be negative");
        }
        if (d <= FREE_MINUTES) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        if (d <= MINUTES_PER_DAY) {
            BigDecimal cost = PRICE_PER_MINUTE.multiply(BigDecimal.valueOf(d - FREE_MINUTES));
            return cost.min(DAILY_CAP).setScale(2, RoundingMode.HALF_UP);
        }
        BigDecimal completeDays = DAILY_CAP.multiply(BigDecimal.valueOf(d / MINUTES_PER_DAY));
        BigDecimal partialDay = PRICE_PER_MINUTE
                .multiply(BigDecimal.valueOf(d % MINUTES_PER_DAY))
                .min(DAILY_CAP);
        return completeDays.add(partialDay).setScale(2, RoundingMode.HALF_UP);
    }
}
