package shootingspaceship.ui; // UI 관련 클래스들을 모아두는 패키지

import javax.swing.*;   // Swing GUI 컴포넌트
import java.awt.*;      // AWT 그래픽, 레이아웃, 색상 등
import java.awt.event.ActionEvent;     // 버튼 클릭 등 액션 이벤트
import java.awt.event.ActionListener;  // 액션 이벤트 리스너 인터페이스
import java.util.HashMap; // 키-값 쌍으로 데이터 저장 (유효 코드와 보상 매핑)
import java.util.HashSet; // 중복 없는 데이터 저장 (사용된 코드 추적)

/**
 * 이벤트 코드를 입력받아 보상을 지급하는 JDialog 클래스.
 * - 모달 다이얼로그로, 이 창이 활성화된 동안 부모 창 조작 불가.
 * - 미리 정의된 유효한 이벤트 코드 목록(VALID_EVENT_CODES)과 보상(골드)을 가짐.
 * - 이미 사용된 코드는 중복 지급되지 않도록 관리 (usedEventCodes).
 *   (현재 usedEventCodes는 static으로 프로그램 실행 중에만 유지, 영구 저장은 AppFrame 레벨에서 필요)
 */
public class EventCodeDialog extends JDialog {

    // --- 멤버 변수 ---
    private AppFrame parentFrame; // 부모 AppFrame 참조 (골드 지급, UI 갱신 등)
    private JTextField codeField; // 사용자로부터 이벤트 코드를 입력받는 텍스트 필드
    private JLabel messageLabel;  // 코드 처리 결과(성공, 실패, 이미 사용 등)를 표시하는 레이블

    // 유효한 이벤트 코드와 해당 코드 입력 시 지급될 골드 보상을 매핑하는 HashMap
    // static final: 클래스 로딩 시 초기화되며, 모든 인스턴스가 공유하고 변경 불가.
    private static final HashMap<String, Integer> VALID_EVENT_CODES = new HashMap<>();
    static { // static 초기화 블록: 클래스 로딩 시 단 한 번 실행됨
        VALID_EVENT_CODES.put("JAVA7TEAM", 10000);
        VALID_EVENT_CODES.put("OPENBETA", 500);
        VALID_EVENT_CODES.put("WELCOME", 200);
        VALID_EVENT_CODES.put("GOLDENKEY", 777); // 예시 코드 추가
    }

    // 이미 사용된 이벤트 코드를 저장하는 HashSet (중복 지급 방지용)ㅁㅁㅇㅁㅇㄴㅇ
    // static: 모든 EventCodeDialog 인스턴스가 이 Set을 공유.
    // (주의) 프로그램 종료 시 내용이 사라짐. 영구적으로 사용된 코드 정보를 관리하려면
    // AppFrame의 사용자별 데이터 저장/로드 메커니즘에 포함시켜야 함.
    private static HashSet<String> usedEventCodes = new HashSet<>(); 
    // TODO: usedEventCodes를 AppFrame의 사용자별 데이터로 관리하도록 개선 필요 (선택적 과제)

