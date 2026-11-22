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
 *   <li>The daily cap applies to every complete or started 24-hour block
 *       counted from the entry time: the cost is the sum over blocks of
 *       {@code min(cost of that block, 20.00)}. The free minutes apply only
 *       once, at the beginning of the stay.</li>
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
        long totalMinutes = totalMinutes(ticket);
        if (totalMinutes <= FREE_MINUTES) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }

        long remaining = totalMinutes;
        BigDecimal total = BigDecimal.ZERO;
        boolean firstBlock = true;

        while (remaining > 0) {
            long blockMinutes = Math.min(remaining, MINUTES_PER_DAY);
            long billableMinutes = firstBlock
                    ? Math.max(0, blockMinutes - FREE_MINUTES)
                    : blockMinutes;

            BigDecimal blockCost = PRICE_PER_MINUTE.multiply(BigDecimal.valueOf(billableMinutes));
            total = total.add(blockCost.min(DAILY_CAP));

            remaining -= blockMinutes;
            firstBlock = false;
        }

        return total.setScale(2, RoundingMode.HALF_UP);
    }

    private long totalMinutes(Ticket ticket) {
        long seconds = Duration.between(ticket.getEntry(), ticket.getExit()).getSeconds();
        return Math.ceilDiv(seconds, 60);
    }
}
