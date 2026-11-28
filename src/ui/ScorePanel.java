package ui;

import model.Result;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

public class ScorePanel extends JPanel {
    private ArrayList<Result> results = new ArrayList<>();

    public void setResults(ArrayList<Result> results) {
        this.results = results;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(Theme.MUTED);
        g2.drawString("Баллы предложений (чем длиннее полоса, тем лучше)", 10, 20);

        int y = 40;
        for (int i = 0; i < results.size(); i++) {
            Result r = results.get(i);
            int width = (int) (r.getScore() * 4);

            // лучшее предложение - фирменным цветом, остальные - серо-синим
            if (i == 0) {
                g2.setColor(Theme.ACCENT);
            } else {
                g2.setColor(new Color(90, 100, 120));
            }
            g2.fillRoundRect(150, y, width, 25, 10, 10);

            g2.setColor(getForeground());
            g2.drawString(r.getOffer().getBankName(), 10, y + 17);
            g2.drawString(String.format("%.1f", r.getScore()), 150 + width + 8, y + 17);
            y += 35;
        }
    }
}