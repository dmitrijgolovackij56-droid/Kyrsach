package ui;

import db.ApplicationDao;
import model.Offer;
import model.Result;
import model.User;
import service.LoanCalculator;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class ApplicationDialog extends JDialog {
    private User user;
    private Result result;
    private double amount;
    private int months;
    private JCheckBox agreeBox = new JCheckBox("Я подтверждаю, что данные верны");
    private JTextArea commentArea = new JTextArea(3, 40);

    public ApplicationDialog(JFrame parent, User user, Result result, double amount, int months) {
        super(parent, "Оформление заявки", true);
        this.user = user;
        this.result = result;
        this.amount = amount;
        this.months = months;

        Offer offer = result.getOffer();
        double total = result.getMonthly() * months;

        // верх - условия кредита
        JPanel info = new JPanel(new GridLayout(0, 1, 0, 4));
        info.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        info.add(new JLabel("Банк: " + offer.getBankName()));
        info.add(new JLabel("Продукт: " + offer.getProductName()));
        info.add(new JLabel(String.format("Сумма кредита: %,.2f", amount)));
        info.add(new JLabel("Срок: " + months + " мес."));
        info.add(new JLabel(String.format("Ставка для вас: %.2f%% годовых", result.getRate())));
        info.add(new JLabel(String.format("Ежемесячный платёж: %,.2f", result.getMonthly())));
        info.add(new JLabel(String.format("Всего к выплате: %,.2f", total)));
        info.add(new JLabel(String.format("Переплата: %,.2f", result.getOverpayment())));

        // центр - график платежей
        String[] columns = {"Месяц", "Платёж", "Проценты", "Основной долг", "Остаток долга"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        ArrayList<double[]> rows = LoanCalculator.schedule(amount, result.getRate(), months);
        for (double[] row : rows) {
            model.addRow(new Object[]{
                    (int) row[0],
                    String.format("%,.2f", row[1]),
                    String.format("%,.2f", row[2]),
                    String.format("%,.2f", row[3]),
                    String.format("%,.2f", row[4])
            });
        }
        JTable table = new JTable(model);
        Theme.styleTable(table);

        // низ - комментарий, подтверждение и кнопки
        commentArea.setLineWrap(true);
        commentArea.setWrapStyleWord(true);

        JPanel commentPanel = new JPanel(new BorderLayout(0, 4));
        commentPanel.add(Theme.muted("Комментарий для администратора (необязательно)"),
                BorderLayout.NORTH);
        commentPanel.add(new JScrollPane(commentArea), BorderLayout.CENTER);

        JButton confirmButton = new JButton("Отправить заявку");
        confirmButton.addActionListener(e -> confirm());
        JButton cancelButton = new JButton("Отмена");
        cancelButton.addActionListener(e -> dispose());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        buttons.add(confirmButton);
        buttons.add(cancelButton);

        JPanel actions = new JPanel(new BorderLayout());
        actions.add(agreeBox, BorderLayout.WEST);
        actions.add(buttons, BorderLayout.EAST);

        JPanel bottom = new JPanel(new BorderLayout(0, 8));
        bottom.setBorder(BorderFactory.createEmptyBorder(5, 15, 10, 15));
        bottom.add(commentPanel, BorderLayout.NORTH);
        bottom.add(actions, BorderLayout.SOUTH);

        add(info, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        setSize(720, 780);
        setLocationRelativeTo(parent);
    }

    private void confirm() {
        if (!agreeBox.isSelected()) {
            JOptionPane.showMessageDialog(this, "Поставьте галочку подтверждения");
            return;
        }

        String comment = commentArea.getText().trim();
        if (comment.length() > 500) {
            JOptionPane.showMessageDialog(this, "Комментарий слишком длинный (максимум 500 символов)");
            return;
        }

        boolean ok = new ApplicationDao().save(user.getId(), result.getOffer().getId(),
                amount, months, result.getRate(), result.getMonthly(), comment);

        if (ok) {
            String phoneText = "";
            if (!user.getPhone().isEmpty()) {
                phoneText = " по номеру " + user.getPhone();
            }
            JOptionPane.showMessageDialog(this,
                    "Заявка отправлена! Администратор свяжется с вами" + phoneText
                            + ". Статус заявки можно посмотреть в разделе «Мои заявки».");
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Не удалось отправить заявку, попробуйте ещё раз");
        }
    }
}