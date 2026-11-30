// Main.java - run the monthly billing
// usage (from the legacy folder):  javac *.java  then  java Main

public class Main {

    public static void main(String[] args) throws Exception {
        ParkingManager pm = new ParkingManager(null, false, true);
        pm.load("data/permits.csv");
        pm.addViolation("S1002", "NP");
        pm.addViolation("S1002", "WL");
        pm.addViolation("F2001", "FL");
        pm.addViolation("V3001", "HC");
        pm.addViolation("V3001", "XX");

        System.out.println("MCTC PARKING SERVICES - PERMIT BILLING");
        System.out.println("=".repeat(105));
        System.out.println(
                "Name                Type           Lot    Period"
                + "                    Permit       Tax     Fines     Total");
        System.out.println("-".repeat(105));
        for (String line : pm.doIt()) {
            System.out.println(line);
        }
        System.out.println("-".repeat(105));
        System.out.println(pm.summary());
        System.out.println();
        System.out.println("VEHICLES");
        for (String line : pm.vehicleReport()) {
            System.out.println(line);
        }
        if (ParkingManager.ERRS.size() > 0) {
            System.out.println();
            System.out.println("ERRORS");
            for (String e : ParkingManager.ERRS) {
                System.out.println("  " + e);
            }
        }
    }
}
