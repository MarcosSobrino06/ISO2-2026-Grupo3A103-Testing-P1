package es.uclm.esi.iso2.parking.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;

/**
 * Standard parking fee policy.
 *
 * <p>Documented assumptions:</p>
 * <ul>
 *   <li>The duration is measured in minutes; partial minutes are rounded up.</li>
 *   <li>Stays of {@value #FREE_MINUTES} minutes or less are free.</li>
 *   <li>Otherwise the charged minutes are the total minutes minus
 *       {@value #FREE_MINUTES}, at a price of {@code 0.05} per minute.</li>
 *   <li>The cap is 20.00 per started day of the stay
 *       (ceil(minutes / 1440) days); the final cost is
 *       {@code min(cost, cap)}.</li>
 *   <li>The result has scale 2 and uses {@link RoundingMode#HALF_UP}.</li>
 * </ul>
 */
public class StandardFeeCalculator implements FeeCalculator {

    public static final long FREE_MINUTES = 30;
    public static final BigDecimal PRICE_PER_MINUTE = new BigDecimal("0.05");
    public static final BigDecimal DAILY_CAP = new BigDecimal("20.00");

    private static final long MINUTES_PER_DAY = 24 * 60;

    @Override
    public BigDecimal calculate(Ticket ticket) {
        long minutes = totalMinutes(ticket);
        if (minutes <= FREE_MINUTES) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }

        BigDecimal charge = PRICE_PER_MINUTE.multiply(BigDecimal.valueOf(minutes - FREE_MINUTES));
        long startedDays = Math.ceilDiv(minutes, MINUTES_PER_DAY);
        BigDecimal cap = DAILY_CAP.multiply(BigDecimal.valueOf(startedDays));

        return charge.min(cap).setScale(2, RoundingMode.HALF_UP);
    }

    private long totalMinutes(Ticket ticket) {
        long seconds = Duration.between(ticket.getEntry(), ticket.getExit()).getSeconds();
        return Math.ceilDiv(seconds, 60);
    }
}
