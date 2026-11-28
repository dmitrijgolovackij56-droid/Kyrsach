package db;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Database {
    private static final String URL = createUrl();

    // база лежит в папке пользователя, чтобы в неё всегда можно было писать
    private static String createUrl() {
        String folder = System.getProperty("user.home") + File.separator + "CreditAdvisor";
        new File(folder).mkdirs();
        File file = new File(folder, "credit.db");
        return "jdbc:sqlite:" + file.getAbsolutePath();
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    // создаёт таблицы, если их ещё нет
    public static void init() {
        try (Connection conn = getConnection(); Statement st = conn.createStatement()) {

            st.execute("CREATE TABLE IF NOT EXISTS users ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "login TEXT UNIQUE NOT NULL, "
                    + "password_hash TEXT NOT NULL, "
                    + "salt TEXT NOT NULL, "
                    + "full_name TEXT, "
                    + "phone TEXT DEFAULT '', "
                    + "role TEXT DEFAULT 'client')");

            // если база создана раньше, добавляем недостающие колонки
            addColumnIfMissing(st, "users", "phone", "TEXT DEFAULT ''");
            addColumnIfMissing(st, "users", "role", "TEXT DEFAULT 'client'");

            st.execute("CREATE TABLE IF NOT EXISTS client_profiles ("
                    + "user_id INTEGER PRIMARY KEY, "
                    + "age INTEGER, "
                    + "income REAL, "
                    + "has_salary_card INTEGER, "
                    + "agree_insurance INTEGER, "
                    + "wants_early_repayment INTEGER, "
                    + "priority INTEGER)");

            st.execute("CREATE TABLE IF NOT EXISTS offers ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "bank_name TEXT, "
                    + "product_name TEXT, "
                    + "min_amount REAL, "
                    + "max_amount REAL, "
                    + "min_months INTEGER, "
                    + "max_months INTEGER, "
                    + "year_rate REAL, "
                    + "min_age INTEGER, "
                    + "max_age INTEGER, "
                    + "min_income REAL, "
                    + "insurance_required INTEGER, "
                    + "early_repayment INTEGER, "
                    + "salary_card_discount REAL)");

            st.execute("CREATE TABLE IF NOT EXISTS applications ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + "user_id INTEGER, "
                    + "offer_id INTEGER, "
                    + "amount REAL, "
                    + "months INTEGER, "
                    + "rate REAL, "
                    + "monthly REAL, "
                    + "status TEXT, "
                    + "created_at TEXT, "
                    + "comment TEXT DEFAULT '', "
                    + "client_notified INTEGER DEFAULT 1)");

            // если база создана раньше, добавляем недостающие колонки
            addColumnIfMissing(st, "applications", "comment", "TEXT DEFAULT ''");
            addColumnIfMissing(st, "applications", "client_notified", "INTEGER DEFAULT 1");

            // если предложений ещё нет, заполняем
            ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM offers");
            rs.next();
            int count = rs.getInt(1);
            rs.close();
            if (count == 0) {
                fillOffers(st);
            }

        } catch (SQLException e) {
            System.out.println("Ошибка базы данных: " + e.getMessage());
        }

        createAdminIfMissing();
    }

    // добавляет колонку в таблицу, если её там ещё нет
    private static void addColumnIfMissing(Statement st, String table, String column,
                                           String definition) throws SQLException {
        ResultSet rs = st.executeQuery("PRAGMA table_info(" + table + ")");
        boolean found = false;
        while (rs.next()) {
            if (rs.getString("name").equals(column)) {
                found = true;
            }
        }
        rs.close();

        if (!found) {
            st.execute("ALTER TABLE " + table + " ADD COLUMN " + column + " " + definition);
        }
    }

    // создаёт учётную запись администратора при первом запуске
    private static void createAdminIfMissing() {
        UserDao dao = new UserDao();
        if (!dao.loginExists("admin")) {
            dao.register("admin", "admin123", "Администратор", "", "admin");
        }
    }

    // учебная база предложений (данные придуманные)
    private static void fillOffers(Statement st) throws SQLException {
        String start = "INSERT INTO offers (bank_name, product_name, min_amount, max_amount, "
                + "min_months, max_months, year_rate, min_age, max_age, min_income, "
                + "insurance_required, early_repayment, salary_card_discount) VALUES ";

        st.execute(start + "('Север-Банк', 'Потребительский', 10000, 500000, 6, 60, 14.5, 21, 65, 20000, 0, 1, 1.0)");
        st.execute(start + "('Горизонт', 'На любые цели', 30000, 3000000, 12, 84, 12.9, 23, 60, 50000, 1, 1, 2.0)");
        st.execute(start + "('Стрела', 'Быстрый', 5000, 100000, 3, 24, 19.9, 18, 70, 10000, 0, 0, 0)");
        st.execute(start + "('Гранит', 'Выгодный', 50000, 5000000, 12, 60, 11.5, 25, 60, 80000, 1, 0, 1.5)");
        st.execute(start + "('Маяк', 'Для молодых', 10000, 300000, 6, 48, 15.9, 18, 30, 15000, 0, 1, 0.5)");
        st.execute(start + "('Берег', 'Пенсионный', 5000, 200000, 6, 60, 13.5, 55, 75, 12000, 0, 1, 1.0)");
    }
}