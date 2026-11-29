// ParkingManager.java - campus parking permit billing
// written 2019, modified many times. works, so don't touch it unless you have to!!

import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayList;

public class ParkingManager {

    public static double TOTAL = 0;     // running total of revenue, updated everywhere
    public static int COUNT = 0;
    public static ArrayList<String> ERRS = new ArrayList<>();

    public ArrayList<Permit> permits = new ArrayList<>();
    private Object futureUse;
    private boolean debugMode;
    private boolean legacyFlag;

    public ParkingManager(Object futureUse, boolean debugMode, boolean legacyFlag) {
        this.futureUse = futureUse;
        this.debugMode = debugMode;
        this.legacyFlag = legacyFlag;
    }

    public void load(String fn) throws Exception {
        BufferedReader r = new BufferedReader(new FileReader(fn));
        String line = r.readLine();
        while ((line = r.readLine()) != null) {
            String[] row = line.split(",");
            if (row.length < 12) {
                ERRS.add("bad row: " + line);
                continue;
            }
            Permit p = createPermit(row[0], row[1], row[2], row[3], row[4], row[5],
                    row[6], row[7], row[8], row[9], row[10], Integer.parseInt(row[11]));
            permits.add(p);
        }
        r.close();
    }

    public Permit createPermit(String first, String last, String sid, String email, String plate, String state,
                               String make, String model, String t, String lot, String start, int months) {
        return new Permit(first, last, sid, email, plate, state, make, model, t, lot, start, months);
    }

    public void addViolation(String sid, String code) {
        for (Permit p : permits) {
            if (p.sid.equals(sid)) {
                p.violations.add(code);
            }
        }
    }

    public ArrayList<String> doIt() {
        ArrayList<String> out = new ArrayList<>();
        for (Permit p : permits) {
            double x;
            // figure out the fee
            if (p.t.equals("S")) {
                if (p.lot.equals("A") || p.lot.equals("B")) {
                    x = 45 * p.months;
                } else {
                    x = 30 * p.months;
                }
                if (p.months >= 4) {
                    x = x - (x * 0.1);
                }
            } else if (p.t.equals("F")) {
                if (p.lot.equals("A") || p.lot.equals("B")) {
                    x = 60 * p.months;
                } else {
                    x = 40 * p.months;
                }
                if (p.months >= 4) {
                    x = x - (x * 0.1);
                }
            } else if (p.t.equals("C")) {
                if (p.lot.equals("A") || p.lot.equals("B")) {
                    x = 45 * p.months * 0.5;
                } else {
                    x = 30 * p.months * 0.5;
                }
                if (p.months >= 4) {
                    x = x - (x * 0.1);
                }
            } else if (p.t.equals("V")) {
                x = 15 * p.months;
            } else {
                ERRS.add("unknown type " + p.t + " for " + p.sid);
                continue;
            }

            // violations
            double v = 0;
            for (String c : p.violations) {
                if (c.equals("NP")) {          // no permit displayed
                    v = v + 25;
                } else if (c.equals("WL")) {   // wrong lot
                    v = v + 35;
                } else if (c.equals("FL")) {   // fire lane
                    v = v + 100;
                } else if (c.equals("HC")) {   // handicap spot
                    v = v + 250;
                }
            }
            if (p.t.equals("F") && v > 0) {
                v = v - 10;    // faculty courtesy
            }

            // tax only on permit not on fines
            double tx = Utils.calcTax(x);
            double d = x + tx + v;

            // end date
            int mm = Integer.parseInt(p.start.split("/")[0]);
            int dd = Integer.parseInt(p.start.split("/")[1]);
            int yy = Integer.parseInt(p.start.split("/")[2]);
            mm = mm + p.months;
            while (mm > 12) {
                mm = mm - 12;
                yy = yy + 1;
            }
            String end = String.format("%02d", mm) + "/" + String.format("%02d", dd) + "/" + yy;

            p.paid = d;
            TOTAL = TOTAL + d;
            COUNT = COUNT + 1;

            // build the line
            String tn = "";
            if (p.t.equals("S")) {
                tn = "Student";
            } else if (p.t.equals("F")) {
                tn = "Faculty/Staff";
            } else if (p.t.equals("C")) {
                tn = "Carpool";
            } else if (p.t.equals("V")) {
                tn = "Visitor";
            }
            String s = Utils.pad(p.last + ", " + p.first, 20) + Utils.pad(tn, 15) + Utils.pad("Lot " + p.lot, 7);
            s = s + Utils.pad(p.start + "-" + end, 23) + Utils.fmtMoney(x) + Utils.fmtMoney(tx)
                    + Utils.fmtMoney(v) + Utils.fmtMoney(d);
            out.add(s);
        }
        return out;
    }

    public ArrayList<String> vehicleReport() {
        ArrayList<String> out = new ArrayList<>();
        for (Permit p : permits) {
            out.add(new Report().vehicleDesc(p));
        }
        return out;
    }
}
