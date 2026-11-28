package ui;

import javax.swing.*;
import java.awt.*;
import javax.swing.table.DefaultTableCellRenderer;

public class Theme {
    public static final Color ACCENT = new Color(16, 185, 129);   // фирменный цвет
    public static final Color CARD_BG = new Color(43, 45, 48);    // фон карточек
    public static final Color MUTED = new Color(150, 155, 165);   // серый текст

    // единый вид таблиц: текст по центру, линии между ячейками
    public static void styleTable(JTable table) {
        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        table.setDefaultRenderer(Object.class, center);

        table.setRowHeight(34);
        table.setShowGrid(true);
        table.setGridColor(new Color(85, 88, 92));
        table.setIntercellSpacing(new Dimension(1, 1));
        table.getTableHeader().setReorderingAllowed(false);
    }

    // задаёт ширину колонок по порядку
    public static void setColumnWidths(JTable table, int... widths) {
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }
    // крупный заголовок
    public static JLabel title(String text) {
        JLabel label = new JLabel(text);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 26f));
        return label;
    }
    // иконка программы для заголовка окон
    public static Image appIcon() {
        java.net.URL url = Theme.class.getResource("/icon.png");
        if (url == null) {
            return null;
        }
        return new ImageIcon(url).getImage();
    }

    // серый поясняющий текст
    public static JLabel muted(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(MUTED);
        return label;
    }

    // главная кнопка в фирменном цвете
    public static JButton accentButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(ACCENT);
        button.setForeground(Color.WHITE);
        button.setFont(button.getFont().deriveFont(Font.BOLD, 15f));
        button.setPreferredSize(new Dimension(300, 44));
        return button;
    }
}