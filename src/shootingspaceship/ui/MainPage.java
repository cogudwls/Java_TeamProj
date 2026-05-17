package shootingspaceship.ui; // UI 관련 클래스들을 모아두는 패키지

import javax.sound.sampled.*; // 사운드(BGM) 처리를 위한 API
import javax.swing.*;         // Swing GUI 컴포넌트
import java.awt.*;          // AWT 그래픽, 레이아웃, 이벤트 등
import java.awt.event.*;      // AWT 이벤트 리스너

// import javax.imageio.ImageIO; // ImageIcon을 직접 사용하므로 ImageIO는 현재 불필요

/**
 * 게임의 메인 시작 화면을 담당하는 JPanel 클래스.
 * - 애니메이션 GIF 배경 표시.
 * - 게임 시작, 이벤트 코드 입력, 도움말, 게임 종료 등의 메뉴 버튼 제공.
 * - BGM 재생 및 볼륨 조절 기능 포함.
 * - BGM 클립(Clip)은 static으로 관리하여 MainPage 인스턴스가 여러 번 생성되어도
 *   BGM이 중복 재생되거나 끊기지 않도록 처리.
 * - 페이지 크기는 고정값(PAGE_WIDTH, PAGE_HEIGHT)을 사용하며, GIF 배경도 이 크기에 맞춰 준비되어야 함.
 */
public class MainPage extends JPanel {
    // --- 의존 객체 및 멤버 변수 ---
    private AppFrame parentFrame; // 부모 AppFrame 참조 (페이지 전환, 데이터 접근 등)
    
    // BGM 관련: static으로 선언하여 모든 MainPage 인스턴스가 공유 (BGM 중복 방지)
    private static Clip bgmClip; 
    private static FloatControl volumeControl; // BGM 볼륨 조절 컨트롤러

    private JSlider volumeSlider; // BGM 볼륨 조절용 UI 슬라이더
    private JLabel goldLabel;     // 플레이어 보유 골드 표시 레이블

    private ImageIcon backgroundImageIcon; // 배경으로 사용될 애니메이션 GIF 아이콘

    // --- UI 상수 ---
    // MainPage의 고정 크기
    private static final int PAGE_WIDTH = 600;  // 페이지 너비
    private static final int PAGE_HEIGHT = 600; // 페이지 높이

    // UI 색상 상수
    private static final Color PRIMARY_TEXT_COLOR = new Color(0xE0E0E0); // 기본 텍스트용 밝은 회색
    private static final Color TITLE_COLOR = new Color(0x7DF9FF);        // 타이틀용 밝은 청록색
    private static final Color GOLD_COLOR = new Color(0xFFD700);         // 골드 표시용 금색
    private static final Color BUTTON_BG_COLOR = new Color(0x2C3E50);    // 버튼 배경용 어두운 남색
    private static final Color BUTTON_TEXT_COLOR = Color.WHITE;          // 버튼 텍스트용 흰색

