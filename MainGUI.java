import java.awt.*;
import java.time.LocalDate;
import javax.swing.*;

public class MainGUI extends JFrame {
    
    private Account account = new Account();

    private JLabel balanceLabel;
    private DefaultListModel<String> transactionListModel;
    private JList<String> transactionList;
    private JSpinner amountSpinner;
    private JTextField categoryField;
    private JToggleButton incomeToggle;
    private JToggleButton expenseToggle;
    
    public MainGUI() {
        setTitle("Finance Tracker - Simple");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLayout(new BorderLayout());

        JPanel container = new JPanel(new BorderLayout(10, 10));
        container.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel topPanel = new JPanel(new GridLayout(2, 1, 10, 10));

        JPanel balancePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        balanceLabel = new JLabel("$0.00");
        balanceLabel.setFont(new Font("Arial", Font.BOLD, 36));
        balanceLabel.setForeground(new Color(0, 100, 0));
        balancePanel.add(balanceLabel);

        JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 5));
        JLabel incomeLabel = new JLabel("Income: $0.00");
        JLabel expenseLabel = new JLabel("Expense: $0.00");
        incomeLabel.setFont(new Font("Arial", Font.BOLD, 14));
        expenseLabel.setFont(new Font("Arial", Font.BOLD, 14));
        incomeLabel.setForeground(new Color(0, 150, 0));
        expenseLabel.setForeground(new Color(200, 0, 0));
        statsPanel.add(incomeLabel);
        statsPanel.add(expenseLabel);
        
        topPanel.add(balancePanel);
        topPanel.add(statsPanel);

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBorder(BorderFactory.createTitledBorder("Recent Transactions"));
        
        transactionListModel = new DefaultListModel<>();
        transactionList = new JList<>(transactionListModel);
        transactionList.setFont(new Font("Monospaced", Font.PLAIN, 12));
        transactionList.setFixedCellHeight(25);

        transactionList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                Component c = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                
                String text = value.toString();
                if (text.startsWith("+")) {
                    c.setForeground(new Color(0, 120, 0));
                } else if (text.startsWith("-")) {
                    c.setForeground(new Color(200, 0, 0)); 
                }
                
                return c;
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(transactionList);
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setPreferredSize(new Dimension(250, 0));
        rightPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 0));

        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBorder(BorderFactory.createTitledBorder("Add Transaction"));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        JPanel typePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        incomeToggle = new JToggleButton("Income");
        expenseToggle = new JToggleButton("Expense");
        
        incomeToggle.setBackground(new Color(220, 255, 220));
        expenseToggle.setBackground(new Color(255, 220, 220));

        ButtonGroup typeGroup = new ButtonGroup();
        typeGroup.add(incomeToggle);
        typeGroup.add(expenseToggle);
        incomeToggle.setSelected(true);
        
        typePanel.add(incomeToggle);
        typePanel.add(expenseToggle);
        
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.gridwidth = 2;
        inputPanel.add(typePanel, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        gbc.gridwidth = 1;
        inputPanel.add(new JLabel("Amount:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 1;
        SpinnerNumberModel spinnerModel = new SpinnerNumberModel(0.0, 0.0, 100000.0, 0.01);
        amountSpinner = new JSpinner(spinnerModel);
        amountSpinner.setPreferredSize(new Dimension(120, 25));
        JSpinner.NumberEditor editor = new JSpinner.NumberEditor(amountSpinner, "$#,##0.00");
        amountSpinner.setEditor(editor);
        inputPanel.add(amountSpinner, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        inputPanel.add(new JLabel("Category:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 2;
        categoryField = new JTextField(12);
        inputPanel.add(categoryField, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        JButton addButton = new JButton("Add Transaction");
        addButton.setBackground(new Color(70, 130, 180));
        addButton.setForeground(Color.WHITE);
        addButton.setFont(new Font("Arial", Font.BOLD, 14));
        addButton.setPreferredSize(new Dimension(180, 35));
        addButton.addActionListener(e -> addTransaction());
        inputPanel.add(addButton, gbc);

        JPanel quickPanel = new JPanel(new GridLayout(0, 2, 5, 5));
        quickPanel.setBorder(BorderFactory.createTitledBorder("Quick Categories"));
        
        String[] quickCats = {"Salary", "Food", "Rent", "Transport", "Shopping", "Entertainment", "Bills", "Other"};
        for (String cat : quickCats) {
            JButton catButton = new JButton(cat);
            catButton.setFont(new Font("Arial", Font.PLAIN, 11));
            catButton.setMargin(new Insets(2, 2, 2, 2));
            catButton.addActionListener(e -> {
                categoryField.setText(cat);

                if (cat.equals("Salary")) {
                    incomeToggle.setSelected(true);
                } else {
                    expenseToggle.setSelected(true);
                }
            });
            quickPanel.add(catButton);
        }

        JPanel actionPanel = new JPanel(new GridLayout(0, 1, 5, 5));
        actionPanel.setBorder(BorderFactory.createTitledBorder("Actions"));
        
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> refreshDisplay());
        
        JButton reportButton = new JButton("Generate Report");
        reportButton.addActionListener(e -> generateReport());
        
        JButton clearButton = new JButton("Clear All");
        clearButton.setBackground(new Color(220, 60, 60));
        clearButton.setForeground(Color.WHITE);
        clearButton.addActionListener(e -> clearAll());
        
        actionPanel.add(refreshButton);
        actionPanel.add(reportButton);
        actionPanel.add(clearButton);
        
        rightPanel.add(inputPanel, BorderLayout.NORTH);
        rightPanel.add(quickPanel, BorderLayout.CENTER);
        rightPanel.add(actionPanel, BorderLayout.SOUTH);
        
        container.add(topPanel, BorderLayout.NORTH);
        container.add(centerPanel, BorderLayout.CENTER);
        container.add(rightPanel, BorderLayout.EAST);
        
        add(container);
        setLocationRelativeTo(null);
        setVisible(true);
    }
    
    private void addTransaction() {
        try {
            double amount = (Double) amountSpinner.getValue();
            String category = categoryField.getText().trim();
            
            if (amount <= 0) {
                JOptionPane.showMessageDialog(this, "Amount must be greater than 0", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (category.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter a category", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            Transaction transaction;
            if (incomeToggle.isSelected()) {
                transaction = new Income(amount, category, LocalDate.now());
            } else {
                transaction = new Expense(amount, category, LocalDate.now());
            }
            
            account.addTransaction(transaction);

            amountSpinner.setValue(0.0);
            categoryField.setText("");

            refreshDisplay();
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void refreshDisplay() {

        double balance = account.getBalance();
        balanceLabel.setText(String.format("$%.2f", balance));
        
        if (balance < 0) {
            balanceLabel.setForeground(new Color(200, 0, 0)); 
        } else if (balance > 1000) {
            balanceLabel.setForeground(new Color(0, 150, 0)); 
        } else {
            balanceLabel.setForeground(new Color(0, 100, 200)); 
        }
        transactionListModel.clear();
        double runningBalance = 0;
        
        for (Transaction t : account.getTransactions()) {
            String type = (t instanceof Income) ? "+" : "-";
            String sign = (t instanceof Income) ? "+" : "-";
            String color = (t instanceof Income) ? "#00AA00" : "#AA0000";
            
            if (t instanceof Income) {
                runningBalance += t.getAmount();
            } else {
                runningBalance -= t.getAmount();
            }
            
            String entry = String.format("%s$%.2f  %-15s  [%s]  Balance: $%.2f",
                sign, t.getAmount(), t.getCategory(), t.getDate(), runningBalance);
            
            transactionListModel.add(0, entry); 
        }
    }
    
    private void generateReport() {
        double totalIncome = 0;
        double totalExpense = 0;
        int incomeCount = 0;
        int expenseCount = 0;
        
        for (Transaction t : account.getTransactions()) {
            if (t instanceof Income) {
                totalIncome += t.getAmount();
                incomeCount++;
            } else {
                totalExpense += t.getAmount();
                expenseCount++;
            }
        }
        
        double balance = account.getBalance();
        double net = totalIncome - totalExpense;
        double avgIncome = incomeCount > 0 ? totalIncome / incomeCount : 0;
        double avgExpense = expenseCount > 0 ? totalExpense / expenseCount : 0;
        
        String report = "<html><div style='font-family: Monospaced;'>";
        report += "══════════════════════════════════<br>";
        report += "       FINANCIAL REPORT<br>";
        report += "══════════════════════════════════<br><br>";
        report += String.format("Total Income:   $%10.2f<br>", totalIncome);
        report += String.format("Total Expense:  $%10.2f<br>", totalExpense);
        report += String.format("Net:            $%10.2f<br><br>", net);
        report += String.format("Balance:        $%10.2f<br>", balance);
        report += String.format("Transactions:   %10d<br><br>", account.getTransactions().size());
        report += String.format("Avg Income:     $%10.2f<br>", avgIncome);
        report += String.format("Avg Expense:    $%10.2f<br><br>", avgExpense);
        
        if (totalIncome > 0) {
            double ratio = (totalExpense / totalIncome) * 100;
            report += String.format("Expense/Income Ratio: %6.1f%%<br>", ratio);
        }
        
        report += "══════════════════════════════════</div></html>";
        
        JOptionPane.showMessageDialog(this, report, "Financial Report", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void clearAll() {
        int confirm = JOptionPane.showConfirmDialog(this,
            "Clear all transactions and reset balance?",
            "Confirm Clear",
            JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            account.clearTransactions();
            refreshDisplay();
            JOptionPane.showMessageDialog(this, "All transactions cleared!", "Cleared", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            new MainGUI();
        });
    }
}