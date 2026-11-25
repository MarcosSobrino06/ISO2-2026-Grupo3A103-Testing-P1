package es.uclm.esi.iso2.parking;

import es.uclm.esi.iso2.parking.domain.StandardFeeCalculator;
import es.uclm.esi.iso2.parking.ui.ConsoleIO;
import es.uclm.esi.iso2.parking.ui.ParkingCli;

public class Main {

    public static void main(String[] args) {
        new ParkingCli(new ConsoleIO(System.in, System.out), new StandardFeeCalculator()).run();
    }
}
