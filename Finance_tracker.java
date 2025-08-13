
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.HashMap;
import java.util.Map;

public class Finance_tracker {
    private JFrame frame;
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField descriptionField, amountField;
    private JComboBox<String> categoryBox, typeBox;
    private JLabel totalIncomeLabel, totalExpenseLabel, balanceLabel, budgetLabel, goalProgressLabel;
    private double totalIncome = 0, totalExpense = 0, totalBudget = 1000, savingsGoal = 500;
    private JProgressBar budgetProgressBar, goalProgressBar;

    public Finance_tracker() {
        frame = new JFrame("Personal Finance Manager");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(900, 600);
        frame.setLayout(new BorderLayout(10, 10));

        // Menu
        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("File");
        JMenuItem exportItem = new JMenuItem("Export to CSV");
        JMenuItem importItem = new JMenuItem("Import from CSV");
        fileMenu.add(exportItem);
        fileMenu.add(importItem);
        menuBar.add(fileMenu);
        frame.setJMenuBar(menuBar);

        // Input panel (compact layout)
        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Add Transaction"));

        descriptionField = new JTextField(12);
        descriptionField.setToolTipText("Description");
        amountField = new JTextField(7);
        amountField.setToolTipText("Amount (positive number)");
        // Placeholder text is not natively supported in Swing JTextField,
        // but we can add a gray label overlay or just use tooltips.

        categoryBox = new JComboBox<>(new String[]{"Food", "Rent", "Salary", "Entertainment", "Others"});
        typeBox = new JComboBox<>(new String[]{"Income", "Expense"});

        JButton addButton = new JButton("Add");
        JButton graphButton = new JButton("Show Graphs");

        inputPanel.add(new JLabel("Description:"));
        inputPanel.add(descriptionField);
        inputPanel.add(new JLabel("Amount:"));
        inputPanel.add(amountField);
        inputPanel.add(new JLabel("Category:"));
        inputPanel.add(categoryBox);
        inputPanel.add(new JLabel("Type:"));
        inputPanel.add(typeBox);
        inputPanel.add(addButton);
        inputPanel.add(graphButton);

        frame.add(inputPanel, BorderLayout.NORTH);

        // Table for transactions
        String[] columnNames = {"Description", "Amount", "Category", "Type"};
        tableModel = new DefaultTableModel(columnNames, 0);
        table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);
        frame.add(scrollPane, BorderLayout.CENTER);

        // Summary Panel
        JPanel summaryPanel = new JPanel(new GridLayout(2, 3, 10, 10));
        totalIncomeLabel = new JLabel("Total Income: $0.00");
        totalExpenseLabel = new JLabel("Total Expense: $0.00");
        balanceLabel = new JLabel("Balance: $0.00");
        budgetLabel = new JLabel("Budget: $" + totalBudget);
        budgetProgressBar = new JProgressBar(0, 100);
        budgetProgressBar.setStringPainted(true);
        goalProgressLabel = new JLabel("Savings Goal: $" + savingsGoal);
        goalProgressBar = new JProgressBar(0, 100);
        goalProgressBar.setStringPainted(true);

        summaryPanel.add(totalIncomeLabel);
        summaryPanel.add(totalExpenseLabel);
        summaryPanel.add(balanceLabel);
        summaryPanel.add(budgetLabel);
        summaryPanel.add(budgetProgressBar);
        summaryPanel.add(goalProgressLabel);
        summaryPanel.add(goalProgressBar);

        frame.add(summaryPanel, BorderLayout.SOUTH);