    /**
     * EventCodeDialog 생성자.
     * 다이얼로그의 UI를 구성하고 이벤트 리스너를 설정.
     * @param owner 이 다이얼로그를 소유하는 부모 프레임 (보통 AppFrame)
     */
    public EventCodeDialog(AppFrame owner) {
        super(owner, "이벤트 코드 입력", true); // 부모, 창 제목, 모달(true) 설정
        this.parentFrame = owner;

        // --- UI 기본 설정 ---
        setLayout(new BorderLayout(10, 15)); // 전체 레이아웃, 컴포넌트 간 간격 (수평10, 수직15)
        setPreferredSize(new Dimension(400, 220)); // 다이얼로그 선호 크기
        setLocationRelativeTo(owner); // 부모 프레임 중앙에 표시
        setResizable(false); // 크기 조절 불가
        // 다이얼로그 배경색 설정 (선택적)
        // getContentPane().setBackground(new Color(0xF0F0F0)); 

        // 1. 상단 패널: 코드 입력 레이블과 텍스트 필드
        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 5)); // 가운데 정렬, 컴포넌트 간 간격
        inputPanel.setBorder(BorderFactory.createEmptyBorder(15, 10, 5, 10)); // 내부 여백
        // inputPanel.setOpaque(false); // 만약 getContentPane 배경색을 사용하고 싶다면

        JLabel codeInfoLabel = new JLabel("이벤트 코드를 입력하세요:");
        codeInfoLabel.setFont(new Font("Malgun Gothic", Font.PLAIN, 14));
        codeField = new JTextField(18); // 텍스트 필드 너비 (컬럼 수 기준)
        codeField.setFont(new Font("Consolas", Font.PLAIN, 14));

        inputPanel.add(codeInfoLabel);
        inputPanel.add(codeField);

        // 2. 중앙 패널: 결과 메시지 표시 레이블
        messageLabel = new JLabel("코드를 입력하고 [확인] 버튼을 누르세요.", SwingConstants.CENTER);
        messageLabel.setFont(new Font("Malgun Gothic", Font.BOLD, 13));
        messageLabel.setForeground(Color.BLUE.darker());
        messageLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // 3. 하단 패널: [확인], [취소] 버튼
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 15, 10));
        // buttonPanel.setOpaque(false);

        JButton confirmButton = new JButton("확인");
        confirmButton.setFont(new Font("Malgun Gothic", Font.BOLD, 13));
        JButton cancelButton = new JButton("취소");
        cancelButton.setFont(new Font("Malgun Gothic", Font.BOLD, 13));

        // "확인" 버튼 클릭 시 이벤트 처리
        confirmButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                processEventCode(); // 입력된 코드 처리 메소드 호출
            }
        });

        // "취소" 버튼 클릭 시 이벤트 처리
        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                setVisible(false); // 다이얼로그 창을 숨김
                dispose();         // 다이얼로그와 관련된 모든 리소스 해제 (창을 완전히 닫음)
            }
        });

        buttonPanel.add(confirmButton);
        buttonPanel.add(cancelButton);

        // --- 컴포넌트들을 다이얼로그에 추가 ---
        add(inputPanel, BorderLayout.NORTH);    // 상단에 입력 패널
        add(messageLabel, BorderLayout.CENTER); // 중앙에 메시지 레이블
        add(buttonPanel, BorderLayout.SOUTH);   // 하단에 버튼 패널

        // Enter 키를 누르면 "확인" 버튼이 동작하도록 설정
        getRootPane().setDefaultButton(confirmButton);

        pack(); // 컴포넌트들의 PreferredSize에 맞게 다이얼로그 창 크기 최종 조절
    }

    /**
     * 사용자가 입력한 이벤트 코드를 검증하고 처리하는 메소드.
     * - 코드 유효성 검사.
     * - 이미 사용된 코드인지 검사.
     * - 유효하고 미사용 코드일 경우, 보상(골드) 지급 및 사용 처리.
     * - 결과 메시지를 messageLabel에 표시.
     */
    private void processEventCode() {
        String enteredCode = codeField.getText().trim().toUpperCase(); // 입력값 공백 제거 및 대문자 변환

        if (enteredCode.isEmpty()) { // 코드가 입력되지 않은 경우
            messageLabel.setText("코드를 입력해주세요.");
            messageLabel.setForeground(Color.RED);
            codeField.requestFocusInWindow(); // 다시 입력 필드에 포커스
            return;
        }

        // 1. 유효한 코드인지 확인 (VALID_EVENT_CODES 맵에 키가 존재하는지)
        if (VALID_EVENT_CODES.containsKey(enteredCode)) {
            // 2. 이미 사용된 코드인지 확인 (usedEventCodes Set에 포함되어 있는지)
            if (usedEventCodes.contains(enteredCode)) {
                messageLabel.setText("'" + enteredCode + "' 코드는 이미 사용되었습니다.");
                messageLabel.setForeground(Color.ORANGE.darker());
            } else { // 유효하고 아직 사용되지 않은 코드인 경우
                int rewardGold = VALID_EVENT_CODES.get(enteredCode); // 해당 코드의 보상 골드 가져오기
                parentFrame.addGold(rewardGold); // AppFrame을 통해 골드 지급
                usedEventCodes.add(enteredCode);  // 이 코드를 '사용된 코드'로 등록 (중복 방지)

                messageLabel.setText("성공! '" + enteredCode + "' 코드로 " + rewardGold + " 골드가 지급되었습니다!");
                messageLabel.setForeground(new Color(0x008000)); // 진한 녹색 (성공)
                
                // MainPage의 골드 표시를 갱신하기 위해 (EventCodeDialog가 닫힌 후 MainPage가 다시 그려질 때 반영됨)
                // 또는 parentFrame에 골드 변경 리스너를 두거나, MainPage의 updateGoldDisplay를 직접 호출할 수 있음.
                // 현재는 EventCodeDialog 닫힐 때 MainPage의 ActionListener에서 updateGoldDisplay() 호출.
                // (이전 코드에서는 EventCodeDialog 생성 후 바로 updateGoldDisplay 호출했었음)
                // 더 확실한 방법은 AppFrame에 골드 변경을 알리는 리스너 패턴 사용.

                // 성공 후 입력 필드 비우고, 다이얼로그를 닫을지 계속 입력받을지 결정.
                // 여기서는 필드만 비우고 다이얼로그는 유지 (여러 코드 연속 입력 가능하도록)
                codeField.setText(""); 
                codeField.requestFocusInWindow();

                // 만약 성공 후 바로 다이얼로그를 닫고 싶다면 아래 주석 해제:
                // setVisible(false);
                // dispose();
            }
        } else { // 유효하지 않은 코드인 경우
            messageLabel.setText("'" + enteredCode + "'는 유효하지 않은 코드입니다. 다시 확인해주세요.");
            messageLabel.setForeground(Color.RED);
        }
    }
}