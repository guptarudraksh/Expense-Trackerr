import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Date;
import java.util.Calendar;

public class AddExpensePanel extends JPanel {
    private ExpenseManager manager;
    private MainFrame mainFrame;

    private JTextField nameField;
    private JTextField amountField;
    private JComboBox<String> categoryBox;
    private JSpinner dateSpinner;
    private JTextArea noteArea;
    private JLabel errorLabel;
    private JLabel successLabel;
    private JButton submitButton;

    private Expense editingExpense = null;

    public AddExpensePanel(ExpenseManager manager, MainFrame mainFrame) {
        this.manager = manager;
        this.mainFrame = mainFrame;

        setLayout(new BorderLayout());
        setBackground(new Color(245, 245, 245));
        setBorder(new EmptyBorder(20, 50, 20, 50));

        JPanel formPanel = new JPanel(new GridLayout(6, 2, 10, 15));
        formPanel.setBackground(new Color(245, 245, 245));

        Font font = new Font("Arial", Font.PLAIN, 14);

        formPanel.add(new JLabel("Expense Name:"));
        nameField = new JTextField();
        nameField.setFont(font);
        formPanel.add(nameField);

        formPanel.add(new JLabel("Amount:"));
        JPanel amountPanel = new JPanel(new BorderLayout());
        amountField = new JTextField();
        amountField.setFont(font);
        amountPanel.add(amountField, BorderLayout.CENTER);
        errorLabel = new JLabel("");
        errorLabel.setForeground(Color.RED);
        errorLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        amountPanel.add(errorLabel, BorderLayout.SOUTH);
        formPanel.add(amountPanel);

        formPanel.add(new JLabel("Category:"));
        String[] categories = { "Food", "Travel", "Bills", "Shopping", "Entertainment", "Other" };
        categoryBox = new JComboBox<>(categories);
        categoryBox.setFont(font);
        formPanel.add(categoryBox);

        formPanel.add(new JLabel("Date:"));
        dateSpinner = new JSpinner(new SpinnerDateModel(new Date(), null, null, Calendar.DAY_OF_MONTH));
        JSpinner.DateEditor dateEditor = new JSpinner.DateEditor(dateSpinner, "dd-MM-yyyy");
        dateSpinner.setEditor(dateEditor);
        dateSpinner.setFont(font);
        formPanel.add(dateSpinner);

        formPanel.add(new JLabel("Note:"));
        noteArea = new JTextArea(3, 20);
        noteArea.setFont(font);
        formPanel.add(new JScrollPane(noteArea));

        add(formPanel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout());
        bottomPanel.setBackground(new Color(245, 245, 245));
        submitButton = new JButton("Add Expense");
        submitButton.setFont(font);
        submitButton.setBackground(new Color(74, 144, 217));
        submitButton.setForeground(Color.WHITE);
        submitButton.setOpaque(true);
        submitButton.setBorderPainted(false);

        successLabel = new JLabel("");
        successLabel.setForeground(new Color(34, 139, 34)); // Forest green
        successLabel.setFont(font);

        bottomPanel.add(submitButton);
        bottomPanel.add(successLabel);

        add(bottomPanel, BorderLayout.SOUTH);

        submitButton.addActionListener(e -> saveExpense());

        addComponentListener(new java.awt.event.ComponentAdapter() {
            public void componentShown(java.awt.event.ComponentEvent evt) {
                successLabel.setText("");
                errorLabel.setText("");
            }
        });
    }

    private void saveExpense() {
        errorLabel.setText("");
        successLabel.setText("");

        String name = nameField.getText().trim();
        String amountStr = amountField.getText().trim();
        String cat = (String) categoryBox.getSelectedItem();
        Date date = (Date) dateSpinner.getValue();
        String note = noteArea.getText().trim();

        if (name.isEmpty() || amountStr.isEmpty()) {
            errorLabel.setText("Name and Amount required.");
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountStr);
            if (amount < 0) {
                errorLabel.setText("Must be positive.");
                return;
            }
        } catch (NumberFormatException ex) {
            errorLabel.setText("Invalid amount.");
            return;
        }

        if (editingExpense == null) {
            Expense exp = new Expense(0, name, amount, cat, date, note);
            manager.addExpense(exp);
            successLabel.setText("Expense added successfully!");
        } else {
            editingExpense.setName(name);
            editingExpense.setAmount(amount);
            editingExpense.setCategory(cat);
            editingExpense.setDate(date);
            editingExpense.setNote(note);
            manager.updateExpense(editingExpense);
            successLabel.setText("Expense updated successfully!");
            editingExpense = null;
            submitButton.setText("Add Expense");
        }

        nameField.setText("");
        amountField.setText("");
        categoryBox.setSelectedIndex(0);
        dateSpinner.setValue(new Date());
        noteArea.setText("");

        mainFrame.refreshTotalSpent();
    }

    public void loadExpenseForEdit(Expense exp) {
        editingExpense = exp;
        nameField.setText(exp.getName());
        amountField.setText(String.valueOf(exp.getAmount()));
        categoryBox.setSelectedItem(exp.getCategory());
        dateSpinner.setValue(exp.getDate());
        noteArea.setText(exp.getNote());
        submitButton.setText("Update Expense");
        successLabel.setText("");
        errorLabel.setText("");
    }
}
