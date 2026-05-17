package shootingspaceship; // 게임의 기본 패키지

import java.awt.*;        // AWT 그래픽, 레이아웃, 이벤트 관련 기본 클래스들
import javax.swing.*;     // Swing GUI 컴포넌트 관련 클래스들
import java.awt.event.*;  // AWT 이벤트 처리 관련 클래스들
import java.util.*;       // 유틸리티 클래스들 (ArrayList, Random, Iterator 등)

/**
 * 메인 게임 패널 클래스 (교수님 제공 원본)
 * 이 파일은 수정 X
 * - JPanel을 상속받아 게임 화면을 구성하고, Runnable을 구현하여 게임 루프를 실행
 * - 플레이어, 적, 총알 객체들을 관리하고 이들의 상호작용을 처리
 * - 키 입력 처리, 적 생성 타이머, 더블 버퍼링을 이용한 화면 그리기를 담당
 */
public class Shootingspaceship extends JPanel implements Runnable {

    // --- 게임 스레드 및 주요 객체 ---
    protected Thread th;                // 게임 루프를 실행할 스레드
    protected Player player;            // 플레이어 객체
    protected Shot[] shots;             // 플레이어가 발사한 총알들을 담는 배열
    protected ArrayList enemies;        // 현재 화면에 있는 Enemy 객체들을 담는 리스트

    // --- 게임 설정 상수 (속도, 크기, 시간 간격 등) ---
    protected final int shotSpeed = -5;             // 총알이 위로 올라가는 속도 (y축 변화량)
    protected final int playerLeftSpeed = -5;       // 플레이어 왼쪽 이동 속도 (x축 변화량)
    protected final int playerRightSpeed = 5;       // 플레이어 오른쪽 이동 속도 (x축 변화량)
    protected final int width = 500;                // 게임 화면의 기본 너비
    protected final int height = 500;               // 게임 화면의 기본 높이
    protected final int playerMargin = 10;          // 플레이어가 화면 가장자리에서 가질 수 있는 최소 여백
    protected final int enemyMaxDownSpeed = 1;      // 적의 최대 초기 하강 속도 (랜덤 생성 시 상한값)
    protected final int enemyMaxHorizonSpeed = 1;   // 적의 최대 초기 수평 이동 속도 (랜덤 생성 시 절대값 상한)
    protected final int enemyTimeGap = 2000;        // 적이 생성되는 시간 간격 (밀리초 단위)
    protected final float enemyDownSpeedInc = 0.3f; // 적이 화면 아래 이탈 후 재등장 시 하강 속도 증가량
    protected final int maxEnemySize = 1;           // 화면에 동시에 나타날 수 있는 최대 적의 수
                                                  

    // --- 게임 상태 변수 ---
    protected int enemySize;            // 현재까지 생성된 적의 수 (maxEnemySize와 비교하여 타이머 중지 결정)
    protected javax.swing.Timer timer;  // 주기적으로 적을 생성하기 위한 Swing 타이머
    protected boolean playerMoveLeft;   // 플레이어 왼쪽 이동 키 눌림 상태 플래그
    protected boolean playerMoveRight;  // 플레이어 오른쪽 이동 키 눌림 상태 플래그

    // --- 그래픽 처리 및 기타 유틸리티 ---
    protected Image dbImage;            // 더블 버퍼링을 위한 오프스크린 이미지
    protected Graphics dbg;             // 더블 버퍼링용 Graphics 객체 (dbImage에 그림)
    protected Random rand;              // 난수 생성을 위한 객체
    protected int maxShotNum = 20;      // 화면에 동시에 존재할 수 있는 플레이어 총알의 최대 수

    /**
     * Shootingspaceship 생성자.
     * 게임 패널의 기본 설정을 하고, 게임 객체들을 초기화하며, 키 리스너와 적 생성 타이머를 설정
     */
    public Shootingspaceship() {
        setBackground(Color.black); // 패널의 배경색을 검은색으로 설정
        setPreferredSize(new Dimension(width, height)); // 패널의 기본 크기 설정

        // 플레이어 객체 생성 (화면 하단 중앙에 위치)
        player = new Player(width / 2, (int) (height * 0.9), playerMargin, width - playerMargin);
        shots = new Shot[maxShotNum];   // 총알 배열 초기화 (최대 총알 수만큼 공간 할당)
        enemies = new ArrayList();      // 적 리스트 초기화 (가변 크기)
        enemySize = 0;                  // 생성된 적 수 초기화
        rand = new Random(1);           // 시드가 1로 고정된 난수 생성기 (항상 동일한 패턴으로 적 등장)

        // 적 생성을 위한 Swing 타이머 설정
        // enemyTimeGap(2000ms)마다 addANewEnemy 액션 리스너의 actionPerformed 메소드 호출
        timer = new javax.swing.Timer(enemyTimeGap, new addANewEnemy());
        timer.start(); // 타이머 시작

        addKeyListener(new ShipControl()); // 키 입력 처리를 위한 KeyListener 등록
        setFocusable(true); // 패널이 키 입력을 받을 수 있도록 포커스 가능 상태로 설정
    }

