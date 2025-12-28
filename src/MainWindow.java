import javax.swing.*;
import java.awt.*;

public class MainWindow extends JFrame {

    public MainWindow(String username) {
        setTitle("Bank App - Welcome " + username);
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);


        JPanel panel = new JPanel(new BorderLayout());

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(Color.BLUE);
        topPanel.setPreferredSize(new Dimension(800, 50));

        JLabel welcomeLabel = new JLabel("Welcome, " + username);
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 16));
        welcomeLabel.setForeground(Color.WHITE);
        topPanel.add(welcomeLabel, BorderLayout.WEST);

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> {
            dispose();
            new LoginWindow().setVisible(true);
        });
        topPanel.add(logoutBtn, BorderLayout.EAST);

        JPanel centerPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));


        JButton createBtn = new JButton("Create Bank Account");
        createBtn.setFont(new Font("Arial", Font.BOLD, 14));
        createBtn.addActionListener(e -> showCreateDialog());


        JButton showBtn = new JButton("Show All Accounts");
        showBtn.setFont(new Font("Arial", Font.BOLD, 14));
        showBtn.addActionListener(e -> showAccounts());

        centerPanel.add(createBtn);
        centerPanel.add(showBtn);

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(centerPanel, BorderLayout.CENTER);

        add(panel);
    }

    private void showCreateDialog() {
        CreateAccountDialog dialog = new CreateAccountDialog(this);
        dialog.setVisible(true);
    }
    private void showAccounts() {
        ShowAccountsDialog dialog = new ShowAccountsDialog(this);
        dialog.setVisible(true);
    }
}