package shootingspaceship.ui; // UI 관련 클래스들을 모아두는 패키지

import javax.swing.*;         // Swing GUI 컴포넌트
import shootingspaceship.model.Stage; // 스테이지 클리어 정보 접근을 위해 import

import java.awt.*;          // AWT 그래픽, 레이아웃, 색상 등
// import java.awt.event.*; // ActionListener는 람다식으로 처리하므로 직접적인 import 불필요

/**
 * 플레이할 스테이지를 선택하는 화면을 제공하는 JPanel 클래스.
 * - 각 스테이지는 썸네일 이미지와 함께 라디오 버튼으로 표시됨.
 * - Stage 클래스의 static 클리어 정보(`Stage.getStageClear(i)`)를 참조하여,
 *   클리어하지 않은 스테이지는 비활성화하고 잠금 아이콘을 표시.
 * - "선택 완료" 버튼 클릭 시 선택된 스테이지 정보를 AppFrame에 전달하고 게임 화면으로 전환.
 * - "이전으로" 버튼 클릭 시 게임 설정 페이지(GameSetupPage)로 돌아감.
 */
public class StageSelectPage extends JPanel {
    // --- 멤버 변수 ---
    private AppFrame parentFrame; // 부모 AppFrame 참조 (페이지 전환, 선택된 스테이지 정보 전달)
    private int currentSelectedStageIndex = -1; // 현재 UI에서 선택된 스테이지 인덱스 (초기값: 선택 없음)

    // 각 스테이지별 썸네일 이미지 리소스 경로 배열
    private String[] stageThumbnailPaths = {
        "/img/menu_desert.png", // 스테이지 1 썸네일
        "/img/menu_forest.png", // 스테이지 2 썸네일
        "/img/menu_sea.png",    // 스테이지 3 썸네일
        "/img/menu_space.png"   // 스테이지 4 썸네일
    };
    // 잠긴 스테이지에 표시할 잠금 아이콘 이미지 리소스 경로
    private String lockImagePath ="/img/menu_lock.png"; 
    // 화면에 표시될 각 스테이지 이름 배열
    private String[] stageDisplayNames = {
        "사막 지대 (Stage 1)", 
        "고대 숲 (Stage 2)", 
        "심해 유적 (Stage 3)", 
        "우주 정거장 (Stage 4)"
    };

