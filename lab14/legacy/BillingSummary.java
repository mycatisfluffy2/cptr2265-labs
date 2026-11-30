
public class BillingSummary {

    private double total = 0;
    private int count = 0;

    public void addPayment(double amount) {
        total += amount;
        count++;
    }

    public double getTotal() {
        return total;
    }

    public int getCount() {
        return count;
    }

    public double getAverage() {
        if (count == 0) {
            return 0;
        }

        return total / count;
    }

    public String generateSummary() {
        String s = "Permits billed: " + count + "\n";
        s += "Total revenue: " + Utils.fmtMoney2(total) + "\n";
        s += "Average per permit: " + Utils.fmtMoney2(getAverage());

        return s;
    }
}
