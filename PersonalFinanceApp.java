import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.io.*;
import java.text.SimpleDateFormat;

class Transaction implements Serializable {
    String type;
    double amount;
    String category;
    Date date;

    public Transaction(String type, double amount, String category, Date date) {
        this.type = type;
        this.amount = amount;
        this.category = category;
        this.date = date;
    }

    public String toString() {
        return new SimpleDateFormat("dd-MM-yyyy").format(date) + " | " + type + " - " + category + ": Rs. " + amount;
    }
}

public class PersonalFinanceApp extends JFrame implements ActionListener {
    private JTextField amountField, categoryField;
    private JComboBox<String> typeBox;
    private JTextArea historyArea;
    private JLabel balanceLabel;
    private double balance = 0;
    private ArrayList<Transaction> transactions = new ArrayList<>();

    public PersonalFinanceApp() {
        setTitle("Advanced Personal Finance Manager");
        setSize(700, 750);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(240, 248, 255));

        JPanel topPanel = new JPanel(new GridLayout(6, 2, 10, 10));
        topPanel.setBorder(BorderFactory.createTitledBorder("Enter Transaction Details"));
        topPanel.setBackground(new Color(224, 255, 255));

        amountField = new JTextField();
        categoryField = new JTextField();
        String[] types = {"Income", "Expense"};
        typeBox = new JComboBox<>(types);

        JButton addButton = new JButton("Add Transaction");
        addButton.setBackground(new Color(173, 216, 230));
        addButton.addActionListener(this);

        JButton saveButton = new JButton("Save Data");
        saveButton.setBackground(new Color(144, 238, 144));
        saveButton.addActionListener(e -> saveData());

        JButton loadButton = new JButton("Load Data");
        loadButton.setBackground(new Color(255, 228, 181));
        loadButton.addActionListener(e -> loadData());

        JButton summaryButton = new JButton("Monthly Summary");
        summaryButton.setBackground(new Color(255, 182, 193));
        summaryButton.addActionListener(e -> showSummary());

        topPanel.add(new JLabel("Amount:"));
        topPanel.add(amountField);
        topPanel.add(new JLabel("Category:"));
        topPanel.add(categoryField);
        topPanel.add(new JLabel("Type:"));
        topPanel.add(typeBox);
        topPanel.add(addButton);
        topPanel.add(saveButton);
        topPanel.add(loadButton);
        topPanel.add(summaryButton);

        historyArea = new JTextArea();
        historyArea.setEditable(false);
        historyArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        historyArea.setBackground(new Color(250, 250, 250));
        JScrollPane scrollPane = new JScrollPane(historyArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Transaction History"));

        JPanel bottomPanel = new JPanel();
        balanceLabel = new JLabel("Current Balance: Rs. 0.00");
        balanceLabel.setFont(new Font("Arial", Font.BOLD, 16));
        balanceLabel.setForeground(Color.BLUE);
        bottomPanel.setBackground(new Color(240, 255, 240));
        bottomPanel.add(balanceLabel);

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        setVisible(true);
    }

    public void actionPerformed(ActionEvent e) {
        try {
            double amount = Double.parseDouble(amountField.getText());
            String type = (String) typeBox.getSelectedItem();
            String category = categoryField.getText().trim();

            if (category.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter a category.", "Missing Category", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Date date = new Date();
            if (type.equals("Income")) {
                balance += amount;
            } else {
                balance -= amount;
            }

            transactions.add(new Transaction(type, amount, category, date));
            updateHistory();
            balanceLabel.setText(String.format("Current Balance: Rs. %.2f", balance));
            amountField.setText("");
            categoryField.setText("");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid amount.", "Invalid Input", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateHistory() {
        StringBuilder sb = new StringBuilder();
        for (Transaction t : transactions) {
            sb.append(t.toString()).append("\n");
        }
        historyArea.setText(sb.toString());
    }

    private void saveData() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream("transactions.dat"))) {
            oos.writeObject(transactions);
            oos.writeDouble(balance);
            JOptionPane.showMessageDialog(this, "Data saved successfully.");
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Failed to save data.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadData() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream("transactions.dat"))) {
            transactions = (ArrayList<Transaction>) ois.readObject();
            balance = ois.readDouble();
            updateHistory();
            balanceLabel.setText(String.format("Current Balance: Rs. %.2f", balance));
            JOptionPane.showMessageDialog(this, "Data loaded successfully.");
        } catch (IOException | ClassNotFoundException ex) {
            JOptionPane.showMessageDialog(this, "Failed to load data.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showSummary() {
        Map<String, Double> summary = new HashMap<>();
        for (Transaction t : transactions) {
            if (t.type.equals("Expense")) {
                summary.put(t.category, summary.getOrDefault(t.category, 0.0) + t.amount);
            }
        }
        StringBuilder sb = new StringBuilder("Monthly Expense Summary:\n");
        for (Map.Entry<String, Double> entry : summary.entrySet()) {
            sb.append(entry.getKey()).append(": Rs. ").append(entry.getValue()).append("\n");
        }
        JOptionPane.showMessageDialog(this, sb.toString(), "Summary", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        new PersonalFinanceApp();
    }
}
