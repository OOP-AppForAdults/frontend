package views;

import components.UIComponents;
import controller.DataMgr;
// 추가
import controller.GUIMain;

// 추가
import controller.HistoryBridge;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.SwingConstants;

public class RankPanel extends JPanel {

    // 추가
    private final GUIMain main;

    // 추가
    private static final int ITEMS_PER_PAGE = 4;

    private final JLabel totalCountValueLabel;
    private final JLabel avgScoreValueLabel;
    private final JLabel maxScoreValueLabel;

    private final JButton categoryFilterBtn;
    private final JButton typeFilterBtn;
    private String selectedCategory = "기초예절";
    private String selectedType = "카드";

    private final JPanel rowsContainer;
    private final JButton prevPageBtn;
    private final JLabel pageNumLabel;
    private final JButton nextPageBtn;

    private int currentPage = 1;
    private int totalPages = 1;
    private final ArrayList<String[]> rankedList = new ArrayList<>();

    public RankPanel(GUIMain main) {

        // 추가
        this.main = main;
        setLayout(new BorderLayout(0, 12));
        setBackground(Color.WHITE);

        add(UIComponents.createHeaderPanel("퀴즈 점수 등수", 20, 5,
                e -> main.showCard(GUIMain.HISTORY_PANEL)), BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new BorderLayout(0, 12));
        centerPanel.setOpaque(false);
        centerPanel.setBorder(BorderFactory.createEmptyBorder(0, 55, 0, 55));

        JPanel topControlPanel = new JPanel(new BorderLayout(0, 14));
        topControlPanel.setOpaque(false);

        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 20, 0));
        statsPanel.setOpaque(false);
        statsPanel.setPreferredSize(new Dimension(0, 92));

        totalCountValueLabel = new JLabel("0회", SwingConstants.CENTER);
        avgScoreValueLabel = new JLabel("0점", SwingConstants.CENTER);
        maxScoreValueLabel = new JLabel("0점", SwingConstants.CENTER);

        statsPanel.add(UIComponents.createStatCard("전체 도전 횟수", totalCountValueLabel));
        statsPanel.add(UIComponents.createStatCard("평균 점수", avgScoreValueLabel));
        statsPanel.add(UIComponents.createStatCard("최고 점수", maxScoreValueLabel));

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        filterPanel.setOpaque(false);

        categoryFilterBtn = UIComponents.createRoundedButton("카테고리: " + selectedCategory, UIComponents.COLOR_GRAY_BG, Color.BLACK, 165, 36, 14);
        typeFilterBtn = UIComponents.createRoundedButton("유형: " + selectedType, UIComponents.COLOR_GRAY_BG, Color.BLACK, 130, 36, 14);

        setupCategoryPopup();
        setupTypePopup();

        filterPanel.add(categoryFilterBtn);
        JPanel gap = new JPanel();
        gap.setOpaque(false);
        gap.setPreferredSize(new Dimension(12, 1));
        filterPanel.add(gap);
        filterPanel.add(typeFilterBtn);

        topControlPanel.add(statsPanel, BorderLayout.NORTH);
        topControlPanel.add(filterPanel, BorderLayout.SOUTH);
        centerPanel.add(topControlPanel, BorderLayout.NORTH);

        JPanel tableWrapper = new JPanel(new BorderLayout());
        tableWrapper.setOpaque(false);

        JPanel tableBox = new JPanel(new BorderLayout());
        tableBox.setBackground(Color.WHITE);
        tableBox.setBorder(BorderFactory.createLineBorder(UIComponents.COLOR_TABLE_BORDER, 1));

        JPanel tableHeader = new JPanel(new GridLayout(1, 5));
        tableHeader.setBackground(UIComponents.COLOR_GRAY_BG);
        tableHeader.setPreferredSize(new Dimension(0, 40));
        String[] headers = { "닉네임", "카테고리", "유형", "점수", "상세" };
        for (String h : headers) {
            JLabel lbl = new JLabel(h, SwingConstants.CENTER);
            lbl.setFont(UIComponents.FONT_TABLE_HEADER);
            tableHeader.add(lbl);
        }

        rowsContainer = new JPanel(new GridLayout(ITEMS_PER_PAGE, 1));
        rowsContainer.setBackground(Color.WHITE);

        tableBox.add(tableHeader, BorderLayout.NORTH);
        tableBox.add(rowsContainer, BorderLayout.CENTER);
        tableWrapper.add(tableBox, BorderLayout.CENTER);

        JPanel pagePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 6));
        pagePanel.setOpaque(false);

        prevPageBtn = new JButton("<");
        prevPageBtn.setFont(UIComponents.FONT_TABLE_HEADER);
        prevPageBtn.setContentAreaFilled(false);
        prevPageBtn.setBorderPainted(false);
        prevPageBtn.setFocusPainted(false);
        prevPageBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        prevPageBtn.addActionListener(e -> {
            if (currentPage > 1) {
                currentPage--;
                updateTableAndPagination();
            }
        });

        pageNumLabel = new JLabel("1", SwingConstants.CENTER);
        pageNumLabel.setFont(UIComponents.FONT_STAT_TITLE);

        nextPageBtn = new JButton(">");
        nextPageBtn.setFont(UIComponents.FONT_TABLE_HEADER);
        nextPageBtn.setContentAreaFilled(false);
        nextPageBtn.setBorderPainted(false);
        nextPageBtn.setFocusPainted(false);
        nextPageBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        nextPageBtn.addActionListener(e -> {
            if (currentPage < totalPages) {
                currentPage++;
                updateTableAndPagination();
            }
        });

        pagePanel.add(prevPageBtn);
        pagePanel.add(pageNumLabel);
        pagePanel.add(nextPageBtn);

        tableWrapper.add(pagePanel, BorderLayout.SOUTH);
        centerPanel.add(tableWrapper, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setOpaque(false);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(0, 55, 25, 55));

        JButton backBtn = UIComponents.createRoundedButton("뒤로", UIComponents.COLOR_GRAY_BG, Color.BLACK, 90, 42, 15);
        backBtn.addActionListener(e -> main.showCard(GUIMain.HISTORY_PANEL));

        bottomPanel.add(backBtn, BorderLayout.WEST);
        add(bottomPanel, BorderLayout.SOUTH);

        refreshData();
    }

    private void setupCategoryPopup() {
        JPopupMenu categoryMenu = new JPopupMenu();
        String[] categories = { "기초예절", "사회상식" };
        for (String cat : categories) {
            JMenuItem item = new JMenuItem(cat);
            item.setFont(UIComponents.FONT_POPUP);
            item.addActionListener(e -> {
                selectedCategory = cat;
                categoryFilterBtn.setText("카테고리: " + cat);
                currentPage = 1;
                refreshData();
            });
            categoryMenu.add(item);
        }
        categoryFilterBtn.addActionListener(e -> categoryMenu.show(categoryFilterBtn, 0, categoryFilterBtn.getHeight()));
    }

    private void setupTypePopup() {
        JPopupMenu typeMenu = new JPopupMenu();
        String[] types = { "카드", "퀴즈" };
        for (String t : types) {
            JMenuItem item = new JMenuItem(t);
            item.setFont(UIComponents.FONT_POPUP);
            item.addActionListener(e -> {
                selectedType = t;
                typeFilterBtn.setText("유형: " + t);
                currentPage = 1;
                refreshData();
            });
            typeMenu.add(item);
        }
        typeFilterBtn.addActionListener(e -> typeMenu.show(typeFilterBtn, 0, typeFilterBtn.getHeight()));
    }

    public void refreshData() {
        rankedList.clear();

        // 추가
        ArrayList<String[]> allHistory = HistoryBridge.rows(main.attempts());

        int sumScore = 0;
        int maxScore = 0;

        for (String[] row : allHistory) {
            if (row == null || row.length < 5) continue;
            String category = row[2];
            String type = row[3];

            boolean catMatch = DataMgr.isSameCategory(category, selectedCategory);
            boolean typeMatch = DataMgr.isSameType(type, selectedType);

            if (catMatch && typeMatch) {
                rankedList.add(row);
                int score = DataMgr.parseScore(row[4]);
                sumScore += score;
                if (score > maxScore) {
                    maxScore = score;
                }
            }
        }

        rankedList.sort((a, b) -> {
            int scoreCompare = Integer.compare(DataMgr.parseScore(b[4]), DataMgr.parseScore(a[4]));
            if (scoreCompare != 0) return scoreCompare;
            return b[0].compareTo(a[0]);
        });

        int count = rankedList.size();
        int avgScore = count > 0 ? Math.round((float) sumScore / count) : 0;

        totalCountValueLabel.setText(count + "회");
        avgScoreValueLabel.setText(avgScore + "점");
        maxScoreValueLabel.setText(maxScore + "점");

        totalPages = Math.max(1, (int) Math.ceil((double) count / ITEMS_PER_PAGE));
        if (currentPage > totalPages) {
            currentPage = totalPages;
        }

        updateTableAndPagination();
    }

    private void updateTableAndPagination() {
        rowsContainer.removeAll();
        int startIndex = (currentPage - 1) * ITEMS_PER_PAGE;

        for (int i = 0; i < ITEMS_PER_PAGE; i++) {
            int dataIndex = startIndex + i;
            JPanel rowPanel = new JPanel(new GridLayout(1, 5));
            rowPanel.setBackground(Color.WHITE);
            if (i < ITEMS_PER_PAGE - 1) {
                rowPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UIComponents.COLOR_ROW_DIVIDER));
            }

            if (dataIndex < rankedList.size()) {
                String[] row = rankedList.get(dataIndex);
                String nickname = row[1];
                String category = DataMgr.normalizeCategory(row[2]);
                String type = DataMgr.normalizeGameType(row[3]);
                String score = row[4];

                rowPanel.add(UIComponents.createCellLabel(nickname, Color.BLACK));
                rowPanel.add(UIComponents.createCellLabel(category, Color.BLACK));
                rowPanel.add(UIComponents.createCellLabel(type, Color.BLACK));
                rowPanel.add(UIComponents.createCellLabel(score, UIComponents.COLOR_BLUE_TEXT));

                JPanel btnCell = new JPanel(new GridBagLayout());
                btnCell.setOpaque(false);
                JButton detailBtn = UIComponents.createRoundedButton("결과 보기", UIComponents.COLOR_GRAY_BG, Color.BLACK, 90, 28, 12);

                // 수정
                detailBtn.addActionListener(e -> main.showResult(HistoryBridge.find(main.attempts(), row[5])));
                btnCell.add(detailBtn);
                rowPanel.add(btnCell);
            } else {
                for (int c = 0; c < 5; c++) {
                    rowPanel.add(new JLabel(""));
                }
            }
            rowsContainer.add(rowPanel);
        }

        pageNumLabel.setText(String.valueOf(currentPage));
        prevPageBtn.setEnabled(currentPage > 1);
        nextPageBtn.setEnabled(currentPage < totalPages);

        rowsContainer.revalidate();
        rowsContainer.repaint();
    }
}
