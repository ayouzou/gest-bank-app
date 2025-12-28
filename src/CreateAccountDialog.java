import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class CreateAccountDialog extends JDialog {
    private JTextField accField, nameField, balanceField;
    private JComboBox<String> typeCombo, statusCombo;

    public CreateAccountDialog(JFrame parent) {
        super(parent, "Create Bank Account", true);
        setSize(450, 400);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        initUI();
    }

    private void initUI() {
        JLabel title = new JLabel("Create New Account", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 16));
        title.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        add(title, BorderLayout.NORTH);


        JPanel formPanel = new JPanel(new GridLayout(5, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));


        formPanel.add(new JLabel("Account Number:"));
        accField = new JTextField();
        accField.setText(generateAccountNumber());
        formPanel.add(accField);


        formPanel.add(new JLabel("Client Name:"));
        nameField = new JTextField();
        formPanel.add(nameField);


        formPanel.add(new JLabel("Initial Balance:"));
        balanceField = new JTextField("0.0");
        formPanel.add(balanceField);


        formPanel.add(new JLabel("Account Type:"));
        String[] types = {"Checking", "Savings", "Business"};
        typeCombo = new JComboBox<>(types);
        formPanel.add(typeCombo);


        formPanel.add(new JLabel("Status:"));
        statusCombo = new JComboBox<>(new String[]{"Active", "Inactive"});
        formPanel.add(statusCombo);

        add(formPanel, BorderLayout.CENTER);


        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));

        JButton createBtn = new JButton("Create");
        createBtn.addActionListener(e -> createAccount());

        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.addActionListener(e -> dispose());

        buttonPanel.add(createBtn);
        buttonPanel.add(cancelBtn);

        add(buttonPanel, BorderLayout.SOUTH);
    }

    private String generateAccountNumber() {
        return "ACC" + (1000 + (int)(Math.random() * 9000));
    }

    private void createAccount() {
        String accNumber = accField.getText().trim();
        String clientName = nameField.getText().trim();
        String balanceStr = balanceField.getText().trim();
        String accountType = (String) typeCombo.getSelectedItem();
        String status = (String) statusCombo.getSelectedItem();

        if (accNumber.isEmpty() || clientName.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please fill in account number and client name",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        double balance;
        try {
            balance = Double.parseDouble(balanceStr);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Invalid balance amount",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        boolean saved = AccountDAO.createAccount(accNumber, clientName, balance, accountType);

        if (saved) {
            JOptionPane.showMessageDialog(this,
                    "Account created!\n\n" +
                            "Account #: " + accNumber + "\n" +
                            "Client: " + clientName + "\n" +
                            "Balance: $" + balance,
                    "Success", JOptionPane.INFORMATION_MESSAGE);

            accField.setText(generateAccountNumber());
            nameField.setText("");
            balanceField.setText("0.0");
            nameField.requestFocus();

        } else {
            JOptionPane.showMessageDialog(this,
                    "Failed to create account",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}