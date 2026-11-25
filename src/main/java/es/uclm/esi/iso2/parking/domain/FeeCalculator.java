package es.uclm.esi.iso2.parking.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface FeeCalculator {

    BigDecimal calculate(Ticket ticket);

    default BigDecimal calculate(LocalDateTime entry, LocalDateTime exit) {
        return calculate(new Ticket(entry, exit));
    }
}
