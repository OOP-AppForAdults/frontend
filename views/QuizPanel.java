package views;
import components.QuizUI;
import controller.*;
import java.awt.*;
import java.util.*;
import java.util.List;
import javax.swing.*;

public class QuizPanel extends JPanel {

    private final GUIMain main;
    private List<QuizQuestion> questions=new ArrayList<>();
    private String nickname;
    private int currentIndex;
    private int[] selected;
    private final JLabel progressLabel=new JLabel();
    private final JProgressBar progressBar=new JProgressBar();
    private final JTextArea questionArea=QuizUI.text("",20,true);
    private final JRadioButton[] optionButtons=new JRadioButton[4];
    private final ButtonGroup group=new ButtonGroup();
    private final JButton prevButton,nextButton;

    // 추가: 화면 구성
    public QuizPanel(GUIMain main){
        this.main=main;QuizUI.styleProgress(progressBar);setLayout(new BorderLayout(0,25));setBackground(Color.WHITE);
        JPanel top=QuizUI.panel(new BorderLayout(0,25));
        top.add(QuizUI.createHeaderPanel("4지선다 퀴즈",22,10,e->leaveQuiz()),BorderLayout.NORTH);
        JPanel progress=QuizUI.panel(new BorderLayout(25,0));progress.setBorder(BorderFactory.createEmptyBorder(0,90,0,90));
        progressLabel.setForeground(QuizUI.COLOR_BLUE_TEXT);progressBar.setForeground(QuizUI.COLOR_BLUE_TEXT);progressBar.setPreferredSize(new Dimension(200,8));
        progress.add(progressLabel,BorderLayout.WEST);progress.add(progressBar,BorderLayout.CENTER);top.add(progress,BorderLayout.SOUTH);add(top,BorderLayout.NORTH);
        setupQuestionPanel();
        JPanel bottom=QuizUI.panel(new BorderLayout());bottom.setBorder(BorderFactory.createEmptyBorder(0,65,28,65));
        prevButton=QuizUI.button("이전",QuizUI.COLOR_GRAY_BG,Color.BLACK,e->{rememberAnswer();if(currentIndex>0){currentIndex--;showQuestion();}});
        nextButton=QuizUI.button("다음",QuizUI.COLOR_GRAY_BG,Color.BLACK,e->nextQuestion());
        bottom.add(prevButton,BorderLayout.WEST);bottom.add(nextButton,BorderLayout.EAST);add(bottom,BorderLayout.SOUTH);
    }

    // 추가: 문제 영역
    private void setupQuestionPanel(){
        JPanel content=QuizUI.panel(new BorderLayout(0,20));content.setBorder(BorderFactory.createEmptyBorder(25,85,25,85));
        questionArea.setRows(3);content.add(questionArea,BorderLayout.NORTH);
        JPanel options=QuizUI.panel(new GridLayout(4,1,0,8));

        for(int i=0;i<4;i++){optionButtons[i]=new JRadioButton();optionButtons[i].setOpaque(false);optionButtons[i].setFont(new Font("맑은 고딕",Font.PLAIN,17));group.add(optionButtons[i]);options.add(optionButtons[i]);}
        content.add(options,BorderLayout.CENTER);add(content,BorderLayout.CENTER);
    }

    // 추가: 퀴즈 시작
    public boolean startQuiz(String category){return startQuiz(QuizQuestion.load(GUIMain.engine,"퀴즈",category),GUIMain.engine.currentNickname);}

    // 추가: 퀴즈 시작
    public boolean startQuiz(List<QuizQuestion> source,String nickname){
        if(source.isEmpty())return false;questions=new ArrayList<>(source);this.nickname=nickname;currentIndex=0;selected=new int[source.size()];Arrays.fill(selected,-1);showQuestion();return true;
    }

    // 추가: 문제 표시
    private void showQuestion(){
        QuizQuestion q=questions.get(currentIndex);questionArea.setText("Q"+(currentIndex+1)+". "+q.text);
        progressLabel.setText((currentIndex+1)+" / "+questions.size());progressBar.setMaximum(questions.size());progressBar.setValue(currentIndex+1);group.clearSelection();
        for(int i=0;i<4;i++){optionButtons[i].setText("<html>"+(i+1)+". "+QuizUI.html(q.options[i])+"</html>");optionButtons[i].setSelected(selected[currentIndex]==i);}
        prevButton.setEnabled(currentIndex>0);nextButton.setEnabled(true);nextButton.setText(currentIndex==questions.size()-1?"결과 확인":"다음");
    }

    // 추가: 선택 기억
    private void rememberAnswer(){for(int i=0;i<4;i++)if(optionButtons[i].isSelected())selected[currentIndex]=i;}

    // 추가: 다음 문제
    private void nextQuestion(){
        rememberAnswer();if(selected[currentIndex]<0){JOptionPane.showMessageDialog(this,"답을 선택해주세요.");return;}
        if(currentIndex<questions.size()-1){currentIndex++;showQuestion();return;}

        QuizResult result=new QuizResult(nickname,questions.get(0).category,"퀴즈");
        for(int i=0;i<questions.size();i++){QuizQuestion q=questions.get(i);result.addAnswer(q,selected[i]<0?"미응답":q.options[selected[i]]);}
        nextButton.setEnabled(false);main.finishQuiz(result);
    }

    // 추가: 퀴즈 종료
    private void leaveQuiz(){if(JOptionPane.showConfirmDialog(this,"퀴즈를 나갈까요? 진행 중인 응답은 저장되지 않습니다.","나가기",JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION)main.showCard(GUIMain.QUIZ_SELECT_PANEL);}
}
