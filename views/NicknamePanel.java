// 추가
package views;

// 추가
import components.QuizUI;
import controller.GUIMain;
// 수정
import java.awt.*;
// 수정
import java.awt.event.*;
// 수정
import javax.swing.*;

// 추가
public class NicknamePanel extends JPanel implements ActionListener {

    // 추가
    private final GUIMain main;
    private final JTextField nicknameField = new JTextField(18);
    private final JButton nextButton = QuizUI.createRoundedButton(
            "다음", QuizUI.COLOR_GRAY_BG, Color.BLACK, 130, 42, 16);

    public NicknamePanel(GUIMain main) {
        // 추가
        this.main = main;
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        // 추가
        setupTopPanel();
        setupInputPanel();
        setupBottomPanel();
    }

    // 추가
    private void setupTopPanel() {
        // 수정
        add(QuizUI.createHeaderPanel("퀴즈 시작", 25, 15,
                // 추가
                e -> main.showCard(GUIMain.HOME_PANEL)), BorderLayout.NORTH);
    }

    // 추가
    private void setupInputPanel() {
        JPanel center = new JPanel(new GridBagLayout());
        center.setOpaque(false);
        JPanel input = new JPanel(new GridLayout(2, 1, 0, 15));
        input.setOpaque(false);
        JLabel label = new JLabel("퀴즈 기록을 저장할 닉네임을 입력하세요", SwingConstants.CENTER);
        label.setFont(QuizUI.FONT_STAT_TITLE);
        nicknameField.setFont(QuizUI.FONT_HEADER);
        nicknameField.setBackground(new Color(230,230,230));
        nicknameField.setHorizontalAlignment(JTextField.CENTER);
        nicknameField.setToolTipText("닉네임 1~20자 입력");
        nicknameField.setBorder(BorderFactory.createEmptyBorder(10,20,10,20));
        nicknameField.addActionListener(this);
        input.add(label);
        input.add(nicknameField);
        center.add(input);
        // 수정
        add(center, BorderLayout.CENTER);
    }

    // 수정
    private void setupBottomPanel() {
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.setBorder(BorderFactory.createEmptyBorder(10, 40, 25, 40));
        nextButton.addActionListener(this);
        bottom.add(nextButton, BorderLayout.EAST);
        bottom.add(QuizUI.button("이전", QuizUI.COLOR_GRAY_BG,Color.BLACK,e->main.showCard(GUIMain.HOME_PANEL)),BorderLayout.WEST);
        add(bottom, BorderLayout.SOUTH);
    }

    // 추가
    @Override

    // 추가
    public void actionPerformed(ActionEvent e) {
        String nickname = nicknameField.getText().trim();
        if (nickname.isEmpty() || nickname.length() > 20) {
            JOptionPane.showMessageDialog(this, "닉네임을 1~20자로 입력해주세요.");
            return;
        }
        // 추가
        GUIMain.engine.currentNickname = nickname;
        main.showCard(GUIMain.QUIZ_SELECT_PANEL);
    }
}
