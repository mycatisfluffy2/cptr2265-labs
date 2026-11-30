
public class BillingCalculator {

    // Parking rates
    private static final double STUDENT_RATE_AB = 45.0;
    private static final double STUDENT_RATE_OTHER = 30.0;
    private static final double FACULTY_RATE_AB = 60.0;
    private static final double FACULTY_RATE_OTHER = 40.0;
    private static final double VISITOR_RATE = 15.0;

    // Discounts
    private static final double CARPOOL_DISCOUNT = 0.50;
    private static final double LONG_TERM_DISCOUNT = 0.10;
    private static final int DISCOUNT_MONTHS = 4;

    // Violation fines
    private static final double NP_FINE = 25.0;
    private static final double WL_FINE = 35.0;
    private static final double FL_FINE = 100.0;
    private static final double HC_FINE = 250.0;
    private static final double FACULTY_COURTESY = 10.0;

    public boolean isValidType(Permit p) {
        return p.t.equals("S") || p.t.equals("F")
                || p.t.equals("C") || p.t.equals("V");
    }

    public double calculatePrice(Permit p) {
        double rate;

        if (p.t.equals("S")) {
            rate = isPreferredLot(p)
                    ? STUDENT_RATE_AB : STUDENT_RATE_OTHER;

        } else if (p.t.equals("F")) {
            rate = isPreferredLot(p)
                    ? FACULTY_RATE_AB : FACULTY_RATE_OTHER;

        } else if (p.t.equals("C")) {
            rate = (isPreferredLot(p)
                    ? STUDENT_RATE_AB : STUDENT_RATE_OTHER)
                    * CARPOOL_DISCOUNT;

        } else if (p.t.equals("V")) {
            rate = VISITOR_RATE;

        } else {
            throw new IllegalArgumentException(
                    "Unknown permit type: " + p.t
            );
        }

        double price = rate * p.months;

        if (!p.t.equals("V") && p.months >= DISCOUNT_MONTHS) {
            price -= price * LONG_TERM_DISCOUNT;
        }

        return price;
    }

    private boolean isPreferredLot(Permit p) {
        return p.lot.equals("A") || p.lot.equals("B");
    }

    public double calculateFine(Permit p) {
        double fine = 0;

        for (String code : p.violations) {
            if (code.equals("NP")) {
                fine += NP_FINE;
            } else if (code.equals("WL")) {
                fine += WL_FINE;
            } else if (code.equals("FL")) {
                fine += FL_FINE;
            } else if (code.equals("HC")) {
                fine += HC_FINE;
            }
        }

        if (p.t.equals("F") && fine > 0) {
            fine -= FACULTY_COURTESY;
        }

        return fine;
    }

    public double calculateTax(double price) {
        return Utils.calcTax(price);
    }

    public String calculateEndDate(Permit p) {
        String[] date = p.start.split("/");

        int month = Integer.parseInt(date[0]);
        int day = Integer.parseInt(date[1]);
        int year = Integer.parseInt(date[2]);

        month += p.months;

        while (month > 12) {
            month -= 12;
            year++;
        }

        return String.format("%02d", month) + "/"
                + String.format("%02d", day) + "/" + year;
    }

    public double calculateTotal(
            double price, double tax, double fine
    ) {
        return price + tax + fine;
    }
}
