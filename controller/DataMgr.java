package controller;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

public class DataMgr {

    public static final String DATA_DIR = "data";
    public static final String QUIZ_FILE = "data/quiz_data.txt";
    public static final String CARD_FILE = "data/card_data.txt";
    public static final String RECORD_FILE = "data/user_record.txt";

    public String[] mannerTitles = {
        "상대방을 존중하는 인사 예절",
        "공공장소에서 지켜야 할 예절"
    };
    public String[] mannerContents = {
        "상대방을 만나면 상황에 맞는 말과 태도로 먼저 인사합니다.\n대화할 때는 상대방의 말을 끝까지 듣고, 말을 끊지 않습니다.\n도움을 받았을 때는 감사의 마음을 표현합니다.",
        "대중교통과 도서관에서는 다른 사람에게 방해가 되지 않도록 합니다.\n휴대전화는 진동으로 설정하고, 통화가 필요하면 조용한 곳으로 이동합니다.\n차례를 기다릴 때는 줄을 지키고, 함께 사용하는 공간을 깨끗하게 씁니다."
    };

    public String[] societyTitles = {
        "기준 금리와 물가 (인플레이션)",
        "주택임대차 대항력의 효력 발생 시점"
    };
    public String[] societyContents = {
        "중앙은행(한국은행)이 기준금리를 인상하면 시중 자금이 은행으로 유입되어\n통화량이 줄어듭니다. 이는 과도하게 치솟는 물가 상승(인플레이션)을\n억제하고 안정화시키는 것이 주된 목적입니다.",
        "주택을 임차하고 이사(인도)를 마친 후 주민센터나 인터넷으로 전입신고를\n완료하면 제3자에게 보증금을 주장할 수 있는 '대항력'이 생깁니다.\n중요한 점은 대항력의 효력이 신고 당일이 아니라 '신고 다음 날 0시'부터\n발생한다는 것입니다."
    };

    public boolean[] mannerLearned = { true, false };
    public boolean[] societyLearned = { false, false };

    public int mannerProgress = 66;
    public int societyProgress = 15;

    public ArrayList<String[]> quizDataList = new ArrayList<>();
    public ArrayList<String[]> cardDataList = new ArrayList<>();
    public ArrayList<String[]> userRecordList = new ArrayList<>();
    public ArrayList<String[]> historyList = new ArrayList<>();

    public String[] multiCategories;
    public String[] multiQuestions;
    public String[][] multiOptions;
    public int[] multiAnswers;

    public String[] oxAnswers;
    public String[] oxQuestions;
    public String[] oxCategories;

    public String currentNickname = "익명";
    public String currentCategory = "사회상식";
    public String currentQuizType = "카드";
    public int currentScore = 80;

    public DataMgr() {
        ensureDataDir();
        initQuizData();
        initCardData();
        initUserRecordData();
        initHistoryData();
    }

