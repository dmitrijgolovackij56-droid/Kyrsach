import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLaf;
import db.Database;
import ui.LoginWindow;

import javax.swing.*;
import java.awt.*;
import java.util.Collections;

public class Main {
    public static void main(String[] args) {
        UIManager.put("Button.arc", 12);
        UIManager.put("Component.arc", 12);
        UIManager.put("TextComponent.arc", 12);
        UIManager.put("defaultFont", new Font("Segoe UI", Font.PLAIN, 14));

        FlatLaf.setGlobalExtraDefaults(Collections.singletonMap("@accentColor", "#10B981"));
        FlatDarkLaf.setup();

        Database.init();
        new LoginWindow().setVisible(true);
    }
}