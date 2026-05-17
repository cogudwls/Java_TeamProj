package shootingspaceship.model; // 게임의 핵심 로직 및 데이터 모델을 담는 패키지

import shootingspaceship.Shot; // 상속받을 교수님의 Shot 클래스

import java.awt.Graphics; // 그래픽 처리를 위한 AWT 클래스
import java.awt.Image;    // 이미지 표시를 위한 AWT 클래스
import javax.swing.ImageIcon; // 이미지 파일(특히 리소스 경로) 로딩에 편리한 클래스

/**
 * 교수님의 Shot 클래스를 확장하여 추가 기능을 구현한 총알 클래스.
 * - 미사일 레벨(스킨) 개념 도입.
 * - 레벨에 따른 데미지 차등화.
 * - 레벨별 다른 이미지 사용 및 화면 표시 크기 조절 기능.
 * - 'alive' 필드는 부모 클래스의 것을 그대로 사용 및 접근.
 */
public class AdvancedShot extends Shot { // shootingspaceship.Shot 클래스를 상속

    // --- 추가된 핵심 멤버 변수 ---
    private int level;      // 현재 미사일 레벨 (0부터 시작, 이미지 및 데미지 결정에 사용)
    private int damage;     // 이 총알의 데미지 (레벨에 따라 결정됨)
    // 'alive' 필드는 부모 클래스(Shot)의 protected 멤버를 사용 (this.alive로 접근)

    // --- 미사일 레벨별 상수 정의 및 이미지 로딩 ---
    // 미사일 데미지
    public static final int[] MISSILE_DAMAGE = {1, 2, 5}; // 레벨 0, 1, 2, 3에 따른 데미지 (개수 변경 가능)
    private static Image[] missileImages = new Image[MISSILE_DAMAGE.length]; // 레벨별 미사일 이미지 배열

    // 화면에 표시될 미사일의 고정 크기 (이 값을 조절하여 모든 레벨의 미사일 크기를 통일하거나 조절)
    private static final int SHOT_DISPLAY_WIDTH = 10;   // 예시: 너비 10픽셀
    private static final int SHOT_DISPLAY_HEIGHT = 22; // 예시: 높이 22픽셀

    // 정적 초기화 블록: 클래스 로딩 시 미사일 이미지들을 미리 로드
    static {
        try {
            // 이미지 파일 경로는 실제 프로젝트 구조에 맞게 설정 필요
            // 예: "/img/shot/missile_level0.png" 등
            // MISSILE_DAMAGE 배열 크기에 맞춰 이미지 로드
            for (int i = 0; i < MISSILE_DAMAGE.length; ++i) {
                // 실제 파일명 규칙에 따라 경로 생성 (예: shot1.png, shot2.png, ...)
                String imagePath = "/img/shot/shot" + (i + 1) + ".png"; 
                java.net.URL imgUrl = AdvancedShot.class.getResource(imagePath);
                if (imgUrl != null) {
                    missileImages[i] = new ImageIcon(imgUrl).getImage();
                } else {
                    System.err.println("미사일 이미지 로딩 실패 (경로 못찾음): " + imagePath);
                    missileImages[i] = null; // 해당 레벨 이미지 로드 실패
                }
            }
        } catch (Exception e) { // 포괄적인 예외 처리
            System.err.println("미사일 이미지 배열 로딩 중 전체 오류 발생: " + e.getMessage());
            e.printStackTrace();
            // missileImages 배열의 요소들은 null로 유지될 수 있음 (drawShot에서 null 체크 필요)
        }
    }

    /**
     * AdvancedShot 생성자.
     * 부모 Shot 클래스 생성자를 호출하고, 미사일 레벨에 따라 데미지를 설정합니다.
     * @param x 발사될 x 좌표 (총알의 중심 기준)
     * @param y 발사될 y 좌표 (총알의 중심 기준)
     * @param level 미사일 레벨 (0부터 MISSILE_DAMAGE.length - 1 까지)
     */
    public AdvancedShot(int x, int y, int level) {
        super(x, y); // 부모 Shot 클래스 생성자 호출 (x_pos, y_pos 설정, alive=true 자동 설정)
        
        // 레벨 값이 유효한 범위 내에 있도록 보정
        this.level = Math.max(0, Math.min(level, MISSILE_DAMAGE.length - 1));
        this.damage = MISSILE_DAMAGE[this.level]; // 해당 레벨의 데미지 설정
    }

