package views;
// 추가
import components.QuizUI;
// 수정
import controller.*;
// 수정
import java.awt.*;
// 수정
import java.util.*;
import java.util.List;
// 수정
import javax.swing.*;

public class WrongNotePanel extends JPanel {

    // 추가
    private final GUIMain main;
    private final JComboBox<String> nick=new JComboBox<>(),category=new JComboBox<>(new String[]{"전체 카테고리","기초예절","사회상식"}),type=new JComboBox<>(new String[]{"전체 유형","4지선다","O/X"});
    private final DefaultListModel<String> model=new DefaultListModel<>();private final JList<String> list=new JList<>(model);
    private final JEditorPane detail=new JEditorPane("text/html","");private final JLabel count=new JLabel();
    private final List<QuizQuestion> questions=new ArrayList<>();private final List<String> answers=new ArrayList<>();
    private final JButton retryOne,retryAll;private boolean refreshing;

    public WrongNotePanel(GUIMain main){
        // 추가
        this.main=main;detail.setEditable(false);setBackground(Color.WHITE);setLayout(new BorderLayout());
        // 추가
        add(QuizUI.createHeaderPanel("오답 노트",22,10,e->main.showCard(GUIMain.HOME_PANEL)),BorderLayout.NORTH);
        JPanel center=QuizUI.panel(new BorderLayout(20,20));center.setBorder(BorderFactory.createEmptyBorder(20,60,20,60));

        // 추가
        JPanel filters=QuizUI.panel(new FlowLayout(FlowLayout.LEFT,12,0));for(JComboBox<String> box:Arrays.asList(nick,category,type)){filters.add(box);box.addActionListener(e->{if(!refreshing)filter();});}count.setForeground(QuizUI.COLOR_BLUE_TEXT);filters.add(count);center.add(filters,BorderLayout.NORTH);
        list.setFixedCellHeight(76);list.setFont(QuizUI.FONT_CELL);list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);list.setSelectionBackground(new Color(232,245,255));
        list.addListSelectionListener(e->showDetail());JScrollPane scroll=new JScrollPane(list);scroll.setPreferredSize(new Dimension(285,280));center.add(scroll,BorderLayout.WEST);
        // 수정
        JPanel right=QuizUI.roundPanel(Color.WHITE,QuizUI.COLOR_TABLE_BORDER);right.setLayout(new BorderLayout());right.add(new JScrollPane(detail));center.add(right,BorderLayout.CENTER);add(center,BorderLayout.CENTER);
        JPanel bottom=QuizUI.panel(new FlowLayout(FlowLayout.RIGHT,14,20));
        bottom.add(QuizUI.button("뒤로",QuizUI.COLOR_GRAY_BG,Color.BLACK,e->main.showCard(GUIMain.HOME_PANEL)));

        // 수정
        retryOne=QuizUI.button("이 문제 다시 풀기",QuizUI.COLOR_GRAY_BG,Color.BLACK,e->{int i=list.getSelectedIndex();if(i>=0)main.retryQuestions(Collections.singletonList(questions.get(i)),(String)nick.getSelectedItem());});
        retryAll=QuizUI.button("오답 전체 다시 풀기",QuizUI.PURPLE,Color.WHITE,e->main.retryQuestions(questions,(String)nick.getSelectedItem()));bottom.add(retryOne);bottom.add(retryAll);add(bottom,BorderLayout.SOUTH);
    }

    // 추가
    public void refreshData(){refreshing=true;nick.removeAllItems();Set<String> names=new LinkedHashSet<>();names.add(GUIMain.engine.currentNickname);for(QuizResult r:main.attempts())names.add(r.nickname);for(String n:names)nick.addItem(n);nick.setSelectedItem(GUIMain.engine.currentNickname);refreshing=false;filter();}

    // 추가
    private void filter(){
        questions.clear();answers.clear();model.clear();

        // 추가
        Set<String> seen=new HashSet<>();List<QuizResult> records=main.attempts();Collections.reverse(records);
        for(QuizResult r:records)if(r.nickname.equals(nick.getSelectedItem()))for(int i:r.wrongIndexes()){
            QuizQuestion q=r.items.get(i);if(category.getSelectedIndex()>0&&!DataMgr.isSameCategory(q.category,(String)category.getSelectedItem()))continue;
            if(type.getSelectedIndex()>0&&!q.typeName().equals(type.getSelectedItem()))continue;

            // 추가
            if(!seen.add(q.category+"\u0000"+q.type+"\u0000"+q.text))continue;
            questions.add(q);answers.add(r.myAnswers.get(i));model.addElement("<html>"+QuizUI.html(q.category+" · "+q.typeName())+"<br><b>"+QuizUI.html(q.text)+"</b></html>");
        }
        count.setText("오답 "+questions.size()+"개");retryAll.setEnabled(!questions.isEmpty());if(!questions.isEmpty())list.setSelectedIndex(0);showDetail();
    }

    // 추가
    private void showDetail(){int i=list.getSelectedIndex();retryOne.setEnabled(i>=0);if(i<0){detail.setText("저장된 오답이 없습니다.");return;}QuizQuestion q=questions.get(i);detail.setText("<html><body style='font-family:SansSerif;font-size:13px;padding:8px'><b>"+QuizUI.html(q.text)+"</b><br><br><span style='color:#777777'>내가 고른 답</span>　<span style='color:#ff474e'>"+QuizUI.html(answers.get(i))+"</span><br><br><span style='color:#777777'>정답</span>　<span style='color:#0088ff'>"+QuizUI.html(q.answer)+"</span><br><br><hr><b>해설</b><br><br>"+QuizUI.html(q.explanation)+"</body></html>");detail.setCaretPosition(0);}
}
