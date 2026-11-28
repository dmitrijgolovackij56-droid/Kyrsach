package db;

import model.Offer;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

public class OfferDao {

    public ArrayList<Offer> getAll() {
        ArrayList<Offer> list = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM offers")) {

            while (rs.next()) {
                Offer o = new Offer(
                        rs.getString("bank_name"),
                        rs.getString("product_name"),
                        rs.getDouble("min_amount"),
                        rs.getDouble("max_amount"),
                        rs.getInt("min_months"),
                        rs.getInt("max_months"),
                        rs.getDouble("year_rate"),
                        rs.getInt("min_age"),
                        rs.getInt("max_age"),
                        rs.getDouble("min_income"),
                        rs.getInt("insurance_required") == 1,
                        rs.getInt("early_repayment") == 1,
                        rs.getDouble("salary_card_discount"));
                o.setId(rs.getInt("id"));
                list.add(o);
            }
        } catch (SQLException e) {
            System.out.println("Не удалось прочитать предложения: " + e.getMessage());
        }
        return list;
    }
}