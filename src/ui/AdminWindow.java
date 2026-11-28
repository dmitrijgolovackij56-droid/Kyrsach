package ui;

import db.ApplicationDao;
import model.AdminApplication;
import model.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.util.ArrayList;

public class AdminWindow extends JFrame {
    private ApplicationDao dao = new ApplicationDao();
    private User admin;

    // заявки, которые сейчас показаны в таблице (в том же порядке)
    private ArrayList<AdminApplication> shown = new ArrayList<>();

    private JComboBox<String> listBox = new JComboBox<>(new String[]{
            "Общий список", "Одобренные заявки"});
    private JComboBox<String> statusBox = new JComboBox<>(ApplicationDao.STATUSES);
    private DefaultTableModel tableModel;
    private JTable table;
    private JTextArea details = new JTextArea();
    private JLabel infoLabel = Theme.muted(" ");

    public AdminWindow(User admin) {
        this.admin = admin;
        setTitle("Панель администратора");
        setIconImage(Theme.appIcon());

        add(createTopPanel(), BorderLayout.NORTH);
        add(createTablePanel(), BorderLayout.CENTER);
        add(createBottomPanel(), BorderLayout.SOUTH);

        loadApplications();

        setSize(1350, 780);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
    }

    // верхняя полоса: заголовок и кнопки
    private JPanel createTopPanel() {
        JPanel top = new JPanel(new BorderLayout());
        top.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(70, 73, 75)),
                BorderFactory.createEmptyBorder(12, 20, 12, 20)));

        JLabel title = new JLabel("Панель администратора");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));

        JPanel texts = new JPanel(new GridLayout(0, 1, 0, 2));
        texts.add(title);
        texts.add(Theme.muted("Вы вошли как " + admin.getFullName()));
        top.add(texts, BorderLayout.WEST);

        JButton refreshButton = new JButton("Обновить");
        refreshButton.addActionListener(e -> loadApplications());
        JButton logoutButton = new JButton("Выйти");
        logoutButton.addActionListener(e -> logout());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.add(refreshButton);
        buttons.add(logoutButton);
        top.add(buttons, BorderLayout.EAST);
        return top;
    }

    // центр: переключатель списков и таблица заявок
    private JPanel createTablePanel() {
        listBox.addActionListener(e -> loadApplications());

        JPanel listRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        listRow.add(new JLabel("Показать:"));
        listRow.add(listBox);
        listRow.add(infoLabel);

        String[] columns = {"Заявка №", "Дата и время", "Банк", "Предложение", "Клиент",
                "Телефон", "Сумма", "Срок, мес.", "Статус", "Комментарий клиента"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        Theme.styleTable(table);
        Theme.setColumnWidths(table, 75, 130, 110, 130, 150, 130, 100, 80, 130, 260);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showDetails();
            }
        });

        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 20, 10, 20));
        panel.add(listRow, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    // низ: данные выбранной заявки и управление статусом
    private JPanel createBottomPanel() {
        details.setEditable(false);
        details.setLineWrap(true);
        details.setWrapStyleWord(true);
        details.setMargin(new Insets(8, 10, 8, 10));
        JScrollPane detailsScroll = new JScrollPane(details);
        detailsScroll.setPreferredSize(new Dimension(500, 220));

        JButton changeButton = Theme.accentButton("Сменить статус");
        changeButton.addActionListener(e -> changeStatus());
        JButton copyButton = new JButton("Копировать для банка");
        copyButton.addActionListener(e -> copyForBank());

        JPanel controls = new JPanel(new GridLayout(0, 1, 0, 8));
        controls.add(Theme.muted("Статус выбранной заявки"));
        controls.add(statusBox);
        controls.add(changeButton);
        controls.add(copyButton);

        JPanel controlsBox = new JPanel(new BorderLayout());
        controlsBox.add(controls, BorderLayout.NORTH);
        controlsBox.setPreferredSize(new Dimension(260, 220));

        JPanel bottom = new JPanel(new BorderLayout(15, 0));
        bottom.setBorder(BorderFactory.createEmptyBorder(0, 20, 20, 20));
        bottom.add(detailsScroll, BorderLayout.CENTER);
        bottom.add(controlsBox, BorderLayout.EAST);
        return bottom;
    }

    // читает заявки из базы и показывает нужный список
    private void loadApplications() {
        ArrayList<AdminApplication> all = dao.getAll();
        boolean showApproved = (listBox.getSelectedIndex() == 1);

        int approvedCount = 0;
        shown.clear();
        tableModel.setRowCount(0);
        for (AdminApplication a : all) {
            boolean approved = a.getStatus().equals(ApplicationDao.APPROVED);
            if (approved) {
                approvedCount++;
            }

            // в общем списке показываем неодобренные, в списке одобренных - одобренные
            if (approved == showApproved) {
                shown.add(a);

                String comment = a.getComment();
                if (comment.isEmpty()) {
                    comment = "—";
                }
                tableModel.addRow(new Object[]{
                        a.getId(),
                        a.getCreatedAt(),
                        a.getBankName(),
                        a.getProductName(),
                        a.getClientName(),
                        a.getClientPhone(),
                        String.format("%,.2f", a.getAmount()),
                        a.getMonths(),
                        a.getStatus(),
                        comment
                });
            }
        }
        details.setText("");
        infoLabel.setText("В общем списке: " + (all.size() - approvedCount)
                + ", одобрено: " + approvedCount);
    }

    // выбранная в таблице заявка (или null)
    private AdminApplication selected() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= shown.size()) {
            return null;
        }
        return shown.get(row);
    }

    private void showDetails() {
        AdminApplication a = selected();
        if (a == null) {
            details.setText("");
            return;
        }
        details.setText(makeText(a));
        statusBox.setSelectedItem(a.getStatus());
    }

    // текст заявки, который удобно передать в банк
    private String makeText(AdminApplication a) {
        String comment = a.getComment();
        if (comment.isEmpty()) {
            comment = "—";
        }

        String text = "Заявка №" + a.getId() + " от " + a.getCreatedAt() + "\n";
        text = text + "Банк: " + a.getBankName() + "\n";
        text = text + "Предложение: " + a.getProductName() + "\n";
        text = text + "Клиент: " + a.getClientName() + "\n";
        text = text + "Телефон: " + a.getClientPhone() + "\n";
        text = text + String.format("Сумма кредита: %,.2f%n", a.getAmount());
        text = text + "Срок: " + a.getMonths() + " мес.\n";
        text = text + String.format("Ставка: %.2f%% годовых%n", a.getRate());
        text = text + String.format("Ежемесячный платёж: %,.2f%n", a.getMonthly());
        text = text + "Комментарий клиента: " + comment + "\n";
        text = text + "Статус: " + a.getStatus();
        return text;
    }

    private void changeStatus() {
        AdminApplication a = selected();
        if (a == null) {
            JOptionPane.showMessageDialog(this, "Сначала выберите заявку в таблице");
            return;
        }

        String newStatus = (String) statusBox.getSelectedItem();
        if (newStatus.equals(a.getStatus())) {
            JOptionPane.showMessageDialog(this, "У заявки уже стоит этот статус");
            return;
        }

        if (dao.updateStatus(a.getId(), newStatus)) {
            loadApplications();
            if (newStatus.equals(ApplicationDao.APPROVED)) {
                JOptionPane.showMessageDialog(this, "Заявка №" + a.getId()
                        + " одобрена и перенесена в список одобренных. Клиент получит уведомление.");
            } else {
                JOptionPane.showMessageDialog(this, "Статус заявки №" + a.getId() + " изменён");
            }
        } else {
            JOptionPane.showMessageDialog(this, "Не удалось изменить статус");
        }
    }

    private void copyForBank() {
        if (selected() == null) {
            JOptionPane.showMessageDialog(this, "Сначала выберите заявку в таблице");
            return;
        }
        Toolkit.getDefaultToolkit().getSystemClipboard()
                .setContents(new StringSelection(details.getText()), null);
        JOptionPane.showMessageDialog(this, "Данные заявки скопированы");
    }

    private void logout() {
        dispose();
        new LoginWindow().setVisible(true);
    }
}