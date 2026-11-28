package ui;

import db.UserDao;
import model.User;

import javax.swing.*;
import java.awt.*;

public class LoginWindow extends JFrame {
    private UserDao userDao = new UserDao();
    private JTabbedPane tabs = new JTabbedPane();

    private JTextField loginField = new JTextField();
    private JPasswordField passwordField = new JPasswordField();

    private JTextField regNameField = new JTextField();
    private JTextField regPhoneField = new JTextField();
    private JTextField regLoginField = new JTextField();
    private JPasswordField regPasswordField = new JPasswordField();
    private JPasswordField regPassword2Field = new JPasswordField();

    public LoginWindow() {
        setTitle("Кредитный помощник");
        setIconImage(Theme.appIcon());

        // подсказки внутри полей и размер
        prepare(loginField, "Логин");
        prepare(passwordField, "Пароль");
        prepare(regNameField, "Имя и фамилия");
        prepare(regPhoneField, "Телефон, например +40 712 345 678");
        prepare(regLoginField, "Логин (от 3 символов)");
        prepare(regPasswordField, "Пароль (от 6 символов)");
        prepare(regPassword2Field, "Повторите пароль");

        // кнопка "показать пароль" в полях пароля
        passwordField.putClientProperty("JPasswordField.showRevealButton", true);
        regPasswordField.putClientProperty("JPasswordField.showRevealButton", true);
        regPassword2Field.putClientProperty("JPasswordField.showRevealButton", true);

        // шапка окна
        JPanel header = new JPanel(new GridLayout(0, 1, 0, 4));
        header.setBorder(BorderFactory.createEmptyBorder(25, 30, 5, 30));
        header.add(Theme.title("Кредитный помощник"));
        header.add(Theme.muted("Подберём кредит под вашу жизнь"));

        tabs.addTab("Вход", createLoginPanel());
        tabs.addTab("Регистрация", createRegisterPanel());
        tabs.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));

        add(header, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);

        setSize(440, 660);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
    }

    // задаёт серую подсказку и высоту поля
    private void prepare(JTextField field, String placeholder) {
        field.putClientProperty("JTextField.placeholderText", placeholder);
        field.setPreferredSize(new Dimension(300, 42));
    }

    private JPanel createLoginPanel() {
        JPanel grid = new JPanel(new GridLayout(0, 1, 0, 12));
        grid.add(loginField);
        grid.add(passwordField);

        JButton button = Theme.accentButton("Войти");
        button.addActionListener(e -> login());
        passwordField.addActionListener(e -> login()); // вход по Enter
        grid.add(button);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(25, 15, 15, 15));
        panel.add(grid, BorderLayout.NORTH);
        return panel;
    }

    private JPanel createRegisterPanel() {
        JPanel grid = new JPanel(new GridLayout(0, 1, 0, 12));
        grid.add(regNameField);
        grid.add(regPhoneField);
        grid.add(regLoginField);
        grid.add(regPasswordField);
        grid.add(regPassword2Field);

        JButton button = Theme.accentButton("Зарегистрироваться");
        button.addActionListener(e -> register());
        regPassword2Field.addActionListener(e -> register()); // регистрация по Enter
        grid.add(button);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(25, 15, 15, 15));
        panel.add(grid, BorderLayout.NORTH);
        return panel;
    }

    private void login() {
        String login = loginField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (login.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Введите логин и пароль");
            return;
        }

        User user = userDao.login(login, password);
        if (user == null) {
            JOptionPane.showMessageDialog(this, "Неверный логин или пароль");
            return;
        }

        // администратор и клиент видят разные окна
        if (user.isAdmin()) {
            new AdminWindow(user).setVisible(true);
        } else {
            new MainWindow(user).setVisible(true);
        }
        dispose(); // закрываем окно входа
    }

    private void register() {
        String name = regNameField.getText().trim();
        String phone = regPhoneField.getText().trim();
        String login = regLoginField.getText().trim();
        String password = new String(regPasswordField.getPassword());
        String password2 = new String(regPassword2Field.getPassword());

        if (name.isEmpty() || phone.isEmpty() || login.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Заполните все поля");
            return;
        }

        // телефон: только цифры, плюс, скобки, дефисы и пробелы; от 9 до 15 цифр
        String digits = phone.replaceAll("[^0-9]", "");
        if (!phone.matches("[0-9+()\\- ]+") || digits.length() < 9 || digits.length() > 15) {
            JOptionPane.showMessageDialog(this, "Введите корректный номер телефона (от 9 до 15 цифр)");
            return;
        }

        if (login.length() < 3) {
            JOptionPane.showMessageDialog(this, "Логин должен быть не короче 3 символов");
            return;
        }
        if (password.length() < 6) {
            JOptionPane.showMessageDialog(this, "Пароль должен быть не короче 6 символов");
            return;
        }
        if (!password.equals(password2)) {
            JOptionPane.showMessageDialog(this, "Пароли не совпадают");
            return;
        }

        boolean ok = userDao.register(login, password, name, phone, "client");
        if (!ok) {
            JOptionPane.showMessageDialog(this, "Такой логин уже занят");
            return;
        }

        JOptionPane.showMessageDialog(this, "Регистрация прошла успешно! Теперь войдите.");
        loginField.setText(login);
        passwordField.setText("");
        tabs.setSelectedIndex(0); // переключаемся на вкладку входа
    }
}