package views;

import components.QuizUI;
import controller.GUIMain;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class QuizSelectPanel extends JPanel implements ActionListener {

    private final GUIMain main;
    private final JComboBox<String> categoryBox =
            new JComboBox<>(new String[]{"기초예절", "사회상식"});
    private final JButton multipleButton = QuizUI.createRoundedButton(
            "사지선다 퀴즈", Color.WHITE, Color.BLACK, 310, 250, 20);
    private final JButton oxButton = QuizUI.createRoundedButton(
            "O / X 퀴즈", Color.WHITE, Color.BLACK, 310, 250, 20);

    // 추가: 화면 구성
    public QuizSelectPanel(GUIMain main) {
        this.main = main;
        setLayout(new BorderLayout(20, 20));
        setBackground(Color.WHITE);
        add(QuizUI.createHeaderPanel("퀴즈 시작", 25, 15,
                e -> main.showCard(GUIMain.NICKNAME_PANEL)), BorderLayout.NORTH);
        setupMainPanel();
    }

    // 추가: 본문 구성
    private void setupMainPanel() {
        JPanel center = new JPanel(new BorderLayout(20, 30));
        center.setOpaque(false);
        center.setBorder(BorderFactory.createEmptyBorder(15, 65, 70, 65));
        JPanel filter = new JPanel();
        filter.setOpaque(false);
        filter.add(new JLabel("문제를 풀어볼 방식을 선택하세요     카테고리"));
        categoryBox.setFont(QuizUI.FONT_STAT_TITLE);
        filter.add(categoryBox);
        center.add(filter, BorderLayout.NORTH);

        JPanel buttons = new JPanel(new GridLayout(1, 2, 25, 0));
        buttons.setOpaque(false);
        multipleButton.setText("<html>1. ──────<br>2. ──────<br>3. ──────<br>4. ──────<hr><b>4지선다 퀴즈</b><br><font size='4'>보기 중 정답 하나를 선택하세요.</font></html>");
        oxButton.setText("<html><font color='#00cc22' size='7'>O</font> | <font color='#ff4444' size='7'>X</font><hr><b>O/X 분류 퀴즈</b><br><font size='4'>문제 카드를 O 또는 X로 끌어 놓으세요.</font></html>");
        for(JButton b:new JButton[]{multipleButton,oxButton}){b.setBorderPainted(true);b.setBorder(new javax.swing.border.AbstractBorder(){

            // 추가: 테두리 그리기
            public void paintBorder(Component c,Graphics g,int x,int y,int width,int height){Graphics2D g2=(Graphics2D)g.create();g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);g2.setColor(Color.GRAY);g2.drawRoundRect(x,y,width-1,height-1,26,26);g2.dispose();}

            // 추가: 테두리 여백
            public Insets getBorderInsets(Component c){return new Insets(20,20,20,20);}
        });}
        multipleButton.addActionListener(this);
        oxButton.addActionListener(this);
        buttons.add(multipleButton);
        buttons.add(oxButton);
        center.add(buttons, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);
    }

    @Override

    // 추가: 클릭 처리
    public void actionPerformed(ActionEvent e) {
        String category = (String) categoryBox.getSelectedItem();
        if (e.getSource() == multipleButton) main.startQuiz("퀴즈", category);
        else if (e.getSource() == oxButton) main.startQuiz("카드", category);
    }
}
