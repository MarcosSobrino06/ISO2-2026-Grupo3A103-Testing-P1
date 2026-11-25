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
        long remaining = ticket.durationMinutes();
        long free = FREE_MINUTES;
        BigDecimal total = BigDecimal.ZERO;
        while (remaining > 0) {
            long block = Math.min(remaining, MINUTES_PER_DAY);
            long billable = Math.max(block - free, 0);
            BigDecimal cost = PRICE_PER_MINUTE.multiply(BigDecimal.valueOf(billable));
            total = total.add(cost.min(DAILY_CAP));
            free = 0;
            remaining -= block;
        }
        return total.setScale(2, RoundingMode.HALF_UP);
    }
}