    /**
     * StageSelectPage 생성자.
     * UI 컴포넌트들을 초기화하고 배치. AppFrame으로부터 현재 선택된 스테이지 인덱스를 가져옴.
     * @param parent 부모 AppFrame 객체
     */
    public StageSelectPage(AppFrame parent) {
        this.parentFrame = parent;
        // AppFrame에 저장된 (이전에 선택했거나 기본값인) 스테이지 인덱스를 가져와 초기 선택 상태로 반영
        this.currentSelectedStageIndex = parent.getSelectedStageIndex(); 

        // --- 기본 레이아웃 및 스타일 설정 ---
        setLayout(new BorderLayout(10, 20)); // 전체 레이아웃: BorderLayout, 컴포넌트 간 간격 (수평10, 수직20)
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20)); // 패널 전체의 내부 여백
        setPreferredSize(new Dimension(700, 350)); // 패널 선호 크기 (스테이지 4개 가로 배치 고려)

        // 1. 상단 제목 레이블
        JLabel titleLabel = new JLabel("플레이할 스테이지를 선택하세요", SwingConstants.CENTER); // 텍스트, 중앙 정렬
        titleLabel.setFont(new Font("Malgun Gothic", Font.BOLD, 24)); // 폰트
        add(titleLabel, BorderLayout.NORTH); // 패널 상단에 추가

        // 2. 중앙 스테이지 선택 영역 (GridLayout 사용)
        // GridLayout: 모든 셀이 동일한 크기를 갖도록 컴포넌트 배치 (1행, stageThumbnailPaths.length개의 열)
        JPanel stageGridPanel = new JPanel(new GridLayout(1, stageThumbnailPaths.length, 15, 15)); // 행, 열, 수평간격, 수직간격
        stageGridPanel.setBorder(BorderFactory.createEmptyBorder(10,0,10,0)); // 스테이지 그리드 패널 자체의 상하 여백
        
        ButtonGroup stageGroup = new ButtonGroup(); // 라디오 버튼들을 그룹화하여 하나만 선택되도록

        // 각 스테이지별 카드(이미지+라디오버튼) 생성 및 추가
        for (int i = 0; i < stageThumbnailPaths.length; ++i) {
            JPanel stageCard = new JPanel(new BorderLayout(5,5)); // 각 스테이지 카드 패널 (BorderLayout)
            stageCard.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY)); // 카드 테두리

            // 스테이지 썸네일 이미지 로드 및 레이블 생성
            ImageIcon icon = null;
            try {
                java.net.URL imgUrl = getClass().getResource(stageThumbnailPaths[i]);
                if (imgUrl != null) {
                    icon = new ImageIcon(imgUrl);
                } else {
                    System.err.println("스테이지 썸네일 로드 실패 (경로): " + stageThumbnailPaths[i]);
                }
            } catch (Exception e) {
                System.err.println("스테이지 썸네일 로딩 중 예외 (" + stageThumbnailPaths[i] + "): " + e.getMessage());
            }
            
            JLabel imageLabel;
            if (icon != null && icon.getImage() != null && icon.getIconWidth() > 0) { // 아이콘 유효성 검사
                imageLabel = new JLabel(icon);
            } else { // 아이콘 로드 실패 시 대체 텍스트 표시
                imageLabel = new JLabel("이미지 없음 (" + stageDisplayNames[i] + ")");
                imageLabel.setPreferredSize(new Dimension(120, 90)); // 기본 크기 지정 (선택적)
            }
            imageLabel.setHorizontalAlignment(SwingConstants.CENTER); // 이미지 레이블 내 이미지 중앙 정렬
            stageCard.add(imageLabel, BorderLayout.CENTER); // 카드 중앙에 이미지 추가

            // 스테이지 선택 라디오 버튼 생성
            JRadioButton radioButton = new JRadioButton(stageDisplayNames[i]);
            radioButton.setFont(new Font("Malgun Gothic", Font.PLAIN, 14));
            radioButton.setHorizontalAlignment(SwingConstants.CENTER); // 버튼 내 텍스트 중앙 정렬
            radioButton.setSelected(i == currentSelectedStageIndex); // 이전에 선택된 스테이지면 체크된 상태로

            // 스테이지 클리어 여부(Stage.getStageClear)에 따라 버튼 활성화 및 잠금 아이콘 처리
            boolean isStageUnlocked = Stage.getStageClear(i); // Stage 클래스의 static 메소드로 해금 여부 확인
            
            if (!isStageUnlocked) { // 스테이지가 잠겨있다면
                ImageIcon lockIcon = null;
                try { // 잠금 아이콘 로드
                    java.net.URL lockImgUrl = getClass().getResource(lockImagePath);
                    if (lockImgUrl != null) lockIcon = new ImageIcon(lockImgUrl);
                } catch (Exception e) { /* 예외 처리 생략 가능 (없으면 그냥 이미지 변경 안됨) */ }

                if (lockIcon != null && lockIcon.getIconWidth() > 0) { // 잠금 아이콘 로드 성공 시
                     // imageLabel의 아이콘을 썸네일 대신 잠금 아이콘으로 교체
                    imageLabel.setIcon(lockIcon);
                } else { // 잠금 아이콘 로드 실패 시
                    imageLabel.setText("잠김"); // 텍스트로 "잠김" 표시
                }
                radioButton.setEnabled(false); // 라디오 버튼 비활성화
            } else { // 스테이지가 해금되었다면
                radioButton.setEnabled(true);  // 라디오 버튼 활성화
            }
            
            final int stageIndex = i; // 람다식에서 사용하기 위해 final 변수로 복사
            radioButton.addActionListener(e -> currentSelectedStageIndex = stageIndex); // 선택 시 인덱스 업데이트
            
            stageGroup.add(radioButton); // 버튼 그룹에 추가
            stageCard.add(radioButton, BorderLayout.SOUTH); // 카드 하단에 라디오 버튼 추가
            stageGridPanel.add(stageCard); // 그리드 패널에 스테이지 카드 추가
        }
        add(stageGridPanel, BorderLayout.CENTER); // 패널 중앙에 스테이지 그리드 추가

        // 3. 하단 네비게이션 버튼 패널
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0)); // 버튼 가운데 정렬, 버튼 간 간격 20
        
        JButton startGameButton = new JButton("선택 완료! 게임 시작");
        startGameButton.setFont(new Font("Malgun Gothic", Font.BOLD, 16));
        startGameButton.addActionListener(e -> { // "게임 시작" 버튼 클릭 시
            if (currentSelectedStageIndex >= 0 && Stage.getStageClear(currentSelectedStageIndex)) { // 스테이지가 선택되었고, 해금된 상태인지 확인
                parentFrame.setSelectedStageIndex(currentSelectedStageIndex); // AppFrame에 선택된 스테이지 인덱스 저장
                parentFrame.showGameStage(); // AppFrame에 게임 화면 표시 요청
                MainPage.stopBgmGlobal();
            } else if (currentSelectedStageIndex < 0) { // 아무 스테이지도 선택하지 않은 경우
                JOptionPane.showMessageDialog(this, "스테이지를 먼저 선택해주세요!", "알림", JOptionPane.INFORMATION_MESSAGE);
            } else { // 선택은 했으나 잠긴 스테이지인 경우 (UI상으로는 선택 불가해야 함)
                JOptionPane.showMessageDialog(this, "선택한 스테이지는 아직 플레이할 수 없습니다.", "알림", JOptionPane.WARNING_MESSAGE);
            }
        });

        JButton backButton = new JButton("이전으로 (게임 설정)");
        backButton.setFont(new Font("Malgun Gothic", Font.PLAIN, 16));
        backButton.addActionListener(e -> parentFrame.showGameSetupPage()); // 게임 설정 페이지로 돌아가기

        buttonPanel.add(startGameButton);
        buttonPanel.add(backButton);
        add(buttonPanel, BorderLayout.SOUTH); // 패널 하단에 버튼 패널 추가
    }
}