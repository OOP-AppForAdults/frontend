package components;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.ActionListener;
import java.io.File;
import java.net.URL;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.plaf.basic.BasicScrollBarUI;

public class UIComponents {

    public static final Color COLOR_GRAY_BG = new Color(217, 217, 217);
    public static final Color COLOR_CARD_HOVER = new Color(205, 205, 205);
    public static final Color COLOR_BLUE_TEXT = new Color(0, 136, 255);
    public static final Color COLOR_ROW_DIVIDER = new Color(225, 225, 225);
    public static final Color COLOR_TABLE_BORDER = new Color(210, 210, 210);
    public static final Color COLOR_SCROLL_THUMB = new Color(150, 150, 150);
    public static final Color COLOR_SCROLL_TRACK = new Color(235, 235, 235);

    public static final Font FONT_BACK = new Font("맑은 고딕", Font.BOLD, 22);
    public static final Font FONT_HEADER = new Font("맑은 고딕", Font.BOLD, 24);
    public static final Font FONT_STAT_TITLE = new Font("맑은 고딕", Font.PLAIN, 15);
    public static final Font FONT_STAT_VALUE = new Font("맑은 고딕", Font.BOLD, 24);
    public static final Font FONT_TABLE_HEADER = new Font("맑은 고딕", Font.BOLD, 14);
    public static final Font FONT_CELL = new Font("맑은 고딕", Font.PLAIN, 14);
    public static final Font FONT_POPUP = new Font("맑은 고딕", Font.PLAIN, 13);

    public static JPanel createHeaderPanel(String title, int topPad, int bottomPad, ActionListener backAction) {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(topPad, 40, bottomPad, 40));

        JButton backBtn = new JButton("<");
        backBtn.setFont(FONT_BACK);
        backBtn.setContentAreaFilled(false);
        backBtn.setBorderPainted(false);
        backBtn.setFocusPainted(false);
        backBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        backBtn.addActionListener(backAction);

        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(FONT_HEADER);

        JLabel dummyLabel = new JLabel("   ");
        dummyLabel.setFont(FONT_BACK);

        headerPanel.add(backBtn, BorderLayout.WEST);
        headerPanel.add(titleLabel, BorderLayout.CENTER);
        headerPanel.add(dummyLabel, BorderLayout.EAST);
        return headerPanel;
    }

    public static JButton createRoundedButton(String text, Color bgColor, Color fgColor, int width, int height, int fontSize) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        button.setPreferredSize(new Dimension(width, height));
        button.setBackground(bgColor);
        button.setForeground(fgColor);
        button.setFont(new Font("맑은 고딕", Font.PLAIN, fontSize));
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    public static JPanel createStatCard(String title, JLabel valueLabel) {
        JPanel card = new JPanel(new GridLayout(2, 1, 0, 2)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(COLOR_GRAY_BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(14, 15, 14, 15));

        JLabel titleLbl = new JLabel(title, SwingConstants.CENTER);
        titleLbl.setFont(FONT_STAT_TITLE);

        valueLabel.setFont(FONT_STAT_VALUE);
        valueLabel.setForeground(COLOR_BLUE_TEXT);

        card.add(titleLbl);
        card.add(valueLabel);
        return card;
    }

    public static JLabel createCellLabel(String text, Color color) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(FONT_CELL);
        label.setForeground(color);
        return label;
    }

    public static ImageIcon loadIcon(String fileName, int size) {
        String[] resourcePaths = { "/assets/" + fileName, "/img/" + fileName, "/" + fileName };
        for (String path : resourcePaths) {
            URL url = UIComponents.class.getResource(path);
            if (url != null) {
                Image scaled = new ImageIcon(url).getImage().getScaledInstance(size, size, Image.SCALE_SMOOTH);
                return new ImageIcon(scaled);
            }
        }
        String[] filePaths = { "src/assets/" + fileName, "assets/" + fileName, "img/" + fileName };
        for (String path : filePaths) {
            File f = new File(path);
            if (f.exists()) {
                Image scaled = new ImageIcon(f.getAbsolutePath()).getImage().getScaledInstance(size, size, Image.SCALE_SMOOTH);
                return new ImageIcon(scaled);
            }
        }
        return null;
    }

    public static BasicScrollBarUI createRoundedScrollBarUI() {
        return new BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                this.thumbColor = COLOR_SCROLL_THUMB;
                this.trackColor = COLOR_SCROLL_TRACK;
            }

            @Override
            protected JButton createDecreaseButton(int orientation) {
                return createZeroButton();
            }

            @Override
            protected JButton createIncreaseButton(int orientation) {
                return createZeroButton();
            }

            private JButton createZeroButton() {
                JButton btn = new JButton();
                Dimension zeroDim = new Dimension(0, 0);
                btn.setPreferredSize(zeroDim);
                btn.setMinimumSize(zeroDim);
                btn.setMaximumSize(zeroDim);
                return btn;
            }

            @Override
            protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(trackColor);
                g2.fillRoundRect(trackBounds.x, trackBounds.y, trackBounds.width, trackBounds.height, 10, 10);
                g2.dispose();
            }

            @Override
            protected void paintThumb(Graphics g, JComponent c, Rectangle thumbBounds) {
                if (thumbBounds.isEmpty() || !scrollbar.isEnabled()) {
                    return;
                }
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(thumbColor);
                g2.fillRoundRect(thumbBounds.x, thumbBounds.y, thumbBounds.width, thumbBounds.height, 10, 10);
                g2.dispose();
            }
        };
    }
}
