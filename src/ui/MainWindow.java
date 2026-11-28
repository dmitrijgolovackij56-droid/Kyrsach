package ui;

import db.ClientProfileDao;
import db.OfferDao;
import model.Client;
import model.Offer;
import model.Result;
import model.User;
import service.Advisor;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import db.ApplicationDao;
import model.Application;

public class MainWindow extends JFrame {
    private ArrayList<Offer> offers = new OfferDao().getAll();
    private ClientProfileDao profileDao = new ClientProfileDao();
    private User user;
    private ApplicationDao applicationDao = new ApplicationDao();
    private javax.swing.Timer notifyTimer;

    // параметры последнего поиска (нужны для оформления заявки)
    private double currentAmount;
    private int currentMonths;

    private JTextField amountField = new JTextField("100000");
    private JTextField monthsField = new JTextField("24");
    private JTextField ageField = new JTextField("30");
    private JTextField incomeField = new JTextField("90000");
    private JCheckBox cardBox = new JCheckBox("Есть зарплатная карта банка");
    private JCheckBox insuranceBox = new JCheckBox("Согласен на страховку");
    private JCheckBox earlyBox = new JCheckBox("Нужно досрочное погашение");
    private JComboBox<String> priorityBox = new JComboBox<>(new String[]{
            "Маленький ежемесячный платёж",
            "Маленькая переплата",
            "Баланс"});

    private JPanel cardsPanel = new JPanel(new GridLayout(0, 1, 0, 12));
    private JLabel resultsInfo = Theme.muted("Заполните анкету слева и нажмите «Подобрать»");

    public MainWindow(User user) {
        this.user = user;
        setTitle("Кредитный помощник - " + user.getFullName());
        setIconImage(Theme.appIcon());

        add(createTopPanel(), BorderLayout.NORTH);
        add(createFormPanel(), BorderLayout.WEST);
        add(createResultsPanel(), BorderLayout.CENTER);

        loadProfile(); // подставляем сохранённую анкету, если она есть
        // проверяем уведомления: сразу после входа и затем раз в 10 секунд
        notifyTimer = new javax.swing.Timer(10000, e -> checkNotifications());
        notifyTimer.setInitialDelay(500);
        notifyTimer.start();

        setSize(1150, 700);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
    }

