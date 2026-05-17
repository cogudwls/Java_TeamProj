package shootingspaceship; // 게임의 최상위 기본 패키지

import shootingspaceship.ui.AppFrame; // 게임의 메인 프레임 클래스 import

import javax.swing.UIManager;         // Swing UI의 LookAndFeel 관련 클래스
import javax.swing.plaf.FontUIResource; // UI 기본 폰트 리소스 클래스
import java.awt.Font;                 // AWT 폰트 클래스
import java.util.Enumeration;         // 컬렉션 요소 반복 접근용 인터페이스
import javax.swing.JOptionPane;       // 간단한 다이얼로그 표시용 Swing 클래스

/**
 * 게임을 시작하는 메인 실행 클래스(Launcher).
 * - 프로그램의 진입점(main 메소드)을 포함.
 * - 사용자 ID를 입력받음 (로그인 기능).
 * - Swing UI의 전역 기본 폰트를 설정.
 * - AppFrame(메인 게임 창)을 생성하고 화면에 표시하여 게임을 시작.
 */
public class Launcher {

    /**
     * 프로그램의 메인 시작점.
     * @param args 커맨드 라인 인자 (현재 게임에서는 사용되지 않음)
     */
    public static void main(String[] args) {
        try {
            FontUIResource baseFont = new FontUIResource("Malgun Gothic", Font.PLAIN, 16);
            Enumeration<Object> keys = UIManager.getDefaults().keys();
            while (keys.hasMoreElements()) {
                Object key = keys.nextElement();
                Object value = UIManager.get(key);
                if (value instanceof FontUIResource) { // UI 기본값 중 FontUIResource인 것들만 대상
                    Font oldFont = (Font) value;
                    // 기존 폰트의 스타일(굵게, 기울임 등)은 유지하면서 폰트 이름과 크기만 변경
                    UIManager.put(key, new FontUIResource(baseFont.getFontName(), oldFont.getStyle(), baseFont.getSize()));
                }
            }
        } catch (Exception e) {
            System.err.println("기본 UI 폰트 설정 중 오류 발생: " + e.getMessage());
            // 폰트 설정 실패 시에도 프로그램은 계속 진행 (시스템 기본 폰트 사용)
        }

        // 2. 사용자 ID 입력 받기
        String userId = null;
        while (userId == null || userId.trim().isEmpty()) { // ID가 입력되거나, 비어있지 않을 때까지 반복
            // JOptionPane을 사용하여 간단한 입력 다이얼로그 표시
            userId = JOptionPane.showInputDialog(null, "사용자 ID를 입력하세요:", "로그인", JOptionPane.PLAIN_MESSAGE);
            
            if (userId == null) { // 사용자가 '취소(Cancel)' 또는 창의 'X' 버튼을 누른 경우
                System.out.println("로그인이 취소되었습니다. 프로그램을 종료합니다.");
                System.exit(0); // 프로그램 즉시 종료
            }
            if (userId.trim().isEmpty()) { // ID를 입력하지 않고 '확인'을 누른 경우
                JOptionPane.showMessageDialog(null, "ID는 비워둘 수 없습니다. 다시 입력해주세요.", "입력 오류", JOptionPane.ERROR_MESSAGE);
            }
        }
        
        // SwingUtilities.invokeLater 내부에서 사용하기 위해 final 변수로 복사
        // (람다 표현식에서 외부 지역 변수 참조 시 effectively final이어야 함)
        final String finalUserId = userId; 

        // 3. AppFrame 생성 및 게임 시작 (Swing EDT에서 실행되도록 보장)
        javax.swing.SwingUtilities.invokeLater(() -> {
            // AppFrame 인스턴스를 생성 (사용자 ID 전달)하고 화면에 표시하여 게임 시작
            new AppFrame(finalUserId).setVisible(true);
        });
    }
}