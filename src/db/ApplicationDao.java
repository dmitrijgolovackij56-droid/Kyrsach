package db;

import model.AdminApplication;
import model.Application;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class ApplicationDao {

    // статус, при котором заявка уходит в список одобренных
    public static final String APPROVED = "Одобрена банком";

    // возможные статусы заявки (первый - начальный)
    public static final String[] STATUSES = {
            "На рассмотрении", "Передана в банк", APPROVED, "Отклонена"};

    // общая часть запроса для клиентских заявок
    private static final String SELECT_FOR_CLIENT = "SELECT a.id, o.bank_name, o.product_name, "
            + "a.amount, a.months, a.rate, a.monthly, a.status, a.created_at, a.comment "
            + "FROM applications a JOIN offers o ON a.offer_id = o.id ";

    // сохраняет новую заявку со статусом "На рассмотрении"
    public boolean save(int userId, int offerId, double amount, int months,
                        double rate, double monthly, String comment) {
        String sql = "INSERT INTO applications "
                + "(user_id, offer_id, amount, months, rate, monthly, status, created_at, comment) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"));

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, offerId);
            ps.setDouble(3, amount);
            ps.setInt(4, months);
            ps.setDouble(5, rate);
            ps.setDouble(6, monthly);
            ps.setString(7, STATUSES[0]);
            ps.setString(8, date);
            ps.setString(9, comment);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Не удалось сохранить заявку: " + e.getMessage());
            return false;
        }
    }

    // превращает текущую строку результата в заявку
    private Application readApplication(ResultSet rs) throws SQLException {
        String comment = rs.getString("comment");
        if (comment == null) {
            comment = "";
        }
        return new Application(
                rs.getInt("id"),
                rs.getString("bank_name"),
                rs.getString("product_name"),
                rs.getDouble("amount"),
                rs.getInt("months"),
                rs.getDouble("rate"),
                rs.getDouble("monthly"),
                rs.getString("status"),
                rs.getString("created_at"),
                comment);
    }

    // все заявки пользователя, новые сверху
    public ArrayList<Application> getByUser(int userId) {
        ArrayList<Application> list = new ArrayList<>();
        String sql = SELECT_FOR_CLIENT + "WHERE a.user_id = ? ORDER BY a.id DESC";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(readApplication(rs));
            }
        } catch (SQLException e) {
            System.out.println("Не удалось прочитать заявки: " + e.getMessage());
        }
        return list;
    }

    // одобренные заявки, о которых клиент ещё не получил уведомление
    public ArrayList<Application> getNewlyApproved(int userId) {
        ArrayList<Application> list = new ArrayList<>();
        String sql = SELECT_FOR_CLIENT
                + "WHERE a.user_id = ? AND a.status = ? AND a.client_notified = 0 ORDER BY a.id";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setString(2, APPROVED);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(readApplication(rs));
            }
        } catch (SQLException e) {
            System.out.println("Не удалось прочитать уведомления: " + e.getMessage());
        }
        return list;
    }

    // помечает, что клиент уже увидел уведомление
    public void markNotified(int applicationId) {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "UPDATE applications SET client_notified = 1 WHERE id = ?")) {
            ps.setInt(1, applicationId);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Не удалось обновить уведомление: " + e.getMessage());
        }
    }

    // все заявки всех клиентов (для администратора), новые сверху
    public ArrayList<AdminApplication> getAll() {
        ArrayList<AdminApplication> list = new ArrayList<>();
        String sql = "SELECT a.id, a.created_at, o.bank_name, o.product_name, "
                + "u.full_name, u.phone, a.amount, a.months, a.rate, a.monthly, "
                + "a.status, a.comment "
                + "FROM applications a "
                + "JOIN offers o ON a.offer_id = o.id "
                + "JOIN users u ON a.user_id = u.id "
                + "ORDER BY a.id DESC";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String phone = rs.getString("phone");
                if (phone == null) {
                    phone = "";
                }
                String comment = rs.getString("comment");
                if (comment == null) {
                    comment = "";
                }
                list.add(new AdminApplication(
                        rs.getInt("id"),
                        rs.getString("created_at"),
                        rs.getString("bank_name"),
                        rs.getString("product_name"),
                        rs.getString("full_name"),
                        phone,
                        rs.getDouble("amount"),
                        rs.getInt("months"),
                        rs.getDouble("rate"),
                        rs.getDouble("monthly"),
                        rs.getString("status"),
                        comment));
            }
        } catch (SQLException e) {
            System.out.println("Не удалось прочитать заявки: " + e.getMessage());
        }
        return list;
    }

    // меняет статус заявки; при одобрении клиенту нужно будет показать уведомление
    public boolean updateStatus(int applicationId, String status) {
        int notified = 1;
        if (status.equals(APPROVED)) {
            notified = 0;
        }

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "UPDATE applications SET status = ?, client_notified = ? WHERE id = ?")) {
            ps.setString(1, status);
            ps.setInt(2, notified);
            ps.setInt(3, applicationId);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Не удалось изменить статус: " + e.getMessage());
            return false;
        }
    }
}