package db;

import model.Client;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ClientProfileDao {

    // сохраняет анкету (если анкета уже была, она заменяется новой)
    public boolean save(int userId, Client client) {
        String sql = "INSERT OR REPLACE INTO client_profiles "
                + "(user_id, age, income, has_salary_card, agree_insurance, "
                + "wants_early_repayment, priority) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, client.getAge());
            ps.setDouble(3, client.getIncome());
            ps.setInt(4, client.isHasSalaryCard() ? 1 : 0);
            ps.setInt(5, client.isAgreeInsurance() ? 1 : 0);
            ps.setInt(6, client.isWantsEarlyRepayment() ? 1 : 0);
            ps.setInt(7, client.getPriority());
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Не удалось сохранить анкету: " + e.getMessage());
            return false;
        }
    }

    // загружает анкету пользователя, если её ещё нет - возвращает null
    public Client load(int userId) {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT * FROM client_profiles WHERE user_id = ?")) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new Client(
                        rs.getInt("age"),
                        rs.getDouble("income"),
                        rs.getInt("has_salary_card") == 1,
                        rs.getInt("agree_insurance") == 1,
                        rs.getInt("wants_early_repayment") == 1,
                        rs.getInt("priority"));
            }
        } catch (SQLException e) {
            System.out.println("Не удалось загрузить анкету: " + e.getMessage());
        }
        return null;
    }
}