    /**
     * 게임 스레드를 시작합니다.
     * 이 메소드가 호출되면 새로운 스레드가 생성되어 run() 메소드를 실행
     */
    public void start() {
        th = new Thread(this); // 현재 객체(Runnable을 구현한 Shootingspaceship)를 사용하여 스레드 생성
        th.start();            // 스레드 시작 -> run() 메소드 호출
    }

    /**
     * 주기적으로 새로운 적을 생성하는 ActionListener 내부 클래스.
     * Swing 타이머에 의해 호출됨
     */
    protected class addANewEnemy implements ActionListener {
        /**
         * 타이머 이벤트 발생 시 호출되어 새로운 적을 생성하고 enemies 리스트에 추가
         * 생성된 적의 수가 maxEnemySize에 도달하면 타이머를 중지
         * @param e ActionEvent 객체 (여기서는 사용되지 않음)
         */
        public void actionPerformed(ActionEvent e) {
            if (++enemySize <= maxEnemySize) { // 생성된 적 수가 최대치 이하일 경우에만 생성
                float downspeed;
                do { // 하강 속도(downspeed)가 0이 아니도록 랜덤 값 생성
                    downspeed = rand.nextFloat() * enemyMaxDownSpeed;
                } while (downspeed == 0);

                // 수평 속도(horspeed)는 양수 또는 음수 가능 (-enemyMaxHorizonSpeed ~ +enemyMaxHorizonSpeed 범위)
                float horspeed = rand.nextFloat() * 2 * enemyMaxHorizonSpeed - enemyMaxHorizonSpeed;

                // 새로운 Enemy 객체 생성 (화면 상단 랜덤 x 위치, 계산된 속도 사용)
                Enemy newEnemy = new Enemy(
                    (int) (rand.nextFloat() * width), // x 시작 위치 (0 ~ width-1)
                    0,                                 // y 시작 위치 (화면 최상단)
                    horspeed,                          // 수평 이동 속도
                    downspeed,                         // 수직 이동 속도
                    width, height,                     // 활동 영역 (게임 화면 크기)
                    enemyDownSpeedInc                  // 수직 속도 증가량
                );
                enemies.add(newEnemy); // 생성된 적을 리스트에 추가
            } else {
                timer.stop(); // 생성된 적 수가 최대치에 도달하면 타이머 중지
            }
        }
    }

    /**
     * 키보드 입력을 처리하는 KeyListener 내부 클래스.
     * 플레이어 이동 및 총알 발사를 담당
     */
    protected class ShipControl implements KeyListener {
        /**
         * 키가 눌렸을 때 호출됩니다.
         * 왼쪽/오른쪽 방향키로 플레이어 이동 플래그를 설정하고, 위쪽 방향키로 총알을 발사
         * @param e KeyEvent 객체 (눌린 키 정보 포함)
         */
        public void keyPressed(KeyEvent e) {
            switch (e.getKeyCode()) { // 눌린 키의 코드 값에 따라 분기
                case KeyEvent.VK_LEFT:      // 왼쪽 방향키
                    playerMoveLeft = true;  // 왼쪽 이동 플래그 활성화
                    break;
                case KeyEvent.VK_RIGHT:     // 오른쪽 방향키
                    playerMoveRight = true; // 오른쪽 이동 플래그 활성화
                    break;
                case KeyEvent.VK_UP:        // 위쪽 방향키 (총알 발사)
                    // shots 배열에서 비어있는(null) 슬롯을 찾아 총알 추가
                    for (int i = 0; i < shots.length; ++i) {
                        if (shots[i] == null) { // 해당 슬롯이 비어있으면
                            // (교수님 원본 주석: shots[i].isAlive() 체크 불가 (isAlive 없음))
                            // -> Shot 클래스에 isAlive() 메소드가 없으므로 null 체크만으로 빈 슬롯 판단
                            shots[i] = player.generateShot(); // 플레이어가 생성한 총알을 슬롯에 할당
                            break; // 총알 하나 발사 후 반복문 종료
                        }
                    }
                    break;
            }
        }

