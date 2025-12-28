import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ShowAccountsDialog extends JDialog {

    private JTable table;
    private DefaultTableModel tableModel;

    public ShowAccountsDialog(JFrame parent) {
        super(parent, "Bank Accounts", true);
        setSize(900, 500);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());
        initUI();
    }

    private void initUI() {
        JLabel title = new JLabel("All Bank Accounts", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 18));
        title.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        add(title, BorderLayout.NORTH);


        JPanel summaryPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        summaryPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        summaryPanel.setBackground(new Color(240, 240, 240));

        try {
            int totalAccounts = getTotalAccountsFromDB();
            double totalBalance = getTotalBalanceFromDB();
            String summary = String.format("📊 Total Accounts: %d | 💰 Total Balance: $%.2f",
                    totalAccounts, totalBalance);
            JLabel summaryLabel = new JLabel(summary);
            summaryPanel.add(summaryLabel);
        } catch (Exception e) {
            JLabel errorLabel = new JLabel("Error: " + e.getMessage());
            summaryPanel.add(errorLabel);
        }

        add(summaryPanel, BorderLayout.NORTH);

        String[] columns = {"Account #", "Client Name", "Balance", "Type", "Status", "Created Date", "Actions"};

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {

                return column == 6;
            }

            @Override
            public Class<?> getColumnClass(int column) {

                if (column == 6) {
                    return JPanel.class;
                }
                return String.class;
            }
        };


        table = new JTable(tableModel);
        table.setFont(new Font("Arial", Font.PLAIN, 12));
        table.setRowHeight(40);

        table.getColumnModel().getColumn(0).setPreferredWidth(100);
        table.getColumnModel().getColumn(1).setPreferredWidth(150);
        table.getColumnModel().getColumn(2).setPreferredWidth(100);
        table.getColumnModel().getColumn(3).setPreferredWidth(80);
        table.getColumnModel().getColumn(4).setPreferredWidth(80);
        table.getColumnModel().getColumn(5).setPreferredWidth(120);
        table.getColumnModel().getColumn(6).setPreferredWidth(150);


        table.getColumnModel().getColumn(6).setCellRenderer(new ButtonRenderer());
        table.getColumnModel().getColumn(6).setCellEditor(new ButtonEditor(new JCheckBox()));


        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Arial", Font.BOLD, 13));
        header.setBackground(new Color(30, 60, 114));
        header.setForeground(Color.WHITE);


        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        table.getColumnModel().getColumn(2).setCellRenderer(centerRenderer); // Balance
        table.getColumnModel().getColumn(3).setCellRenderer(centerRenderer); // Type
        table.getColumnModel().getColumn(4).setCellRenderer(centerRenderer); // Status
        table.getColumnModel().getColumn(5).setCellRenderer(centerRenderer); // Created Date


        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(JLabel.RIGHT);
        table.getColumnModel().getColumn(2).setCellRenderer(rightRenderer);


        loadTableData();


        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(scrollPane, BorderLayout.CENTER);


        JPanel buttonPanel = new JPanel();

        JButton refreshBtn = new JButton("🔄 Refresh");
        refreshBtn.addActionListener(e -> refreshData());

        JButton closeBtn = new JButton("Close");
        closeBtn.addActionListener(e -> dispose());

        buttonPanel.add(refreshBtn);
        buttonPanel.add(closeBtn);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void loadTableData() {

        tableModel.setRowCount(0);

        List<Object[]> accountsList = new ArrayList<>();

        try {
            String sql = "SELECT account_number, client_name, balance, account_type, status, created_date FROM bank_accounts ORDER BY created_date DESC";

            try (Connection conn = Database.connect();
                 Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sql)) {

                while (rs.next()) {
                    String accNumber = rs.getString("account_number");
                    String clientName = rs.getString("client_name");
                    double balance = rs.getDouble("balance");
                    String type = rs.getString("account_type");
                    String status = rs.getString("status");
                    String created = rs.getString("created_date");


                    String formattedBalance = String.format("$%.2f", balance);


                    tableModel.addRow(new Object[]{
                            accNumber, clientName, formattedBalance, type, status, created, null
                    });
                }
            }

        } catch (SQLException e) {
            System.err.println("❌ Error getting accounts: " + e.getMessage());
            e.printStackTrace();
            tableModel.addRow(new Object[]{"Database Error", e.getMessage(), "", "", "", "", null});
        }


        if (tableModel.getRowCount() == 0) {
            tableModel.addRow(new Object[]{"No accounts found", "Create accounts first", "", "", "", "", null});
        }
    }


    class ButtonRenderer extends JPanel implements TableCellRenderer {
        private JButton updateBtn;
        private JButton deleteBtn;

        public ButtonRenderer() {
            setLayout(new FlowLayout(FlowLayout.CENTER, 5, 0));
            setOpaque(true);

            updateBtn = new JButton("✏️");
            updateBtn.setFont(new Font("Arial", Font.PLAIN, 12));
            updateBtn.setBackground(new Color(70, 130, 180));
            updateBtn.setForeground(Color.WHITE);
            updateBtn.setFocusPainted(false);
            updateBtn.setMargin(new Insets(2, 5, 2, 5));

            deleteBtn = new JButton("🗑️");
            deleteBtn.setFont(new Font("Arial", Font.PLAIN, 12));
            deleteBtn.setBackground(new Color(220, 53, 69));
            deleteBtn.setForeground(Color.WHITE);
            deleteBtn.setFocusPainted(false);
            deleteBtn.setMargin(new Insets(2, 5, 2, 5));

            add(updateBtn);
            add(deleteBtn);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus, int row, int column) {
            if (isSelected) {
                setBackground(table.getSelectionBackground());
            } else {
                setBackground(table.getBackground());
            }
            return this;
        }
    }


    class ButtonEditor extends DefaultCellEditor {
        private JPanel panel;
        private JButton updateBtn;
        private JButton deleteBtn;
        private int currentRow;
        private String currentAccountNumber;

        public ButtonEditor(JCheckBox checkBox) {
            super(checkBox);

            panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
            panel.setOpaque(true);

            updateBtn = new JButton("✏️");
            updateBtn.setFont(new Font("Arial", Font.PLAIN, 12));
            updateBtn.setBackground(new Color(70, 130, 180));
            updateBtn.setForeground(Color.WHITE);
            updateBtn.setFocusPainted(false);
            updateBtn.setMargin(new Insets(2, 5, 2, 5));

            deleteBtn = new JButton("🗑️");
            deleteBtn.setFont(new Font("Arial", Font.PLAIN, 12));
            deleteBtn.setBackground(new Color(220, 53, 69));
            deleteBtn.setForeground(Color.WHITE);
            deleteBtn.setFocusPainted(false);
            deleteBtn.setMargin(new Insets(2, 5, 2, 5));


            updateBtn.addActionListener(e -> {
                fireEditingStopped();
                updateAccount(currentRow);
            });

            deleteBtn.addActionListener(e -> {
                fireEditingStopped();
                deleteAccount(currentRow);
            });

            panel.add(updateBtn);
            panel.add(deleteBtn);
        }

        @Override
        public Component getTableCellEditorComponent(JTable table, Object value,
                                                     boolean isSelected, int row, int column) {
            currentRow = row;
            currentAccountNumber = table.getValueAt(row, 0).toString();

            if (isSelected) {
                panel.setBackground(table.getSelectionBackground());
            } else {
                panel.setBackground(table.getBackground());
            }

            return panel;
        }

        @Override
        public Object getCellEditorValue() {
            return null;
        }

        @Override
        public boolean stopCellEditing() {
            return super.stopCellEditing();
        }
    }

    private void updateAccount(int row) {
        String accountNumber = table.getValueAt(row, 0).toString();
        String clientName = table.getValueAt(row, 1).toString();
        String balanceStr = table.getValueAt(row, 2).toString().replace("$", "").replace(",", "");
        String type = table.getValueAt(row, 3).toString();
        String status = table.getValueAt(row, 4).toString();


        UpdateAccountDialog updateDialog = new UpdateAccountDialog(
                (JFrame) getParent(),
                accountNumber,
                clientName,
                balanceStr,
                type,
                status
        );
        updateDialog.setVisible(true);


        if (updateDialog.isUpdated()) {
            refreshData();
        }
    }

    private void deleteAccount(int row) {
        String accountNumber = table.getValueAt(row, 0).toString();
        String clientName = table.getValueAt(row, 1).toString();

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete account #" + accountNumber + " for " + clientName + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                String sql = "DELETE FROM bank_accounts WHERE account_number = ?";
                try (Connection conn = Database.connect();
                     PreparedStatement pstmt = conn.prepareStatement(sql)) {

                    pstmt.setString(1, accountNumber);
                    int rowsAffected = pstmt.executeUpdate();

                    if (rowsAffected > 0) {
                        JOptionPane.showMessageDialog(this,
                                "Account deleted successfully!",
                                "Success",
                                JOptionPane.INFORMATION_MESSAGE);
                        refreshData();
                    }
                }
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this,
                        "Error deleting account: " + e.getMessage(),
                        "Database Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void refreshData() {
        loadTableData();
        try {

            int totalAccounts = getTotalAccountsFromDB();
            double totalBalance = getTotalBalanceFromDB();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private int getTotalAccountsFromDB() throws SQLException {
        String sql = "SELECT COUNT(*) FROM bank_accounts";
        try (Connection conn = Database.connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private double getTotalBalanceFromDB() throws SQLException {
        String sql = "SELECT SUM(balance) FROM bank_accounts";
        try (Connection conn = Database.connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            return rs.next() ? rs.getDouble(1) : 0.0;
        }
    }
}

class UpdateAccountDialog extends JDialog {
    private boolean updated = false;
    private JTextField clientNameField;
    private JTextField balanceField;
    private JComboBox<String> typeCombo;
    private JComboBox<String> statusCombo;
    private String accountNumber;

    public UpdateAccountDialog(JFrame parent, String accNumber, String clientName,
                               String balance, String type, String status) {
        super(parent, "Update Account", true);
        this.accountNumber = accNumber;

        setSize(400, 300);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        initUI(clientName, balance, type, status);
    }

    private void initUI(String clientName, String balance, String type, String status) {
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;


        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        JLabel title = new JLabel("Update Account #" + accountNumber, SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 16));
        mainPanel.add(title, gbc);

        gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.EAST;


        gbc.gridy = 1;
        gbc.gridx = 0;
        mainPanel.add(new JLabel("Client Name:"), gbc);

        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        clientNameField = new JTextField(clientName, 20);
        mainPanel.add(clientNameField, gbc);


        gbc.gridy = 2;
        gbc.gridx = 0;
        gbc.anchor = GridBagConstraints.EAST;
        mainPanel.add(new JLabel("Balance:"), gbc);

        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        balanceField = new JTextField(balance, 20);
        mainPanel.add(balanceField, gbc);


        gbc.gridy = 3;
        gbc.gridx = 0;
        gbc.anchor = GridBagConstraints.EAST;
        mainPanel.add(new JLabel("Account Type:"), gbc);

        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        String[] types = {"Checking", "Savings", "Business"};
        typeCombo = new JComboBox<>(types);
        typeCombo.setSelectedItem(type);
        mainPanel.add(typeCombo, gbc);


        gbc.gridy = 4;
        gbc.gridx = 0;
        gbc.anchor = GridBagConstraints.EAST;
        mainPanel.add(new JLabel("Status:"), gbc);

        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.WEST;
        String[] statuses = {"Active", "Inactive", "Closed"};
        statusCombo = new JComboBox<>(statuses);
        statusCombo.setSelectedItem(status);
        mainPanel.add(statusCombo, gbc);

        add(mainPanel, BorderLayout.CENTER);


        JPanel buttonPanel = new JPanel();
        JButton updateBtn = new JButton("Update");
        JButton cancelBtn = new JButton("Cancel");

        updateBtn.addActionListener(e -> {
            if (updateAccount()) {
                updated = true;
                dispose();
            }
        });

        cancelBtn.addActionListener(e -> dispose());

        buttonPanel.add(updateBtn);
        buttonPanel.add(cancelBtn);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private boolean updateAccount() {
        try {
            String sql = "UPDATE bank_accounts SET client_name = ?, balance = ?, " +
                    "account_type = ?, status = ? WHERE account_number = ?";

            try (Connection conn = Database.connect();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {

                pstmt.setString(1, clientNameField.getText());
                pstmt.setDouble(2, Double.parseDouble(balanceField.getText()));
                pstmt.setString(3, typeCombo.getSelectedItem().toString());
                pstmt.setString(4, statusCombo.getSelectedItem().toString());
                pstmt.setString(5, accountNumber);

                int rowsAffected = pstmt.executeUpdate();

                if (rowsAffected > 0) {
                    JOptionPane.showMessageDialog(this,
                            "Account updated successfully!",
                            "Success",
                            JOptionPane.INFORMATION_MESSAGE);
                    return true;
                }
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a valid balance amount.",
                    "Invalid Input",
                    JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Error updating account: " + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE);
        }
        return false;
    }

    public boolean isUpdated() {
        return updated;
    }
}