        // Listeners
        addButton.addActionListener(e -> addTransaction());
        graphButton.addActionListener(e -> showGraphs());
        exportItem.addActionListener(e -> exportToCSV());
        importItem.addActionListener(e -> importFromCSV());

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private void addTransaction() {
        String description = descriptionField.getText().trim();
        String amountText = amountField.getText().trim();
        String category = (String) categoryBox.getSelectedItem();
        String type = (String) typeBox.getSelectedItem();

        if (description.isEmpty() || amountText.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "Please fill in all fields.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountText);
            if (amount <= 0) {
                JOptionPane.showMessageDialog(frame, "Amount must be greater than 0.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(frame, "Enter a valid number for amount.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if ("Income".equals(type) && amount > totalBudget) {
            int result = JOptionPane.showConfirmDialog(frame,
                    "Income exceeds your budget. Continue?",
                    "Warning", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (result != JOptionPane.YES_OPTION) {
                return;
            }
        }

        if ("Income".equals(type)) {
            totalIncome += amount;
        } else {
            totalExpense += amount;
        }

        tableModel.addRow(new Object[]{description, amount, category, type});
        updateSummary();

        descriptionField.setText("");
        amountField.setText("");
    }

    private void updateSummary() {
        double balance = totalIncome - totalExpense;
        totalIncomeLabel.setText(String.format("Total Income: $%.2f", totalIncome));
        totalExpenseLabel.setText(String.format("Total Expense: $%.2f", totalExpense));
        balanceLabel.setText(String.format("Balance: $%.2f", balance));

        int budgetPercent = (int) ((totalExpense / totalBudget) * 100);
        budgetPercent = Math.min(100, Math.max(0, budgetPercent));
        budgetProgressBar.setValue(budgetPercent);

        int goalPercent = (int) ((balance / savingsGoal) * 100);
        goalPercent = Math.min(100, Math.max(0, goalPercent));
        goalProgressBar.setValue(goalPercent);
    }

    private void showGraphs() {
        double income = totalIncome;
        double expense = totalExpense;
        double savings = income - expense;

        // Gather expenses by category
        Map<String, Double> categoryMap = new HashMap<>();
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            String type = tableModel.getValueAt(i, 3).toString();
            if ("Expense".equals(type)) {
                String category = tableModel.getValueAt(i, 2).toString();
                double amount = Double.parseDouble(tableModel.getValueAt(i, 1).toString());
                categoryMap.put(category, categoryMap.getOrDefault(category, 0.0) + amount);
            }
        }

        // Create panel for graphs side by side
        JPanel panel = new JPanel(new GridLayout(1, 2, 10, 10));
        panel.setPreferredSize(new Dimension(700, 400));
        panel.add(new BarChartPanel(income, expense, savings));
        panel.add(new PieChartPanel(categoryMap));

        JOptionPane.showMessageDialog(frame, panel, "Financial Overview", JOptionPane.PLAIN_MESSAGE);
    }

    // Bar chart for Income, Expense, Savings
    class BarChartPanel extends JPanel {
        private double income, expense, savings;

        BarChartPanel(double income, double expense, double savings) {
            this.income = income;
            this.expense = expense;
            this.savings = savings;
            setPreferredSize(new Dimension(350, 400));
            setBackground(Color.WHITE);
            setBorder(BorderFactory.createTitledBorder("Income vs Expense vs Savings"));
        }

        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            int w = getWidth();
            int h = getHeight();
            int margin = 50;
            int barWidth = 60;

            double maxVal = Math.max(income, Math.max(expense, savings));
            if (maxVal == 0) maxVal = 1;  // avoid div by zero

            // Bars data
            double[] values = {income, expense, savings};
            String[] labels = {"Income", "Expense", "Savings"};
            Color[] colors = {new Color(0, 128, 0), new Color(200, 0, 0), new Color(0, 0, 255)};

            for (int i = 0; i < 3; i++) {
                int barHeight = (int) ((values[i] / maxVal) * (h - 2 * margin));
                int x = margin + i * (barWidth + 40);
                int y = h - margin - barHeight;

                g.setColor(colors[i]);
                g.fillRect(x, y, barWidth, barHeight);
                g.setColor(Color.BLACK);
                g.drawRect(x, y, barWidth, barHeight);

                String label = labels[i];
                String valStr = String.format("$%.2f", values[i]);
                g.drawString(label, x + 10, h - margin + 20);
                g.drawString(valStr, x + 5, y - 10);
            }
        }
    }

    // Pie chart for expense categories
    class PieChartPanel extends JPanel {
        private Map<String, Double> data;

        PieChartPanel(Map<String, Double> data) {
            this.data = data;
            setPreferredSize(new Dimension(350, 400));
            setBackground(Color.WHITE);
            setBorder(BorderFactory.createTitledBorder("Expense by Category"));
        }

        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            int w = getWidth();
            int h = getHeight();

            int diameter = Math.min(w, h) - 100;
            int x = (w - diameter) / 2;
            int y = (h - diameter) / 2;

            double total = data.values().stream().mapToDouble(Double::doubleValue).sum();
            if (total == 0) {
                g.setColor(Color.BLACK);
                g.drawString("No expense data to display.", w / 2 - 60, h / 2);
                return;
            }

            int startAngle = 0;
            Color[] colors = {Color.RED, Color.BLUE, Color.ORANGE, Color.MAGENTA, Color.CYAN, Color.GREEN, Color.PINK};
            int i = 0;

            // Draw pie slices
            for (Map.Entry<String, Double> entry : data.entrySet()) {
                int arc = (int) Math.round(entry.getValue() / total * 360);
                g.setColor(colors[i % colors.length]);
                g.fillArc(x, y, diameter, diameter, startAngle, arc);
                startAngle += arc;
                i++;
            }

            // Draw legend
            int legendX = 10;
            int legendY = 20;
            i = 0;
            for (Map.Entry<String, Double> entry : data.entrySet()) {
                g.setColor(colors[i % colors.length]);
                g.fillRect(legendX, legendY, 15, 15);
                g.setColor(Color.BLACK);
                String label = String.format("%s: $%.2f", entry.getKey(), entry.getValue());
                g.drawString(label, legendX + 20, legendY + 12);
                legendY += 20;
                i++;
            }
        }
    }

    private void exportToCSV() {
        try (java.io.FileWriter writer = new java.io.FileWriter("transactions.csv")) {
            for (int i = 0; i < tableModel.getRowCount(); i++) {
                for (int j = 0; j < tableModel.getColumnCount(); j++) {
                    writer.write(tableModel.getValueAt(i, j).toString());
                    if (j < tableModel.getColumnCount() - 1) writer.write(",");
                }
                writer.write("\n");
            }
            JOptionPane.showMessageDialog(frame, "Data exported successfully!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(frame, "Error exporting data.");
        }
    }

    private void importFromCSV() {
        try (java.io.BufferedReader reader = new java.io.BufferedReader(new java.io.FileReader("transactions.csv"))) {
            String line;
            totalIncome = 0;
            totalExpense = 0;
            tableModel.setRowCount(0);
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 4) {
                    tableModel.addRow(parts);
                    double amount = Double.parseDouble(parts[1]);
                    if ("Income".equals(parts[3])) totalIncome += amount;
                    else if ("Expense".equals(parts[3])) totalExpense += amount;
                }
            }
            updateSummary();
            JOptionPane.showMessageDialog(frame, "Data imported successfully!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(frame, "Error importing data.");
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Finance_tracker::new);
    }
}
