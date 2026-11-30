
import java.io.BufferedReader;
import java.io.FileReader;
import java.util.ArrayList;

public class PermitLoader {

    public ArrayList<String> errors = new ArrayList<>();

    public ArrayList<Permit> load(String filename) throws Exception {
        ArrayList<Permit> permits = new ArrayList<>();

        try (BufferedReader reader =
                 new BufferedReader(new FileReader(filename))) {

            String line = reader.readLine(); // Skip header

            while ((line = reader.readLine()) != null) {
                String[] row = line.split(",");

                if (row.length < 12) {
                    errors.add("bad row: " + line);
                    continue;
                }

                Permit p = createPermit(row);
                permits.add(p);
            }
        }

        return permits;
    }

    private Permit createPermit(String[] row) {
        return new Permit(
            row[0], row[1], row[2], row[3],
            row[4], row[5], row[6], row[7],
            row[8], row[9], row[10],
            Integer.parseInt(row[11])
        );
    }
}