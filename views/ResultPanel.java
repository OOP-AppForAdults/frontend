package views;
import components.QuizUI;
import controller.*;
import java.awt.*;
import javax.swing.*;

public class ResultPanel extends JPanel {

    private final GUIMain main;
    private QuizResult result;
    private final JLabel score=new JLabel("",SwingConstants.CENTER),name=new JLabel("",SwingConstants.CENTER),message=new JLabel("",SwingConstants.CENTER);
    private final JButton save,review;

    // 추가: 화면 구성
    public ResultPanel(GUIMain main){
        this.main=main;setLayout(new BorderLayout());setBackground(Color.WHITE);
        add(QuizUI.createHeaderPanel("퀴즈 결과",22,10,e->main.showCard(GUIMain.HOME_PANEL)),BorderLayout.NORTH);
        JPanel center=QuizUI.panel(new GridLayout(3,1,0,15));center.setBorder(BorderFactory.createEmptyBorder(35,45,45,45));
        name.setFont(QuizUI.FONT_CELL);score.setFont(new Font("맑은 고딕",Font.BOLD,42));message.setFont(new Font("맑은 고딕",Font.BOLD,18));
        center.add(name);center.add(score);center.add(message);add(center,BorderLayout.CENTER);
        JPanel bottom=QuizUI.panel(new FlowLayout(FlowLayout.CENTER,22,35));

        review=QuizUI.button("오답 확인",QuizUI.RED,Color.WHITE,e->main.showWrongAnswers(result));
        JButton retry=QuizUI.button("다시 풀기",new Color(239,239,255),QuizUI.PURPLE,e->main.retryQuestions(result.items,result.nickname));

        save=QuizUI.button("결과 저장",QuizUI.PURPLE,Color.WHITE,e->{main.saveAttempt(result);showResult(result);});
        JButton rank=QuizUI.button("등수 확인",new Color(237,255,240),QuizUI.GREEN,e->main.showCard(GUIMain.RANK_PANEL));
        for(JButton b:new JButton[]{review,retry,save,rank})bottom.add(b);add(bottom,BorderLayout.SOUTH);
    }

    // 추가: 결과 표시
    public void showResult(QuizResult r){
        result=r;name.setText(r.nickname+" · "+r.category+" · "+r.date);
        score.setText("<html><font color='#0088ff'>"+r.getScore()+"</font> / 100점</html>");
        message.setText(r.wrongIndexes().isEmpty()?"모든 문제를 맞혔어요!":"틀린 문항의 핵심 해설을 확인하고 다시 도전해보세요!");
        review.setEnabled(!r.wrongIndexes().isEmpty());save.setEnabled(!r.saved);save.setText(r.saved?"저장 완료":"결과 저장");
    }
}
