import java.sql.*;
import java.util.Arrays;

public class AccountDAO {

    public static boolean createAccount(String accountNumber, String clientName, double balance, String accountType) {

        String sql = "INSERT INTO bank_accounts (account_number, client_name, balance, account_type, status,created_date) VALUES (?, ?, ?, ?, 'Active',DATE('now'))";

        try (Connection conn = Database.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, accountNumber);
            pstmt.setString(2, clientName);
            pstmt.setDouble(3, balance);
            pstmt.setString(4, accountType);

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("❌ Create account error: " + e.getMessage());
            return false;
        }
    }

    public static Object[][] getAllAccounts() {

        try (Connection conn = Database.connect();
             Statement stmt = conn.createStatement()) {

            ResultSet countRs = stmt.executeQuery("SELECT * FROM bank_accounts");
            countRs.next();
            int count = countRs.getInt(1);
            System.out.println("DEBUG: Found " + count + " accounts");

            if (count == 0) {

                return new Object[][]{{"No accounts found", "Create accounts first", "", "", "", ""}};
            }


            ResultSet rs = stmt.executeQuery("SELECT * FROM bank_accounts ORDER BY created_date DESC");
            Object[][] data = new Object[count][6];
            int row = 0;

            while (rs.next()) {
                data[row][0] = rs.getString("account_number");
                data[row][1] = rs.getString("client_name");
                data[row][2] = String.format("$%.2f", rs.getDouble("balance"));
                data[row][3] = rs.getString("account_type");
                data[row][4] = rs.getString("status");
                data[row][5] = rs.getString("created_date");
                row++;
            }
            System.out.println("DEBUG: Successfully loaded " + row + " accounts into array");
            if (row > 0) {
                System.out.println("DEBUG: First row data: " + Arrays.toString(data[0]));
            }
            return data;

        } catch (SQLException e) {
            System.err.println("❌ Get accounts error: " + e.getMessage());
            return new Object[][]{{"Error: " + e.getMessage(), "", "", "", "", ""}};
        }
    }

    public static boolean accountNumberExists(String accountNumber) {
        String sql = "SELECT COUNT(*) FROM bank_accounts WHERE account_number = ?";

        try (Connection conn = Database.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, accountNumber);
            ResultSet rs = pstmt.executeQuery();

            return rs.next() && rs.getInt(1) > 0;

        } catch (SQLException e) {
            System.err.println("❌ Check error: " + e.getMessage());
            return false;
        }
    }

}