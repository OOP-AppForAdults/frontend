package controller;

import java.awt.CardLayout;
import java.awt.Dimension;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import views.CategoryPanel;
import views.ConceptStudyPanel;
import views.HistoryPanel;
import views.HomePanel;
import views.NicknamePanel;
import views.RankPanel;
import views.WrongNotePanel;

// 추가
import views.QuizSelectPanel;
import views.QuizPanel;
import views.OxQuizPanel;
import views.ResultPanel;
import views.WrongAnswerPanel;
import javax.swing.JOptionPane;

public class GUIMain extends JFrame {

    // 추가
    public static final String OX_QUIZ_PANEL = "OX_QUIZ";
    public static final String WRONG_ANSWER_PANEL = "WRONG_ANSWER";

    private final CardLayout cardLayout;
    private final JPanel mainPanel;

    public static final String HOME_PANEL = "HOME";
    public static final String CATEGORY_PANEL = "CATEGORY";
    public static final String STUDY_MANNER_PANEL = "STUDY_MANNER";
    public static final String STUDY_SOCIETY_PANEL = "STUDY_SOCIETY";
    public static final String NICKNAME_PANEL = "NICKNAME";
    public static final String QUIZ_SELECT_PANEL = "QUIZ_SELECT";
    public static final String QUIZ_PANEL = "QUIZ";
    public static final String RESULT_PANEL = "RESULT";
    public static final String WRONG_NOTE_PANEL = "WRONG_NOTE";
    public static final String HISTORY_PANEL = "HISTORY";
    public static final String RANK_PANEL = "RANK";

    public static DataMgr engine;

    private final CategoryPanel categoryPanel;
    private final HistoryPanel historyPanel;
    private final RankPanel rankPanel;

    // 추가
    private final QuizPanel quizPanel;
    private final OxQuizPanel oxQuizPanel;
    private final ResultPanel resultPanel;
    private final WrongAnswerPanel wrongAnswerPanel;
    private final WrongNotePanel wrongNotePanel;

    // 추가
    private AttemptStore store;
    private String storeError;

    // 추가
    private final java.util.LinkedList<java.util.List<QuizQuestion>> retryGroups=new java.util.LinkedList<>();
    private QuizResult retryResult;
    private String retryNickname;

    public GUIMain(DataMgr en) {
        engine = (en != null) ? en : new DataMgr();

        // 추가
        try { store = new AttemptStore(java.nio.file.Paths.get("data", "quiz_attempts.properties")); }
        catch (java.io.IOException ex) { storeError = ex.getMessage(); }
        setTitle("성인을 위한 필수 상식 가이드");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setMinimumSize(new Dimension(850, 580));
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        categoryPanel = new CategoryPanel(this);
        historyPanel = new HistoryPanel(this);
        // 추가
        rankPanel = new RankPanel(this);

        // 추가
        quizPanel = new QuizPanel(this);
        oxQuizPanel = new OxQuizPanel(this);
        resultPanel = new ResultPanel(this);
        wrongAnswerPanel = new WrongAnswerPanel(this);

        mainPanel.add(new HomePanel(this), HOME_PANEL);
        mainPanel.add(categoryPanel, CATEGORY_PANEL);
        mainPanel.add(historyPanel, HISTORY_PANEL);
        mainPanel.add(rankPanel, RANK_PANEL);
        mainPanel.add(new ConceptStudyPanel(this, "기초예절", "예절", engine.getMannerTitles(), engine.getMannerContents()), STUDY_MANNER_PANEL);
        mainPanel.add(new ConceptStudyPanel(this, "사회상식", "개념", engine.getSocietyTitles(), engine.getSocietyContents()), STUDY_SOCIETY_PANEL);
        mainPanel.add(new NicknamePanel(this), NICKNAME_PANEL);

        // 추가
        wrongNotePanel = new WrongNotePanel(this);
        mainPanel.add(wrongNotePanel, WRONG_NOTE_PANEL);

        // 수정
        mainPanel.add(new QuizSelectPanel(this), QUIZ_SELECT_PANEL);
        mainPanel.add(quizPanel, QUIZ_PANEL);
        mainPanel.add(oxQuizPanel, OX_QUIZ_PANEL);
        mainPanel.add(resultPanel, RESULT_PANEL);
        mainPanel.add(wrongAnswerPanel, WRONG_ANSWER_PANEL);

        add(mainPanel);
    }

