package shootingspaceship.ui; // UI 관련 클래스들을 모아두는 패키지

// --- 교수님 제공 기본 클래스 ---
import shootingspaceship.Shootingspaceship; // 상속받을 기본 게임 패널 클래스
import shootingspaceship.Shot;             // 기본 총알 클래스 (isCollidedWithShot의 매개변수 타입)
import shootingspaceship.Enemy;            // 기본 적 클래스 (enemies 리스트의 요소 타입)

// --- 직접 구현한 모델 클래스 ---
import shootingspaceship.model.AdvancedPlayer;   // 확장된 플레이어 모델
import shootingspaceship.model.AdvancedShot;     // 확장된 총알 모델
import shootingspaceship.model.AdvancedEnemy;    // 확장된 적 모델
import shootingspaceship.model.BossEnemy;        // 보스 적 모델
import shootingspaceship.model.EnemyBullet;      // 적이 발사하는 총알 모델
import shootingspaceship.model.Score;            // 점수 관리 모델
import shootingspaceship.model.Stage;            // 스테이지 정보 관리 모델
import shootingspaceship.model.Item;             // 아이템 데이터 모델

// --- Swing 및 AWT 관련 클래스 ---
import javax.swing.Timer;          // 주기적 이벤트 발생용 Swing 타이머 (적 생성)
import javax.imageio.ImageIO;      // 이미지 파일 로딩
import javax.swing.ImageIcon;      // 이미지 아이콘 (이미지 로딩 및 표시)
import javax.swing.JOptionPane;    // 간단한 메시지 다이얼로그
import javax.swing.SwingUtilities; // Swing 유틸리티 (invokeLater 등)

import java.awt.Color;             // 색상
import java.awt.Dimension;         // 크기 (너비, 높이)
import java.awt.Font;              // 폰트
import java.awt.Graphics;          // 기본 그래픽 컨텍스트
import java.awt.Image;             // 이미지 객체
import java.awt.FontMetrics;       // 폰트 크기 및 문자열 너비 측정
// import java.awt.Point;          // 좌표 (현재 코드에서 직접 사용 안 함, 모델 클래스에서 사용)
import java.awt.event.ActionEvent;   // 액션 이벤트
import java.awt.event.ActionListener; // 액션 이벤트 리스너
import java.awt.event.KeyEvent;      // 키 이벤트
import java.awt.event.KeyListener;   // 키 이벤트 리스너
import java.awt.image.BufferedImage; // 버퍼 이미지 (파일에서 로드 시 사용)
import java.io.File;               // 파일 경로
import java.io.IOException;          // 입출력 예외
import java.util.ArrayList;        // 가변 크기 리스트
import java.util.Iterator;         // 컬렉션 순회용
import java.util.Random;           // 난수 생성
import java.awt.Graphics2D;        // 고급 2D 그래픽 기능

// --- 사운드(BGM) 관련 클래스 ---
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;

/**
 * 교수님의 Shootingspaceship 클래스를 확장하여 실제 게임 플레이 로직을 구현하는 JPanel.
 * - 새로운 게임 화면 크기 및 다양한 게임 요소(스테이지, 아이템 효과, 점수, HUD) 관리.
 * - 스테이지별 다른 배경 및 BGM 적용.
 * - 플레이어, 적, 총알 등의 객체 생성, 업데이트, 충돌 처리, 그리기 수행.
 * - 게임 일시정지, 게임오버, 스테이지 클리어 등의 상태 처리.
 * - 키 입력을 받아 플레이어 조작 및 아이템 사용.
 */
public class AdvancedShootingspaceship extends Shootingspaceship { // Shootingspaceship 상속

    // --- 게임 화면 크기 상수 ---
    private static final int NEW_GAME_WIDTH = 800;  // 새로운 게임 화면 너비
    private static final int NEW_GAME_HEIGHT = 800; // 새로운 게임 화면 높이

    // --- 주요 객체 참조 및 게임 요소 리스트 ---
    private AppFrame parentFrame; // 부모 AppFrame (페이지 전환, 골드/데이터 접근)
    private ArrayList<EnemyBullet> enemyBullets; // 적이 발사한 총알들을 담는 리스트

    // --- 게임 상태 및 설정 관련 필드 ---
    private Score scoreManager;         // 현재 게임 점수 관리 객체
    private int currentStageGold;       // 현재 스테이지에서 획득한 골드
    private Stage[] gameStages;         // 게임 내 모든 스테이지 설정 정보를 담는 배열
    private int currentStageIndex;      // 현재 플레이 중인 스테이지 인덱스
    private Stage currentStageConfig;   // 현재 스테이지의 설정 정보 객체 (gameStages[currentStageIndex])
    private int enemiesSpawnedThisStage; // 현재 스테이지에서 스폰된 일반 적의 수
    private boolean bossHasSpawned;     // 현재 스테이지에서 보스가 스폰되었는지 여부
    private Timer enemySpawnTimerUi;    // 주기적으로 적을 스폰시키는 Swing 타이머 (교수님 timer와 별개)
    
    private long playerInvincibleUntil = 0; // 플레이어 무적 상태 종료 시간 (밀리초, System.currentTimeMillis() 기준)
    private String activeEffectMessage = null; // 화면에 표시할 아이템 효과 등의 메시지
    private long effectMessageUntil = 0;      // 효과 메시지 표시 종료 시간

    // --- 배경 스크롤 관련 ---
    private Image[] backgroundImages;   // 스테이지별 배경 이미지 배열
    private int backgroundYPos;         // 현재 배경 이미지의 y 좌표 (스크롤 효과용)
    private final int backgroundScrollSpeed = 1; // 배경 스크롤 속도
    private int backgroundImageHeight = 1700; // 배경 이미지의 세로 크기 (스크롤 루프 계산용)
    private int backgroundImageWidth = 800;   // 배경 이미지의 가로 크기

    // --- UI (HUD, 메뉴) 관련 ---
    private Font hudFont = new Font("Malgun Gothic", Font.BOLD, 16);        // HUD용 폰트
    private Font pauseMenuFont = new Font("Malgun Gothic", Font.BOLD, 24);  // 일시정지 메뉴 제목용 폰트
    private Font pauseHelpFont = new Font("Malgun Gothic", Font.PLAIN, 16); // 일시정지 메뉴 옵션용 폰트
    private boolean gamePaused = false;         // 게임 일시정지 상태 플래그
    private int pauseMenuSelection = 0;         // 일시정지 메뉴에서 현재 선택된 항목 인덱스
    private boolean showExitMessage = false;    // 메인 화면 이동 전 팝업 메시지 표시 여부
    private String  exitMessage     = "";       // 팝업 메시지 내용
    private javax.swing.Timer exitTimer;        // 팝업 메시지 후 자동 화면 전환용 타이머

    // --- 기타 게임 로직 관련 ---
    private Random gameRandom;          // 게임 내 난수 생성용 (적 스폰 위치, 패턴 등)
    private ArrayList<Item> activeItems; // 현재 스테이지에 적용 중인 아이템 목록 (GameSetupPage에서 전달받음)
  
    // 적 이미지 경로 및 변형 관련 (EnemySpawner에서 사용)
    private boolean enemyVariationSwitch = false; // 일반 적 이미지 경로 번갈아 사용하기 위한 스위치
    private int enemyVariationHp;         // 적 HP 변형 시 사용 (현재 스포너 로직에서 직접 계산)
    private BufferedImage tempEnemyImageLoaded; // 스포너에서 임시로 로드하는 적 이미지 (필드명 수정: image -> tempEnemyImageLoaded)
    private String[] normalEnemyImageDirectory = { // 일반 적 이미지 파일 경로 배열 (스테이지별)
           "src/img/stage1_normalEnemy.png", // src/ 경로는 IDE 환경에 따라 문제될 수 있음. 리소스 경로 권장.
           "src/img/stage2_normalEnemy.png",
           "src/img/stage3_normalEnemy.png",
           "src/img/stage4_normalEnemy.png"
       };
    private String[] bossEnemyImageDirectory = { // 보스 적 이미지 파일 경로 배열
           "src/img/stage2_boss.png",
           "src/img/stage3_boss.png",
           "src/img/stage4_boss.png",
       };
    