    private void ensureDataDir() {
        File dir = new File(DATA_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    private void initQuizData() {
        quizDataList.clear();
        File file = resolveFile(QUIZ_FILE, "quiz_data.txt");
        if (file.exists()) {
            loadQuizDataFromFile(file);
        }
        if (quizDataList.isEmpty()) {
            String[] defaults = {
                "사회상식|다음 중 근로기준법상 법정 근로시간은 주당 몇 시간일까요?|40시간|45시간|52시간|60시간|1",
                "기초예절|직장 상사에게 이메일을 보낼 때 올바른 제목 작성법은?|안녕하세요.|[업무보고] 10월 매출 현황 보고드립니다.|제목 없음|저기요|2",
                "사회상식|한국은행이 기준금리를 인상할 때 얻을 수 있는 대표적인 효과는 무엇일까요?|시중 통화량을 늘려 경기 과열을 유도한다.|물가 상승(인플레이션)을 억제하고 안정시킨다.|시중 대출 금리를 낮춰 빚부담을 줄인다.|예금 이자율을 낮춰 소비를 촉진한다.|2",
                "사회상식|주택임대차 계약 후 보증금을 우선 변제받기 위해 전입신고와 함께 꼭 받아야 하는 것은?|확정일자|인감증명서|건축물대장|납세증명서|1",
                "사회상식|다음 중 맞춤법 표기가 올바른 표현은 무엇일까요?|며칠|몇일|몃일|몇칠|1",
                "사회상식|근로자가 퇴직할 때 퇴직금을 받기 위한 최소 계속 근로 기간 기준은?|3개월 이상|6개월 이상|1년 이상|2년 이상|3",
                "기초예절|명함을 주고받을 때의 예절로 올바른 것은?|앉은 채로 한 손으로 건넨다.|일어서서 두 손으로 상대가 읽기 편한 방향으로 건넨다.|받은 명함은 즉시 주머니에 넣는다.|받은 명함 위에 바로 메모를 적는다.|2",
                "기초예절|경조사 조문 시 복장 및 예절로 적절한 것은?|화려한 원색 계열의 옷을 입는다.|유가족에게 사망 원인을 상세히 묻는다.|어두운 계열의 단정한 복장을 갖추고 묵념 또는 절을 한다.|조문 후 건배사를 제의한다.|3",
                "기초예절|대중교통 이용 시 올바른 에티켓은?|사람이 많을 때 백팩을 앞으로 메거나 손에 든다.|이어폰 없이 동영상을 크게 시청한다.|출입문 바로 앞에 서서 내리는 사람을 막는다.|좌석에 가방을 올려두어 옆자리를 차지한다.|1",
                "기초예절|식사 자리에서의 기본 테이블 매너로 알맞은 것은?|어른보다 먼저 수저를 든다.|입안에 음식이 가득 찬 상태로 대화한다.|윗사람이 수저를 든 후에 식사를 시작한다.|식사 도중 그릇을 손에 들고 마신다.|3"
            };
            for (String line : defaults) {
                parseAndAddQuizLine(line);
            }
            saveLinesToFile(new File(QUIZ_FILE), defaults);
        }
        syncQuizArrays();
    }

    private void loadQuizDataFromFile(File file) {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                parseAndAddQuizLine(line);
            }
        } catch (Exception ignored) {
        }
    }

    private void parseAndAddQuizLine(String line) {
        if (line == null || line.trim().isEmpty()) return;
        String[] parts = line.split("\\|");
        if (parts.length >= 7) {
            quizDataList.add(new String[] {
                normalizeCategory(parts[0].trim()),
                parts[1].trim(),
                parts[2].trim(),
                parts[3].trim(),
                parts[4].trim(),
                parts[5].trim(),
                parts[6].trim()
            });
        }
    }

    private void syncQuizArrays() {
        int size = quizDataList.size();
        multiCategories = new String[size];
        multiQuestions = new String[size];
        multiOptions = new String[size][4];
        multiAnswers = new int[size];

        for (int i = 0; i < size; i++) {
            String[] row = quizDataList.get(i);
            multiCategories[i] = row[0];
            multiQuestions[i] = row[1];
            multiOptions[i][0] = row[2];
            multiOptions[i][1] = row[3];
            multiOptions[i][2] = row[4];
            multiOptions[i][3] = row[5];
            try {
                multiAnswers[i] = Integer.parseInt(row[6].trim());
            } catch (NumberFormatException e) {
                multiAnswers[i] = 1;
            }
        }
    }

    private void initCardData() {
        cardDataList.clear();
        File file = resolveFile(CARD_FILE, "card_data.txt");
        if (file.exists()) {
            loadCardDataFromFile(file);
        }
        if (cardDataList.isEmpty()) {
            String[] defaults = {
                "O|결혼식 축의금 봉투 뒷면 왼쪽 하단에 소속과 이름을 적습니다.",
                "X|장례식장에서 상주에게 인사할 때는 먼저 다가가 악수를 청하는 것이 예의입니다.",
                "O|대중교통에서 부피가 큰 백팩을 맸을 때는 앞으로 안거나 선반에 올려두어야 합니다.",
                "X|직장 상사에게 결재 서류를 건넬 때는 내용이 보이지 않게 뒤집어서 드려야 합니다.",
                "O|연말정산은 소득세법에 따라 1년간의 최종 납부할 세액 차액을 정산하는 제도입니다.",
                "X|전세 계약 시 확정일자는 집주인의 동의가 있어야만 받을 수 있습니다.",
                "O|체크카드를 꾸준히 사용하면 신용점수 상승에 긍정적인 영향을 줄 수 있습니다.",
                "O|예금자보호법에 따라 금융기관 파산 시 보호받을 수 있는 한도는 원리금 합산 최대 5,000만 원입니다.",
                "X|주휴수당은 1주 소정근로시간이 15시간 미만인 근로자에게도 의무 지급됩니다.",
                "O|악수는 일반적으로 윗사람이나 상급자가 먼저 손을 내밀었을 때 응하는 것이 예절입니다."
            };
            for (String line : defaults) {
                parseAndAddCardLine(line);
            }
            saveLinesToFile(new File(CARD_FILE), defaults);
        }
        syncCardArrays();
    }

