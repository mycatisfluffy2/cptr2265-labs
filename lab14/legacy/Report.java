// Report.java - annotated version

public class Report {
        // CODE SMELL (Feature Envy): this method reads nearly every field of Permit
        // while using no state of its own. The behavior belongs to Permit.
        
    public String vehicleDesc(Permit p) {
        return p.vehicleDesc();
    }

    public String billingLine(
            Permit p, String end, double price,
            double tax, double fine, double total
    ) {
        String typeName = "";

        if (p.t.equals("S")) {
            typeName = "Student";
        } else if (p.t.equals("F")) {
            typeName = "Faculty/Staff";
        } else if (p.t.equals("C")) {
            typeName = "Carpool";
        } else if (p.t.equals("V")) {
            typeName = "Visitor";
        }

        String s = Utils.pad(p.last + ", " + p.first, 20)
                + Utils.pad(typeName, 15)
                + Utils.pad("Lot " + p.lot, 7);

        s += Utils.pad(p.start + "-" + end, 23)
                + Utils.fmtMoney(price)
                + Utils.fmtMoney(tax)
                + Utils.fmtMoney(fine)
                + Utils.fmtMoney(total);

        return s;
    }

    public String summary(BillingSummary billingSummary) {
        return billingSummary.generateSummary();
    }
}
