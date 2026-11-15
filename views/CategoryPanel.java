package views;

import components.UIComponents;
import controller.GUIMain;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class CategoryPanel extends JPanel {

    private static final Color COLOR_HIGH_PROGRESS = new Color(0, 200, 0);
    private static final Color COLOR_LOW_PROGRESS = new Color(210, 20, 20);
    private static final Color COLOR_COUNT_TEXT = new Color(60, 60, 60);

    private static final Font FONT_CARD_TITLE = new Font("맑은 고딕", Font.BOLD, 26);
    private static final Font FONT_SUBTITLE = new Font("맑은 고딕", Font.BOLD, 15);
    private static final Font FONT_COUNT = new Font("맑은 고딕", Font.PLAIN, 13);
    private static final Font FONT_PERCENT = new Font("맑은 고딕", Font.BOLD, 16);
    private static final Font FONT_ICON_FALLBACK = new Font("맑은 고딕", Font.PLAIN, 28);

    private final JLabel mannerPercentLabel;
    private final JLabel societyPercentLabel;

    public CategoryPanel(GUIMain main) {
        setLayout(new BorderLayout(20, 20));
        setBackground(Color.WHITE);

        add(UIComponents.createHeaderPanel("학습할 카테고리 선택", 25, 10,
                e -> main.showCard(GUIMain.HOME_PANEL)), BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new GridLayout(2, 1, 0, 25));
        centerPanel.setOpaque(false);
        centerPanel.setBorder(BorderFactory.createEmptyBorder(10, 65, 45, 65));

        mannerPercentLabel = new JLabel("", SwingConstants.RIGHT);
        mannerPercentLabel.setFont(FONT_PERCENT);

        societyPercentLabel = new JLabel("", SwingConstants.RIGHT);
        societyPercentLabel.setFont(FONT_PERCENT);

        refreshProgress();

        JPanel mannerCard = createCategoryCard(
                "👥", "icon_manner.png",
                "기초예절",
                "사회 초년생 및 성인 필수 매너",
                "총 40개 핵심 개념 수록",
                mannerPercentLabel,
                e -> main.showCard(GUIMain.STUDY_MANNER_PANEL)
        );

        JPanel societyCard = createCategoryCard(
                "ⓘ", "icon_society.png",
                "사회상식",
                "부동산 계약, 세금 공제, 노동법 기본 권리",
                "총 40개 핵심 개념 수록",
                societyPercentLabel,
                e -> main.showCard(GUIMain.STUDY_SOCIETY_PANEL)
        );

        centerPanel.add(mannerCard);
        centerPanel.add(societyCard);
        add(centerPanel, BorderLayout.CENTER);
    }

    public void refreshProgress() {
        int mProg = GUIMain.engine.getMannerProgress();
        mannerPercentLabel.setText(mProg + "% 완료");
        mannerPercentLabel.setForeground(mProg >= 50 ? COLOR_HIGH_PROGRESS : COLOR_LOW_PROGRESS);

        int sProg = GUIMain.engine.getSocietyProgress();
        societyPercentLabel.setText(sProg + "% 완료");
        societyPercentLabel.setForeground(sProg >= 50 ? COLOR_HIGH_PROGRESS : COLOR_LOW_PROGRESS);
    }

    private JPanel createCategoryCard(String fallbackIcon, String imageName, String title, String subTitle, String countText,
                                      JLabel percentLabel, ActionListener listener) {
        JPanel card = new JPanel(new BorderLayout(15, 10)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
                g2.setColor(Color.DARK_GRAY);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(22, 30, 22, 30));

        JPanel leftBox = new JPanel();
        leftBox.setLayout(new BoxLayout(leftBox, BoxLayout.Y_AXIS));
        leftBox.setOpaque(false);

        JPanel titleRow = new JPanel();
        titleRow.setLayout(new BoxLayout(titleRow, BoxLayout.X_AXIS));
        titleRow.setOpaque(false);
        titleRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel iconLabel = new JLabel();
        ImageIcon loadedIcon = UIComponents.loadIcon(imageName, 38);
        if (loadedIcon != null) {
            iconLabel.setIcon(loadedIcon);
        } else {
            iconLabel.setText(fallbackIcon);
            iconLabel.setFont(FONT_ICON_FALLBACK);
        }
        iconLabel.setAlignmentY(Component.CENTER_ALIGNMENT);

        JLabel titleTextLabel = new JLabel(title);
        titleTextLabel.setFont(FONT_CARD_TITLE);
        titleTextLabel.setAlignmentY(Component.CENTER_ALIGNMENT);

        titleRow.add(iconLabel);
        titleRow.add(Box.createHorizontalStrut(10));
        titleRow.add(titleTextLabel);

        JLabel subTitleLabel = new JLabel(subTitle);
        subTitleLabel.setFont(FONT_SUBTITLE);
        subTitleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel countLabel = new JLabel(countText);
        countLabel.setFont(FONT_COUNT);
        countLabel.setForeground(COLOR_COUNT_TEXT);
        countLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        leftBox.add(titleRow);
        leftBox.add(Box.createVerticalStrut(10));
        leftBox.add(subTitleLabel);
        leftBox.add(Box.createVerticalStrut(6));
        leftBox.add(countLabel);

        JPanel leftWrapper = new JPanel(new GridBagLayout());
        leftWrapper.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.weightx = 1.0;
        gbc.anchor = GridBagConstraints.WEST;
        leftWrapper.add(leftBox, gbc);

        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setOpaque(false);
        rightPanel.add(percentLabel, BorderLayout.NORTH);

        JButton studyBtn = new JButton("학습하기") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UIComponents.COLOR_GRAY_BG);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                g2.setColor(Color.GRAY);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        studyBtn.setFont(FONT_PERCENT);
        studyBtn.setPreferredSize(new Dimension(145, 42));
        studyBtn.setContentAreaFilled(false);
        studyBtn.setBorderPainted(false);
        studyBtn.setFocusPainted(false);
        studyBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        studyBtn.addActionListener(listener);

        JPanel btnWrapper = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        btnWrapper.setOpaque(false);
        btnWrapper.add(studyBtn);
        rightPanel.add(btnWrapper, BorderLayout.SOUTH);

        card.add(leftWrapper, BorderLayout.CENTER);
        card.add(rightPanel, BorderLayout.EAST);

        return card;
    }
}
