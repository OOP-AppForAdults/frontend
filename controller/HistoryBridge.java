package controller;

import java.util.ArrayList;
import java.util.List;

public class HistoryBridge {

    // 추가: 행 변환
    public static ArrayList<String[]> rows(List<QuizResult> attempts) {
        ArrayList<String[]> rows = new ArrayList<>();
        for (QuizResult result : attempts) {
            rows.add(new String[]{result.date, result.nickname, result.category,
                    result.type, result.getScore() + "점", result.id});
        }
        return rows;
    }

    // 추가: 결과 찾기
    public static QuizResult find(List<QuizResult> attempts, String id) {
        for (QuizResult result : attempts) {
            if (result.id.equals(id)) return result;
        }
        return null;
    }
}
