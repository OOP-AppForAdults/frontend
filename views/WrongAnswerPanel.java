package views;
import components.QuizUI;
import controller.*;
import java.awt.*;
import java.util.*;
import java.util.List;
import javax.swing.*;

public class WrongAnswerPanel extends JPanel {

    private final GUIMain main;private QuizResult result;private List<Integer> wrong=new ArrayList<>();private int currentIndex;
    private final JPanel body=QuizUI.panel(new BorderLayout(0,12));
    private final JLabel progress=new JLabel();private final JProgressBar bar=new JProgressBar();
    private final JButton prev,next,retry;

    // 추가: 화면 구성
    public WrongAnswerPanel(GUIMain main){
        this.main=main;QuizUI.styleProgress(bar);setLayout(new BorderLayout());setBackground(Color.WHITE);
        add(QuizUI.createHeaderPanel("오답 확인",22,10,e->main.showResult(result)),BorderLayout.NORTH);
        body.setBorder(BorderFactory.createEmptyBorder(10,80,15,80));add(body,BorderLayout.CENTER);
        JPanel bottom=QuizUI.panel(new FlowLayout(FlowLayout.CENTER,12,20));
        prev=QuizUI.button("이전",QuizUI.COLOR_GRAY_BG,Color.BLACK,e->{currentIndex--;showQuestion();});
        next=QuizUI.button("다음",QuizUI.COLOR_GRAY_BG,Color.BLACK,e->{currentIndex++;showQuestion();});
        retry=QuizUI.button("오답 다시 풀기",QuizUI.COLOR_GRAY_BG,Color.BLACK,e->main.retryQuestions(result.wrongQuestions(),result.nickname));
        JButton back=QuizUI.button("결과로 돌아가기",QuizUI.PURPLE,Color.WHITE,e->main.showResult(result));
        for(JButton b:new JButton[]{prev,next,retry,back})bottom.add(b);add(bottom,BorderLayout.SOUTH);
    }

    // 추가: 결과 표시
    public void showResult(QuizResult r){result=r;wrong=r.wrongIndexes();currentIndex=0;showQuestion();}

    // 추가: 문제 표시
    private void showQuestion(){
        body.removeAll();prev.setEnabled(currentIndex>0);next.setEnabled(currentIndex<wrong.size()-1);retry.setEnabled(!wrong.isEmpty());
        if(wrong.isEmpty()){body.add(new JLabel("틀린 문제가 없습니다.",SwingConstants.CENTER));body.revalidate();body.repaint();return;}

        int index=wrong.get(currentIndex);QuizQuestion q=result.items.get(index);String mine=result.myAnswers.get(index);
        JPanel top=QuizUI.panel(new BorderLayout(0,10));JPanel progressRow=QuizUI.panel(new BorderLayout(20,0));
        progress.setText((currentIndex+1)+" / "+wrong.size());progress.setForeground(QuizUI.COLOR_BLUE_TEXT);bar.setMaximum(wrong.size());bar.setValue(currentIndex+1);bar.setForeground(QuizUI.COLOR_BLUE_TEXT);
        progressRow.add(progress,BorderLayout.WEST);progressRow.add(bar,BorderLayout.CENTER);top.add(progressRow,BorderLayout.NORTH);
        JTextArea heading=QuizUI.text(q.category+" · "+q.typeName()+"\nQ"+(index+1)+". "+q.text,18,true);top.add(heading,BorderLayout.CENTER);body.add(top,BorderLayout.NORTH);
        JPanel choices=QuizUI.panel(new GridLayout(q.options.length,1,0,7));
        for(int i=0;i<q.options.length;i++){

            String option=q.options[i];boolean correct=option.equals(q.answer),chosen=option.equals(mine);
            JPanel row=QuizUI.roundPanel(correct?new Color(235,247,255):chosen?new Color(255,238,239):new Color(242,242,242),Color.WHITE);row.setLayout(new BorderLayout());row.setBorder(BorderFactory.createEmptyBorder(5,12,5,12));
            JTextArea text=QuizUI.text((i+1)+". "+option,15,false);text.setForeground(correct?QuizUI.COLOR_BLUE_TEXT:chosen?QuizUI.RED:Color.BLACK);row.add(text,BorderLayout.CENTER);
            JLabel label=new JLabel(correct?"정답":chosen?"내가 고른 답":"");label.setForeground(text.getForeground());row.add(label,BorderLayout.EAST);choices.add(row);
        }
        body.add(choices,BorderLayout.CENTER);
        JPanel explanation=QuizUI.roundPanel(QuizUI.COLOR_GRAY_BG,Color.WHITE);explanation.setLayout(new BorderLayout());
        JTextArea text=QuizUI.text("해설\n"+q.explanation+(mine.startsWith("미응답")?"\n내 답: "+mine:""),14,false);text.setRows(3);explanation.add(text);body.add(explanation,BorderLayout.SOUTH);body.revalidate();body.repaint();
    }
}
