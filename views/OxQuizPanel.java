package views;
import components.QuizUI;
import controller.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.datatransfer.*;
import java.awt.image.BufferedImage;
import java.util.*;
import java.util.List;
import javax.swing.*;

public class OxQuizPanel extends JPanel {

    private final GUIMain main;
    private List<QuizQuestion> questions=new ArrayList<>();
    private QuizResult result;
    private int currentIndex, oCount, xCount;
    private boolean accepting;
    private String token;
    private long deadline;
    private int generation;
    private final javax.swing.Timer timer=new javax.swing.Timer(100,e->updateTimer());
    private final JLabel progressLabel=new JLabel(), timerLabel=new JLabel("15초 남음",SwingConstants.CENTER);
    private final JProgressBar progressBar=new JProgressBar();
    private final JLabel oCounter=new JLabel(),xCounter=new JLabel();
    private final JTextPane questionArea=new JTextPane();
    private final JLabel instruction=new JLabel();
    private final JPanel questionCard=QuizUI.roundPanel(Color.WHITE,Color.BLACK);

    // 추가: 화면 구성
    public OxQuizPanel(GUIMain main){
        this.main=main;QuizUI.styleProgress(progressBar);setBackground(Color.WHITE);setLayout(new BorderLayout(0,22));
        setupTopPanel();setupQuestionPanel();
        addHierarchyListener(e->{if((e.getChangeFlags()&HierarchyEvent.SHOWING_CHANGED)!=0 && !isShowing()) stopQuiz();});
    }

    // 추가: 상단 구성
    private void setupTopPanel(){
        JPanel top=QuizUI.panel(new BorderLayout(0,25));
        top.add(QuizUI.createHeaderPanel("O/X 분류 퀴즈",22,10,e->leaveQuiz()),BorderLayout.NORTH);
        JPanel progress=QuizUI.panel(new BorderLayout(25,0));progress.setBorder(BorderFactory.createEmptyBorder(0,90,0,90));
        progressLabel.setForeground(QuizUI.COLOR_BLUE_TEXT);progressBar.setForeground(QuizUI.COLOR_BLUE_TEXT);progressBar.setPreferredSize(new Dimension(200,8));
        progress.add(progressLabel,BorderLayout.WEST);progress.add(progressBar,BorderLayout.CENTER);top.add(progress,BorderLayout.SOUTH);add(top,BorderLayout.NORTH);
    }

    // 추가: 문제 영역
    private void setupQuestionPanel(){
        JPanel center=QuizUI.panel(new BorderLayout(0,32));center.setBorder(BorderFactory.createEmptyBorder(10,65,55,65));
        timerLabel.setFont(QuizUI.FONT_HEADER);center.add(timerLabel,BorderLayout.NORTH);
        JPanel cards=QuizUI.panel(new GridBagLayout());GridBagConstraints c=new GridBagConstraints();c.gridy=0;c.fill=GridBagConstraints.BOTH;c.weighty=1;
        c.gridx=0;c.weightx=1;c.insets=new Insets(0,0,0,25);cards.add(createTarget("O",QuizUI.GREEN,oCounter),c);
        questionCard.setLayout(new BorderLayout(0,20));instruction.setFont(new Font("맑은 고딕",Font.BOLD,16));questionCard.add(instruction,BorderLayout.NORTH);
        questionArea.setEditable(false);questionArea.setOpaque(false);questionArea.setFont(new Font("맑은 고딕",Font.PLAIN,18));
        javax.swing.text.SimpleAttributeSet alignment=new javax.swing.text.SimpleAttributeSet();
        javax.swing.text.StyleConstants.setAlignment(alignment,javax.swing.text.StyleConstants.ALIGN_CENTER);
        questionArea.setParagraphAttributes(alignment,true);
        JPanel questionBody=QuizUI.panel(new GridBagLayout());GridBagConstraints textConstraints=new GridBagConstraints();textConstraints.weightx=1;textConstraints.fill=GridBagConstraints.HORIZONTAL;
        questionBody.add(questionArea,textConstraints);questionCard.add(questionBody,BorderLayout.CENTER);questionCard.setPreferredSize(new Dimension(320,240));
        c.gridx=1;c.weightx=2;c.insets=new Insets(0,0,0,25);cards.add(questionCard,c);
        c.gridx=2;c.weightx=1;c.insets=new Insets(0,0,0,0);cards.add(createTarget("X",QuizUI.RED,xCounter),c);
        center.add(cards,BorderLayout.CENTER);add(center,BorderLayout.CENTER);

        questionCard.setTransferHandler(new TransferHandler(){

            // 추가: 드래그 방식
            public int getSourceActions(JComponent source){return COPY;}

            // 추가: 토큰 전달
            protected Transferable createTransferable(JComponent source){return accepting?new StringSelection(token):null;}
        });

        MouseAdapter drag=new MouseAdapter(){public void mouseDragged(MouseEvent e){
            if(!accepting)return;
            BufferedImage ghost=new BufferedImage(questionCard.getWidth(),questionCard.getHeight(),BufferedImage.TYPE_INT_ARGB);
            Graphics2D g=ghost.createGraphics();questionCard.printAll(g);g.dispose();
            TransferHandler handler=questionCard.getTransferHandler();handler.setDragImage(ghost);
            handler.setDragImageOffset(new Point(12,12));handler.exportAsDrag(questionCard,e,TransferHandler.COPY);
        }};
        installDrag(questionCard,drag);
    }

