package by.mebelminsk.util;

import java.sql.*;

public class DatabaseManager {
    private static final String DB_URL = "jdbc:sqlite:furniture_shop.db";
    private static DatabaseManager instance;

    private DatabaseManager() {
        initializeDatabase();
    }

    public static DatabaseManager getInstance() {
        if (instance == null) {
            synchronized (DatabaseManager.class) {
                if (instance == null) {
                    instance = new DatabaseManager();
                }
            }
        }
        return instance;
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    private void initializeDatabase() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.execute("CREATE TABLE IF NOT EXISTS users (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "username TEXT UNIQUE NOT NULL, " +
                    "password TEXT NOT NULL, " +
                    "email TEXT NOT NULL, " +
                    "full_name TEXT NOT NULL, " +
                    "phone TEXT, " +
                    "is_admin INTEGER DEFAULT 0)");

            stmt.execute("CREATE TABLE IF NOT EXISTS products (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "name TEXT NOT NULL, " +
                    "description TEXT, " +
                    "price REAL NOT NULL, " +
                    "cost REAL NOT NULL, " +
                    "quantity INTEGER DEFAULT 0, " +
                    "image_url TEXT)");

            stmt.execute("CREATE TABLE IF NOT EXISTS orders (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "user_id INTEGER NOT NULL, " +
                    "order_date TEXT NOT NULL, " +
                    "total_amount REAL NOT NULL, " +
                    "status TEXT DEFAULT 'Завершен', " +
                    "FOREIGN KEY (user_id) REFERENCES users(id))");

            stmt.execute("CREATE TABLE IF NOT EXISTS order_items (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "order_id INTEGER NOT NULL, " +
                    "product_id INTEGER NOT NULL, " +
                    "product_name TEXT NOT NULL, " +
                    "quantity INTEGER NOT NULL, " +
                    "price REAL NOT NULL, " +
                    "FOREIGN KEY (order_id) REFERENCES orders(id), " +
                    "FOREIGN KEY (product_id) REFERENCES products(id))");

            insertDefaultData(conn);

            System.out.println("База данных инициализирована успешно");

        } catch (SQLException e) {
            System.err.println("Ошибка инициализации базы данных: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void insertDefaultData(Connection conn) throws SQLException {
        try (PreparedStatement userCheck = conn.prepareStatement("SELECT COUNT(*) FROM users")) {
            ResultSet rs = userCheck.executeQuery();
            if (rs.next() && rs.getInt(1) == 0) {
                try (PreparedStatement userInsert = conn.prepareStatement(
                        "INSERT INTO users (username, password, email, full_name, phone, is_admin) VALUES (?, ?, ?, ?, ?, ?)")) {

                    userInsert.setString(1, "admin");
                    userInsert.setString(2, PasswordUtils.hashPassword("admin123"));
                    userInsert.setString(3, "admin@mebelminsk.by");
                    userInsert.setString(4, "Администратор");
                    userInsert.setString(5, "+375 29 123-45-67");
                    userInsert.setInt(6, 1);
                    userInsert.executeUpdate();

                    userInsert.setString(1, "user");
                    userInsert.setString(2, PasswordUtils.hashPassword("user123"));
                    userInsert.setString(3, "user@example.com");
                    userInsert.setString(4, "Иван Иванов");
                    userInsert.setString(5, "+375 29 987-65-43");
                    userInsert.setInt(6, 0);
                    userInsert.executeUpdate();

                    System.out.println("Добавлены пользователи по умолчанию (admin/admin123, user/user123)");
                }
            }
        }

        try (PreparedStatement productCheck = conn.prepareStatement("SELECT COUNT(*) FROM products")) {
            ResultSet rs = productCheck.executeQuery();
            if (rs.next() && rs.getInt(1) == 0) {
                try (PreparedStatement productInsert = conn.prepareStatement(
                        "INSERT INTO products (name, description, price, cost, quantity, image_url) VALUES (?, ?, ?, ?, ?, ?)")) {

                    productInsert.setString(1, "Стул классический");
                    productInsert.setString(2, "Удобный деревянный стул с мягкой обивкой");
                    productInsert.setDouble(3, 150.00);
                    productInsert.setDouble(4, 90.00);
                    productInsert.setInt(5, 50);
                    productInsert.setString(6, "images/chair.png");
                    productInsert.executeUpdate();

                    productInsert.setString(1, "Стол обеденный");
                    productInsert.setString(2, "Прочный обеденный стол из натурального дерева");
                    productInsert.setDouble(3, 450.00);
                    productInsert.setDouble(4, 270.00);
                    productInsert.setInt(5, 20);
                    productInsert.setString(6, "images/table.png");
                    productInsert.executeUpdate();

                    productInsert.setString(1, "Диван угловой");
                    productInsert.setString(2, "Комфортный угловой диван с механизмом трансформации");
                    productInsert.setDouble(3, 1200.00);
                    productInsert.setDouble(4, 700.00);
                    productInsert.setInt(5, 15);
                    productInsert.setString(6, "images/sofa.png");
                    productInsert.executeUpdate();

                    System.out.println("Добавлены товары по умолчанию");
                }
            }
        }
    }
}
