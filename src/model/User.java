package model;

public class User {
    private int id;
    private String login;
    private String fullName;
    private String phone;
    private String role; // "client" или "admin"

    public User(int id, String login, String fullName, String phone, String role) {
        this.id = id;
        this.login = login;
        this.fullName = fullName;
        this.phone = phone;
        this.role = role;
    }

    public int getId() { return id; }
    public String getLogin() { return login; }
    public String getFullName() { return fullName; }
    public String getPhone() { return phone; }
    public String getRole() { return role; }

    public boolean isAdmin() {
        return "admin".equals(role);
    }
}