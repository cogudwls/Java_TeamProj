package shootingspaceship.ui;

import javax.swing.*;
import javax.swing.border.MatteBorder;
import java.awt.*;

/**
 * 게임 도움말을 표시하는 JDialog 클래스.
 * - 스크롤바 없이 모든 내용이 창 안에 표시되도록 크기 자동 조절.
 * - 가독성을 높이기 위해 색상과 스타일을 개선.
 */
public class GameHelpDialog extends JDialog {

    // --- UI 스타일을 위한 상수 정의 ---
    private static final Color COLOR_BACKGROUND = new Color(0x040924);      // 배경: 깊은 남색
    private static final Color COLOR_DIALOG_TITLE = new Color(0xA9CCE3);    // 다이얼로그 제목: 밝은 하늘색
    private static final Color COLOR_ITEM_TITLE = new Color(0xF4D03F);      // 항목 제목: 금색 계열
    private static final Color COLOR_ITEM_DESC = new Color(0xEAECEE);       // 항목 설명: 밝은 회색
    private static final Color COLOR_SEPARATOR = new Color(0x1A5276);      // 구분선 색상
    private static final Color COLOR_BUTTON_BG = new Color(0x1E8449);       // 버튼 배경: 진한 녹색

    // 이모지별 색상
    private static final Color COLOR_MOVE    = new Color(0x5DADE2); // 파랑
    private static final Color COLOR_ATTACK  = new Color(0xF5B041); // 주황
    private static final Color COLOR_ITEM    = new Color(0x48C9B0); // 청록
    private static final Color COLOR_UPGRADE = new Color(0x58D68D); // 녹색
    private static final Color COLOR_BOSS    = new Color(0xEC7063); // 빨강
    private static final Color COLOR_PAUSE   = new Color(0xAEB6BF); // 회색

    // 폰트 상수
    private static final Font FONT_DIALOG_TITLE = new Font("Malgun Gothic", Font.BOLD, 24);
    private static final Font FONT_ITEM_TITLE = new Font("Malgun Gothic", Font.BOLD, 16);
    private static final Font FONT_ITEM_DESC = new Font("Malgun Gothic", Font.PLAIN, 14);
    private static final Font FONT_EMOJI = new Font("Segoe UI Emoji", Font.PLAIN, 28);


    public GameHelpDialog(JFrame parent) {
        super(parent, "게임 도움말", true);

        // --- 다이얼로그 기본 설정 ---
        setLayout(new BorderLayout());
        // setPreferredSize()를 제거하여 pack()이 크기를 결정하도록 함
        setResizable(false);
        getContentPane().setBackground(COLOR_BACKGROUND);

        // --- 상단 제목 ---
        JLabel titleLabel = new JLabel("🎮 지구방위대 도움말 🎮", SwingConstants.CENTER);
        titleLabel.setFont(FONT_DIALOG_TITLE);
        titleLabel.setForeground(COLOR_DIALOG_TITLE);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 15, 0));
        add(titleLabel, BorderLayout.NORTH);

        // --- 중앙 도움말 목록 패널 ---
        JPanel contentPanel = new JPanel();
        contentPanel.setBackground(COLOR_BACKGROUND);
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(10, 30, 10, 30));

        // 도움말 항목들 추가
        contentPanel.add(createHelpItem("🚀", "이동", "좌우 방향키를 사용하여 우주선을 자유롭게 조종하세요.", COLOR_MOVE));
        contentPanel.add(createHelpItem("💥", "공격", "위쪽 방향키를 눌러 강력한 미사일을 발사하여 적들을 격파하세요.", COLOR_ATTACK));
        contentPanel.add(createHelpItem("💎", "아이템", "스테이지 시작 전, 상점에서 다양한 아이템을 구매하면 게임을 더 유리하게 이끌 수 있습니다.", COLOR_ITEM));
        contentPanel.add(createHelpItem("🔧", "강화", "획득한 골드를 사용해서 우주선과 미사일을 업그레이드하여 더욱 강력해지세요.", COLOR_UPGRADE));
        contentPanel.add(createHelpItem("👹", "보스전", "스테이지의 마지막에는 강력한 보스가 등장합니다! 모든 공격 패턴을 파악하고 격퇴하세요.", COLOR_BOSS));
        contentPanel.add(createHelpItem("ESC", "일시정지", "게임 플레이 중 ESC 키를 누르면 일시정지 메뉴가 나타납니다. 잠시 쉬거나 메인 화면으로 돌아갈 수 있습니다.", COLOR_PAUSE));
        
        // --- JScrollPane을 제거하고 contentPanel을 직접 추가 ---
        add(contentPanel, BorderLayout.CENTER);


        // --- 하단 닫기 버튼 ---
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 15));
        buttonPanel.setBackground(COLOR_BACKGROUND);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10,0,15,0)); // 상하 여백 추가

        JButton closeButton = new JButton("확인했습니다!");
        closeButton.setFont(new Font("Malgun Gothic", Font.BOLD, 14));
        closeButton.setBackground(COLOR_BUTTON_BG);
        closeButton.setForeground(Color.WHITE);
        closeButton.setFocusPainted(false);
        closeButton.setPreferredSize(new Dimension(160, 45));
        closeButton.addActionListener(e -> dispose());
        buttonPanel.add(closeButton);
        add(buttonPanel, BorderLayout.SOUTH);
        
        // --- pack() 호출: 모든 내용물이 보이도록 창 크기를 자동으로 맞춤 ---
        pack();
        setLocationRelativeTo(parent);
    }

    /**
     * 각 도움말 항목 UI(아이콘, 제목, 설명)를 생성하는 헬퍼 메소드
     * (이 메소드는 변경할 필요 없이 그대로 사용합니다)
     */
    private JPanel createHelpItem(String emoji, String title, String description, Color emojiColor) {
        JPanel itemPanel = new JPanel(new BorderLayout(20, 0));
        itemPanel.setBackground(COLOR_BACKGROUND);
        itemPanel.setBorder(BorderFactory.createCompoundBorder(
            new MatteBorder(0, 0, 1, 0, COLOR_SEPARATOR),
            BorderFactory.createEmptyBorder(15, 10, 15, 10)
        ));

        JLabel emojiLabel = new JLabel(emoji);
        emojiLabel.setFont(FONT_EMOJI);
        emojiLabel.setForeground(emojiColor);
        itemPanel.add(emojiLabel, BorderLayout.WEST);

        JPanel textPanel = new JPanel();
        textPanel.setOpaque(false);
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(FONT_ITEM_TITLE);
        titleLabel.setForeground(COLOR_ITEM_TITLE);

        JLabel descriptionLabel = new JLabel("<html><p style='width: 480px;'>" + description + "</p></html>");
        descriptionLabel.setFont(FONT_ITEM_DESC);
        descriptionLabel.setForeground(COLOR_ITEM_DESC);

        textPanel.add(titleLabel);
        textPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        textPanel.add(descriptionLabel);

        itemPanel.add(textPanel, BorderLayout.CENTER);

        return itemPanel;
    }
}