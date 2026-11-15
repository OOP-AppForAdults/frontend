package views;

import components.UIComponents;
import controller.GUIMain;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

public class HomePanel extends JPanel {

    private static final Color COLOR_TITLE = new Color(20, 20, 20);
    private static final Color COLOR_DESC = new Color(75, 75, 75);

    private static final Font FONT_SUB_HEADER = new Font("맑은 고딕", Font.BOLD, 28);
    private static final Font FONT_MAIN_HEADER = new Font("맑은 고딕", Font.BOLD, 36);
    private static final Font FONT_ICON_FALLBACK = new Font("맑은 고딕", Font.PLAIN, 26);
    private static final Font FONT_TITLE = new Font("맑은 고딕", Font.BOLD, 19);
    private static final Font FONT_DESC = new Font("맑은 고딕", Font.PLAIN, 14);

    public HomePanel(GUIMain main) {
        setLayout(new BorderLayout(20, 20));
        setBackground(Color.WHITE);

        JPanel titlePanel = new JPanel(new GridLayout(2, 1, 0, 5));
        titlePanel.setOpaque(false);
        titlePanel.setBorder(BorderFactory.createEmptyBorder(45, 0, 10, 0));

        JLabel subTitleLabel = new JLabel("성인을 위한", SwingConstants.CENTER);
        subTitleLabel.setFont(FONT_SUB_HEADER);

        JLabel mainTitleLabel = new JLabel("필수 상식 가이드", SwingConstants.CENTER);
        mainTitleLabel.setFont(FONT_MAIN_HEADER);

        titlePanel.add(subTitleLabel);
        titlePanel.add(mainTitleLabel);
        add(titlePanel, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new GridLayout(2, 2, 25, 25));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(15, 65, 55, 65));
        centerPanel.setOpaque(false);

        centerPanel.add(createMenuCard(
                "📖", "icon_book.png", "카테고리별 학습",
                "기초예절부터 사회상식까지", "단계별 집중 개념 학습",
                e -> main.showCard(GUIMain.CATEGORY_PANEL)));

        centerPanel.add(createMenuCard(
                "▷", "icon_play.png", "퀴즈 시작",
                "내가 익힌 상식을 카드 분류 또는", "사지선다 퀴즈로 즉시 테스트",
                e -> main.showCard(GUIMain.NICKNAME_PANEL)));

        centerPanel.add(createMenuCard(
                "📄", "icon_note.png", "오답 노트",
                "이전에 틀렸던 퀴즈 문항과 헷갈리는", "핵심 해설을 한 번에 정리",
                e -> main.showCard(GUIMain.WRONG_NOTE_PANEL)));

        centerPanel.add(createMenuCard(
                "📊", "icon_chart.png", "학습 이력",
                "나의 평균 점수, 최고 점수, 퀴즈", "응시 기록 등의 통계 리포트",
                e -> main.showCard(GUIMain.HISTORY_PANEL)));

        add(centerPanel, BorderLayout.CENTER);
    }

    private JPanel createMenuCard(String fallbackIcon, String imageName, String title, String line1, String line2, ActionListener listener) {
        JPanel card = new JPanel(new GridBagLayout()) {
            private boolean isHovered = false;
            private boolean isPressed = false;

            {
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        isHovered = true;
                        repaint();
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        isHovered = false;
                        isPressed = false;
                        repaint();
                    }

                    @Override
                    public void mousePressed(MouseEvent e) {
                        if (SwingUtilities.isLeftMouseButton(e)) {
                            isPressed = true;
                        }
                    }

                    @Override
                    public void mouseReleased(MouseEvent e) {
                        if (isPressed && SwingUtilities.isLeftMouseButton(e) && contains(e.getPoint())) {
                            isPressed = false;
                            listener.actionPerformed(new ActionEvent(this, ActionEvent.ACTION_PERFORMED, "click"));
                        }
                        isPressed = false;
                    }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(isHovered ? UIComponents.COLOR_CARD_HOVER : UIComponents.COLOR_GRAY_BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(22, 30, 22, 30));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.X_AXIS));
        headerPanel.setOpaque(false);
        headerPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel iconLabel = new JLabel();
        ImageIcon loadedIcon = UIComponents.loadIcon(imageName, 30);
        if (loadedIcon != null) {
            iconLabel.setIcon(loadedIcon);
        } else {
            iconLabel.setText(fallbackIcon);
            iconLabel.setFont(FONT_ICON_FALLBACK);
        }
        iconLabel.setAlignmentY(Component.CENTER_ALIGNMENT);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(FONT_TITLE);
        titleLabel.setForeground(COLOR_TITLE);
        titleLabel.setAlignmentY(Component.CENTER_ALIGNMENT);

        headerPanel.add(iconLabel);
        headerPanel.add(Box.createHorizontalStrut(10));
        headerPanel.add(titleLabel);

        JLabel descLine1 = new JLabel(line1);
        descLine1.setFont(FONT_DESC);
        descLine1.setForeground(COLOR_DESC);
        descLine1.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel descLine2 = new JLabel(line2);
        descLine2.setFont(FONT_DESC);
        descLine2.setForeground(COLOR_DESC);
        descLine2.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel contentBox = new JPanel();
        contentBox.setLayout(new BoxLayout(contentBox, BoxLayout.Y_AXIS));
        contentBox.setOpaque(false);

        contentBox.add(headerPanel);
        contentBox.add(Box.createVerticalStrut(12));
        contentBox.add(descLine1);
        contentBox.add(Box.createVerticalStrut(4));
        contentBox.add(descLine2);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.weightx = 1.0;
        gbc.anchor = GridBagConstraints.WEST;
        card.add(contentBox, gbc);

        return card;
    }
}
