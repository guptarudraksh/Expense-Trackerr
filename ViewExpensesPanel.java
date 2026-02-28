import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.util.List;

public class ViewExpensesPanel extends JPanel {
    private ExpenseManager manager;
    private MainFrame mainFrame;
    private JTable table;
    private DefaultTableModel tableModel;

    public ViewExpensesPanel(ExpenseManager manager, MainFrame mainFrame) {
        this.manager = manager;
        this.mainFrame = mainFrame;

        setLayout(new BorderLayout());
        setBackground(new Color(245, 245, 245));
        setBorder(new EmptyBorder(20, 20, 20, 20));

        String[] cols = { "ID", "Name", "Amount", "Category", "Date", "Note" };
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setFont(new Font("Arial", Font.PLAIN, 14));
        table.setRowHeight(25);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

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

        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout());
        btnPanel.setBackground(new Color(245, 245, 245));

        Font font = new Font("Arial", Font.PLAIN, 14);
        JButton editBtn = new JButton("Edit Selected");
        styleButton(editBtn, font);

        JButton deleteBtn = new JButton("Delete Selected");
        styleButton(deleteBtn, font);

        btnPanel.add(editBtn);
        btnPanel.add(deleteBtn);
        add(btnPanel, BorderLayout.SOUTH);

        editBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                int id = (int) tableModel.getValueAt(row, 0);
                Expense exp = manager.getAllExpenses().stream().filter(ex -> ex.getId() == id).findFirst().orElse(null);
                if (exp != null) {
                    mainFrame.getAddExpensePanel().loadExpenseForEdit(exp);
                    mainFrame.switchToAddExpensePanel();
                }
            } else {
                JOptionPane.showMessageDialog(this, "Select a row to edit.");
            }
        });

        deleteBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                int id = (int) tableModel.getValueAt(row, 0);
                manager.deleteExpense(id);
                refreshData();
                mainFrame.refreshTotalSpent();
            } else {
                JOptionPane.showMessageDialog(this, "Select a row to delete.");
            }
        });

        addComponentListener(new java.awt.event.ComponentAdapter() {
            public void componentShown(java.awt.event.ComponentEvent evt) {
                refreshData();
            }
        });
    }

    private void styleButton(JButton btn, Font font) {
        btn.setFont(font);
        btn.setBackground(new Color(74, 144, 217));
        btn.setForeground(Color.WHITE);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
    }

    public void refreshData() {
        tableModel.setRowCount(0);
        List<Expense> expenses = manager.getAllExpenses();
        for (Expense e : expenses) {
            tableModel.addRow(new Object[] {
                    e.getId(), e.getName(), e.getAmount(), e.getCategory(), e.getFormattedDate(), e.getNote()
            });
        }
    }
}
