import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.util.List;

public class FilterPanel extends JPanel {
    private ExpenseManager manager;
    private JTable table;
    private DefaultTableModel tableModel;
    private JComboBox<String> categoryBox;

    public FilterPanel(ExpenseManager manager) {
        this.manager = manager;
        setLayout(new BorderLayout());
        setBackground(new Color(245, 245, 245));
        setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.setBackground(new Color(245, 245, 245));
        Font font = new Font("Arial", Font.PLAIN, 14);

        topPanel.add(new JLabel("Category:"));
        String[] categories = { "Food", "Travel", "Bills", "Shopping", "Entertainment", "Other" };
        categoryBox = new JComboBox<>(categories);
        categoryBox.setFont(font);
        topPanel.add(categoryBox);

        JButton filterBtn = new JButton("Filter");
        filterBtn.setFont(font);
        filterBtn.setBackground(new Color(74, 144, 217));
        filterBtn.setForeground(Color.WHITE);
        filterBtn.setOpaque(true);
        filterBtn.setBorderPainted(false);
        topPanel.add(filterBtn);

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

        filterBtn.addActionListener(e -> refreshData());

        addComponentListener(new java.awt.event.ComponentAdapter() {
            public void componentShown(java.awt.event.ComponentEvent evt) {
                refreshData();
            }
        });
    }

    private void refreshData() {
        tableModel.setRowCount(0);
        String cat = (String) categoryBox.getSelectedItem();
        if (cat != null) {
            List<Expense> expenses = manager.filterByCategory(cat);
            for (Expense e : expenses) {
                tableModel.addRow(new Object[] {
                        e.getId(), e.getName(), e.getAmount(), e.getCategory(), e.getFormattedDate(), e.getNote()
                });
            }
        }
    }
}
