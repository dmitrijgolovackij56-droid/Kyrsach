package ui;

import db.ApplicationDao;
import model.Application;
import model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class MyApplicationsDialog extends JDialog {

    public MyApplicationsDialog(JFrame parent, User user) {
        super(parent, "Мои заявки", true);

        String[] columns = {"№", "Дата", "Банк", "Продукт", "Сумма", "Срок, мес.",
                "Ставка, %", "Платёж", "Статус", "Комментарий"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        ArrayList<Application> list = new ApplicationDao().getByUser(user.getId());
        for (int i = 0; i < list.size(); i++) {
            Application a = list.get(i);
            String comment = a.getComment();
            if (comment.isEmpty()) {
                comment = "—";
            }
            model.addRow(new Object[]{
                    i + 1,
                    a.getCreatedAt(),
                    a.getBankName(),
                    a.getProductName(),
                    String.format("%,.2f", a.getAmount()),
                    a.getMonths(),
                    String.format("%.2f", a.getRate()),
                    String.format("%,.2f", a.getMonthly()),
                    a.getStatus(),
                    comment
            });
        }

        JTable table = new JTable(model);
        Theme.styleTable(table);
        Theme.setColumnWidths(table, 40, 130, 110, 140, 100, 80, 80, 100, 140, 220);
        add(new JScrollPane(table), BorderLayout.CENTER);

        if (list.isEmpty()) {
            JLabel empty = new JLabel("У вас пока нет заявок", SwingConstants.CENTER);
            empty.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
            add(empty, BorderLayout.SOUTH);
        }

        setSize(1250, 420);
        setLocationRelativeTo(parent);
    }
}