// Permit.java

import java.util.ArrayList;

public class Permit {

    public String first;
    public String last;
    public String sid;
    public String email;
    public String plate;
    public String state;
    public String make;
    public String model;
    public String t;        // S = student, F = faculty/staff, V = visitor, C = carpool
    public String lot;
    public String start;    // "MM/DD/YYYY"
    public int months;
    public double paid = 0;
    public ArrayList<String> violations = new ArrayList<>();

    public Permit(String first, String last, String sid, String email, String plate, String state,
            String make, String model, String t, String lot, String start, int months) {
        this.first = first;
        this.last = last;
        this.sid = sid;
        this.email = email;
        this.plate = plate;
        this.state = state;
        this.make = make;
        this.model = model;
        this.t = t;
        this.lot = lot;
        this.start = start;
        this.months = months;
    }

    public String vehicleDesc() {
        String s = plate.toUpperCase() + " (" + state.toUpperCase() + ") "
                + make + " " + model;

        if (violations.size() > 0) {
            s = s + "  violations: " + String.join(",", violations);
        }

        s = s + "  owner: " + first + " " + last + " <" + email + ">";

        return s;
    }
}
