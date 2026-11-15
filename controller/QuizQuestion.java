package controller;
import java.util.*;

public class QuizQuestion {

    public final String category, type, text, answer, explanation;
    public final String[] options;

    // 추가: 문제 생성
    public QuizQuestion(String category, String type, String text, String[] options, String answer, String explanation) {
        this.category=category; this.type=type; this.text=text;
        this.options=options.clone(); this.answer=answer; this.explanation=explanation;
    }

    // 추가: 데이터 불러오기
    public static List<QuizQuestion> load(DataMgr data, String type, String category) {
        List<QuizQuestion> list=new ArrayList<>();
        if ("카드".equals(type)) {
            for(int i=0;i<data.oxQuestions.length;i++)
                if(DataMgr.isSameCategory(category,data.oxCategories[i]) && Arrays.asList("O","X").contains(data.oxAnswers[i]))
                    list.add(new QuizQuestion(category,type,data.oxQuestions[i],new String[]{"O","X"},data.oxAnswers[i],"등록된 해설이 없습니다. 개념 학습에서 관련 내용을 확인하세요."));
        } else {
            for(int i=0;i<data.multiQuestions.length;i++)
                if(DataMgr.isSameCategory(category,data.multiCategories[i]) && data.multiAnswers[i]>=1 && data.multiAnswers[i]<=data.multiOptions[i].length)
                    list.add(new QuizQuestion(category,type,data.multiQuestions[i],data.multiOptions[i],data.multiOptions[i][data.multiAnswers[i]-1],"등록된 해설이 없습니다. 개념 학습에서 관련 내용을 확인하세요."));
        }
        return list;
    }

    // 추가: 유형 표시
    public String typeName() { return "카드".equals(type)?"O/X":"4지선다"; }
}
