import java.io.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class FileHandler {
    private static final String FILE_NAME = "expenses.csv";
    private static final SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");

    public static List<Expense> loadExpenses() {
        List<Expense> expenses = new ArrayList<>();
        File file = new File(FILE_NAME);
        if (!file.exists()) {
            return expenses;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            boolean isFirstLine = true;
            while ((line = br.readLine()) != null) {
                if (isFirstLine) {
                    isFirstLine = false;
                    continue; // Skip header
                }
                String[] parts = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)", -1);
                if (parts.length >= 6) {
                    int id = Integer.parseInt(parts[0].trim());
                    String name = parts[1].replaceAll("^\"|\"$", "").trim();
                    double amount = Double.parseDouble(parts[2].trim());
                    String category = parts[3].replaceAll("^\"|\"$", "").trim();
                    Date date = sdf.parse(parts[4].trim());
                    String note = parts[5].replaceAll("^\"|\"$", "").trim();
                    expenses.add(new Expense(id, name, amount, category, date, note));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return expenses;
    }

    public static void saveExpenses(List<Expense> expenses) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(FILE_NAME))) {
            pw.println("ID,Name,Amount,Category,Date,Note"); // Header
            for (Expense e : expenses) {
                String name = "\"" + e.getName().replace("\"", "\"\"") + "\"";
                String category = "\"" + e.getCategory().replace("\"", "\"\"") + "\"";
                String note = "\"" + e.getNote().replace("\"", "\"\"") + "\"";
                pw.printf("%d,%s,%.2f,%s,%s,%s%n",
                        e.getId(), name, e.getAmount(), category, e.getFormattedDate(), note);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
