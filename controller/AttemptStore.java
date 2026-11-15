package controller;
import java.nio.file.*;
import java.io.*;
import java.util.*;

public class AttemptStore {

    private final Path file;
    private final List<QuizResult> records=new ArrayList<>();

    // 추가: 저장소 초기화
    public AttemptStore(Path file) throws IOException {this.file=file;load();}

    // 추가: 목록 조회
    public List<QuizResult> all(){return new ArrayList<>(records);}

    // 추가: 데이터 불러오기
    private void load() throws IOException {
        if(!Files.exists(file))return;
        Properties p=new Properties();try(Reader r=Files.newBufferedReader(file)){p.load(r);}
        try {
            int count=Integer.parseInt(p.getProperty("count","0"));
            for(int i=0;i<count;i++) {
                String k=i+".";
                QuizResult a=new QuizResult(p.getProperty(k+"nick"),p.getProperty(k+"category"),p.getProperty(k+"type"));

                a.id=p.getProperty(k+"id");a.date=p.getProperty(k+"date");
                int n=Integer.parseInt(p.getProperty(k+"size"));
                for(int j=0;j<n;j++) {
                    String q=k+j+".";int m=Integer.parseInt(p.getProperty(q+"options"));String[] options=new String[m];
                    for(int o=0;o<m;o++) options[o]=Objects.requireNonNull(p.getProperty(q+"option"+o));

                    a.addAnswer(new QuizQuestion(p.getProperty(q+"category"),p.getProperty(q+"type"),Objects.requireNonNull(p.getProperty(q+"text")),options,
                            Objects.requireNonNull(p.getProperty(q+"answer")),p.getProperty(q+"explanation","등록된 해설이 없습니다.")),Objects.requireNonNull(p.getProperty(q+"mine")));
                }
                if(a.id==null || a.nickname==null || a.date==null)throw new IllegalArgumentException();
                a.saved=true;records.add(a);
            }
        }catch(RuntimeException ex){records.clear();throw new IOException("학습 기록 파일 형식을 읽을 수 없습니다. 원본 파일을 보관하고 확인해주세요.",ex);}
    }

    // 추가: 파일 저장
    public void save(QuizResult a) throws IOException {

        for(QuizResult old:records)if(old.id.equals(a.id)){a.saved=true;return;}

        List<QuizResult> next=new ArrayList<>(records);next.add(a);Properties p=new Properties();p.setProperty("count",""+next.size());
        for(int i=0;i<next.size();i++) {
            QuizResult r=next.get(i);String k=i+".";
            p.setProperty(k+"nick",r.nickname);p.setProperty(k+"id",r.id);p.setProperty(k+"date",r.date);p.setProperty(k+"category",r.category);p.setProperty(k+"type",r.type);p.setProperty(k+"size",""+r.items.size());
            for(int j=0;j<r.items.size();j++) {
                QuizQuestion t=r.items.get(j);String q=k+j+".";
                p.setProperty(q+"category",t.category);p.setProperty(q+"type",t.type);p.setProperty(q+"text",t.text);p.setProperty(q+"answer",t.answer);p.setProperty(q+"explanation",t.explanation);p.setProperty(q+"mine",r.myAnswers.get(j));p.setProperty(q+"options",""+t.options.length);
                for(int o=0;o<t.options.length;o++)p.setProperty(q+"option"+o,t.options[o]);
            }
        }

        Files.createDirectories(file.toAbsolutePath().getParent());
        Path temp=Files.createTempFile(file.toAbsolutePath().getParent(),"attempts-",".tmp");
        try {
            try(Writer w=Files.newBufferedWriter(temp)){p.store(w,"AdultQuiz attempts v2");}

            try{Files.move(temp,file,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}
            catch(AtomicMoveNotSupportedException e){Files.move(temp,file,StandardCopyOption.REPLACE_EXISTING);}
        } finally {Files.deleteIfExists(temp);}

        records.add(a);a.saved=true;
    }
}
