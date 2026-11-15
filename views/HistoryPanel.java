package views;

import components.UIComponents;
import controller.DataMgr;
// 추가
import controller.GUIMain;
import controller.QuizResult;
import java.util.List;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.SwingConstants;

public class HistoryPanel extends JPanel {

    private static final int ITEMS_PER_PAGE = 4;

    // 추가
    private final GUIMain main;

    // 추가
    private final JButton nicknameFilterBtn;
    private String selectedNickname;
    private String lastSessionNickname;
    private static final Color COLOR_RANK_BTN = new Color(0, 230, 0);
    private static final Color COLOR_EXPORT_BTN = new Color(68, 76, 255);

    private final JLabel totalCountValueLabel;
    private final JLabel avgScoreValueLabel;
    private final JLabel maxScoreValueLabel;

    private final JButton categoryFilterBtn;
    private final JButton typeFilterBtn;
    private String selectedCategory = "전체 카테고리";
    private String selectedType = "전체 유형";

    private final JPanel rowsContainer;
    private final JButton prevPageBtn;
    private final JLabel pageNumLabel;
    private final JButton nextPageBtn;

    private int currentPage = 1;
    private int totalPages = 1;

    // 수정
    private final ArrayList<QuizResult> filteredList = new ArrayList<>();

    public HistoryPanel(GUIMain main) {
        // 추가
        this.main = main;
        selectedNickname = sessionNickname();
        lastSessionNickname = selectedNickname;
        setLayout(new BorderLayout(0, 12));
        setBackground(Color.WHITE);

        add(UIComponents.createHeaderPanel("학습 기록", 20, 5,
                e -> main.showCard(GUIMain.HOME_PANEL)), BorderLayout.NORTH);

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

        statsPanel.add(UIComponents.createStatCard("완료한 퀴즈", totalCountValueLabel));
        statsPanel.add(UIComponents.createStatCard("평균 점수", avgScoreValueLabel));
        statsPanel.add(UIComponents.createStatCard("최고 점수", maxScoreValueLabel));

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        filterPanel.setOpaque(false);

        categoryFilterBtn = UIComponents.createRoundedButton("전체 카테고리", UIComponents.COLOR_GRAY_BG, Color.BLACK, 145, 36, 14);
        typeFilterBtn = UIComponents.createRoundedButton("전체 유형", UIComponents.COLOR_GRAY_BG, Color.BLACK, 120, 36, 14);

        setupCategoryPopup();
        setupTypePopup();

        filterPanel.add(categoryFilterBtn);
        JPanel gap = new JPanel();
        gap.setOpaque(false);
        gap.setPreferredSize(new Dimension(12, 1));
        filterPanel.add(gap);
        filterPanel.add(typeFilterBtn);

        topControlPanel.add(statsPanel, BorderLayout.NORTH);

        // 추가
        nicknameFilterBtn = UIComponents.createRoundedButton(selectedNickname, UIComponents.COLOR_GRAY_BG, Color.BLACK, 145, 36, 14);
        nicknameFilterBtn.setToolTipText("학습 기록을 조회할 닉네임 선택");
        nicknameFilterBtn.addActionListener(e -> showNicknamePopup());
        JPanel filtersRow = new JPanel(new BorderLayout());
        filtersRow.setOpaque(false);
        filtersRow.add(filterPanel, BorderLayout.WEST);
        filtersRow.add(nicknameFilterBtn, BorderLayout.EAST);
        // 수정
        topControlPanel.add(filtersRow, BorderLayout.SOUTH);
        centerPanel.add(topControlPanel, BorderLayout.NORTH);

        JPanel tableWrapper = new JPanel(new BorderLayout());
        tableWrapper.setOpaque(false);

        JPanel tableBox = new JPanel(new BorderLayout());
        tableBox.setBackground(Color.WHITE);
        tableBox.setBorder(BorderFactory.createLineBorder(UIComponents.COLOR_TABLE_BORDER, 1));

        JPanel tableHeader = new JPanel(new GridLayout(1, 5));
        tableHeader.setBackground(UIComponents.COLOR_GRAY_BG);
        tableHeader.setPreferredSize(new Dimension(0, 40));
        String[] headers = { "날짜", "카테고리", "유형", "점수", "상세" };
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
        backBtn.addActionListener(e -> main.showCard(GUIMain.HOME_PANEL));

        JPanel rightBtnGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        rightBtnGroup.setOpaque(false);

        JButton rankBtn = UIComponents.createRoundedButton("퀴즈 등수 확인", COLOR_RANK_BTN, Color.WHITE, 165, 42, 15);
        rankBtn.addActionListener(e -> main.showCard(GUIMain.RANK_PANEL));

        JButton exportBtn = UIComponents.createRoundedButton("기록 내보내기", COLOR_EXPORT_BTN, Color.WHITE, 165, 42, 15);
        exportBtn.addActionListener(e -> exportHistoryToTxt());

        rightBtnGroup.add(rankBtn);
        rightBtnGroup.add(exportBtn);

        bottomPanel.add(backBtn, BorderLayout.WEST);
        bottomPanel.add(rightBtnGroup, BorderLayout.EAST);
        add(bottomPanel, BorderLayout.SOUTH);

        refreshData();
    }