    /**
     * MainPage 생성자.
     * UI 컴포넌트들을 초기화하고 배치하며, 배경 GIF 및 BGM을 로드.
     * @param frame 부모 AppFrame 객체
     */
    public MainPage(AppFrame frame) {
        this.parentFrame = frame;
        setPreferredSize(new Dimension(PAGE_WIDTH, PAGE_HEIGHT)); // 패널의 고정 크기 설정

        // 1. 배경 GIF 로드 시도
        try {
            java.net.URL imgUrl = getClass().getResource("/img/main_background.gif");
            if (imgUrl != null) {
                backgroundImageIcon = new ImageIcon(imgUrl);
            } else { // 리소스 경로에서 파일을 찾지 못한 경우
                System.err.println("메인 배경 GIF 파일을 로드할 수 없습니다. 기본 배경이 사용됩니다.");
                backgroundImageIcon = null;
            }
        } catch (Exception e) { // 기타 예외 발생 시 (파일 손상 등)
            System.err.println("메인 배경 GIF 로딩 중 오류 발생: " + e.getMessage());
            e.printStackTrace();
            backgroundImageIcon = null; // 로딩 실패 시 null로 설정하여 기본 배경 그리도록 유도
        }

        // 2. 레이아웃 설정 및 컴포넌트 추가
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS)); // 수직 정렬 레이아웃
        // 페이지 전체의 상하좌우 여백 설정 (페이지 크기 기준으로 비율 설정)
        setBorder(BorderFactory.createEmptyBorder(PAGE_HEIGHT / 12, PAGE_WIDTH / 10, PAGE_HEIGHT / 12, PAGE_WIDTH / 10));

        // 골드 표시 레이블
        goldLabel = new JLabel("My Gold: " + parentFrame.getGold() + " G");
        goldLabel.setFont(new Font("Consolas", Font.BOLD, 22));
        goldLabel.setForeground(GOLD_COLOR);
        goldLabel.setAlignmentX(Component.CENTER_ALIGNMENT); // 가운데 정렬
        add(goldLabel);
        add(Box.createRigidArea(new Dimension(0, PAGE_HEIGHT / 20))); // 다음 컴포넌트와의 간격

        // 게임 타이틀 이미지 레이블
        ImageIcon titleImageIcon = null; // 타이틀 이미지 아이콘
        JLabel titleImageLabel;          // 이미지를 표시할 레이블

        try {
            // 리소스 경로에서 타이틀 이미지 로드
            java.net.URL imgUrl = getClass().getResource("/img/label/titleImg.png");
            if (imgUrl != null) {
                titleImageIcon = new ImageIcon(imgUrl);
                // 이미지 크기 조절
                java.awt.Image originalImage = titleImageIcon.getImage();
                java.awt.Image scaledImage = originalImage.getScaledInstance(400, 100, java.awt.Image.SCALE_SMOOTH);
                titleImageIcon = new ImageIcon(scaledImage); // 크기가 조절된 이미지로 ImageIcon 업데이트
                titleImageLabel = new JLabel(titleImageIcon); // 크기가 조절된 이미지로 레이블 생성
            } else {
                System.err.println("타이틀 이미지를 찾을 수 없습니다: /img/label/titleImg.png. 텍스트로 대체합니다.");
                titleImageLabel = new JLabel("지구방위대"); // 이미지 로드 실패 시 텍스트로 대체
                titleImageLabel.setFont(new Font("Arial Black", Font.BOLD, 48)); // 텍스트 스타일 설정
                titleImageLabel.setForeground(TITLE_COLOR);                   // 텍스트 색상 설정
            }
        } catch (Exception e) {
            System.err.println("타이틀 이미지 로딩 중 오류 발생: " + e.getMessage());
            e.printStackTrace();
            titleImageLabel = new JLabel("지구방위대"); // 로딩 중 예외 발생 시 텍스트로 대체
            titleImageLabel.setFont(new Font("Arial Black", Font.BOLD, 48));
            titleImageLabel.setForeground(Color.RED); // 에러 표시는 빨간색으로
        }

        titleImageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        titleImageLabel.setToolTipText("은하계 최고의 슈터가 되어보세요!"); // 툴팁은 그대로 유지 가능
        add(titleImageLabel);
        add(Box.createRigidArea(new Dimension(0, PAGE_HEIGHT / 12)));

        // 메뉴 버튼들 추가
        addButton("게임 시작", e -> { // "게임 시작" 버튼 클릭 시
//            stopBgmGlobal(); // 메인 페이지 BGM 정지 (다른 화면으로 넘어가므로)
            parentFrame.showGameSetupPage(); // AppFrame에 게임 설정 페이지 표시 요청
        });
        addButton("이벤트", e -> { // "이벤트 코드" 버튼 클릭 시
            EventCodeDialog eventDialog = new EventCodeDialog(parentFrame); // 이벤트 코드 입력 다이얼로그 생성
            eventDialog.setVisible(true); // 다이얼로그 표시 (모달)
            updateGoldDisplay(); // 다이얼로그 닫힌 후 골드 표시 갱신
        });
        addButton("도움말", e -> { // "도움말" 버튼 클릭 시
            new GameHelpDialog(parentFrame).setVisible(true); // 도움말 다이얼로그 생성 및 표시
        });
        addButton("게임 종료", e -> System.exit(0)); // "게임 종료" 버튼 클릭 시 프로그램 종료

        add(Box.createVerticalGlue()); // 하단 BGM 컨트롤과 버튼 그룹 사이에 유동적인 공간 추가

        // BGM 볼륨 조절 UI 패널
        JPanel soundPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5)); // 가운데 정렬, 컴포넌트 간 간격
        soundPanel.setOpaque(false); // 배경 GIF가 보이도록 패널 배경 투명 처리
        soundPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel volumeLabel = new JLabel("BGM Volume:");
        volumeLabel.setFont(new Font("Consolas", Font.PLAIN, 14));
        volumeLabel.setForeground(PRIMARY_TEXT_COLOR);

        // 볼륨 슬라이더 초기값 설정 (이전에 설정된 BGM 볼륨이 있다면 그 값으로)
        int initialVolume = 50; // 기본값 50
        if (volumeControl != null) { // BGM 볼륨 컨트롤러가 이미 존재한다면 (이전에 MainPage가 로드된 적 있다면)
            float currentDb = volumeControl.getValue();
            float minDb = volumeControl.getMinimum();
            float maxDb = volumeControl.getMaximum();
            if (maxDb > minDb) { // 유효한 dB 범위인지 확인
                initialVolume = (int) (((currentDb - minDb) / (maxDb - minDb)) * 100); // dB값을 0-100 스케일로 변환
            }
        }
        volumeSlider = new JSlider(0, 100, initialVolume); // 최소0, 최대100, 초기값 설정
        volumeSlider.setPreferredSize(new Dimension(180, 25)); // 슬라이더 크기
        volumeSlider.setOpaque(false); // 슬라이더 배경 투명 처리
        volumeSlider.addChangeListener(ev -> { // 슬라이더 값 변경 시 이벤트 처리 (람다식, 매개변수명 ev)
            if (volumeControl != null) { // 볼륨 컨트롤러가 유효하면
                setClipVolume(volumeSlider.getValue()); // BGM 볼륨 변경
            }
        });
        soundPanel.add(volumeLabel);
        soundPanel.add(volumeSlider);
        add(soundPanel); // 메인 패널에 사운드 패널 추가
        add(Box.createRigidArea(new Dimension(0, PAGE_HEIGHT / 30))); // 최하단 여백

        // 3. BGM 로드 및 재생
        loadAndPlayBgm();
    }

    /**
     * 패널의 배경을 그림. JPanel의 paintComponent를 오버라이드.
     * 배경 GIF 아이콘이 있으면 그것을 그리고, 없으면 기본 그라데이션 배경을 그림.
     * @param g Graphics 컨텍스트
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g); // 상위 클래스의 paintComponent 호출 (필수적인 기본 그리기 작업 수행)
        if (backgroundImageIcon != null) {
            // ImageIcon의 paintIcon 메소드를 사용하여 (0,0) 위치에 GIF 애니메이션을 그림.
            // 패널 크기와 GIF 크기가 정확히 일치해야 잘림이나 여백 없이 꽉 채워짐.
            backgroundImageIcon.paintIcon(this, g, 0, 0);
        } else {
            // 배경 GIF 로드 실패 또는 없을 경우, 대체 배경(그라데이션)을 그림.
            Graphics2D g2d = (Graphics2D) g;
            g2d.setPaint(new GradientPaint(0, 0, new Color(0x102030), 0, getHeight(), new Color(0x304050)));
            g2d.fillRect(0, 0, getWidth(), getHeight());
        }
    }

    /**
     * 스타일이 적용된 버튼을 생성하여 메인 패널에 추가하는 헬퍼 메소드.
     * @param text 버튼에 표시될 텍스트
     * @param actionListener 버튼 클릭 시 실행될 ActionListener
     */
    private void addButton(String text, ActionListener actionListener) {
        JButton button = new JButton(text);
        button.setFont(new Font("Malgun Gothic", Font.BOLD, 18)); // 버튼 폰트
        button.setAlignmentX(Component.CENTER_ALIGNMENT); // 가운데 정렬
        button.setMargin(new Insets(10, 30, 10, 30)); // 버튼 내부 텍스트와 테두리 사이 여백
        button.setBackground(BUTTON_BG_COLOR);       // 버튼 배경색
        button.setForeground(BUTTON_TEXT_COLOR);     // 버튼 글자색
        button.setFocusPainted(false); // 포커스 받았을 때 테두리 표시 안 함
        // 버튼 테두리 스타일 (외부선 + 내부 여백)
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BUTTON_BG_COLOR.brighter(), 1), // 약간 밝은 색의 외부선
            BorderFactory.createEmptyBorder(5, 5, 5, 5) // 외부선과 버튼 내용 사이 여백
        ));
        // 마우스 오버 시 버튼 배경색 살짝 밝게 변경하는 효과
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(BUTTON_BG_COLOR.brighter().brighter());
            }
            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(BUTTON_BG_COLOR);
            }
        });
        button.addActionListener(actionListener); // 이벤트 리스너 등록
        add(button); // 메인 패널에 버튼 추가
        add(Box.createRigidArea(new Dimension(0, 20))); // 다음 버튼과의 수직 간격
    }

    /**
     * BGM 파일을 로드하고 재생 (static bgmClip 사용).
     * 이미 로드/재생 중이면 중복 실행 방지.
     */
    private void loadAndPlayBgm() {
        // 이미 BGM 클립이 로드되어 열려있는 경우
        if (bgmClip != null && bgmClip.isOpen()) {
            if (!bgmClip.isRunning()) { // 재생 중이 아니라면 (예: stop 후 다시 MainPage로 돌아온 경우)
                bgmClip.loop(Clip.LOOP_CONTINUOUSLY); // 다시 무한 반복 재생
            }
            // 현재 슬라이더 값으로 볼륨 재설정 (MainPage 인스턴스 재생성 시 이전 볼륨 유지)
            if (volumeControl != null && volumeSlider != null) {
                 setClipVolume(volumeSlider.getValue());
            }
            return; // 이미 처리되었으므로 종료
        }

        // BGM 클립이 없거나 닫혀있으면 새로 로드
        try {
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(
                getClass().getResource("/bgm/mainPageBGM.wav") // BGM 파일 경로
            );
            if (audioStream == null) { // 파일 못 찾으면
                System.err.println("BGM 파일을 찾을 수 없습니다. (mainPageBGM.wav)");
                return;
            }
            bgmClip = AudioSystem.getClip(); // static 필드에 새 Clip 할당
            bgmClip.open(audioStream);       // 오디오 스트림 열기

            if (bgmClip.isControlSupported(FloatControl.Type.MASTER_GAIN)) { // 볼륨 조절 지원 확인
                volumeControl = (FloatControl) bgmClip.getControl(FloatControl.Type.MASTER_GAIN); // static 필드
                if (volumeSlider != null) { // 슬라이더가 이미 생성되었다면 현재 값으로 볼륨 설정
                    setClipVolume(volumeSlider.getValue());
                }
            } else { // 볼륨 조절 미지원 시
                System.err.println("MASTER_GAIN 볼륨 컨트롤을 지원하지 않습니다.");
                volumeControl = null;
            }
            bgmClip.loop(Clip.LOOP_CONTINUOUSLY); // BGM 무한 반복 재생
        } catch (Exception e) { // 모든 종류의 예외 포괄 처리 (UnsupportedAudioFileException, IOException, LineUnavailableException 등)
             System.err.println("BGM 로드/재생 중 오류: " + e.getMessage());
             e.printStackTrace();
        }
    }

    /**
     * (static) 메인 페이지 BGM을 정지하고 관련 리소스를 해제.
     * 다른 화면으로 전환되어 MainPage BGM이 더 이상 필요 없을 때 호출.
     */
    public static void stopBgmGlobal() {
        if (bgmClip != null) {
            if (bgmClip.isRunning()) {
                bgmClip.stop(); // 재생 중지
            }
            bgmClip.close();    // Clip 리소스 해제
            bgmClip = null;     // 다음 로드를 위해 null로 설정
            volumeControl = null; // 볼륨 컨트롤러도 null로 설정
        }
    }

    /**
     * 슬라이더 값(0-100)에 따라 BGM 클립의 볼륨을 조절 (static volumeControl 사용).
     * @param value 새로운 볼륨 값 (0 ~ 100)
     */
    private void setClipVolume(int value) {
        if (volumeControl == null) return; // 볼륨 컨트롤러 없으면 조절 불가
        float minDb = volumeControl.getMinimum(); // dB 단위 최소 볼륨
        float maxDb = volumeControl.getMaximum(); // dB 단위 최대 볼륨
        if (maxDb <= minDb) return; // 유효하지 않은 dB 범위면 조절 불가

        // 0-100 값을 dB 값으로 변환 (선형 비례)
        float newVolumeDb = minDb + ( (float)value / 100.0f ) * (maxDb - minDb);
        newVolumeDb = Math.min(maxDb, Math.max(minDb, newVolumeDb)); // 유효 dB 범위 내로 제한
        volumeControl.setValue(newVolumeDb); // 실제 볼륨 적용
    }

    /**
     * 화면 상단의 골드 표시 레이블을 현재 AppFrame의 골드 값으로 갱신.
     */
    public void updateGoldDisplay() {
        if (goldLabel != null && parentFrame != null) {
            goldLabel.setText("My Gold: " + parentFrame.getGold() + " G");
        }
    }

    /**
     * 이 패널이 화면에서 제거될 때 호출됨 (AppFrame에서 다른 패널로 교체 시).
     * (선택적) 여기서 BGM을 중지할 수 있으나, "게임 시작" 버튼 등에서 이미 처리하고 있음.
     * 만약 이 MainPage가 다른 경로로 화면에서 사라지는 경우가 있다면 여기서 BGM 중지 필요.
     */
    @Override
    public void removeNotify() {
        super.removeNotify();
        // "게임 시작" 버튼에서 stopBgmGlobal()을 호출하므로,
        // 일반적인 페이지 전환 시에는 여기서 BGM을 또 중지할 필요는 없음.
        // 만약 AppFrame에서 MainPage를 명시적으로 숨기거나 제거하는 다른 로직이 있다면 고려.
        // stopBgmGlobal(); 
    }
}