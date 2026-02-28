import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.util.List;

public class SummaryPanel extends JPanel {
    private ExpenseManager manager;
    private JComboBox<String> monthBox;
    private JSpinner yearSpinner;
    private JTable table;
    private DefaultTableModel tableModel;
    private JLabel monthTotalLabel;

    public SummaryPanel(ExpenseManager manager) {
        this.manager = manager;
        setLayout(new BorderLayout());
        setBackground(new Color(245, 245, 245));
        setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.setBackground(new Color(245, 245, 245));
        Font font = new Font("Arial", Font.PLAIN, 14);

        topPanel.add(new JLabel("Month:"));
        String[] months = { "January", "February", "March", "April", "May", "June",
                "July", "August", "September", "October", "November", "December" };
        monthBox = new JComboBox<>(months);
        monthBox.setFont(font);
        int currentMonth = java.util.Calendar.getInstance().get(java.util.Calendar.MONTH);
        monthBox.setSelectedIndex(currentMonth);
        topPanel.add(monthBox);

        topPanel.add(new JLabel("Year:"));
        int currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR);
        yearSpinner = new JSpinner(new SpinnerNumberModel(currentYear, 2000, 2100, 1));
        yearSpinner.setEditor(new JSpinner.NumberEditor(yearSpinner, "#"));
        yearSpinner.setFont(font);
        topPanel.add(yearSpinner);

        JButton viewBtn = new JButton("View Summary");
        viewBtn.setFont(font);
        viewBtn.setBackground(new Color(74, 144, 217));
        viewBtn.setForeground(Color.WHITE);
        viewBtn.setOpaque(true);
        viewBtn.setBorderPainted(false);
        topPanel.add(viewBtn);

        add(topPanel, BorderLayout.NORTH);

        String[] cols = { "ID", "Name", "Amount", "Category", "Date", "Note" };
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setFont(font);
        table.setRowHeight(25);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(240, 248, 255));
                }
                return c;
            }
        });

        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.setBackground(new Color(245, 245, 245));
        monthTotalLabel = new JLabel("Total Spent this Month: $0.00");
        monthTotalLabel.setFont(new Font("Arial", Font.BOLD, 16));
        bottomPanel.add(monthTotalLabel);
        add(bottomPanel, BorderLayout.SOUTH);

        viewBtn.addActionListener(e -> refreshData());

        addComponentListener(new java.awt.event.ComponentAdapter() {
            public void componentShown(java.awt.event.ComponentEvent evt) {
                refreshData();
            }
        });
    }

    private void refreshData() {
        tableModel.setRowCount(0);
        int month = monthBox.getSelectedIndex();
        int year = (Integer) yearSpinner.getValue();

        List<Expense> expenses = manager.getExpensesForMonth(month, year);
        double total = 0;
        for (Expense e : expenses) {
            tableModel.addRow(new Object[] {
                    e.getId(), e.getName(), e.getAmount(), e.getCategory(), e.getFormattedDate(), e.getNote()
            });
            total += e.getAmount();
        }
        monthTotalLabel.setText(String.format("Total Spent this Month: $%.2f", total));
    }
}
