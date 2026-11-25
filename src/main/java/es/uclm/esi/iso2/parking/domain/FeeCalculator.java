package es.uclm.esi.iso2.parking.domain;

import java.math.BigDecimal;

public interface FeeCalculator {

    BigDecimal calculate(Ticket ticket);
}
