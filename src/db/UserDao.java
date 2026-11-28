package db;

import model.User;
import service.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDao {

    // есть ли уже такой логин
    public boolean loginExists(String login) {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT COUNT(*) FROM users WHERE login = ?")) {
            ps.setString(1, login);
            ResultSet rs = ps.executeQuery();
            rs.next();
            return rs.getInt(1) > 0;
        } catch (SQLException e) {
            System.out.println("Ошибка проверки логина: " + e.getMessage());
            return false;
        }
    }

    // регистрация, возвращает true если получилось
    public boolean register(String login, String password, String fullName, String phone, String role) {
        if (loginExists(login)) {
            return false;
        }
        String salt = PasswordUtil.generateSalt();
        String hash = PasswordUtil.hash(password, salt);

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "INSERT INTO users (login, password_hash, salt, full_name, phone, role) "
                             + "VALUES (?, ?, ?, ?, ?, ?)")) {
            ps.setString(1, login);
            ps.setString(2, hash);
            ps.setString(3, salt);
            ps.setString(4, fullName);
            ps.setString(5, phone);
            ps.setString(6, role);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Ошибка регистрации: " + e.getMessage());
            return false;
        }
    }

    // вход, возвращает пользователя или null если логин/пароль неверные
    public User login(String login, String password) {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM users WHERE login = ?")) {
            ps.setString(1, login);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String salt = rs.getString("salt");
                String savedHash = rs.getString("password_hash");
                String hash = PasswordUtil.hash(password, salt);
                if (hash.equals(savedHash)) {
                    String phone = rs.getString("phone");
                    if (phone == null) {
                        phone = "";
                    }
                    String role = rs.getString("role");
                    if (role == null) {
                        role = "client";
                    }
                    return new User(rs.getInt("id"), rs.getString("login"),
                            rs.getString("full_name"), phone, role);
                }
            }
        } catch (SQLException e) {
            System.out.println("Ошибка входа: " + e.getMessage());
        }
        return null;
    }
}