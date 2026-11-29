// Report.java - annotated version
public class Report {

    public String vehicleDesc(Permit p) {
        // CODE SMELL (Feature Envy): this method reads nearly every field of Permit
        // while using no state of its own. The behavior belongs to Permit.
        String s = p.plate.toUpperCase() + " (" + p.state.toUpperCase() + ") " + p.make + " " + p.model;
        if (p.violations.size() > 0) {
            s = s + "  violations: " + String.join(",", p.violations);
        }
        s = s + "  owner: " + p.first + " " + p.last + " <" + p.email + ">";
        return s;
    }

    public String summary() {
        String s = "Permits billed: " + ParkingManager.COUNT + "\n";
        s = s + "Total revenue: " + Utils.fmtMoney2(ParkingManager.TOTAL) + "\n";
        if (ParkingManager.COUNT > 0) {
            s = s + "Average per permit: " + Utils.fmtMoney2(ParkingManager.TOTAL / ParkingManager.COUNT);
        } else {
            s = s + "Average per permit: " + Utils.fmtMoney2(0);
        }
        return s;
    }
}
