import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.Calendar;

public class ExpenseManager {
    private List<Expense> expenses;
    private int nextId = 1;

    public ExpenseManager() {
        expenses = FileHandler.loadExpenses();
        for (Expense e : expenses) {
            if (e.getId() >= nextId) {
                nextId = e.getId() + 1;
            }
        }
    }

    public List<Expense> getAllExpenses() {
        return new ArrayList<>(expenses);
    }

    public void addExpense(Expense expense) {
        expense.setId(nextId++);
        expenses.add(expense);
        FileHandler.saveExpenses(expenses);
    }

    public void updateExpense(Expense updatedExpense) {
        for (int i = 0; i < expenses.size(); i++) {
            if (expenses.get(i).getId() == updatedExpense.getId()) {
                expenses.set(i, updatedExpense);
                break;
            }
        }
        FileHandler.saveExpenses(expenses);
    }

    public void deleteExpense(int id) {
        expenses.removeIf(e -> e.getId() == id);
        FileHandler.saveExpenses(expenses);
    }

    public List<Expense> filterByCategory(String category) {
        return expenses.stream()
                .filter(e -> e.getCategory().equalsIgnoreCase(category))
                .collect(Collectors.toList());
    }

    public List<Expense> search(String keyword) {
        String lowerKw = keyword.toLowerCase();
        return expenses.stream()
                .filter(e -> e.getName().toLowerCase().contains(lowerKw) ||
                        e.getNote().toLowerCase().contains(lowerKw))
                .collect(Collectors.toList());
    }

    public List<Expense> getExpensesForMonth(int month, int year) {
        return expenses.stream().filter(e -> {
            Calendar cal = Calendar.getInstance();
            cal.setTime(e.getDate());
            return cal.get(Calendar.MONTH) == month && cal.get(Calendar.YEAR) == year;
        }).collect(Collectors.toList());
    }

    public double getTotalSpent() {
        return expenses.stream().mapToDouble(Expense::getAmount).sum();
    }
}
