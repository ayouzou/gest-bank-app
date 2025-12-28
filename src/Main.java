public class Main {
    public static void main(String[] args) {
        System.out.println("=== Bank Management System ===\n");

        javax.swing.SwingUtilities.invokeLater(() -> {
            new LoginWindow().setVisible(true);
        });
    }
}