    // --- 스테이지 BGM 관련 ---
    private Clip stageBgmClip;                  // 현재 스테이지의 BGM 재생용 Clip 객체
    private FloatControl stageBgmVolumeControl; // 현재 스테이지 BGM 볼륨 조절용 컨트롤러
    private String[] stageBgmPaths = {          // 스테이지별 BGM 파일 리소스 경로 배열
        "/bgm/stage_1.wav", "/bgm/stage_2.wav",
        "/bgm/stage_3.wav", "/bgm/stage_4.wav"
    };
    private int currentBgmVolume = 70; // 현재 설정된 BGM 볼륨 (0-100, MainPage와 동기화 필요시 AppFrame 통해)

    /**
     * AdvancedShootingspaceship 생성자.
     * 게임 패널의 크기 설정, 게임 객체들 초기화, 스테이지 정보 로드,
     * 배경 및 BGM 설정, 키 리스너 등록 등 게임 시작을 위한 준비 작업을 수행.
     * @param appFrame 부모 AppFrame 참조 (전역 데이터 및 페이지 전환 제어)
     * @param selectedShipType 플레이어가 선택한 우주선 타입 인덱스
     * @param selectedMissileType 플레이어가 선택한 미사일 레벨 인덱스
     * @param selectedStageIndex 플레이어가 선택한 시작 스테이지 인덱스
     * @param activeItemsForStage 이번 스테이지에 적용될 아이템 리스트
     */
    public AdvancedShootingspaceship(AppFrame appFrame, int selectedShipType, int selectedMissileType, 
                                     int selectedStageIndex, ArrayList<Item> activeItemsForStage) {
        super(); // 부모 Shootingspaceship 생성자 호출 (기본 패널 설정 등)

        this.parentFrame = appFrame;
        this.gameRandom = new Random(); // 여기서 Random 객체 새로 생성 (시드 미지정)
                                        // 교수님 코드의 rand(시드1)와 다른 동작 가능성 있음.
                                        // 만약 동일 패턴 원하면 super.rand 사용 또는 동일 시드 지정.
        this.activeItems = activeItemsForStage; // 전달받은 활성 아이템 목록 저장

        if (this.activeItems != null) {
            for (Item item : this.activeItems) {
                item.resetConsumedState(); // 각 아이템을 '미사용' 상태로 설정
            }
        }
        
        setPreferredSize(new Dimension(NEW_GAME_WIDTH, NEW_GAME_HEIGHT)); // 게임 화면 크기 설정
        initializeStages(); // 스테이지 설정 정보 배열(gameStages) 초기화
        this.currentStageIndex = selectedStageIndex; // 선택된 스테이지로 현재 스테이지 설정
        // 유효하지 않은 스테이지 인덱스 방어
        if (this.currentStageIndex < 0 || this.currentStageIndex >= gameStages.length) {
            System.err.println("경고: 잘못된 스테이지 인덱스(" + selectedStageIndex + "). 첫 번째 스테이지로 시작합니다.");
            this.currentStageIndex = 0; 
        }
        this.currentStageConfig = gameStages[this.currentStageIndex]; // 현재 스테이지 설정 객체 가져오기

        initializeBackgrounds(); // 스테이지별 배경 이미지 로드
        this.backgroundYPos = 0; // 배경 스크롤 y좌표 초기화

        // 플레이어 객체 생성 (AdvancedPlayer 사용)
        // super.player는 protected이므로 직접 접근하여 새 인스턴스 할당 가능
        super.player = new AdvancedPlayer(
            NEW_GAME_WIDTH / 2,                      // x 시작 위치 (화면 중앙)
            (int) (NEW_GAME_HEIGHT * 0.9),           // y 시작 위치 (화면 하단)
            super.playerMargin,                      // 이동 가능 최소 x 경계 (부모 클래스 값 사용)
            NEW_GAME_WIDTH - super.playerMargin,     // 이동 가능 최대 x 경계 (새로운 너비 기준)
            selectedShipType,                        // 선택된 우주선 타입
            selectedMissileType                      // 선택된 미사일 레벨
        );

        applyActiveItemEffects(); // 선택된 아이템 효과 적용 (예: HP 증가)

        // 게임 객체 리스트들 초기화
        super.shots = new AdvancedShot[maxShotNum]; // 총알 배열 (AdvancedShot 타입으로 채워질 것)
        super.enemies = new ArrayList<>();          // 적 리스트 (AdvancedEnemy/BossEnemy 타입으로 채워질 것)
        this.enemyBullets = new ArrayList<>();      // 적 총알 리스트
        this.scoreManager = new Score();            // 점수 관리 객체 생성
        
        // 스테이지 관련 상태 초기화
        this.currentStageGold = 0;
        this.enemiesSpawnedThisStage = 0;
        this.bossHasSpawned = false;

        // 부모 클래스의 적 생성 타이머(super.timer)가 있다면 중지 (새로운 타이머 사용)
        if (super.timer != null) {
            super.timer.stop();
        }
        // 이 클래스에서 사용할 새로운 적 생성 타이머(enemySpawnTimerUi) 설정
        this.enemySpawnTimerUi = new Timer(1000, new EnemySpawner()); // 1초 간격, EnemySpawner 동작
        this.enemySpawnTimerUi.setInitialDelay(1000); // 첫 실행 전 1초 대기

        // 기존 키 리스너(부모의 ShipControl) 제거 후, 이 클래스의 ShipControl 등록
        for (KeyListener kl : getKeyListeners()) { // 현재 패널에 등록된 모든 KeyListener 가져오기
            removeKeyListener(kl);                 // 모두 제거
        }
        addKeyListener(new ShipControl()); // 이 클래스 내부의 ShipControl 인스턴스를 새 KeyListener로 등록
        setFocusable(true); // 키 입력을 받기 위해 포커스 가능하도록 설정
    }

    /**
     * 게임 시작 시 활성화된 아이템들의 효과를 플레이어에게 적용.
     * (현재는 "item_extraHp" 아이템 효과만 처리)
     */
    private void applyActiveItemEffects() {
        AdvancedPlayer advPlayer = (AdvancedPlayer) player; // 플레이어 객체 형변환
        if (activeItems == null || activeItems.isEmpty()) {
            return; // 적용할 아이템 없으면 종료
        }
        for (Item item : activeItems) {
            if (item.getName().equals("박카스")) { // "체력 1 증가" 아이템인 경우
                advPlayer.applyHpBoost(1); // 플레이어 HP 부스트 효과 적용
            }
            // 다른 아이템 효과가 있다면 여기에 추가 (예: 시작 시 쉴드, 특정 능력치 강화 등)
        }
    }

    /**
     * 게임 내 모든 스테이지의 설정 정보를 초기화하여 `gameStages` 배열에 저장.
     */
    private void initializeStages() {
        // 각 Stage 객체는 (일반적HP, 일반적속도, 일반적등장수, 보스유무, 보스HP, 보스속도) 정보를 가짐
        gameStages = new Stage[]{
            new Stage(1, 2.0f, 10, false, 0, 0),    // 스테이지 1: 일반적HP 1, 속도 2, 10마리, 보스X
            new Stage(2, 2.5f, 15, true, 200, 1.5f), // 스테이지 2: 일반적HP 2, 속도 2.5, 15마리, 보스HP 200, 보스속도 1.5
            new Stage(4, 3.0f, 20, true, 300, 2.0f), // 스테이지 3: (설정값은 이전 코드와 동일, 주석만 변경)
            new Stage(7, 3.5f, 25, true, 400, 2.5f)  // 스테이지 4: 
        };
    }

    /**
     * 스테이지별 배경 이미지를 로드하여 `backgroundImages` 배열에 저장.
     */
    private void initializeBackgrounds() {
        backgroundImages = new Image[4]; // 스테이지 수만큼 배열 생성 (현재 4개 스테이지 가정)
        try {
            // 리소스 경로에서 배경 이미지 로드
            backgroundImages[0] = new ImageIcon(getClass().getResource("/img/background_desert.png")).getImage();
            backgroundImages[1] = new ImageIcon(getClass().getResource("/img/background_forest.png")).getImage();
            backgroundImages[2] = new ImageIcon(getClass().getResource("/img/background_sea.png")).getImage();
            backgroundImages[3] = new ImageIcon(getClass().getResource("/img/background_space.png")).getImage();
        } catch (Exception e) { 
            System.err.println("스테이지 배경 이미지 로딩 실패: " + e.getMessage());
            // 이미지 로딩 실패 시 해당 배열 요소는 null로 유지됨 (paintComponent에서 null 체크 필요)
        }
    }