    /**
     * 이 미사일의 데미지를 반환합니다.
     * @return 미사일 데미지 값
     */
    public int getDamage() {
        return damage;
    }

    /**
     * 이 미사일의 현재 레벨(스킨 타입)을 반환합니다.
     * @return 미사일 레벨 값 (0부터 시작)
     */
    public int getLevel() {
        return level;
    }

    /**
     * 이 총알이 현재 활성 상태(살아있는지)인지 여부를 반환합니다.
     * 부모 클래스 Shot의 'alive' 필드 값을 직접 사용합니다.
     * @return 총알이 살아있으면 true, 아니면 false
     */
    public boolean isAlive() {
        return this.alive; // 'alive'는 shootingspaceship.Shot의 protected 멤버
    }

    /**
     * 총알의 유효 반지름 또는 크기를 반환합니다. (주로 원형 충돌 판정에 사용)
     * 여기서는 화면 표시 너비(SHOT_DISPLAY_WIDTH)의 절반을 기준으로 합니다.
     * (만약 더 정확한 충돌 판정이 필요하다면, 실제 이미지 모양에 맞게 조절 가능)
     * @return 총알의 유효 반지름
     */
    public int getRadius() {
        // 이 값은 이미지 기반 충돌 판정에 사용될 때, 총알의 시각적 크기에 기반한 반지름.
        // 교수님 Shot의 radius 필드(기본 도형 그리기용)와는 별개로, AdvancedShot의 크기를 나타냄.
        return SHOT_DISPLAY_WIDTH / 2; // 또는 (SHOT_DISPLAY_WIDTH + SHOT_DISPLAY_HEIGHT) / 4 등으로 평균낼수도 있음
    }

    /**
     * 지정된 레벨의 미사일 이미지를 반환하는 정적(static) 메소드입니다.
     * 외부(예: UI)에서 특정 레벨의 미사일 이미지를 표시할 필요가 있을 때 사용할 수 있습니다.
     * @param missileLevel 가져올 미사일 이미지의 레벨 (0부터 시작)
     * @return 해당 레벨의 미사일 Image 객체, 없거나 범위를 벗어나면 null
     */
    public static Image getMissileImage(int missileLevel) {
        if (missileLevel >= 0 && missileLevel < missileImages.length) {
            return missileImages[missileLevel];
        }
        return null; // 유효하지 않은 레벨이면 null 반환
    }

    /**
     * 미사일을 화면에 그립니다. 부모의 drawShot을 오버라이드하여 레벨별 이미지 및 크기 조정을 적용합니다.
     * 이미지가 성공적으로 로드된 경우 해당 이미지를 그리고, 그렇지 않으면 부모 클래스의 기본 모양을 그립니다.
     * @param g Graphics 객체
     */
    @Override
    public void drawShot(Graphics g) {
        if (!isAlive()) { // 자체 isAlive() 메소드를 사용하여 생존 여부 확인 (결국 부모의 alive 필드)
            return;
        }

        Image currentMissileImage = null;
        if (level >= 0 && level < missileImages.length) {
            currentMissileImage = missileImages[this.level]; // 현재 레벨에 맞는 이미지 가져오기
        }

        if (currentMissileImage != null && currentMissileImage.getWidth(null) > 0) { // 이미지가 유효한 경우
            // 이미지를 SHOT_DISPLAY_WIDTH, SHOT_DISPLAY_HEIGHT 크기로 스케일링하여 그립니다.
            // x_pos, y_pos가 총알의 중심이 되도록 그릴 위치(이미지의 왼쪽 상단)를 계산합니다.
            int drawX = x_pos - SHOT_DISPLAY_WIDTH / 2;
            int drawY = y_pos - SHOT_DISPLAY_HEIGHT / 2;
            
            g.drawImage(currentMissileImage,
                        drawX, drawY,                      // 그릴 위치 x, y (이미지 왼쪽 상단)
                        SHOT_DISPLAY_WIDTH,                // 화면에 그려질 너비
                        SHOT_DISPLAY_HEIGHT,               // 화면에 그려질 높이
                        null); // ImageObserver (보통 JPanel 자신이지만, 여기서는 null로 단순화)
        } else {
            // 현재 레벨의 이미지가 없거나 로드 실패 시, 부모 클래스(교수님 Shot)의 drawShot()을 호출
            super.drawShot(g); // 기본 노란색 타원 모양을 그림
        }
    }
}