    // 추가: 드래그 연결
    private void installDrag(Component component,MouseAdapter drag){
        component.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));component.addMouseMotionListener(drag);
        if(component instanceof Container)for(Component child:((Container)component).getComponents())installDrag(child,drag);
    }

    // 추가: 드롭 영역
    private JPanel createTarget(String answer,Color color,JLabel counter){
        JPanel target=QuizUI.roundPanel(Color.WHITE,color);target.setPreferredSize(new Dimension(160,240));target.setLayout(new BorderLayout(0,16));
        JLabel symbol=new JLabel(answer,SwingConstants.CENTER);symbol.setFont(new Font("SansSerif",Font.BOLD,48));symbol.setForeground(color);
        JPanel content=QuizUI.panel(new BorderLayout(0,12));JSeparator divider=new JSeparator();divider.setForeground(color);
        content.add(divider,BorderLayout.NORTH);counter.setFont(QuizUI.FONT_HEADER);content.add(counter,BorderLayout.CENTER);
        target.add(symbol,BorderLayout.NORTH);target.add(content,BorderLayout.CENTER);

        TransferHandler drop=new TransferHandler(){

            // 추가: 드롭 허용
            public boolean canImport(TransferSupport support){return accepting && support.isDataFlavorSupported(DataFlavor.stringFlavor);}

            // 추가: 드롭 수신
            public boolean importData(TransferSupport support){
                if(!canImport(support))return false;
                try{return acceptDrop((String)support.getTransferable().getTransferData(DataFlavor.stringFlavor),answer);}
                catch(Exception ex){return false;}
            }
        };
        installDrop(target,drop);return target;
    }

    // 추가: 드롭 연결
    private void installDrop(JComponent component,TransferHandler handler){
        component.setTransferHandler(handler);
        for(Component child:component.getComponents())if(child instanceof JComponent)installDrop((JComponent)child,handler);
    }

    // 추가: 퀴즈 시작
    public boolean startQuiz(String category){return startQuiz(QuizQuestion.load(GUIMain.engine,"카드",category),GUIMain.engine.currentNickname);}

    // 추가: 퀴즈 시작
    public boolean startQuiz(List<QuizQuestion> source,String nickname){
        stopQuiz();if(source.isEmpty())return false;questions=new ArrayList<>(source);
        result=new QuizResult(nickname,source.get(0).category,"카드");currentIndex=0;oCount=0;xCount=0;showQuestion();return true;
    }

    // 추가: 문제 표시
    private void showQuestion(){
        QuizQuestion q=questions.get(currentIndex);questionArea.setText(q.text);questionArea.setCaretPosition(0);
        javax.swing.text.SimpleAttributeSet alignment=new javax.swing.text.SimpleAttributeSet();javax.swing.text.StyleConstants.setAlignment(alignment,javax.swing.text.StyleConstants.ALIGN_CENTER);questionArea.setParagraphAttributes(alignment,true);
        javax.swing.text.SimpleAttributeSet fontStyle=new javax.swing.text.SimpleAttributeSet();javax.swing.text.StyleConstants.setFontSize(fontStyle,18);javax.swing.text.StyleConstants.setFontFamily(fontStyle,"맑은 고딕");questionArea.getStyledDocument().setCharacterAttributes(0,questionArea.getDocument().getLength(),fontStyle,false);
        instruction.setText((currentIndex+1)+"  O 또는 X로 드래그 하시오");progressLabel.setText((currentIndex+1)+" / "+questions.size());
        progressBar.setMaximum(questions.size());progressBar.setValue(currentIndex+1);oCounter.setText(""+oCount);xCounter.setText(""+xCount);
        token=UUID.randomUUID().toString();accepting=true;deadline=System.nanoTime()+15_000_000_000L;updateTimer();timer.start();
    }

    // 추가: 드롭 검사
    boolean acceptDrop(String draggedToken,String answer){
        if(!accepting || !Objects.equals(token,draggedToken) || !("O".equals(answer)||"X".equals(answer)))return false;
        if(System.nanoTime()>=deadline){submitAnswer("미응답 (시간 초과)");return false;}
        submitAnswer(answer);return true;
    }

    // 추가: 남은 시간
    private void updateTimer(){
        if(!accepting)return;long left=deadline-System.nanoTime();
        timerLabel.setText(Math.max(0,(left+999_999_999L)/1_000_000_000L)+"초 남음");
        if(left<=0)submitAnswer("미응답 (시간 초과)");
    }

    // 추가: 응답 제출
    private void submitAnswer(String answer){
        if(!accepting)return;accepting=false;timer.stop();token=null;
        result.addAnswer(questions.get(currentIndex),answer);if("O".equals(answer))oCount++;if("X".equals(answer))xCount++;
        currentIndex++;

        int submittedGeneration=generation;
        SwingUtilities.invokeLater(()->{if(generation!=submittedGeneration)return;if(currentIndex<questions.size())showQuestion();else main.finishQuiz(result);});
    }

    // 추가: 타이머 중지
    public void stopQuiz(){generation++;timer.stop();accepting=false;token=null;}

    // 추가: 퀴즈 종료
    private void leaveQuiz(){
        timer.stop();int choice=JOptionPane.showConfirmDialog(this,"퀴즈를 나갈까요? 진행 중인 응답은 저장되지 않습니다.","나가기",JOptionPane.YES_NO_OPTION);
        if(choice==JOptionPane.YES_OPTION){stopQuiz();main.showCard(GUIMain.QUIZ_SELECT_PANEL);}else{updateTimer();if(accepting)timer.start();}
    }
}