    // верхняя полоса: приветствие и кнопки
    private JPanel createTopPanel() {
        JPanel top = new JPanel(new BorderLayout());
        top.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(70, 73, 75)),
                BorderFactory.createEmptyBorder(12, 20, 12, 20)));

        JLabel hello = new JLabel("Здравствуйте, " + user.getFullName() + "!");
        hello.setFont(hello.getFont().deriveFont(Font.BOLD, 16f));
        top.add(hello, BorderLayout.WEST);

        JButton myAppsButton = new JButton("Мои заявки");
        myAppsButton.addActionListener(e -> new MyApplicationsDialog(this, user).setVisible(true));
        JButton logoutButton = new JButton("Выйти");
        logoutButton.addActionListener(e -> logout());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.add(myAppsButton);
        buttons.add(logoutButton);
        top.add(buttons, BorderLayout.EAST);
        return top;
    }

    // левая часть: анкета
    private JPanel createFormPanel() {
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel title = new JLabel("Анкета");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(title);

        addField(form, "Сумма кредита", amountField);
        addField(form, "Срок (месяцев)", monthsField);
        addField(form, "Возраст", ageField);
        addField(form, "Доход в месяц", incomeField);
        addField(form, "Что важнее", priorityBox);

        cardBox.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));
        cardBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        insuranceBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        earlyBox.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(cardBox);
        form.add(insuranceBox);
        form.add(earlyBox);

        JButton searchButton = Theme.accentButton("Подобрать");
        searchButton.addActionListener(e -> search());

        JButton saveButton = new JButton("Сохранить анкету");
        saveButton.addActionListener(e -> saveProfile());

        JPanel buttons = new JPanel(new GridLayout(2, 1, 0, 8));
        buttons.setBorder(BorderFactory.createEmptyBorder(18, 0, 0, 0));
        buttons.setAlignmentX(Component.LEFT_ALIGNMENT);
        buttons.add(searchButton);
        buttons.add(saveButton);
        form.add(buttons);

        // обёртка, чтобы анкета занимала ровно столько места, сколько нужно
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(form, BorderLayout.NORTH);
        return wrapper;
    }

    // добавляет в анкету подпись и поле под ней
    private void addField(JPanel panel, String caption, JComponent field) {
        JLabel label = Theme.muted(caption);
        label.setBorder(BorderFactory.createEmptyBorder(12, 0, 4, 0));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setPreferredSize(new Dimension(280, 40));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        panel.add(label);
        panel.add(field);
    }

    // правая часть: заголовок и список карточек
    private JPanel createResultsPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 5, 15, 20));

        JLabel title = new JLabel("Подходящие предложения");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));

        JPanel header = new JPanel(new GridLayout(0, 1, 0, 2));
        header.add(title);
        header.add(resultsInfo);
        panel.add(header, BorderLayout.NORTH);

        // карточки прижаты к верху и прокручиваются
        JPanel holder = new JPanel(new BorderLayout());
        holder.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));
        holder.add(cardsPanel, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(holder);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    // подставляет в поля сохранённую анкету пользователя
    private void loadProfile() {
        Client c = profileDao.load(user.getId());
        if (c == null) {
            return; // анкеты ещё нет, оставляем значения по умолчанию
        }
        ageField.setText(String.valueOf(c.getAge()));
        incomeField.setText(String.valueOf((long) c.getIncome()));
        cardBox.setSelected(c.isHasSalaryCard());
        insuranceBox.setSelected(c.isAgreeInsurance());
        earlyBox.setSelected(c.isWantsEarlyRepayment());
        priorityBox.setSelectedIndex(c.getPriority());
    }

    // читает анкету с экрана и проверяет её, при ошибке возвращает null
    private Client readClient() {
        int age;
        double income;
        try {
            age = Integer.parseInt(ageField.getText().trim());
            income = Double.parseDouble(incomeField.getText().replace(',', '.'));
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Возраст и доход должны быть числами");
            return null;
        }

        if (age < 18 || age > 100) {
            JOptionPane.showMessageDialog(this, "Возраст должен быть от 18 до 100 лет");
            return null;
        }
        if (income <= 0) {
            JOptionPane.showMessageDialog(this, "Доход должен быть больше нуля");
            return null;
        }

        return new Client(age, income, cardBox.isSelected(), insuranceBox.isSelected(),
                earlyBox.isSelected(), priorityBox.getSelectedIndex());
    }

    private void saveProfile() {
        Client client = readClient();
        if (client == null) {
            return;
        }
        if (profileDao.save(user.getId(), client)) {
            JOptionPane.showMessageDialog(this, "Анкета сохранена");
        } else {
            JOptionPane.showMessageDialog(this, "Не удалось сохранить анкету");
        }
    }

    // оформление заявки на выбранное предложение
    private void apply(Result selected) {
        new ApplicationDialog(this, user, selected, currentAmount, currentMonths).setVisible(true);
    }

    // выход из аккаунта: закрываем это окно и открываем окно входа
    private void logout() {
        notifyTimer.stop();
        dispose();
        new LoginWindow().setVisible(true);
    }
    // показывает клиенту уведомление об одобренных заявках
    private void checkNotifications() {
        ArrayList<Application> approved = applicationDao.getNewlyApproved(user.getId());
        if (approved.isEmpty()) {
            return;
        }
        notifyTimer.stop(); // пока открыто сообщение, повторные проверки не нужны

        String text = "";
        for (Application a : approved) {
            text = text + "Заявка №" + a.getId() + " одобрена: " + a.getBankName() + ", "
                    + a.getProductName() + ", " + String.format("%,.2f", a.getAmount()) + "\n";
            applicationDao.markNotified(a.getId());
        }

        String phoneText = "";
        if (!user.getPhone().isEmpty()) {
            phoneText = " по номеру " + user.getPhone();
        }
        text = text + "\nСотрудник банка в ближайшее время свяжется с вами" + phoneText + ".";

        JOptionPane.showMessageDialog(this, text, "Заявка одобрена",
                JOptionPane.INFORMATION_MESSAGE);
        notifyTimer.start();
    }

    private void search() {
        double amount;
        int months;
        try {
            amount = Double.parseDouble(amountField.getText().replace(',', '.'));
            months = Integer.parseInt(monthsField.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Сумма и срок должны быть числами");
            return;
        }
        if (amount <= 0 || months <= 0) {
            JOptionPane.showMessageDialog(this, "Сумма и срок должны быть больше нуля");
            return;
        }

        Client client = readClient();
        if (client == null) {
            return;
        }

        ArrayList<Result> results = Advisor.find(offers, client, amount, months);

        // запоминаем параметры, чтобы потом оформить заявку
        currentAmount = amount;
        currentMonths = months;

        // перерисовываем карточки
        cardsPanel.removeAll();
        if (results.isEmpty()) {
            cardsPanel.add(Theme.muted("Подходящих предложений нет. Попробуйте изменить сумму, срок или условия."));
            resultsInfo.setText("Ничего не найдено");
        } else {
            for (int i = 0; i < results.size(); i++) {
                Result r = results.get(i);
                cardsPanel.add(new OfferCard(i + 1, r, () -> apply(r)));
            }
            resultsInfo.setText("Найдено предложений: " + results.size() + ". Лучшие сверху.");
        }
        cardsPanel.revalidate();
        cardsPanel.repaint();
    }
}