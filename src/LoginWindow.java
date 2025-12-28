import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class LoginWindow extends JFrame {

    public LoginWindow() {
        setTitle("Bank Management System");
        setSize(900, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());


        JPanel leftPanel = new JPanel();
        leftPanel.setBackground(new Color(30, 60, 114));
        leftPanel.setLayout(new GridBagLayout());

        JLabel bankLabel = new JLabel("BANK MANAGER", SwingConstants.CENTER);
        bankLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        bankLabel.setForeground(Color.WHITE);
        leftPanel.add(bankLabel);


        JPanel rightPanel = new JPanel();
        rightPanel.setBackground(Color.WHITE);
        rightPanel.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 20, 10, 20);
        gbc.fill = GridBagConstraints.HORIZONTAL;


        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        JLabel loginTitle = new JLabel("Welcome Back", SwingConstants.CENTER);
        loginTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
        loginTitle.setForeground(new Color(30, 60, 114));
        rightPanel.add(loginTitle, gbc);


        gbc.gridy = 1;
        JLabel subtitle = new JLabel("Sign in to your account", SwingConstants.CENTER);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(Color.GRAY);
        rightPanel.add(subtitle, gbc);


        gbc.gridwidth = 1;
        gbc.gridy = 2;
        gbc.gridx = 0;
        JLabel userLabel = new JLabel("Username");
        userLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        rightPanel.add(userLabel, gbc);

        gbc.gridy = 3;
        JTextField usernameField = createStyledTextField();
        rightPanel.add(usernameField, gbc);


        gbc.gridy = 4;
        JLabel passLabel = new JLabel("Password");
        passLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        rightPanel.add(passLabel, gbc);

        gbc.gridy = 5;
        JPasswordField passwordField = createStyledPasswordField();
        rightPanel.add(passwordField, gbc);


        gbc.gridy = 6;
        gbc.gridwidth = 2;
        JButton loginBtn = createStyledButton("LOGIN", new Color(30, 60, 114));
        loginBtn.setPreferredSize(new Dimension(300, 40));
        rightPanel.add(loginBtn, gbc);

        gbc.gridy = 7;
        JButton registerBtn = createStyledButton("CREATE ACCOUNT", new Color(255, 255, 255));
        registerBtn.setForeground(new Color(30, 60, 114));
        registerBtn.setBorder(BorderFactory.createLineBorder(new Color(30, 60, 114), 2));
        rightPanel.add(registerBtn, gbc);

        gbc.gridy = 8;
        JLabel forgotLabel = new JLabel("Forgot password?", SwingConstants.CENTER);
        forgotLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        forgotLabel.setForeground(new Color(30, 60, 114));
        rightPanel.add(forgotLabel, gbc);

        add(leftPanel, BorderLayout.WEST);
        add(rightPanel, BorderLayout.CENTER);

        leftPanel.setPreferredSize(new Dimension(350, 500));

        loginBtn.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());

            if (validateInput(username, password)) {
                if (UserDAO.login(username, password)) {
                    JOptionPane.showMessageDialog(this, "Login Successful!", "Success",
                            JOptionPane.INFORMATION_MESSAGE);
                    openMainWindow(username);
                } else {
                    showError("Invalid username or password");
                }
            }
        });

        registerBtn.addActionListener(e -> showRegisterDialog());


        passwordField.addActionListener(e -> loginBtn.doClick());
    }

    private JTextField createStyledTextField() {
        JTextField field = new JTextField(20);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        return field;
    }

    private JPasswordField createStyledPasswordField() {
        JPasswordField field = new JPasswordField(20);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        return field;
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBackground(bgColor);
        button.setForeground(bgColor.equals(Color.WHITE) ? new Color(30, 60, 114) : Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(!bgColor.equals(Color.WHITE));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent evt) {
                button.setBackground(bgColor.darker());
            }
            public void mouseExited(MouseEvent evt) {
                button.setBackground(bgColor);
            }
        });

        return button;
    }

    private boolean validateInput(String username, String password) {
        if (username.isEmpty() || password.isEmpty()) {
            showError("Please fill in all fields");
            return false;
        }
        return true;
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void showRegisterDialog() {
        JDialog registerDialog = new JDialog(this, "Create Account", true);
        registerDialog.setSize(400, 350);
        registerDialog.setLocationRelativeTo(this);
        registerDialog.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        JLabel title = new JLabel("Create New Account", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        registerDialog.add(title, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.gridx = 0;
        registerDialog.add(new JLabel("Username:"), gbc);

        gbc.gridx = 1;
        JTextField userField = createStyledTextField();
        registerDialog.add(userField, gbc);


        gbc.gridy = 2;
        gbc.gridx = 0;
        registerDialog.add(new JLabel("Password:"), gbc);

        gbc.gridx = 1;
        JPasswordField passField = createStyledPasswordField();
        registerDialog.add(passField, gbc);


        gbc.gridy = 3;
        gbc.gridx = 0;
        registerDialog.add(new JLabel("Confirm:"), gbc);

        gbc.gridx = 1;
        JPasswordField confirmField = createStyledPasswordField();
        registerDialog.add(confirmField, gbc);


        gbc.gridy = 4;
        gbc.gridx = 0;
        registerDialog.add(new JLabel("Email:"), gbc);

        gbc.gridx = 1;
        JTextField emailField = createStyledTextField();
        registerDialog.add(emailField, gbc);


        gbc.gridy = 5;
        gbc.gridwidth = 2;
        JButton regBtn = createStyledButton("REGISTER", new Color(30, 60, 114));
        regBtn.addActionListener(e -> {
            String username = userField.getText().trim();
            String password = new String(passField.getPassword());
            String confirm = new String(confirmField.getPassword());
            String email = emailField.getText().trim();

            if (validateRegistration(username, password, confirm, email)) {
                if (UserDAO.register(username, password, email)) {
                    JOptionPane.showMessageDialog(registerDialog,
                            "Account created successfully!", "Success",
                            JOptionPane.INFORMATION_MESSAGE);
                    registerDialog.dispose();
                } else {
                    showError("Username already exists");
                }
            }
        });
        registerDialog.add(regBtn, gbc);

        registerDialog.setVisible(true);
    }

    private boolean validateRegistration(String username, String password,
                                         String confirm, String email) {
        if (username.isEmpty() || password.isEmpty() || confirm.isEmpty()) {
            showError("Please fill in all required fields");
            return false;
        }

        if (!password.equals(confirm)) {
            showError("Passwords do not match");
            return false;
        }

        if (password.length() < 6) {
            showError("Password must be at least 6 characters");
            return false;
        }

        if (UserDAO.usernameExists(username)) {
            showError("Username already exists");
            return false;
        }

        return true;
    }

    private void openMainWindow(String username) {

        dispose();

        SwingUtilities.invokeLater(() -> {
            MainWindow mainWindow = new MainWindow(username);
            mainWindow.setVisible(true);
        });
    }

}