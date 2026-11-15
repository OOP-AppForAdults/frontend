package controller;
import java.util.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class QuizResult {

    public String id=UUID.randomUUID().toString();
    public String date=LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    public final String nickname, category, type;
    public final List<QuizQuestion> items=new ArrayList<>();
    public final List<String> questions=new ArrayList<>(), myAnswers=new ArrayList<>(), correctAnswers=new ArrayList<>();
    public int correctCount;
    public boolean saved;

    // 추가: 응시 생성
    public QuizResult(String nickname,String category,String type) {this.nickname=nickname;this.category=category;this.type=type;}

    // 추가: 응답 기록
    public void addAnswer(QuizQuestion question,String answer) {
        items.add(question);questions.add(question.text);myAnswers.add(answer);correctAnswers.add(question.answer);
        if(question.answer.equals(answer)) correctCount++;
    }

    // 추가: 점수 계산
    public int getScore(){return items.isEmpty()?0:(int)Math.round(correctCount*100.0/items.size());}

    // 추가: 오답 위치
    public List<Integer> wrongIndexes(){List<Integer> out=new ArrayList<>();for(int i=0;i<items.size();i++) if(!myAnswers.get(i).equals(correctAnswers.get(i)))out.add(i);return out;}

    // 추가: 오답 추출
    public List<QuizQuestion> wrongQuestions(){List<QuizQuestion> out=new ArrayList<>();for(int i:wrongIndexes())out.add(items.get(i));return out;}
}
