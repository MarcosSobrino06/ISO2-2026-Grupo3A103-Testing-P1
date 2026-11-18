package es.uclm.esi.iso2.parking;

import es.uclm.esi.iso2.parking.domain.StandardFeeCalculator;
import es.uclm.esi.iso2.parking.ui.ConsoleIO;
import es.uclm.esi.iso2.parking.ui.ParkingCli;

/**
 * Application entry point.
 */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        new ParkingCli(new ConsoleIO(), new StandardFeeCalculator()).run();
    }
}