    private void loadCardDataFromFile(File file) {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                parseAndAddCardLine(line);
            }
        } catch (Exception ignored) {
        }
    }

    private void parseAndAddCardLine(String line) {
        if (line == null || line.trim().isEmpty()) return;
        String[] parts = line.split("\\|");
        if (parts.length >= 2) {
            String ox = normalizeOX(parts[0].trim());
            String sentence = parts[1].trim();
            cardDataList.add(new String[] { ox, sentence });
        }
    }

    private void syncCardArrays() {
        int size = cardDataList.size();
        oxAnswers = new String[size];
        oxQuestions = new String[size];
        oxCategories = new String[size];

        for (int i = 0; i < size; i++) {
            String[] row = cardDataList.get(i);
            oxAnswers[i] = row[0];
            oxQuestions[i] = row[1];
            oxCategories[i] = inferCardCategory(row[1]);
        }
    }

    public String inferCardCategory(String sentence) {
        if (sentence == null) return "기초예절";
        if (sentence.contains("소득") || sentence.contains("전세") || sentence.contains("신용")
                || sentence.contains("예금") || sentence.contains("근로") || sentence.contains("수당")) {
            return "사회상식";
        }
        return "기초예절";
    }

    private void initUserRecordData() {
        userRecordList.clear();
        File file = resolveFile(RECORD_FILE, "user_record.txt");
        if (file.exists()) {
            loadUserRecordFromFile(file);
        }
        if (userRecordList.isEmpty()) {
            String[] defaults = {
                "퀴즈|직장 상사에게 이메일을 보낼 때 올바른 제목 작성법은?|1|2",
                "카드|장례식장에서 상주에게 인사할 때는 먼저 다가가 악수를 청하는 것이 예의입니다.|O|X"
            };
            for (String line : defaults) {
                parseAndAddUserRecordLine(line);
            }
            saveLinesToFile(new File(RECORD_FILE), defaults);
        }
    }

    public void reloadUserRecords() {
        File file = resolveFile(RECORD_FILE, "user_record.txt");
        if (file.exists()) {
            userRecordList.clear();
            loadUserRecordFromFile(file);
        }
    }

    private void loadUserRecordFromFile(File file) {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                parseAndAddUserRecordLine(line);
            }
        } catch (Exception ignored) {
        }
    }

    private void parseAndAddUserRecordLine(String line) {
        if (line == null || line.trim().isEmpty()) return;
        String[] parts = line.split("\\|");
        if (parts.length >= 4) {
            String type = normalizeGameType(parts[0].trim());
            String question = parts[1].trim();
            String myAns = parts[2].trim();
            String correctAns = parts[3].trim();
            if ("카드".equals(type)) {
                myAns = normalizeOX(myAns);
                correctAns = normalizeOX(correctAns);
            }
            userRecordList.add(new String[] { type, question, myAns, correctAns });
        }
    }

    private File resolveFile(String dataFolderPath, String fallbackRootPath) {
        File dataFile = new File(dataFolderPath);
        if (dataFile.exists()) {
            return dataFile;
        }
        File rootFile = new File(fallbackRootPath);
        if (rootFile.exists()) {
            return rootFile;
        }
        return dataFile;
    }

    private void initHistoryData() {
        historyList.add(new String[] { "2026.11.08", "일인자", "기초예절", "카드", "90점" });
        historyList.add(new String[] { "2026.11.07", "만년이등", "기초예절", "카드", "80점" });
        historyList.add(new String[] { "2026.11.06", "내일을위해", "기초예절", "카드", "70점" });
        historyList.add(new String[] { "2026.11.05", "신노스케", "기초예절", "카드", "100점" });
        historyList.add(new String[] { "2026.11.04", "홍길동", "기초예절", "카드", "60점" });

        historyList.add(new String[] { "2026.11.08", "이영희", "사회상식", "퀴즈", "80점" });
        historyList.add(new String[] { "2026.11.07", "김창섭", "사회상식", "퀴즈", "95점" });
        historyList.add(new String[] { "2026.11.06", "알라", "사회상식", "퀴즈", "70점" });

        historyList.add(new String[] { "2026.11.05", "김철수", "사회상식", "카드", "90점" });
        historyList.add(new String[] { "2026.11.04", "이영희", "사회상식", "카드", "85점" });

        historyList.add(new String[] { "2026.11.03", "박남수", "기초예절", "퀴즈", "90점" });
        historyList.add(new String[] { "2026.11.02", "이유리", "기초예절", "퀴즈", "75점" });
    }

    private void saveLinesToFile(File file, String[] lines) {
        ensureDataDir();
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
            writer.flush();
        } catch (Exception ignored) {
        }
    }

    public void addUserRecord(String gameType, String question, String myAnswer, String correctAnswer) {
        String normType = normalizeGameType(gameType);
        String normMy = "카드".equals(normType) ? normalizeOX(myAnswer) : myAnswer.trim();
        String normCorrect = "카드".equals(normType) ? normalizeOX(correctAnswer) : correctAnswer.trim();
        String[] record = { normType, question.trim(), normMy, normCorrect };
        userRecordList.add(record);
        saveUserRecordsToFile(new File(RECORD_FILE));
    }

    public boolean saveUserRecordsToFile(File file) {
        ensureDataDir();
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {
            for (String[] row : userRecordList) {
                writer.write(row[0] + "|" + row[1] + "|" + row[2] + "|" + row[3]);
                writer.newLine();
            }
            writer.flush();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public static String normalizeOX(String val) {
        if (val == null) return "O";
        String trimmed = val.trim().toUpperCase();
        if ("X".equals(trimmed)) return "X";
        return "O";
    }

    public static String normalizeCategory(String category) {
        if (category == null) return "";
        String cleaned = category.replace(" ", "");
        if (cleaned.contains("예절")) return "기초예절";
        if (cleaned.contains("사회") || cleaned.contains("상식")) return "사회상식";
        return cleaned;
    }

    public static boolean isSameCategory(String cat1, String cat2) {
        return normalizeCategory(cat1).equals(normalizeCategory(cat2));
    }

    public static String normalizeGameType(String type) {
        if (type == null) return "";
        String cleaned = type.trim().toUpperCase();
        if (cleaned.contains("퀴즈") || cleaned.contains("4지") || cleaned.contains("사지") || cleaned.contains("객관")) {
            return "퀴즈";
        }
        if (cleaned.contains("카드") || cleaned.contains("O/X") || cleaned.contains("OX")) {
            return "카드";
        }
        return type.trim();
    }

    public static boolean isSameType(String type1, String type2) {
        return normalizeGameType(type1).equals(normalizeGameType(type2));
    }

    public static int parseScore(String scoreText) {
        if (scoreText == null || scoreText.isEmpty()) {
            return 0;
        }
        try {
            return Integer.parseInt(scoreText.replaceAll("[^0-9-]", "").trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    public String[] getMannerTitles() { return mannerTitles; }
    public String[] getMannerContents() { return mannerContents; }
    public String[] getSocietyTitles() { return societyTitles; }
    public String[] getSocietyContents() { return societyContents; }
    public ArrayList<String[]> getQuizDataList() { return quizDataList; }
    public ArrayList<String[]> getCardDataList() { return cardDataList; }
    public ArrayList<String[]> getUserRecordList() {
        reloadUserRecords();
        return userRecordList;
    }
    public ArrayList<String[]> getHistoryList() { return historyList; }

    public int getMannerProgress() { return mannerProgress; }
    public int getSocietyProgress() { return societyProgress; }

    public void markConceptLearned(String category, int conceptIndex) {
        if (isSameCategory("기초예절", category) && conceptIndex >= 0 && conceptIndex < mannerLearned.length) {
            mannerLearned[conceptIndex] = true;
            int count = 0;
            for (boolean b : mannerLearned) if (b) count++;
            mannerProgress = (int) Math.round((count * 100.0) / mannerLearned.length);
        } else if (isSameCategory("사회상식", category) && conceptIndex >= 0 && conceptIndex < societyLearned.length) {
            societyLearned[conceptIndex] = true;
            int count = 0;
            for (boolean b : societyLearned) if (b) count++;
            societyProgress = (int) Math.round((count * 100.0) / societyLearned.length);
        }
    }

    public void saveCurrentResult(String date) {
        historyList.add(0, new String[] {
            date,
            currentNickname,
            normalizeCategory(currentCategory),
            normalizeGameType(currentQuizType),
            currentScore + "점"
        });
    }
}