    /**
     * 게임 시작. 게임 루프 스레드 실행, 적 스폰 타이머 시작, BGM 재생, 포커스 요청.
     * 부모 클래스의 start()를 오버라이드.
     */
    @Override
    public void start() { 
        super.th = new Thread(this); // 새 게임 루프 스레드 생성 (Runnable은 this)
        super.th.start();            // 스레드 시작 -> run() 메소드 실행
        
        enemySpawnTimerUi.start();   // 적 스폰 타이머 시작
        playStageBgm();              // 현재 스테이지 BGM 재생
        requestFocusInWindow();      // 이 패널에 키 입력 포커스 요청 (게임 시작 시 필수)
    }
    
    // --- BGM 제어 메소드들 ---
    /** 현재 스테이지에 맞는 BGM을 재생. 기존 BGM은 중지. */
    private void playStageBgm() {
        stopStageBgm(); // 기존 BGM이 있다면 중지 및 리소스 해제

        // 현재 스테이지 인덱스가 유효한 BGM 경로 배열 범위 내에 있는지 확인
        if (currentStageIndex < 0 || currentStageIndex >= stageBgmPaths.length) {
            System.err.println("현재 스테이지(" + currentStageIndex + ")에 대한 BGM 경로가 없습니다.");
            return;
        }
        String bgmPath = stageBgmPaths[currentStageIndex]; // 현재 스테이지의 BGM 파일 경로

        try {
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(getClass().getResource(bgmPath));
            if (audioStream == null) {
                System.err.println("스테이지 BGM 파일을 찾을 수 없습니다: " + bgmPath);
                return;
            }
            stageBgmClip = AudioSystem.getClip(); // 새 Clip 객체 생성
            stageBgmClip.open(audioStream);       // 오디오 스트림 열기

            // 볼륨 조절 컨트롤러 설정
            if (stageBgmClip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                stageBgmVolumeControl = (FloatControl) stageBgmClip.getControl(FloatControl.Type.MASTER_GAIN);
                setStageBgmVolume(currentBgmVolume); // 저장된 볼륨값(currentBgmVolume)으로 초기 볼륨 설정
            } else {
                stageBgmVolumeControl = null; // 지원 안 하면 null
                System.err.println(bgmPath + " BGM은 볼륨 조절(MASTER_GAIN)을 지원하지 않습니다.");
            }
            stageBgmClip.loop(Clip.LOOP_CONTINUOUSLY); // BGM 무한 반복 재생
        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
            System.err.println("스테이지 BGM 로드/재생 오류 (" + bgmPath + "): " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) { // 그 외 예외
            System.err.println("알 수 없는 스테이지 BGM 오류 (" + bgmPath + "): " + e.getMessage());
            e.printStackTrace();
        }
    }

    /** 현재 재생 중인 스테이지 BGM을 중지하고 관련 리소스를 해제. */
    private void stopStageBgm() {
        if (stageBgmClip != null) {
            if (stageBgmClip.isRunning()) {
                stageBgmClip.stop();
            }
            stageBgmClip.close();    // Clip 리소스 반환
            stageBgmClip = null;     // 다음 사용을 위해 참조 해제
            stageBgmVolumeControl = null;
        }
    }

    /** 스테이지 BGM의 볼륨을 설정 (0-100 값 사용). */
    private void setStageBgmVolume(int value) { 
        if (stageBgmVolumeControl == null) return; // 볼륨 컨트롤러 없으면 조절 불가
        this.currentBgmVolume = value; // 현재 볼륨값 저장 (UI와 동기화 위함)
        
        float minDb = stageBgmVolumeControl.getMinimum();
        float maxDb = stageBgmVolumeControl.getMaximum();
        if (maxDb <= minDb) return; // 유효하지 않은 dB 범위
        
        float newVolumeDb = minDb + ((float) value / 100.0f) * (maxDb - minDb);
        newVolumeDb = Math.min(maxDb, Math.max(minDb, newVolumeDb)); // 범위 제한
        stageBgmVolumeControl.setValue(newVolumeDb); // 실제 볼륨 적용
    }

    /** 스테이지 BGM을 일시 정지 (Clip의 stop() 사용, 재생 위치는 유지됨). */
    private void pauseStageBgm() {
        if (stageBgmClip != null && stageBgmClip.isRunning()) {
            stageBgmClip.stop(); // stop()은 재생을 멈추지만, 위치는 기억. loop()로 재시작 가능.
        }
    }

    /** 일시 정지된 스테이지 BGM을 이어서 재생 (loop()로 처음부터 무한 반복). */
    private void resumeStageBgm() {
        if (stageBgmClip != null && !stageBgmClip.isRunning() && stageBgmClip.isOpen()) {
            stageBgmClip.loop(Clip.LOOP_CONTINUOUSLY); // 다시 무한 반복 시작
        }
    }

    /**
     * 주기적으로 새로운 적을 생성하는 ActionListener 내부 클래스.
     * `enemySpawnTimerUi`에 의해 호출됨.
     */
    protected class EnemySpawner implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            if (gamePaused) return; // 게임 일시정지 중에는 적 스폰 안 함

            // 1. 일반 적 스폰 로직
            // 현재 스테이지에서 스폰해야 할 최대 일반 적 수(currentStageConfig.getMaxEnemiesToSpawn)보다
            // 적게 스폰되었다면 새로운 일반 적 생성 시도.
            if (enemiesSpawnedThisStage < currentStageConfig.getMaxEnemiesToSpawn()) {
                // 스폰 위치 및 속도 랜덤 설정
                int x = gameRandom.nextInt(NEW_GAME_WIDTH - 40) + 20; // 화면 좌우 약간의 여백을 두고 랜덤 x좌표
                // 수평 속도 기본값 (부모 클래스 값이 0일 경우 대비)
                float hSpeedBase = enemyMaxHorizonSpeed != 0 ? enemyMaxHorizonSpeed : 1.0f; 
                float hSpeed = (gameRandom.nextFloat() * 2 - 1) * hSpeedBase; // -hSpeedBase ~ +hSpeedBase

                // 적 HP 변형 로직 (짝/홀수 스폰마다 다르게)
                if(!enemyVariationSwitch && currentStageIndex > 0) { // 홀수번째 스폰이면서 첫 스테이지가 아닐 때
                   enemyVariationHp = currentStageConfig.getEnemyHp() > 1 ? currentStageConfig.getEnemyHp() - 1 : 1; // HP 1 감소 (최소 1)
                } else { // 짝수번째 스폰 또는 첫 스테이지일 때
                   enemyVariationHp = currentStageConfig.getEnemyHp(); // 기본 HP
                }
 
                // 적 이미지 경로 설정 (스테이지 및 변형 스위치에 따라)
                String imagePath = normalEnemyImageDirectory[currentStageIndex]; // 기본적으로 현재 스테이지 이미지
                if (currentStageIndex > 0) { // 첫 스테이지가 아닐 경우
                   if(enemyVariationSwitch) { // 스위치 true면 현재 스테이지 이미지
                      imagePath = normalEnemyImageDirectory[currentStageIndex];
                   } else { // 스위치 false면 이전 스테이지 이미지 (또는 첫 스테이지 이미지)
                      imagePath = normalEnemyImageDirectory[Math.max(0, currentStageIndex -1)];
                   }
                    enemyVariationSwitch = !enemyVariationSwitch; // 스위치 상태 반전
                }

                // 이미지 로드
                try {
                    // "src/" 경로는 배포 시 문제될 수 있으므로, 리소스 경로 사용 권장.
                    // 예: tempEnemyImageLoaded = ImageIO.read(getClass().getResource(imagePath_as_resource));
                    tempEnemyImageLoaded = ImageIO.read(new File(imagePath)); 
                } catch (IOException e1) {
                   e1.printStackTrace(); // 이미지 로드 실패 시 에러 출력
                   return; // 적 생성 실패, 다음 타이머 호출 대기
                }

                // 새로운 AdvancedEnemy 객체 생성
                // 수직 하강 가속도(enemyDownSpeedInc) 기본값 설정 (부모 클래스 값이 0일 경우 대비)
                float currentEnemyDownSpeedInc = enemyDownSpeedInc != 0 ? enemyDownSpeedInc : 0.1f;
                AdvancedEnemy newEnemy = new AdvancedEnemy(
                    x, 0, hSpeed, currentStageConfig.getEnemySpeed(), // 위치, 초기속도
                    NEW_GAME_WIDTH, NEW_GAME_HEIGHT, currentEnemyDownSpeedInc, // 활동영역, 하강가속도
                    enemyVariationHp, 18, tempEnemyImageLoaded); // HP, 히트박스반지름, 이미지

                enemies.add(newEnemy); // 생성된 적을 게임의 적 리스트에 추가
                ++enemiesSpawnedThisStage; // 현재 스테이지 스폰된 적 수 증가
                enemySpawnTimerUi.setDelay(400 + gameRandom.nextInt(800)); // 다음 적 스폰까지의 시간 랜덤 설정 (0.4초 ~ 1.2초)
            }
            
            // 2. 보스 스폰 로직
            // 현재 스테이지가 보스를 가지고 있고(&&), 아직 보스가 스폰되지 않았고(&&),
            // 모든 일반 적이 스폰되었고(&&), 현재 화면에 남아있는 일반 적이 없다면 보스 스폰.
            if (currentStageConfig.hasBoss() && !bossHasSpawned && 
                enemiesSpawnedThisStage >= currentStageConfig.getMaxEnemiesToSpawn() && enemies.isEmpty()) {
                
                // 보스 이미지 경로 유효성 검사
                if (currentStageIndex > 0 && (currentStageIndex-1) < bossEnemyImageDirectory.length) {
                    String bossImagePath = bossEnemyImageDirectory[currentStageIndex-1]; // 보스 이미지 경로
                    try {
                        tempEnemyImageLoaded = ImageIO.read(new File(bossImagePath)); // 보스 이미지 로드
                    } catch(IOException e2) {
                        e2.printStackTrace();
                        System.err.println("보스 이미지 로드 실패: " + bossImagePath);
                        return; // 보스 생성 실패
                    }

                    // BossEnemy 객체 생성
                    BossEnemy boss = new BossEnemy(
                        NEW_GAME_WIDTH/2, -200, // x: 중앙, y: 화면 상단 외부에서 등장 시작
                        1, currentStageConfig.getBossSpeed(), // delta_x, delta_y (초기 이동 속도)
                        NEW_GAME_WIDTH, NEW_GAME_HEIGHT, 0f, // 활동영역, 하강가속도(0)
                        currentStageConfig.getBossHp(), 70, tempEnemyImageLoaded, // HP, 히트박스반지름, 이미지
                        currentStageIndex + 1); // 스테이지 번호 (1부터 시작하는 값 전달)

                    enemies.add(boss); // 보스를 적 리스트에 추가
                    bossHasSpawned = true; // 보스 스폰됨 플래그 설정
                } else {
                    System.err.println("보스 이미지 경로 설정 오류 또는 해당 스테이지(" + currentStageIndex + ") 보스 설정 없음.");
                }
            }
            
            // 3. 스폰 타이머 중지 조건
            // 모든 일반 적이 스폰되었고, (보스가 없는 스테이지이거나 또는 보스가 이미 스폰되었다면)
            // 더 이상 적을 스폰할 필요가 없으므로 타이머 중지.
            if (enemiesSpawnedThisStage >= currentStageConfig.getMaxEnemiesToSpawn() &&
                (!currentStageConfig.hasBoss() || bossHasSpawned)) {
                enemySpawnTimerUi.stop();
            }
        }
    }
    
    /**
     * 키보드 입력을 처리하는 KeyListener 내부 클래스.
     * Shootingspaceship의 ShipControl을 상속받아 기능을 확장/변경.
     */
    protected class ShipControl extends Shootingspaceship.ShipControl { // 부모의 내부 클래스 상속
        @Override
        public void keyPressed(KeyEvent e) { // 키 눌렸을 때
            if (gamePaused) { // 게임이 일시정지 상태일 때
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_UP: // 위 방향키: 메뉴 항목 위로 이동
                        pauseMenuSelection = (pauseMenuSelection - 1 + 2) % 2; // 0과 1 사이 순환
                        break;
                    case KeyEvent.VK_DOWN: // 아래 방향키: 메뉴 항목 아래로 이동
                        pauseMenuSelection = (pauseMenuSelection + 1) % 2; // 0과 1 사이 순환
                        break;
                    case KeyEvent.VK_ENTER: // 엔터 키: 선택된 메뉴 항목 실행
                        if (pauseMenuSelection == 0) { // "계속하기" 선택
                            gamePaused = false;   // 일시정지 해제
                            resumeStageBgm();     // BGM 다시 재생
                        } else { // "메인 화면으로" 선택
                            currentStageGold = 0; // 현재 스테이지 골드 초기화
                            scoreManager.reset(); // 점수 초기화
                            showExitMessage = true; // 화면 전환 메시지 표시 플래그
                            exitMessage = "메인 메뉴로 이동합니다..."; // 메시지 내용
                            
                            // 기존 exitTimer가 실행 중이면 중지 (중복 실행 방지)
                            if (exitTimer != null && exitTimer.isRunning()) exitTimer.stop();
                            // 1초 후 메인 화면으로 전환하는 타이머 설정
                            exitTimer = new Timer(1000, ae -> {
                                stopStageBgm(); // 현재 스테이지 BGM 중지
                                parentFrame.showMainPage(); // 메인 페이지 표시
                                if (exitTimer != null) exitTimer.stop(); // 타이머 자신 중지
                            });
                            exitTimer.setRepeats(false); // 한 번만 실행
                            exitTimer.start(); // 타이머 시작
                        }
                        break;
                    case KeyEvent.VK_ESCAPE: // ESC 키 (일시정지 중): 게임 즉시 종료 (사용자 확인)
                        currentStageGold = 0; // 골드/점수 초기화 (종료 시 저장 안 되도록)
                        scoreManager.reset();
                        stopStageBgm(); // BGM 중지
                        JOptionPane.showMessageDialog( // 종료 확인 메시지 (필요시 옵션 변경)
                            parentFrame, "게임을 종료합니다.", "종료", JOptionPane.INFORMATION_MESSAGE
                        );
                        System.exit(0); // 프로그램 종료
                        break;
                }
            } else { // 게임 진행 중일 때
                AdvancedPlayer advPlayer = (AdvancedPlayer) AdvancedShootingspaceship.this.player;
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_LEFT:  playerMoveLeft = true; break;  // 왼쪽 이동 플래그 on
                    case KeyEvent.VK_RIGHT: playerMoveRight = true; break; // 오른쪽 이동 플래그 on
                    case KeyEvent.VK_UP: // 총알 발사
                        boolean doubleMissileActive = false; // 더블 미사일 아이템 활성화 여부
                        if (activeItems != null) { // 활성화된 아이템 목록 확인
                            for (Item item : activeItems) {
                                if (item.getName().equals("더블미사일")) {
                                    doubleMissileActive = true;
                                    break;
                                }
                            }
                        }
                        // 더블 미사일 활성화 상태에 따라 발사 방식 변경
                        if (doubleMissileActive) {
                            AdvancedShot[] doubleShots = advPlayer.generateDoubleShot(); // 두 발 생성
                            addShotToList(doubleShots[0]); // 첫 번째 총알 추가
                            addShotToList(doubleShots[1]); // 두 번째 총알 추가
                        } else {
                            addShotToList((AdvancedShot) advPlayer.generateShot()); // 단일 총알 추가
                        }
                        break;
                    case KeyEvent.VK_ESCAPE: // ESC 키 (게임 진행 중): 일시정지
                        gamePaused = true;    // 일시정지 상태로 변경
                        pauseStageBgm();      // BGM 일시 정지
                        pauseMenuSelection = 0; // 일시정지 메뉴 기본 선택 항목 초기화
                        break;
                    case KeyEvent.VK_Q: // Q 키: 플레이어 속도 증가 아이템 사용
                        if (activeItems != null && advPlayer != null) {
                            for (Item item : activeItems) {
                                if (item.getName().equals("스피드 업")) {
                                    // <<< 추가: 아이템 사용 여부 확인 >>>
                                    if (!item.isConsumedThisStage()) { // 아직 사용되지 않은 아이템이면
                                        advPlayer.activateSpeedBooster(600); 
                                        activeEffectMessage = "아이템 사용: 10초간 플레이어 속도 2배!";
                                        effectMessageUntil = System.currentTimeMillis() + 10000;
                                        item.setConsumedThisStage(true); // <<< 추가: 사용됨으로 표시
                                        System.out.println("▶ Q키 아이템 사용: 플레이어 속도 UP");
                                    } else {
                                        System.out.println("▶ Q키 아이템은 이미 사용했습니다.");
                                        // (선택적) 사용자에게 이미 사용했다는 메시지 표시
                                        // activeEffectMessage = "플레이어 속도 UP 아이템은 이미 사용했습니다.";
                                        // effectMessageUntil = System.currentTimeMillis() + 2000;
                                    }
                                    break; 
                                }
                            }
                        }
                        break;
                    case KeyEvent.VK_W: // W 키: 적 속도 감소 아이템 사용
                        boolean enemySlowedByItem = false;
                        if (activeItems != null && enemies != null && !enemies.isEmpty()) {
                            for (Item item : activeItems) {
                                if (item.getName().equals("슬로우 모션")) {
                                    // <<< 추가: 아이템 사용 여부 확인 >>>
                                    if (!item.isConsumedThisStage()) { // 아직 사용되지 않은 아이템이면
                                        for (Object enemyObj : enemies) { 
                                            if (enemyObj instanceof AdvancedEnemy) {
                                                AdvancedEnemy advEnemy = (AdvancedEnemy) enemyObj;
                                                if (!advEnemy.isDead()) {
                                                    advEnemy.activateSpeedHalver(600); 
                                                    enemySlowedByItem = true;
                                                }
                                            }
                                        }
                                        if (enemySlowedByItem) {
                                            activeEffectMessage = "아이템 사용: 10초간 모든 적 속도 1/2배!";
                                            effectMessageUntil = System.currentTimeMillis() + 10000;
                                            item.setConsumedThisStage(true); // <<< 추가: 사용됨으로 표시
                                            System.out.println("▶ W키 아이템 사용: 적 속도 DOWN");
                                        }
                                    } else {
                                        System.out.println("▶ W키 아이템은 이미 사용했습니다.");
                                        // (선택적) 사용자에게 이미 사용했다는 메시지 표시
                                    }
                                    break;
                                }
                            }
                        }
                        break;
                }
            }
            repaint(); // 키 입력에 따른 상태 변경 후 화면 즉시 갱신 요청
        }

        @Override
        public void keyReleased(KeyEvent e) { // 키 놓았을 때
            if (!gamePaused) { // 게임 진행 중일 때만
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_LEFT: playerMoveLeft = false; break;  // 왼쪽 이동 플래그 off
                    case KeyEvent.VK_RIGHT: playerMoveRight = false; break; // 오른쪽 이동 플래그 off
                }
            }
        }
    }

    /**
     * 생성된 총알(AdvancedShot)을 화면에 표시될 총알 목록(shots 배열)에 추가.
     * 배열의 빈 슬롯(null 또는 비활성 총알)을 찾아 새 총알을 할당.
     * @param shotToAdd 추가할 AdvancedShot 객체
     */
    private void addShotToList(AdvancedShot shotToAdd) {
        for (int i = 0; i < shots.length; ++i) { // shots 배열 순회
            if (shots[i] == null) { // 빈 슬롯 발견
                shots[i] = shotToAdd;
                return; // 추가 후 종료
            } else { // 슬롯이 비어있지 않다면 (기존 총알이 있다면)
                 // 해당 총알이 AdvancedShot이고, 비활성(isAlive()==false) 상태인지 확인
                 if (shots[i] instanceof AdvancedShot && !((AdvancedShot)shots[i]).isAlive()) {
                     shots[i] = shotToAdd; // 비활성 총알 자리에 새 총알로 교체
                     return; // 추가 후 종료
                 }
            }
        }
        // 모든 슬롯이 차 있거나 활성 총알로 가득 차 있으면 새 총알 추가 실패 (콘솔 메시지 등 추가 가능)
        // System.out.println("화면에 총알이 너무 많아 발사할 수 없습니다.");
    }

    /**
     * 게임의 메인 루프 실행 (Runnable 인터페이스 구현).
     * 게임 상태 업데이트(이동, 충돌), 화면 다시 그리기를 반복.
     */
    @Override
    public void run() { 
        Thread.currentThread().setPriority(Thread.MIN_PRIORITY); // 게임 스레드 우선순위 낮게 시작
        AdvancedPlayer advPlayer = (AdvancedPlayer) player; // 자주 사용되므로 형변환하여 변수 저장

        // 메인 게임 루프: 현재 스레드가 게임 스레드(th)이고 인터럽트되지 않은 동안 반복
        while (Thread.currentThread() == th && !Thread.currentThread().isInterrupted()) {
            // 1. 일시정지 상태 처리
            if (gamePaused) { 
                try { Thread.sleep(50); } // 일시정지 중에는 CPU 사용 줄이기 위해 약간 대기
                catch (InterruptedException e) { 
                    Thread.currentThread().interrupt(); // 인터럽트 발생 시 스레드 종료 준비
                    stopStageBgm(); // BGM 중지 (종료 전 정리)
                    return; 
                }
                continue; // 일시정지 상태면 아래 로직 실행 안 하고 루프 처음으로
            }

            // 2. 플레이어 사망 처리
            if (advPlayer.isDead()) {
               currentStageGold = 0; // 게임 오버 시 현재 스테이지 골드 무효화
               scoreManager.reset();   // 점수 초기화
               handleStageEnd("Game Over! 최종 점수: " + scoreManager.getCurrentScore()); // 게임 종료 처리
               return; // 게임 루프 종료
            }

            // 3. 배경 스크롤 업데이트
            backgroundYPos = (backgroundYPos + backgroundScrollSpeed) % backgroundImageHeight;

            // 4. 플레이어 이동 및 효과 타이머 업데이트
            if (playerMoveLeft) advPlayer.movePlayer(-1); 
            if (playerMoveRight) advPlayer.movePlayer(1); 
            advPlayer.updateEffectTimers(); // 플레이어에게 적용된 아이템 효과 시간 업데이트

            // 5. 플레이어 총알 상태 업데이트 (이동, 화면 이탈 처리)
            for (int i = 0; i < shots.length; ++i) {
                if (shots[i] != null && shots[i] instanceof AdvancedShot) { // AdvancedShot 타입인지 확인
                    AdvancedShot currentAdvShot = (AdvancedShot) shots[i]; 
                    if (currentAdvShot.isAlive()) { // 살아있는 총알만
                        currentAdvShot.moveShot(shotSpeed); // 위로 이동 (shotSpeed는 음수)
                        if (currentAdvShot.getY() < -currentAdvShot.getRadius()*2) { // 화면 완전히 벗어나면
                             currentAdvShot.collided(); // 비활성화
                        }
                    }
                    if (!currentAdvShot.isAlive()) shots[i] = null; // 비활성화된 총알은 배열에서 제거
                }
            }

            // 6. 적들 상태 업데이트 (이동, 행동 패턴, 화면 이탈 처리)
            Iterator<Enemy> enemyIter = enemies.iterator(); // 제네릭 사용 (ArrayList<Enemy>로 가정)
            while (enemyIter.hasNext()) {
                Enemy enemyBase = enemyIter.next(); // 기본 Enemy 타입으로 가져옴
                if (enemyBase instanceof AdvancedEnemy) { // AdvancedEnemy 타입인지 확인
                    AdvancedEnemy enemy = (AdvancedEnemy) enemyBase;
                    if (enemy.isDead()) { // 죽은 적이면
                        enemyIter.remove(); // 리스트에서 제거
                        continue; // 다음 적으로
                    }
                    // 보스인 경우 특별 행동(총알 발사 등) 업데이트
                    if (enemy instanceof BossEnemy) {
                        ((BossEnemy) enemy).updateBehavior(enemyBullets);
                    }
                    enemy.updateEffectTimers(); // 적에게 적용된 아이템 효과 시간 업데이트
                    enemy.move(); // 적 이동

                    // 적이 화면 아래로 완전히 벗어나면 제거
                    if (enemy.getYPos() > NEW_GAME_HEIGHT + enemy.getRadius()) {
                        enemyIter.remove();
                    }
                } else { // 교수님 기본 Enemy 타입인 경우 (확장 안 된 적)
                    enemyBase.move(); // 기본 이동만 수행
                    // 화면 이탈 처리 등은 Enemy 클래스 자체 로직에 따름
                }
            }

            // 7. 적 총알 상태 업데이트 (이동, 화면 이탈, 플레이어 충돌)
            Iterator<EnemyBullet> bulletIter = enemyBullets.iterator();
            while (bulletIter.hasNext()) {
                EnemyBullet bullet = bulletIter.next();
                bullet.move(NEW_GAME_HEIGHT); // 적 총알 이동 (화면 높이 전달하여 경계 처리)
                if (!bullet.isAlive()) { // 죽은 총알이면
                    bulletIter.remove(); // 리스트에서 제거
                } else if (bullet.checkCollisionWithPlayer(advPlayer)) { // 플레이어와 충돌 시
                    bulletIter.remove(); // 총알 제거
                    // 플레이어 데미지 및 무적 시간 처리는 checkCollisionWithPlayer 내부 또는 handleCollisions에서
                    if (System.currentTimeMillis() >= playerInvincibleUntil) { // 플레이어가 무적이 아닐 때만
                         // advPlayer.damage(1); // checkCollisionWithPlayer에서 이미 처리함
                         playerInvincibleUntil = System.currentTimeMillis() + 1000; // 1초 무적 설정
                    }
                }
            }
            
            // 플레이어가 적 총알에 맞아 방금 죽었다면, 이후 로직(충돌처리, 스테이지클리어) 불필요
            if (advPlayer.isDead()) continue; 

            // 8. 충돌 처리 (플레이어 총알-적, 플레이어-적)
            handleCollisions();
            
            // 9. 스테이지 클리어 조건 확인
            if (checkStageClear()) {
                // 스테이지 클리어 처리
                handleStageEnd("스테이지 " + (currentStageIndex + 1) + " 클리어! 점수: " + scoreManager.getCurrentScore());
                // 다음 스테이지 해금 (마지막 스테이지가 아니라면)
                if(currentStageIndex < gameStages.length - 1) { 
                    parentFrame.setClearedStage(currentStageIndex + 1, true); // AppFrame 통해 클리어 상태 저장 및 Stage와 동기화
                }
                return; // 게임 루프 종료 (스테이지 클리어 시)
            }

            // 10. 화면 다시 그리기 요청
            repaint(); 

            // 11. 게임 루프 속도 조절 (약 60FPS 목표)
            try {
                Thread.sleep(16); // 1000ms / 60fps ~= 16.66ms
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt(); // 인터럽트 상태 설정
                stopStageBgm(); // BGM 중지
                return; // 스레드 종료
            }
            // 부모 클래스의 우선순위 변경 로직은 제거 (일관된 우선순위 유지)
        }
        // 루프 정상 종료 (예: interrupt) 시 BGM 정리
        stopStageBgm();
        System.out.println("AdvancedShootingspaceship 게임 스레드가 정상적으로 종료되었습니다.");
    }

    /**
     * 게임 내 충돌 처리 로직을 담당.
     * - 플레이어 총알과 적들 간의 충돌.
     * - 플레이어와 적들 간의 충돌 (플레이어 무적 시간 고려).
     */
    private void handleCollisions() {
       AdvancedPlayer advPlayer = (AdvancedPlayer) player;
       long currentTime = System.currentTimeMillis(); // 현재 시간 (무적 시간 비교용)

        // 1. 플레이어 총알과 적의 충돌 처리
        // shots 배열(플레이어 총알)을 순회
        for (int i = 0; i < shots.length; ++i) {
            if (shots[i] == null || !(shots[i] instanceof AdvancedShot)) continue; // null이거나 AdvancedShot 아니면 스킵
            AdvancedShot advShot = (AdvancedShot) shots[i];
            if (!advShot.isAlive()) continue; // 죽은 총알 스킵

            // 적 리스트 순회 (ConcurrentModificationException 방지를 위해 복사본 사용은 좋은 습관이나,
            // 현재 로직은 적 제거 후 break 하므로 한 프레임에 한 총알은 하나의 적만 처리.
            // 더 안전하게는 Iterator 사용 또는 복사본 순회)
            // Iterator<Enemy> enemyIterForShotCollision = enemies.iterator();
            // while (enemyIterForShotCollision.hasNext()) { ... }
            for (Object enemyObj : new ArrayList<>(enemies)) { // 복사본 순회로 안정성 확보
                if (!(enemyObj instanceof AdvancedEnemy)) continue;
                AdvancedEnemy enemy = (AdvancedEnemy) enemyObj;
                if (enemy.isDead()) continue; // 죽은 적 스킵

                // AdvancedEnemy의 isCollidedWithShot은 단일 Shot을 받아야 함.
                // 현재는 Shot[]을 받도록 되어 있으므로, 새 배열 생성하여 전달.
                if (enemy.isCollidedWithShot(new Shot[]{advShot})) { // 총알과 적 충돌 시
                    // isCollidedWithShot 내부에서 advShot.collided() 및 enemy.takeDamage() 호출됨.
                    if (enemy.isDead()) { // 적이 이 총알에 의해 죽었다면
                        scoreManager.increaseScore((enemy instanceof BossEnemy) ? 50 : 10); // 점수 증가 (보스는 더 많이)
                        currentStageGold += (enemy instanceof BossEnemy) ? 20 : 5; // 골드 획득
                        enemies.remove(enemy); // 죽은 적을 실제 리스트에서 제거 (중요!)
                    }
                    // 하나의 총알은 하나의 적과만 충돌처리하고 다음 총알로 넘어감 (관통하지 않는 총알)
                    break; 
                }
            }
        }

        // 2. 플레이어와 적의 충돌 처리
        // 적 리스트 순회
        Iterator<Enemy> enemyIterForPlayerCollision = enemies.iterator();
        while (enemyIterForPlayerCollision.hasNext()) {
            Enemy enemyBase = enemyIterForPlayerCollision.next();
            if (!(enemyBase instanceof AdvancedEnemy)) continue;
            AdvancedEnemy enemy = (AdvancedEnemy) enemyBase;

            if (enemy.isDead() || advPlayer.isDead()) continue; // 둘 중 하나라도 죽었으면 스킵

            // 플레이어가 무적 상태가 아닐 때만 충돌 판정 및 데미지 처리
            if (currentTime >= playerInvincibleUntil) { 
                if (enemy.isCollidedWithPlayer(advPlayer)) { // 플레이어와 적 충돌 시
                    advPlayer.damage(1); // 플레이어 HP 1 감소
                    playerInvincibleUntil = currentTime + 1000; // 1초간 무적 상태 설정
                    
                    // (선택적) 적도 데미지를 입거나 파괴될 수 있음
                    // enemy.takeDamage(999); // 예: 적은 즉시 파괴
                    // if (enemy.isDead()) enemyIterForPlayerCollision.remove();
                }
            }
        }
    }

    /**
     * 현재 스테이지 클리어 조건을 만족했는지 확인.
     * - 모든 일반 적이 스폰되었고,
     * - (보스가 있는 스테이지라면) 보스가 스폰되었고,
     * - 현재 화면에 살아있는 모든 적(일반적, 보스 포함)이 제거되었는지.
     * @return 스테이지 클리어 시 true, 아니면 false
     */
    private boolean checkStageClear() {
        boolean allRegularEnemiesSpawned = (enemiesSpawnedThisStage >= currentStageConfig.getMaxEnemiesToSpawn());
        // 보스 조건: 보스가 없는 스테이지거나, 보스가 있고 이미 스폰되었다면 충족
        boolean bossConditionMet = (!currentStageConfig.hasBoss() || (currentStageConfig.hasBoss() && bossHasSpawned));
        boolean allEnemiesCleared = enemies.isEmpty(); // 화면에 살아있는 적이 없음
        
        return allRegularEnemiesSpawned && bossConditionMet && allEnemiesCleared;
    }

    /**
     * 스테이지 종료(클리어 또는 게임오버) 시 필요한 마무리 작업 수행.
     * - 게임 일시정지, 타이머 중지, BGM 중지.
     * - 골드 정산 (골드 2배 아이템 효과 적용).
     * - AppFrame에 결과 알림 및 메인 페이지로 전환 요청.
     * @param message 게임 결과 메시지 (예: "스테이지 클리어!", "게임 오버!")
     */
    private void handleStageEnd(String message) {
        gamePaused = true; // 다른 동작 중단 (루프 상단에서 체크)
        enemySpawnTimerUi.stop(); // 적 스폰 타이머 확실히 중지
        stopStageBgm(); // 현재 스테이지 BGM 중지

        // "골드 2배" 아이템 효과 적용
        boolean currentGoldDoubledEffect = false;
        if (activeItems != null) {
            for (Item item : activeItems) {
                if (item.getName().equals("부자가 될거야")) {
                    currentStageGold *= 2; // 획득 골드 2배
                    currentGoldDoubledEffect = true;
                    System.out.println("아이템 효과: 골드 2배! 최종 스테이지 골드: " + currentStageGold);
                    break;
                }
            }
        }

        parentFrame.addGold(currentStageGold); // AppFrame에 최종 획득 골드 합산 (AppFrame 데이터에 저장됨)
        parentFrame.clearActiveItemsForNextStage(); // 다음 게임을 위해 사용된 아이템 목록(AppFrame) 초기화

        // 게임 루프 스레드가 현재 스레드가 아니고 살아있다면 인터럽트 (만약을 위함)
        if (th != null && th.isAlive() && Thread.currentThread() != th) {
            th.interrupt();
        }

        // SwingUtilities.invokeLater을 사용하여 GUI 업데이트(JOptionPane)를 Event Dispatch Thread(EDT)에서 처리
        final String finalMessage = message;
        final int finalGoldAmount = currentStageGold;
        final boolean wasGoldDoubled = currentGoldDoubledEffect;

        SwingUtilities.invokeLater(() -> {
            JOptionPane.showMessageDialog( // 결과 메시지 다이얼로그 표시
                this.parentFrame, // 부모 프레임
                finalMessage + "\n획득 골드: " + finalGoldAmount + (wasGoldDoubled ? " (2배 적용!)" : ""),
                "게임 결과",
                JOptionPane.INFORMATION_MESSAGE
            );
            parentFrame.showMainPage(); // 메인 페이지로 돌아가기
        });
    }

    /**
     * 화면에 게임 요소들을 그리는 메소드 (JPanel의 paintComponent 오버라이드).
     * 더블 버퍼링을 사용하여 화면 깜빡임 없이 부드럽게 그림.
     * @param g Graphics 컨텍스트
     */
    @Override
    public void paintComponent(Graphics g) {       
        // 1. 더블 버퍼링용 오프스크린 이미지(dbImage) 및 Graphics 객체(dbg) 준비
        //    화면 크기가 변경되었거나 처음 그릴 때 새로 생성.
        if (dbImage == null || dbImage.getWidth(this) != getWidth() || dbImage.getHeight(this) != getHeight()) {
            if (getWidth() <= 0 || getHeight() <= 0) return; // 유효하지 않은 크기면 그리기 중단 (초기화 중 발생 가능)
            dbImage = createImage(getWidth(), getHeight()); // 현재 패널 크기로 오프스크린 이미지 생성
            if (dbImage == null) { System.err.println("dbImage 생성 실패 (paintComponent)"); return; }
            dbg = dbImage.getGraphics(); // 오프스크린 이미지에 그릴 Graphics 객체 가져오기
            if (dbg == null) { System.err.println("dbg 생성 실패 (paintComponent)"); return; }
        }

        // 2. 배경 그리기 (오프스크린 버퍼 dbg에)
        if (backgroundImages != null && currentStageIndex < backgroundImages.length && 
            backgroundImages[currentStageIndex] != null) { // 현재 스테이지 배경 이미지 유효하면
            // 스크롤 효과를 위해 배경 이미지를 두 번 이어 그림
            dbg.drawImage(backgroundImages[currentStageIndex], 0, backgroundYPos, backgroundImageWidth, backgroundImageHeight, null);
            dbg.drawImage(backgroundImages[currentStageIndex], 0, backgroundYPos - backgroundImageHeight, backgroundImageWidth, backgroundImageHeight, null);
        } else { // 배경 이미지 없으면 검은색으로 채움
            dbg.setColor(Color.BLACK);
            dbg.fillRect(0, 0, getWidth(), getHeight());
        }
        
        // 3. 플레이어 그리기 (오프스크린 버퍼 dbg에)
        if (player != null && player instanceof AdvancedPlayer && !((AdvancedPlayer)player).isDead()) {
            // 플레이어 무적 시 깜빡임 효과
            if (System.currentTimeMillis() < playerInvincibleUntil) { // 현재 무적 상태라면
                if ((System.currentTimeMillis() / 150) % 2 == 0) { // 150ms 주기로 깜빡 (보였다 안보였다)
                    // 안 보이는 주기 (아무것도 안 그림)
                } else {
                    player.drawPlayer(dbg); // 보이는 주기
                }
            } else { // 무적 상태 아니면 항상 그림
                player.drawPlayer(dbg);
            }
        }

        // 4. 플레이어 총알 그리기 (오프스크린 버퍼 dbg에)
        for (Shot shot : shots) { 
            if (shot != null && shot instanceof AdvancedShot && ((AdvancedShot)shot).isAlive()) {
                shot.drawShot(dbg); 
            }
        }

        // 5. 적 그리기 (오프스크린 버퍼 dbg에)
        for (Object enemyObj : enemies) { 
            if (enemyObj instanceof AdvancedEnemy) {
                AdvancedEnemy enemy = (AdvancedEnemy) enemyObj;
                if (enemy != null && !enemy.isDead()) { // 살아있는 AdvancedEnemy만
                    enemy.draw(dbg); 
                }
            } else if (enemyObj instanceof Enemy) { // 혹시 기본 Enemy 타입이 있다면
                 ((Enemy)enemyObj).draw(dbg); // 기본 Enemy의 draw 호출
            }
        }

        // 6. 적 총알 그리기 (오프스크린 버퍼 dbg에)
        for (EnemyBullet bullet : enemyBullets) {
            if (bullet != null && bullet.isAlive()) {
                bullet.draw(dbg);
            }
        }

        // 7. HUD(점수, HP 등) 그리기 (오프스크린 버퍼 dbg에)
        drawHUD(dbg);
        
        // 8. 게임 상태에 따른 추가 화면 그리기 (팝업 메시지, 일시정지 메뉴 등)
        if (showExitMessage) { // 메인 화면 이동 전 메시지 표시
            Graphics2D g2d_overlay = (Graphics2D) dbg; // Graphics2D로 형변환하여 고급 기능 사용
            int w = getWidth();
            int h = getHeight();
            // 반투명 검은색 배경으로 전체 화면 덮기
            g2d_overlay.setColor(new Color(0, 0, 0, 180)); 
            g2d_overlay.fillRect(0, 0, w, h);

            // 메시지 텍스트 중앙에 표시
            g2d_overlay.setFont(new Font("Malgun Gothic", Font.BOLD, 28));
            g2d_overlay.setColor(Color.WHITE);
            FontMetrics fm = g2d_overlay.getFontMetrics();
            int msgWidth = fm.stringWidth(exitMessage);
            g2d_overlay.drawString(exitMessage, (w - msgWidth) / 2, h / 2 - fm.getAscent() / 2 + fm.getAscent()); // 수직 중앙정렬 개선
        }
        else if (gamePaused) { // 일시정지 메뉴 표시
            Graphics2D g2d_pause = (Graphics2D) dbg;
            int w = getWidth();
            int h = getHeight();

            // 반투명 배경
            g2d_pause.setColor(new Color(0, 0, 0, 180));
            g2d_pause.fillRect(0, 0, w, h);

            // 일시정지 메뉴 패널 모양
            int panelWidth = 300;
            int panelHeight = 200;
            int panelX = (w - panelWidth) / 2;
            int panelY = (h - panelHeight) / 2;
            g2d_pause.setColor(new Color(20, 20, 40, 230)); // 어둡고 약간 투명한 남색 배경
            g2d_pause.fillRoundRect(panelX, panelY, panelWidth, panelHeight, 25, 25); // 둥근 모서리
            g2d_pause.setColor(Color.CYAN); // 테두리 색
            g2d_pause.drawRoundRect(panelX, panelY, panelWidth, panelHeight, 25, 25);


            // "일시정지" 타이틀
            g2d_pause.setFont(pauseMenuFont); 
            g2d_pause.setColor(Color.WHITE);
            FontMetrics fmTitle = g2d_pause.getFontMetrics();
            String title = "일 시 정 지"; // 간격 추가
            int titleWidth = fmTitle.stringWidth(title);
            g2d_pause.drawString(title, panelX + (panelWidth - titleWidth) / 2, panelY + 50);

            // 메뉴 옵션 ("계속하기", "메인 화면으로")
            String[] opts = { "계속하기", "메인 화면으로" };
            g2d_pause.setFont(pauseHelpFont); 
            FontMetrics fmOpt = g2d_pause.getFontMetrics();
            for (int i = 0; i < opts.length; ++i) {
                int optY = panelY + 100 + i * 45; // 옵션 y 위치
                int optTextHeight = fmOpt.getAscent() - fmOpt.getDescent(); // 텍스트 순수 높이

                if (i == pauseMenuSelection) { // 현재 선택된 옵션이면 강조
                    g2d_pause.setColor(Color.YELLOW);
                    // 선택된 항목 배경 채우기 (텍스트 높이와 여백 고려)
                    g2d_pause.fillRoundRect(panelX + 40, optY - optTextHeight - 3, panelWidth - 80, optTextHeight + 10, 10, 10);
                    g2d_pause.setColor(Color.BLACK); // 선택된 항목 텍스트 색
                } else {
                    g2d_pause.setColor(Color.WHITE); // 선택 안 된 항목 텍스트 색
                }
                int optWidth = fmOpt.stringWidth(opts[i]);
                g2d_pause.drawString(opts[i], panelX + (panelWidth - optWidth)/2 , optY); 
            }
        }

        // 9. 최종적으로 오프스크린 버퍼(dbImage)의 내용을 실제 화면(g)으로 복사
        g.drawImage(dbImage, 0, 0, this);
        
        // 10. 효과 메시지 그리기 (가장 위에, 실제 화면 g에 직접)
        //    (또는 dbg에 그리고 g로 복사해도 됨. 여기선 g에 직접 그려 다른 요소 위에 보이도록)
        if (activeEffectMessage != null && System.currentTimeMillis() < effectMessageUntil) {
            g.setColor(Color.ORANGE); 
            g.setFont(new Font("Malgun Gothic", Font.BOLD, 20));
            FontMetrics fmEffect = g.getFontMetrics();
            int msgWidth = fmEffect.stringWidth(activeEffectMessage);
            // 화면 하단 중앙에 메시지 표시
            g.drawString(activeEffectMessage, (getWidth() - msgWidth) / 2, getHeight() - 50); 
        }
    }

    /**
     * HUD(Heads-Up Display) 정보를 화면에 그림.
     * (점수, 현재 스테이지 골드, 플레이어 HP, 현재 스테이지 번호, 사용 가능 아이템 키 안내 등)
     * @param g Graphics 컨텍스트 (오프스크린 버퍼의 dbg가 전달됨)
     */
    private void drawHUD(Graphics g) { 
        // 폰트 및 기본 색상 설정
        FontMetrics fmDefault = g.getFontMetrics(); // 현재 g의 기본 폰트에 대한 FontMetrics (또는 hudFont 사용)
        g.setFont(hudFont); // HUD 전체에 적용할 폰트 설정
        FontMetrics fmHud = g.getFontMetrics(); // hudFont에 대한 FontMetrics 가져오기

        g.setColor(Color.WHITE);
        
        // 점수 표시
        if (scoreManager != null) g.drawString("Score: " + scoreManager.getCurrentScore(), 10, 20);
        
        // 현재 스테이지 획득 골드 표시
        g.setColor(Color.YELLOW);
        g.drawString("Stage Gold: " + currentStageGold, 10, 40);

        // 플레이어 HP 바 및 텍스트 표시
        if (player != null && player instanceof AdvancedPlayer) {
            AdvancedPlayer advPlayer = (AdvancedPlayer) player;
            int barY = 55; 
            int barHeight = 12; 
            int hpBarMaxWidth = 120; 
            int currentHpBarWidth = (advPlayer.getMaxHp() > 0) ?
                (int) (hpBarMaxWidth * ((double) advPlayer.getHp() / advPlayer.getMaxHp())) : 0;
            
            g.setColor(new Color(80,80,80));
            g.fillRect(10, barY, hpBarMaxWidth, barHeight);
            if (advPlayer.getHp() > advPlayer.getMaxHp() * 0.6) g.setColor(Color.GREEN);
            else if (advPlayer.getHp() > advPlayer.getMaxHp() * 0.3) g.setColor(Color.ORANGE);
            else g.setColor(Color.RED);
            g.fillRect(10, barY, currentHpBarWidth, barHeight); 
            g.setColor(Color.WHITE);
            g.drawRect(10, barY, hpBarMaxWidth, barHeight); 
            // HP 텍스트 y좌표 계산 시 fmHud 사용
            g.drawString("HP: " + advPlayer.getHp() + "/" + advPlayer.getMaxHp(), 10 + hpBarMaxWidth + 10, barY + fmHud.getAscent() - 2); // <<< 수정된 부분
        }
        
        if (activeItems != null && !activeItems.isEmpty()) {
            int iconSize = 64; // HUD에 표시할 아이콘 크기
            int padding = 5;   // 아이콘 간 간격
            int startX = getWidth() - padding - iconSize; // 가장 오른쪽 아이콘의 시작 x좌표
            int startY = 40; // HUD 상단 스테이지 번호 아래쯤 y좌표

            // Q, W에 매핑될 아이템들을 먼저 그리기 위해 순서를 정하거나, 이름으로 찾아서 그림.
            // 여기서는 "usingItem_playerSpeedUp" (Q), "usingItem_enemySpeedDown" (W) 순서로 가정.
            Item playerSpeedUpItem = null;
            Item enemySpeedDownItem = null;

            for (Item item : activeItems) {
                if (item.getName().equals("스피드 업")) {
                    playerSpeedUpItem = item;
                } else if (item.getName().equals("슬로우 모션")) {
                    enemySpeedDownItem = item;
                }
            }

            // Q 아이템 아이콘 그리기
            if (playerSpeedUpItem != null && playerSpeedUpItem.getImage() != null) {
                Image itemImage = playerSpeedUpItem.getImage().getImage();
                g.drawImage(itemImage, startX, startY, iconSize, iconSize, null);
                
                // 사용된 아이템이면 반투명 회색 처리 또는 X 표시
                if (playerSpeedUpItem.isConsumedThisStage()) {
                    g.setColor(new Color(100, 100, 100, 150)); // 반투명 회색
                    g.fillRect(startX, startY, iconSize, iconSize);
                    g.setColor(Color.RED);
                    g.drawLine(startX, startY, startX + iconSize, startY + iconSize); // X 표시 (대각선1)
                    g.drawLine(startX + iconSize, startY, startX, startY + iconSize); // X 표시 (대각선2)
                }
                // 아이콘 위에 사용 키 'Q' 표시
                g.setColor(Color.WHITE);
                g.setFont(new Font("Arial", Font.BOLD, 12));
                g.drawString("Q", startX + iconSize / 2 - 4, startY + iconSize + 12);
                
                startX -= (iconSize + padding); // 다음 아이콘 위치 왼쪽으로 이동
            }

            // W 아이템 아이콘 그리기
            if (enemySpeedDownItem != null && enemySpeedDownItem.getImage() != null) {
                Image itemImage = enemySpeedDownItem.getImage().getImage();
                g.drawImage(itemImage, startX, startY, iconSize, iconSize, null);

                if (enemySpeedDownItem.isConsumedThisStage()) {
                    g.setColor(new Color(100, 100, 100, 150));
                    g.fillRect(startX, startY, iconSize, iconSize);
                    g.setColor(Color.RED);
                    g.drawLine(startX, startY, startX + iconSize, startY + iconSize);
                    g.drawLine(startX + iconSize, startY, startX, startY + iconSize);
                }
                g.setColor(Color.WHITE);
                g.setFont(new Font("Arial", Font.BOLD, 12));
                g.drawString("W", startX + iconSize / 2 - 4, startY + iconSize + 12);

                // startX -= (iconSize + padding); // 더 많은 아이템이 있다면 계속 이동
            }
        }
        g.setFont(hudFont); // HUD의 다른 부분 그리기를 위해 폰트 원래대로 (필요하다면)
    }
    
    // Getter 메소드 (현재 게임의 너비/높이 반환 - 외부에서 필요시 사용)
    public int getGameWidth() { return NEW_GAME_WIDTH; }
    public int getGameHeight() { return NEW_GAME_HEIGHT; }
}