        /**
         * 눌렸던 키가 놓였을 때 호출
         * 왼쪽/오른쪽 방향키가 놓이면 해당 이동 플래그를 비활성화
         * @param e KeyEvent 객체
         */
        public void keyReleased(KeyEvent e) {
            switch (e.getKeyCode()) {
                case KeyEvent.VK_LEFT:
                    playerMoveLeft = false;  // 왼쪽 이동 플래그 비활성화
                    break;
                case KeyEvent.VK_RIGHT:
                    playerMoveRight = false; // 오른쪽 이동 플래그 비활성화
                    break;
            }
        }

        /**
         * 키가 타이핑되었을 때 호출 (여기서는 사용되지 않음)
         * @param e KeyEvent 객체
         */
        public void keyTyped(KeyEvent e) {}
    }

    /**
     * 게임의 메인 루프를 실행하는 메소드 (Runnable 인터페이스의 run 메소드 구현).
     * 무한 루프를 돌면서 게임 상태 업데이트(총알 이동, 플레이어 이동, 적 이동)와 화면 다시 그리기를 반복
     * Thread.sleep()을 사용하여 FPS를 조절
     */
    public void run() {
        Thread.currentThread().setPriority(Thread.MIN_PRIORITY); // 현재 스레드(게임 루프 스레드)의 우선순위를 낮게 설정

        while (true) { // 게임 루프 (무한 반복)
            // 1. 총알 상태 업데이트 (이동 및 화면 이탈 처리)
            for (int i = 0; i < shots.length; ++i) {
                if (shots[i] != null) { // 총알이 있는 슬롯만 처리
                    shots[i].moveShot(shotSpeed); // 총알을 위로 이동 (shotSpeed는 음수)
                    // 총알이 화면 위쪽(y < 0)으로 벗어나면 배열에서 제거 (null로 만듦)
                    if (shots[i].getY() < 0) {
                        shots[i] = null;
                    }
                }
            }

            // 2. 플레이어 상태 업데이트 (키 입력에 따른 이동 처리)
            if (playerMoveLeft) {
                player.moveX(playerLeftSpeed);  // 왼쪽으로 이동
            } else if (playerMoveRight) {
                player.moveX(playerRightSpeed); // 오른쪽으로 이동
            }

            // 3. 적 상태 업데이트 (이동 처리)
            // Iterator를 사용하여 안전하게 리스트 순회 (순회 중 삭제가 발생할 수 있으므로)
            Iterator enemyList = enemies.iterator(); // 제네릭 미사용 ArrayList이므로 raw Iterator
            while (enemyList.hasNext()) {
                Enemy enemy = (Enemy) enemyList.next(); // Object 타입을 Enemy로 형변환 필요
                enemy.move(); // 각 적의 move() 메소드 호출
            }

            // 4. 화면 다시 그리기 요청
            repaint(); // JPanel의 repaint() 메소드 호출 -> paintComponent() 호출로 이어짐

            // 5. 게임 속도 조절 (FPS 제어)
            try {
                Thread.sleep(10); // 약 10ms 대기 (이론상 약 100 FPS)
            } catch (InterruptedException ex) {
                // 스레드가 interrupt되면 InterruptedException 발생, 루프 종료
                return;
            }
            // (교수님 원본 주석: 스레드 우선순위 높게 설정 (권장되지 않음))
            // -> 루프의 특정 부분에서 우선순위를 변경하는 것은 복잡성을 야기할 수 있고,
            //    Swing GUI 환경에서는 EDT와의 상호작용 때문에 예측하기 어려울 수 있음.
            //    일반적으로 게임 루프 전체에 일관된 우선순위를 적용하는 것이 좋음.
            Thread.currentThread().setPriority(Thread.MAX_PRIORITY);
        }
    }

