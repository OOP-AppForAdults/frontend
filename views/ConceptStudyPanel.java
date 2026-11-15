package views;

import components.UIComponents;
import controller.GUIMain;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.ScrollPaneConstants;

public class ConceptStudyPanel extends JPanel {

    private static final Font FONT_BADGE = new Font("맑은 고딕", Font.BOLD, 14);
    private static final Font FONT_CARD_TITLE = new Font("맑은 고딕", Font.BOLD, 19);
    private static final Font FONT_CARD_DESC = new Font("맑은 고딕", Font.PLAIN, 14);

    public ConceptStudyPanel(GUIMain main, String categoryTitle, String itemPrefix, String[] titles, String[] contents) {
        setLayout(new BorderLayout(15, 15));
        setBackground(Color.WHITE);

        add(UIComponents.createHeaderPanel(categoryTitle, 25, 5,
                e -> main.showCard(GUIMain.CATEGORY_PANEL)), BorderLayout.NORTH);

        JPanel listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        listPanel.setBackground(Color.WHITE);
        listPanel.setBorder(BorderFactory.createEmptyBorder(10, 40, 20, 25));

        int itemCount = (titles != null && contents != null) ? Math.min(titles.length, contents.length) : 0;
        for (int i = 0; i < itemCount; i++) {
            JPanel itemCard = createConceptCard(itemPrefix + " " + (i + 1), titles[i], contents[i]);
            listPanel.add(itemCard);
            if (i < itemCount - 1) {
                listPanel.add(Box.createVerticalStrut(25));
            }
        }
        listPanel.add(Box.createVerticalStrut(20));

        JScrollPane scrollPane = new JScrollPane(listPanel);
        scrollPane.setBackground(Color.WHITE);
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(0, 20, 30, 45));
        scrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getVerticalScrollBar().setUnitIncrement(20);
        scrollPane.getVerticalScrollBar().setPreferredSize(new Dimension(10, 0));
        scrollPane.getVerticalScrollBar().setOpaque(false);
        scrollPane.getVerticalScrollBar().setUI(UIComponents.createRoundedScrollBarUI());

        add(scrollPane, BorderLayout.CENTER);
    }

    private JPanel createConceptCard(String badgeText, String title, String content) {
        JPanel card = new JPanel(new BorderLayout(20, 10)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UIComponents.COLOR_GRAY_BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 25, 25);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        card.setOpaque(false);
        card.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.setBorder(BorderFactory.createEmptyBorder(20, 25, 25, 25));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 240));

        JLabel badgeLabel = new JLabel(badgeText);
        badgeLabel.setFont(FONT_BADGE);
        card.add(badgeLabel, BorderLayout.NORTH);

        JPanel whiteImageBox = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        whiteImageBox.setOpaque(false);
        whiteImageBox.setPreferredSize(new Dimension(150, 130));
        card.add(whiteImageBox, BorderLayout.WEST);

        JPanel textPanel = new JPanel(new BorderLayout(0, 10));
        textPanel.setOpaque(false);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(FONT_CARD_TITLE);

        JTextArea descArea = new JTextArea(content);
        descArea.setFont(FONT_CARD_DESC);
        descArea.setEditable(false);
        descArea.setFocusable(false);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setOpaque(false);
        descArea.setCaretPosition(0);

        textPanel.add(titleLabel, BorderLayout.NORTH);
        textPanel.add(descArea, BorderLayout.CENTER);
        card.add(textPanel, BorderLayout.CENTER);

        return card;
    }
}
