// Utils.java - annotated version

public class Utils {

    private static final double MINNEAPOLIS_TAX_RATE = 0.07875;
    private static final double ROUNDING_FACTOR = 100.0;

    // CODE SMELL (Duplicated Code): money conversion and the dollar prefix are
    // repeated in fmtMoney and fmtMoney2. Extract a shared formatting method.
    // public static String fmtMoney(double n) {
    //     String s = String.format("%.2f", n);
    //     s = "$" + s;
    //     while (s.length() < 10) {
    //         s = " " + s;
    //     }
    //     return s;
    // }
    // public static String fmtMoney2(double n) {
    //     // same as fmtMoney but no padding
    //     String s = String.format("%.2f", n);
    //     s = "$" + s;
    //     return s;
    // }
    public static String fmtMoney(double n) {
        return padLeft(formatMoney(n), 10);
    }

    public static String fmtMoney2(double n) {
        return formatMoney(n);
    }

    private static String formatMoney(double n) {
        return "$" + String.format("%.2f", n);
    }

    private static String padLeft(String s, int n) {
        while (s.length() < n) {
            s = " " + s;
        }
        return s;
    }

    public static String pad(String s, int n) {
        while (s.length() < n) {
            s = s + " ";
        }
        return s;
    }

    public static double calcTax(double amt) {
        // 7.875% Minneapolis sales tax
        // CODE SMELL (Magic Numbers): the tax rate and rounding scale need names.
        return Math.round(amt * MINNEAPOLIS_TAX_RATE * ROUNDING_FACTOR) / ROUNDING_FACTOR;
    }

    public static double calcTaxOld(double amt) {
        // old rate, keep just in case
        return Math.round(amt * 0.07775 * ROUNDING_FACTOR) / ROUNDING_FACTOR;
    }

    // public static double calcFee(String t, String lot, int months) {
    //     if (t.equals("S")) {
    //         return 40 * months;
    //     } else {
    //         return 55 * months;
    //     }
    // }
    public static double oldCalcFee(String t, int months) {
        if (t.equals("S")) {
            return 40 * months;
        }
        return 55 * months;
    }
}