    public void showCard(String cardName) {
        // 추가
        if (cardName == null) return;

        // 추가
        if (!OX_QUIZ_PANEL.equals(cardName)) oxQuizPanel.stopQuiz();
        if (WRONG_NOTE_PANEL.equals(cardName)) wrongNotePanel.refreshData();

        // 추가
        if (storeError != null && (HISTORY_PANEL.equals(cardName) || WRONG_NOTE_PANEL.equals(cardName) || RANK_PANEL.equals(cardName)))
            JOptionPane.showMessageDialog(this, "기록을 읽지 못했습니다. 원본 파일은 변경하지 않았습니다.\n" + storeError);
        if (CATEGORY_PANEL.equals(cardName)) {
            categoryPanel.refreshProgress();
        } else if (HISTORY_PANEL.equals(cardName)) {
            historyPanel.refreshData();
        } else if (RANK_PANEL.equals(cardName)) {
            rankPanel.refreshData();
        }
        cardLayout.show(mainPanel, cardName);
    }

    // 추가
    public void startQuiz(String type, String category) {
        retryGroups.clear(); retryResult=null;
        boolean ready;
        String target;
        if ("카드".equals(type)) {
            ready = oxQuizPanel.startQuiz(category);
            target = OX_QUIZ_PANEL;
        } else {
            ready = quizPanel.startQuiz(category);
            target = QUIZ_PANEL;
        }
        if (!ready) {
            JOptionPane.showMessageDialog(this, "해당 카테고리에 사용 가능한 문제가 없습니다.");
            return;
        }
        engine.currentCategory = category;
        engine.currentQuizType = type;
        showCard(target);
    }

    // 추가
    public java.util.List<QuizResult> attempts(){return store==null?new java.util.ArrayList<>():store.all();}

    // 추가
    public void saveAttempt(QuizResult result){
        try {
            if(store==null)throw new java.io.IOException(storeError);
            store.save(result);
        }catch(java.io.IOException ex){JOptionPane.showMessageDialog(this,"저장하지 못했습니다. 결과 저장 버튼으로 다시 시도하세요.\n"+ex.getMessage());}
    }

    // 추가
    public void finishQuiz(QuizResult result) {
        if(retryResult!=null){
            for(int i=0;i<result.items.size();i++)retryResult.addAnswer(result.items.get(i),result.myAnswers.get(i));
            if(!retryGroups.isEmpty()){startNextRetry();return;}
            result=retryResult;retryResult=null;
        }
        saveAttempt(result);
        showResult(result);
    }

    // 추가
    public void showResult(QuizResult result){
        if(result==null){showCard(HOME_PANEL);return;}
        resultPanel.showResult(result);showCard(RESULT_PANEL);
    }

    // 추가
    public void retryQuestions(java.util.List<QuizQuestion> questions,String nickname){
        if(questions.isEmpty())return;
        retryGroups.clear();retryNickname=nickname;engine.currentNickname=nickname;
        String category=questions.get(0).category,type=questions.get(0).type;
        for(QuizQuestion q:questions){if(!category.equals(q.category))category="혼합";if(!type.equals(q.type))type="혼합";}
        retryResult=new QuizResult(nickname,category,type);
        for(QuizQuestion q:questions){
            if(retryGroups.isEmpty() || !retryGroups.getLast().get(0).type.equals(q.type))retryGroups.add(new java.util.ArrayList<>());
            retryGroups.getLast().add(q);
        }
        startNextRetry();
    }

    // 추가
    private void startNextRetry(){
        java.util.List<QuizQuestion> group=retryGroups.removeFirst();
        if("카드".equals(group.get(0).type)){oxQuizPanel.startQuiz(group,retryNickname);showCard(OX_QUIZ_PANEL);}
        else {quizPanel.startQuiz(group,retryNickname);showCard(QUIZ_PANEL);}
    }

    // 추가
    public void showWrongAnswers(QuizResult result) {
        wrongAnswerPanel.showResult(result);
        showCard(WRONG_ANSWER_PANEL);
    }

    // 추가
    public static void main(String[] args) {
        DataMgr dataMgr = new DataMgr();
        SwingUtilities.invokeLater(() -> new GUIMain(dataMgr).setVisible(true));
    }
}
