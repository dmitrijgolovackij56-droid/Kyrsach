package ui;

import model.Result;

import javax.swing.*;
import java.awt.*;

public class OfferCard extends JPanel {
    private boolean best; // лучшее ли это предложение

    public OfferCard(int place, Result result, Runnable onApply) {
        this.best = (place == 1);

        setLayout(new BorderLayout(20, 0));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        // левая часть: банк, продукт, шкала баллов
        JPanel left = new JPanel(new GridLayout(0, 1, 0, 6));
        left.setOpaque(false);

        JLabel bank = new JLabel(place + ". " + result.getOffer().getBankName());
        bank.setFont(bank.getFont().deriveFont(Font.BOLD, 18f));
        left.add(bank);
        left.add(Theme.muted(result.getOffer().getProductName()));

        if (best) {
            JLabel badge = new JLabel("Лучший выбор");
            badge.setForeground(Theme.ACCENT);
            left.add(badge);
        }

        JProgressBar bar = new JProgressBar(0, 100);
        bar.setValue((int) Math.min(100, Math.round(result.getScore())));
        bar.setStringPainted(true);
        bar.setString(String.format("%.1f баллов", result.getScore()));
        left.add(bar);

        left.setPreferredSize(new Dimension(240, left.getPreferredSize().height));

        // середина: три крупные цифры
        JPanel figures = new JPanel(new GridLayout(1, 3, 30, 0));
        figures.setOpaque(false);
        figures.add(figure("Платёж в месяц", String.format("%,.2f", result.getMonthly())));
        figures.add(figure("Ставка для вас", String.format("%.2f%%", result.getRate())));
        figures.add(figure("Переплата", String.format("%,.2f", result.getOverpayment())));

        JPanel centerBox = new JPanel(new GridBagLayout());
        centerBox.setOpaque(false);
        centerBox.add(figures);

        // справа: кнопка
        JButton button = Theme.accentButton("Оформить");
        button.setPreferredSize(new Dimension(130, 40));
        button.addActionListener(e -> onApply.run());

        JPanel buttonBox = new JPanel(new GridBagLayout());
        buttonBox.setOpaque(false);
        buttonBox.add(button);

        add(left, BorderLayout.WEST);
        add(centerBox, BorderLayout.CENTER);
        add(buttonBox, BorderLayout.EAST);
    }

    // одна цифра с подписью под ней
    private JPanel figure(String caption, String value) {
        JPanel panel = new JPanel(new GridLayout(0, 1, 0, 2));
        panel.setOpaque(false);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(valueLabel.getFont().deriveFont(Font.BOLD, 17f));
        panel.add(valueLabel);
        panel.add(Theme.muted(caption));
        return panel;
    }

    // рисуем скруглённый фон карточки
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(Theme.CARD_BG);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);

        if (best) {
            g2.setColor(Theme.ACCENT);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}