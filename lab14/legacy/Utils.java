// Utils.java - annotated version
public class Utils {

    // CODE SMELL (Duplicated Code): money conversion and the dollar prefix are
    // repeated in fmtMoney and fmtMoney2. Extract a shared formatting method.
    public static String fmtMoney(double n) {
        String s = String.format("%.2f", n);
        s = "$" + s;
        while (s.length() < 10) {
            s = " " + s;
        }
        return s;
    }

    public static String fmtMoney2(double n) {
        // same as fmtMoney but no padding
        String s = String.format("%.2f", n);
        s = "$" + s;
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
        return Math.round(amt * 0.07875 * 100.0) / 100.0;
    }

    public static double calcTaxOld(double amt) {
        // old rate, keep just in case
        return Math.round(amt * 0.07775 * 100.0) / 100.0;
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