    private void setupCategoryPopup() {
        JPopupMenu categoryMenu = new JPopupMenu();
        // 추가
        String[] categories = { "전체 카테고리", "기초예절", "사회상식", "맞춤법", "사회역사", "혼합" };
        for (String cat : categories) {
            JMenuItem item = new JMenuItem(cat);
            item.setFont(UIComponents.FONT_POPUP);
            item.addActionListener(e -> {
                selectedCategory = cat;
                categoryFilterBtn.setText(cat);
                currentPage = 1;
                refreshData();
            });
            categoryMenu.add(item);
        }
        categoryFilterBtn.addActionListener(e -> categoryMenu.show(categoryFilterBtn, 0, categoryFilterBtn.getHeight()));
    }

    private void setupTypePopup() {
        JPopupMenu typeMenu = new JPopupMenu();
        // 수정
        String[] types = { "전체 유형", "사지선다", "O/X", "혼합" };
        for (String t : types) {
            JMenuItem item = new JMenuItem(t);
            item.setFont(UIComponents.FONT_POPUP);
            item.addActionListener(e -> {
                selectedType = t;
                typeFilterBtn.setText(t);
                currentPage = 1;
                refreshData();
            });
            typeMenu.add(item);
        }
        typeFilterBtn.addActionListener(e -> typeMenu.show(typeFilterBtn, 0, typeFilterBtn.getHeight()));
    }

    // 추가
    private String sessionNickname() {
        return GUIMain.engine == null ? "익명" : GUIMain.engine.currentNickname;
    }

    // 추가
    private List<QuizResult> records() {
        return main == null ? Collections.emptyList() : main.attempts();
    }

    // 추가
    private void showNicknamePopup() {
        JPopupMenu menu = new JPopupMenu();
        Set<String> names = new LinkedHashSet<>();
        names.add(sessionNickname());
        for (QuizResult result : records()) names.add(result.nickname);
        for (String nickname : names) {
            JMenuItem item = new JMenuItem(nickname);
            item.setFont(UIComponents.FONT_POPUP);
            item.addActionListener(e -> {
                selectedNickname = nickname;
                currentPage = 1;
                refreshData();
            });
            menu.add(item);
        }
        menu.show(nicknameFilterBtn, 0, nicknameFilterBtn.getHeight());
    }

    // 추가
    private static String typeLabel(String type) {
        if ("퀴즈".equals(type)) return "사지선다";
        if ("카드".equals(type)) return "O/X";
        return type;
    }

    public void refreshData() {

        // 수정
        if (!sessionNickname().equals(lastSessionNickname)) {
            selectedNickname = sessionNickname();
            // 추가
            lastSessionNickname = selectedNickname;
            currentPage = 1;
        }
        nicknameFilterBtn.setText(selectedNickname);
        nicknameFilterBtn.setToolTipText("조회 닉네임: " + selectedNickname);
        applyRecords(records());
    }