    /**
     * 더블 버퍼링을 위한 초기화 및 배경 그리기를 수행
     * dbImage(오프스크린 버퍼)가 없으면 생성하고, dbg(버퍼용 Graphics)를 얻음
     * 이후 버퍼를 배경색으로 채움
     * 최종적으로 완성된 버퍼 이미지를 실제 화면(g)에 그림
     * @param g 현재 패널의 Graphics 객체 (실제 화면에 그릴 때 사용)
     */
    public void initImage(Graphics g) {
        // 더블 버퍼용 이미지가 없거나 크기가 현재 패널 크기와 다르면 새로 생성
        if (dbImage == null) { // || dbImage.getWidth(this) != getSize().width || dbImage.getHeight(this) != getSize().height) {
            // 주석 처리된 부분은 패널 크기 변경 시 버퍼 재생성을 위한 코드 (교수님 원본에서는 null 체크만)
            dbImage = createImage(this.getSize().width, this.getSize().height);
            dbg = dbImage.getGraphics(); // 버퍼에 그림을 그릴 Graphics 객체
        }

        // 버퍼를 현재 패널의 배경색으로 채움 (이전 프레임 잔상 제거)
        dbg.setColor(getBackground());
        dbg.fillRect(0, 0, this.getSize().width, this.getSize().height);

        // 버퍼에 그림을 그릴 때 사용할 전경색 설정 (여기서는 특별히 사용되지 않음)
        dbg.setColor(getForeground());

        // 완성된 더블 버퍼 이미지를 실제 화면에 그림
        g.drawImage(dbImage, 0, 0, this);
    }

    /**
     * 화면에 게임 요소들을 그리는 메소드. Swing에 의해 호출 (repaint() 요청 시).
     * 더블 버퍼링을 사용하여 화면 깜빡임을 줄임
     * 플레이어, 적, 총알을 그리고 충돌 처리를 수행
     * @param g Graphics 객체
     */
    @Override
    public void paintComponent(Graphics g) {
        // super.paintComponent(g); // JPanel의 기본 그리기 (필요시 호출, 여기서는 initImage에서 배경을 그리므로 생략 가능)
        initImage(g); // 더블 버퍼링 준비 및 배경 그리기 (실제로는 dbg에 그려지고 마지막에 g에 복사됨)

        // 1. 플레이어 그리기
        player.drawPlayer(dbg); // 오프스크린 버퍼(dbg)에 플레이어를 그림

        // 2. 적 그리기 및 충돌 처리
        Iterator enemyList = enemies.iterator();
        while (enemyList.hasNext()) {
            Enemy enemy = (Enemy) enemyList.next();
            enemy.draw(dbg); // 오프스크린 버퍼에 적을 그림

            // 적과 플레이어 총알 간의 충돌 처리
            if (enemy.isCollidedWithShot(shots)) {
                enemyList.remove(); // 충돌한 적을 리스트에서 제거
                                    // (주의: 점수 증가 등의 로직은 여기에 없음)
            }
            // 적과 플레이어 간의 충돌 처리
            if (enemy.isCollidedWithPlayer(player)) {
                enemyList.remove(); // 충돌한 적 제거
                System.exit(0);     // 플레이어와 적 충돌 시 게임 즉시 종료
            }
        }

        // 3. 총알 그리기
        for (int i = 0; i < shots.length; ++i) {
            if (shots[i] != null) { // 활성화된 총알만 그림
                shots[i].drawShot(dbg); // 오프스크린 버퍼에 총알을 그림
            }
        }
    }

    /**
     * 게임을 실행하는 메인 메소드.
     * JFrame을 생성하고 그 안에 Shootingspaceship 패널을 추가하여 게임을 시작
     * @param args 커맨드 라인 인자 (여기서는 사용되지 않음)
     */
    public static void main(String[] args) {
        JFrame frame = new JFrame("Shooting Spaceship (Professor's Original)"); // 게임 창 생성
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // 창 닫기 버튼 시 프로그램 종료
        
        Shootingspaceship shipPanel = new Shootingspaceship(); // 게임 패널 인스턴스 생성
        frame.getContentPane().add(shipPanel); // 프레임의 컨텐츠 영역에 게임 패널 추가
        
        frame.pack(); // 패널의 PreferredSize에 맞게 프레임 크기 자동 조절
        frame.setResizable(false); // 사용자가 창 크기를 변경할 수 없도록 설정 (선택적)
        frame.setVisible(true);    // 프레임을 화면에 표시
        
        shipPanel.start(); // 게임 패널의 게임 스레드 시작 -> 게임 시작
    }
}