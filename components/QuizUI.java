package components;

import java.awt.*;
import javax.swing.*;

public class QuizUI extends UIComponents {

    public static final Color PURPLE=new Color(85,75,255), RED=new Color(255,71,78), GREEN=new Color(0,190,45);

    // 추가: 투명 패널
    public static JPanel panel(java.awt.LayoutManager layout) {JPanel p=new JPanel(layout);p.setOpaque(false);return p;}

    // 추가: 둥근 패널
    public static JPanel roundPanel(Color background,Color outline) {
        JPanel p=new JPanel(){protected void paintComponent(Graphics g){
            Graphics2D g2=(Graphics2D)g.create();g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());g2.fillRoundRect(1,1,getWidth()-3,getHeight()-3,24,24);
            g2.setColor(outline);g2.drawRoundRect(1,1,getWidth()-3,getHeight()-3,24,24);g2.dispose();super.paintComponent(g);
        }};
        p.setOpaque(false);p.setBackground(background);p.setBorder(BorderFactory.createEmptyBorder(16,18,16,18));return p;
    }

    // 추가: 버튼 생성
    public static JButton button(String text,Color bg,Color fg,java.awt.event.ActionListener action){
        JButton b=createRoundedButton(text,bg,fg,140,38,15);b.addActionListener(action);return b;
    }

    // 추가: 텍스트 생성
    public static javax.swing.JTextArea text(String text,int size,boolean bold){
        javax.swing.JTextArea t=new javax.swing.JTextArea(text);t.setEditable(false);t.setOpaque(false);t.setLineWrap(true);t.setWrapStyleWord(true);
        t.setFont(new Font("맑은 고딕",bold?Font.BOLD:Font.PLAIN,size));return t;
    }

    // 추가: 문자 변환
    public static String html(String s){return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;").replace("\n","<br>");}

    // 추가: 진행률 디자인
    public static void styleProgress(javax.swing.JProgressBar bar){
        bar.setOpaque(false);bar.setBorderPainted(false);bar.setForeground(COLOR_BLUE_TEXT);
        bar.setUI(new javax.swing.plaf.basic.BasicProgressBarUI(){

            // 추가: 진행률 그리기
            public void paint(Graphics g,JComponent c){
                Graphics2D g2=(Graphics2D)g.create();g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                int y=(c.getHeight()-7)/2;g2.setColor(new Color(235,235,235));g2.fillRoundRect(0,y,c.getWidth(),7,7,7);
                g2.setColor(bar.getForeground());g2.fillRoundRect(0,y,(int)(c.getWidth()*bar.getPercentComplete()),7,7,7);g2.dispose();
            }
        });
    }
}
