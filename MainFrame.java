import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class MainFrame extends JFrame {
    private CardLayout cardLayout;
    private JPanel mainContentPanel;
    private JLabel totalSpentLabel;
    private ExpenseManager expenseManager;

    private AddExpensePanel addExpensePanel;
    private ViewExpensesPanel viewExpensesPanel;
    private FilterPanel filterPanel;
    private SummaryPanel summaryPanel;
    private SearchPanel searchPanel;

    public MainFrame() {
        super("Expense Tracker");
        expenseManager = new ExpenseManager();

        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(245, 245, 245));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        topPanel.setBackground(Color.WHITE);
        topPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        totalSpentLabel = new JLabel("Total Spent: ₹0.00");
        totalSpentLabel.setFont(new Font("Arial", Font.BOLD, 18));
        topPanel.add(totalSpentLabel);
        add(topPanel, BorderLayout.NORTH);

        cardLayout = new CardLayout();
        mainContentPanel = new JPanel(cardLayout);
        add(mainContentPanel, BorderLayout.CENTER);

        addExpensePanel = new AddExpensePanel(expenseManager, this);
        viewExpensesPanel = new ViewExpensesPanel(expenseManager, this);
        filterPanel = new FilterPanel(expenseManager);
        summaryPanel = new SummaryPanel(expenseManager);
        searchPanel = new SearchPanel(expenseManager);

        mainContentPanel.add(addExpensePanel, "Add");
        mainContentPanel.add(viewExpensesPanel, "View");
        mainContentPanel.add(filterPanel, "Filter");
        mainContentPanel.add(summaryPanel, "Summary");
        mainContentPanel.add(searchPanel, "Search");

        JPanel navPanel = new JPanel(new GridLayout(6, 1, 10, 10));
        navPanel.setBackground(new Color(245, 245, 245));
        navPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        navPanel.setPreferredSize(new Dimension(200, 600));

        navPanel.add(createNavButton("Add Expense", "Add"));
        navPanel.add(createNavButton("View All", "View"));
        navPanel.add(createNavButton("Filter", "Filter"));
        navPanel.add(createNavButton("Summary", "Summary"));
        navPanel.add(createNavButton("Search", "Search"));

        add(navPanel, BorderLayout.WEST);

        refreshTotalSpent();
    }

    private JButton createNavButton(String text, String cardName) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Arial", Font.PLAIN, 14));
        btn.setBackground(new Color(74, 144, 217));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setBorderPainted(false);

        btn.addActionListener(e -> {
            cardLayout.show(mainContentPanel, cardName);
            for (Component comp : mainContentPanel.getComponents()) {
                if (comp.isVisible()) {
                    comp.dispatchEvent(
                            new java.awt.event.ComponentEvent(comp, java.awt.event.ComponentEvent.COMPONENT_SHOWN));
                }
            }
        });
        return btn;
    }

    public void refreshTotalSpent() {
        totalSpentLabel.setText(String.format("Total Spent: ₹%.2f", expenseManager.getTotalSpent()));
    }

    public void switchToAddExpensePanel() {
        cardLayout.show(mainContentPanel, "Add");
        addExpensePanel.dispatchEvent(
                new java.awt.event.ComponentEvent(addExpensePanel, java.awt.event.ComponentEvent.COMPONENT_SHOWN));
    }

    public AddExpensePanel getAddExpensePanel() {
        return addExpensePanel;
    }
}