    // 추가
    private void applyRecords(List<QuizResult> records) {
        filteredList.clear();
        // 수정
        ArrayList<QuizResult> newestFirst = new ArrayList<>(records);
        // 추가
        Collections.reverse(newestFirst);
        int sumScore = 0;
        int maxScore = 0;
        // 수정
        for (QuizResult row : newestFirst) {
            // 수정
            boolean nicknameMatch = row.nickname.equals(selectedNickname);
            boolean catMatch = "전체 카테고리".equals(selectedCategory)
                    // 추가
                    || DataMgr.isSameCategory(row.category, selectedCategory);
            boolean typeMatch = "전체 유형".equals(selectedType)
                    // 수정
                    || typeLabel(row.type).equals(selectedType);
            // 추가
            if (nicknameMatch && catMatch && typeMatch) {
                filteredList.add(row);
                // 수정
                sumScore += row.getScore();
                // 수정
                maxScore = Math.max(maxScore, row.getScore());
            }
        }
        int count = filteredList.size();
        totalCountValueLabel.setText(count + "회");
        // 수정
        avgScoreValueLabel.setText((count == 0 ? 0 : Math.round((float) sumScore / count)) + "점");
        maxScoreValueLabel.setText(maxScore + "점");
        totalPages = Math.max(1, (int) Math.ceil((double) count / ITEMS_PER_PAGE));
        // 수정
        currentPage = Math.min(currentPage, totalPages);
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

            if (dataIndex < filteredList.size()) {
                // 수정
                QuizResult row = filteredList.get(dataIndex);
                // 수정
                String date = row.date.length() >= 10 ? row.date.substring(0, 10).replace('-', '.') : row.date;
                // 수정
                String category = DataMgr.normalizeCategory(row.category);
                // 수정
                String type = typeLabel(row.type);
                // 수정
                String score = row.getScore() + "점";

                rowPanel.add(UIComponents.createCellLabel(date, Color.BLACK));
                rowPanel.add(UIComponents.createCellLabel(category, Color.BLACK));
                rowPanel.add(UIComponents.createCellLabel(type, Color.BLACK));
                rowPanel.add(UIComponents.createCellLabel(score, UIComponents.COLOR_BLUE_TEXT));

                JPanel btnCell = new JPanel(new GridBagLayout());
                btnCell.setOpaque(false);
                JButton detailBtn = UIComponents.createRoundedButton("결과 보기", UIComponents.COLOR_GRAY_BG, Color.BLACK, 90, 28, 12);

                // 추가
                detailBtn.addActionListener(e -> main.showResult(row));
                detailBtn.setToolTipText(row.nickname + " · " + row.date);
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

    // 수정
    private String exportText() {
        // 수정
        StringBuilder text = new StringBuilder();
        // 수정
        text.append("학습 기록\n닉네임: ").append(selectedNickname)
            // 수정
            .append("\n카테고리: ").append(selectedCategory)
            // 수정
            .append("\n유형: ").append(selectedType).append("\n\n");
        for (QuizResult row : filteredList) {
            text.append(row.date).append(" | ").append(row.nickname).append(" | ")
                .append(row.category).append(" | ").append(typeLabel(row.type))
                .append(" | ").append(row.getScore()).append("점\n");
            for (int i = 0; i < row.items.size(); i++) {
                text.append("  Q").append(i + 1).append(". ").append(row.questions.get(i))
                    .append("\n  내 답: ").append(row.myAnswers.get(i))
                    .append("\n  정답: ").append(row.correctAnswers.get(i)).append("\n");
            }
            // 수정
            text.append("\n");
        }
        // 수정
        return text.toString();
    }

    private void exportHistoryToTxt() {
        // 추가
        if (filteredList.isEmpty()) {
            JOptionPane.showMessageDialog(this, "내보낼 학습 기록이 없습니다.");
            return;
        }
        JFileChooser chooser = new JFileChooser(new File(DataMgr.DATA_DIR));
        // 수정
        chooser.setDialogTitle("현재 조회 중인 학습 기록 내보내기");
        // 수정
        chooser.setSelectedFile(new File(DataMgr.DATA_DIR, "learning_history.txt"));
        // 수정
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File file = chooser.getSelectedFile();
        // 추가
        if (!file.getName().toLowerCase(java.util.Locale.ROOT).endsWith(".txt")) {
            file = new File(file.getParentFile(), file.getName() + ".txt");
        }
        // 추가
        if (file.exists() && JOptionPane.showConfirmDialog(this,
                "같은 이름의 파일이 있습니다. 덮어쓸까요?", "내보내기", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(
                new FileOutputStream(file), StandardCharsets.UTF_8))) {
            // 수정
            writer.write(exportText());
        } catch (Exception ex) {
            // 수정
            JOptionPane.showMessageDialog(this, "내보내기에 실패했습니다: " + ex.getMessage());
            return;
        }
        // 수정
        JOptionPane.showMessageDialog(this, "학습 기록을 내보냈습니다.\n" + file.getAbsolutePath());
    }
}
