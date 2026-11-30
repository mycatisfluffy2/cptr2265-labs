// ParkingManager.java - annotated version

import java.util.ArrayList;

// CODE SMELL (God Class): this class coordinates loading, pricing, fines, dates,
// aggregation, and reporting. It has too many responsibilities.
public class ParkingManager {

    public static ArrayList<String> ERRS = new ArrayList<>();

    private ArrayList<Permit> permits = new ArrayList<>();

    private PermitLoader loader = new PermitLoader();
    private BillingCalculator calculator = new BillingCalculator();
    private BillingSummary summary = new BillingSummary();
    private Report report = new Report();

    // Keep the original constructor for compatibility.
    public ParkingManager(
            Object futureUse, boolean debugMode, boolean legacyFlag
    ) {
    }

    public void load(String filename) throws Exception {
        permits = loader.load(filename);
        ERRS.addAll(loader.errors);
    }

    public void addViolation(String sid, String code) {
        for (Permit p : permits) {
            if (p.sid.equals(sid)) {
                p.violations.add(code);
            }
        }
    }

    public ArrayList<String> doIt() {
        ArrayList<String> output = new ArrayList<>();

        for (Permit p : permits) {

            if (!calculator.isValidType(p)) {
                ERRS.add("unknown type " + p.t + " for " + p.sid);
                continue;
            }

            double price = calculator.calculatePrice(p);
            double fine = calculator.calculateFine(p);
            double tax = calculator.calculateTax(price);

            double total = calculator.calculateTotal(
                    price, tax, fine
            );

            String endDate = calculator.calculateEndDate(p);

            p.paid = total;

            summary.addPayment(total);

            output.add(report.billingLine(
                    p, endDate, price, tax, fine, total
            ));
        }

        return output;
    }

    public ArrayList<String> vehicleReport() {
        ArrayList<String> output = new ArrayList<>();

        for (Permit p : permits) {
            output.add(report.vehicleDesc(p));
        }

        return output;
    }

    public String summary() {
        return report.summary(summary);
    }
}
