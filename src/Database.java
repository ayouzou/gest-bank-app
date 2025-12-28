import java.sql.*;

public class Database {
    private static final String URL = "jdbc:sqlite:bank1.db";
    private static Connection connection = null;

    public static Connection connect() {
        try {
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection(URL);
                System.out.println("✅ Connected to SQLite database.");
                createTables();
            }
            return connection;
        } catch (SQLException e) {
            System.out.println("❌ Connection failed: " + e.getMessage());
            return null;
        }
    }

    private static Connection getConnection() {
        if (connection == null) {
            return connect();
        }
        try {
            if (connection.isClosed()) {
                return connect();
            }
            return connection;
        } catch (SQLException e) {
            return connect();
        }
    }

    private static void createTables() {

        String createUsersTable = """
            CREATE TABLE IF NOT EXISTS users (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                username TEXT UNIQUE NOT NULL,
                password TEXT NOT NULL,
                email TEXT,
                role TEXT DEFAULT 'user',
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            );
            """;

        String createAccountsTable = """
        CREATE TABLE IF NOT EXISTS bank_accounts (
            account_id INTEGER PRIMARY KEY AUTOINCREMENT UNIQUE,
            account_number TEXT UNIQUE NOT NULL,
            client_name TEXT NOT NULL,
            balance REAL DEFAULT 0.0,
            account_type TEXT DEFAULT 'Checking',
            status TEXT DEFAULT 'Active',
            created_date DATE DEFAULT CURRENT_DATE
        );
        """;
        try (Statement stmt = getConnection().createStatement()) {

            try {
                stmt.execute(createUsersTable);
                stmt.execute(createAccountsTable);
                System.out.println("🗑️  Dropped old tables (for debugging)");
            } catch (SQLException e) {

            }


            stmt.execute(createUsersTable);
            System.out.println("✅ 'users' table created with columns: id, username, password, email, role, created_at");


            stmt.execute(createAccountsTable);
            System.out.println("✅ 'bank_accounts' table created!");


            createDefaultAdmin();

        } catch (SQLException e) {
            System.err.println("❌ Error creating tables: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void createDefaultAdmin() {
        String insertAdmin = """
            INSERT OR IGNORE INTO users (username, password, email, role)
            VALUES ('admin', 'admin123', 'admin@bank.com', 'admin')
            """;

        try (Statement stmt = getConnection().createStatement()) {
            int rows = stmt.executeUpdate(insertAdmin);
            if (rows > 0) {
                System.out.println("✅ Default admin account created (admin/admin123)");
            } else {
                System.out.println("✅ Admin account already exists");
            }
        } catch (SQLException e) {
            System.err.println("⚠️ Note creating admin: " + e.getMessage());
        }
    }

    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("✅ Database connection closed!");
            }
        } catch (SQLException e) {
            System.err.println("❌ Error closing connection: " + e.getMessage());
        }
    }
}