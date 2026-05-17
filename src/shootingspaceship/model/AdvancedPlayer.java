package shootingspaceship.model; // 게임의 핵심 로직 및 데이터 모델을 담는 패키지

import shootingspaceship.Player; // 상속받을 교수님의 Player 클래스
import shootingspaceship.Shot;   // generateShot 메소드 오버라이드를 위해 Shot 타입 필요

import java.awt.Graphics; // 그래픽 처리를 위한 AWT 클래스
import java.awt.Image;    // 이미지 표시를 위한 AWT 클래스
import java.awt.Point;    // 중심 좌표 표현을 위한 AWT 클래스
import javax.imageio.ImageIO; // 이미지 파일 로딩을 위한 클래스
import java.io.IOException;   // 이미지 로딩 중 발생할 수 있는 예외 처리

/**
 * 교수님의 Player 클래스를 확장하여 추가 기능을 구현한 플레이어 클래스.
 * - HP(체력) 개념 도입.
 * - 다양한 우주선 타입(외형, HP, 속도, 크기 다름) 및 미사일 레벨(데미지, 외형 다름) 시스템 추가.
 * - 이미지 기반으로 플레이어 외형 표시.
 * - 원형 히트박스 및 관련 메소드 추가 (getCenter, getRadius).
 * - 아이템 효과(예: 속도 증가, HP 증가)를 받을 수 있는 기능 추가.
 * - 더블 샷 발사 기능 추가.
 */
public class AdvancedPlayer extends Player { // shootingspaceship.Player 클래스를 상속

    // --- 플레이어 스탯 및 상태 관련 필드 ---
    private int hp;                 // 현재 체력
    private int maxHp;              // 최대 체력 (우주선 타입에 따라 변동)
    private int playerSpeedUnits;   // 플레이어의 이동 속도 단위 (우주선 타입에 따라 변동)
    private int radius;             // 플레이어의 원형 히트박스 반지름 (우주선 타입에 따라 변동)
    private int shipType;           // 현재 선택된 우주선 타입 (인덱스)
    private int currentMissileLevel; // 현재 미사일 레벨 (AdvancedShot 생성 시 사용)

    // --- 아이템 효과 관련 필드 ---
    private boolean isSpeedBoosterActive = false; // 속도 증가 아이템 효과 적용 여부 (변수명 명확화: isSpeedBooster -> isSpeedBoosterActive)
    private int speedBoosterTimer = 0;      // 속도 증가 효과의 남은 지속 시간 (프레임 단위)
    private int originalPlayerSpeedUnits;   // 속도 증가 효과 적용 전 원래 이동 속도 단위

    // --- 우주선 타입별 상수 정의 ---
    public static final int SHIP_TYPE_COUNT = 3; // 총 우주선 종류 수
    // 우주선 정보
    public static final int[] SHIP_MAX_HP = {3, 5, 7};      // 타입별 최대 HP
    public static final int[] SHIP_SPEED_UNITS = {3, 5, 7}; // 타입별 이동 속도 단위 (값이 클수록 빠름)
    public static final int[] SHIP_RADIUS = {28, 26, 22};   // 타입별 히트박스 반지름

    // --- 우주선 이미지 로딩 ---
    public static Image[] shipImages = new Image[SHIP_TYPE_COUNT]; // 타입별 우주선 이미지 배열

    // 정적 초기화 블록: 클래스 로딩 시 한 번만 실행되어 우주선 이미지들을 미리 로드
    static {
        try {
            // 이미지 파일 경로는 실제 프로젝트 구조에 맞게 설정 필요
            // 예: "/img/spaceship/spaceship_type0.png" 등
            shipImages[0] = ImageIO.read(AdvancedPlayer.class.getResource("/img/spaceship/spaceship1.png"));
            shipImages[1] = ImageIO.read(AdvancedPlayer.class.getResource("/img/spaceship/spaceship2.png"));
            shipImages[2] = ImageIO.read(AdvancedPlayer.class.getResource("/img/spaceship/spaceship3.png"));
        } catch (IOException e) {
            System.err.println("플레이어 우주선 스킨 이미지 로딩 중 IOException 발생: " + e.getMessage());
            e.printStackTrace();
        } catch (IllegalArgumentException e) {
            // getResourceAsStream 사용 시 null 반환될 경우 ImageIO.read에서 발생 가능
            System.err.println("플레이어 우주선 스킨 이미지 리소스를 찾을 수 없음: " + e.getMessage());
            e.printStackTrace();
        }
        // 이미지 로딩 실패 시 해당 shipImages 배열 요소는 null로 유지됨 (drawPlayer에서 null 체크 필요)
    }

    /**
     * AdvancedPlayer 생성자.
     * 부모 Player 클래스의 생성자를 호출하고, 우주선 타입 및 미사일 레벨에 따라 플레이어 스탯을 초기화합니다.
     * @param x 초기 x 좌표
     * @param y 초기 y 좌표
     * @param min_x 이동 가능한 최소 x 좌표 (부모 클래스 필드)
     * @param max_x 이동 가능한 최대 x 좌표 (부모 클래스 필드)
     * @param initialShipType 초기 우주선 타입 인덱스
     * @param initialMissileLevel 초기 미사일 레벨
     */
    public AdvancedPlayer(int x, int y, int min_x, int max_x, int initialShipType, int initialMissileLevel) {
        super(x, y, min_x, max_x); // 부모 생성자 호출
        setShipType(initialShipType); // 우주선 타입 설정 (내부적으로 HP, 속도, 반지름 등 초기화)
        this.currentMissileLevel = initialMissileLevel;
        this.originalPlayerSpeedUnits = this.playerSpeedUnits; // 초기 속도 저장
    }

    /**
     * 플레이어의 우주선 타입을 설정하고, 해당 타입에 맞는 스탯(HP, 속도, 반지름)으로 업데이트합니다.
     * @param type 설정할 우주선 타입 인덱스 (0부터 SHIP_TYPE_COUNT-1 까지)
     */
    public void setShipType(int type) {
        // 유효한 타입 인덱스 범위로 보정
        this.shipType = Math.max(0, Math.min(type, SHIP_TYPE_COUNT - 1));
        
        this.maxHp = SHIP_MAX_HP[this.shipType];
        this.hp = this.maxHp; // 타입 변경 시 HP 완전 회복
        this.playerSpeedUnits = SHIP_SPEED_UNITS[this.shipType];
        this.radius = SHIP_RADIUS[this.shipType];
        
        // 만약 속도 부스터가 활성화된 상태에서 우주선 타입이 변경되면,
        // originalPlayerSpeedUnits도 새 우주선 타입의 기본 속도로 업데이트해야 할 수 있음.
        // 현재는 activateSpeedBooster에서 originalPlayerSpeedUnits를 현재 playerSpeedUnits로 저장하므로,
        // 타입 변경 후 부스터 재활성화 시 문제 없음.
        if (!isSpeedBoosterActive) { // 부스터 비활성 상태면 original도 함께 업데이트
            this.originalPlayerSpeedUnits = this.playerSpeedUnits;
        }
    }

    /**
     * 플레이어를 x축으로 이동시킵니다. 이동량은 현재 우주선의 playerSpeedUnits에 따릅니다.
     * 부모 클래스의 moveX는 int speed를 직접 받았지만, 여기서는 방향만 받습니다.
     * @param direction 이동 방향 (-1: 왼쪽, 1: 오른쪽, 0: 이동 없음)
     */
    public void movePlayer(int direction) { // 부모의 moveX(int speed)와 시그니처 다름 (오버라이드 아님)
        if (direction == 0) return;

        // playerSpeedUnits는 아이템 효과 등으로 변경될 수 있는 "현재 속도 단위"
        int speed = direction * playerSpeedUnits;
        x_pos += speed;

        // 화면 경계 처리 (부모 클래스의 로직과 유사)
        if( x_pos < min_x + radius ) x_pos = min_x + radius; // 경계값을 반지름 고려하여 수정
        if( x_pos > max_x - radius ) x_pos = max_x - radius;
    }

    /**
     * 현재 플레이어 위치에서 AdvancedShot 타입의 총알을 생성하여 반환합니다.
     * 교수님 Player 클래스의 generateShot() 메소드를 오버라이드합니다.
     * @return 생성된 AdvancedShot 객체
     */
    @Override
    public Shot generateShot() { // 반환 타입은 Shot이지만, 실제로는 AdvancedShot 인스턴스
        // x_pos, y_pos는 플레이어의 중심 좌표라고 가정하고 총알 생성
        return new AdvancedShot(x_pos, y_pos, this.currentMissileLevel);
    }

    /**
     * 현재 플레이어 위치에서 AdvancedShot 타입의 총알 두 발을 생성하여 배열로 반환합니다. (더블 샷)
     * @return 생성된 AdvancedShot 객체 두 개를 담은 배열
     */
    public AdvancedShot[] generateDoubleShot() {
        // 총알 발사 위치를 플레이어 좌우로 약간씩 조정
        AdvancedShot shot1 = new AdvancedShot(x_pos - 8, y_pos, this.currentMissileLevel);
        AdvancedShot shot2 = new AdvancedShot(x_pos + 8, y_pos, this.currentMissileLevel);
        return new AdvancedShot[]{shot1, shot2};
    }

    /**
     * 플레이어를 화면에 그립니다. 교수님 Player의 drawPlayer 메소드를 오버라이드합니다.
     * 현재 우주선 타입에 맞는 이미지를 사용하여 그립니다. 이미지가 없으면 부모의 그리기 방식을 따릅니다.
     * @param g Graphics 객체
     */
    @Override
    public void drawPlayer(Graphics g) {
        Image currentShipImage = null;
        if (shipType >= 0 && shipType < shipImages.length) {
            currentShipImage = shipImages[this.shipType];
        }

        if (currentShipImage != null && currentShipImage.getWidth(null) > 0) {
            // 이미지를 그릴 때 x_pos, y_pos가 중심이 되도록 좌표 계산
            // (이미지 너비/높이의 절반만큼 빼줌)
            // radius는 히트박스 반지름이지만, 시각적 크기는 이미지 자체 크기를 따르거나,
            // radius*2를 이미지 크기로 사용할 수 있음. 여기서는 radius*2를 사용.
            int drawX = x_pos - radius; // 이미지 왼쪽 상단 x
            int drawY = y_pos - radius; // 이미지 왼쪽 상단 y
            int drawWidth = radius * 2;  // 그려질 너비
            int drawHeight = radius * 2; // 그려질 높이
            g.drawImage(currentShipImage, drawX, drawY, drawWidth, drawHeight, null);
        } else {
            super.drawPlayer(g); // 이미지가 없으면 부모 클래스(삼각형) 방식으로 그림
        }
    }

    // --- HP 및 생존 관련 메소드 ---
    /**
     * 플레이어에게 데미지를 입힙니다. HP는 0 미만으로 내려가지 않습니다.
     * @param amount 입힐 데미지 양
     */
    public void damage(int amount) { 
        this.hp = Math.max(0, this.hp - amount); 
    }

    /**
     * 플레이어의 HP를 회복시킵니다. HP는 maxHp를 초과하지 않습니다.
     * @param amount 회복할 HP 양
     */
    public void heal(int amount) { 
        this.hp = Math.min(this.maxHp, this.hp + amount); 
    }

    /**
     * 플레이어의 사망 여부를 반환합니다. (HP가 0 이하이면 사망)
     * @return 사망했으면 true, 아니면 false
     */
    public boolean isDead() { 
        return this.hp <= 0; 
    }

    /**
     * 플레이어의 HP를 현재 우주선 타입의 최대 HP로 초기화(회복)합니다.
     */
    public void resetHp() { 
        this.hp = this.maxHp; 
    }

    // --- 아이템 효과 적용 메소드 ---
    /**
     * HP 증가 아이템 효과를 적용합니다. 최대 HP와 현재 HP가 함께 증가합니다.
     * @param amount 증가시킬 HP 양
     */
    public void applyHpBoost(int amount) {
        this.maxHp += amount;
        this.hp += amount; // 현재 HP도 함께 증가 (최대치까지)
        if (this.hp > this.maxHp) this.hp = this.maxHp; // 혹시 모를 초과 방지
        System.out.println("아이템 효과: 플레이어 HP 증가! 현재 HP: " + this.hp + "/" + this.maxHp);
    }

    /**
     * 속도 증가 아이템 효과(스피드 부스터)를 활성화합니다.
     * 지정된 시간(프레임) 동안 플레이어의 이동 속도 단위를 2배로 만듭니다.
     * 이미 효과가 적용 중이면 다시 적용되지 않습니다 (또는 타이머 연장 가능).
     * @param durationFrames 효과 지속 시간 (게임 루프의 프레임 수 기준)
     */
    public void activateSpeedBooster(int durationFrames) {
        if (!isSpeedBoosterActive) { // 효과가 적용 중이 아닐 때만
            this.originalPlayerSpeedUnits = playerSpeedUnits; // 현재 속도를 원래 속도로 기억
            playerSpeedUnits = originalPlayerSpeedUnits * 2;  // 속도 2배
            speedBoosterTimer = durationFrames;               // 지속 시간 설정
            isSpeedBoosterActive = true;                      // 효과 활성화 상태로 변경
            System.out.println("아이템 효과: 플레이어 속도 2배!");
        }
        // else { // 이미 효과 적용 중이라면 타이머만 연장할 수도 있음 (선택적)
        //    speedBoosterTimer = Math.max(speedBoosterTimer, durationFrames);
        // }
    }

    /**
     * 플레이어에게 적용된 아이템 효과들의 타이머를 업데이트합니다.
     * 속도 부스터 효과의 경우, 타이머가 0이 되면 원래 속도로 복구합니다.
     * 이 메소드는 게임 루프에서 주기적으로 호출되어야 합니다.
     */
    public void updateEffectTimers() {
        if (isSpeedBoosterActive) { // 속도 부스터 효과가 활성화된 경우
            --speedBoosterTimer;    // 타이머 감소
            if (speedBoosterTimer <= 0) { // 타이머가 다 되면
                playerSpeedUnits = originalPlayerSpeedUnits; // 원래 속도로 복구
                isSpeedBoosterActive = false;                // 효과 비활성화
                System.out.println("플레이어 속도 2배 효과 종료, 원래 속도로 복귀");
            }
        }
        // 다른 아이템 효과 타이머가 있다면 여기에 추가
    }

    // --- Public Getter 메소드들 (플레이어 상태 조회용) ---
    public int getHp() { return hp; }
    public int getMaxHp() { return maxHp; }
    public int getPlayerSpeedUnits() { return playerSpeedUnits; } // 현재 적용된 속도 단위
    public int getRadius() { return radius; }
    public int getCurrentShipType() { return shipType; }
    public int getCurrentMissileLevel() { return currentMissileLevel; }
    
    /**
     * 플레이어의 현재 미사일 레벨을 설정합니다.
     * @param level 새로운 미사일 레벨
     */
    public void setCurrentMissileLevel(int level) { 
        this.currentMissileLevel = level; 
    }

    /**
     * 플레이어의 중심 좌표(x_pos, y_pos)를 Point 객체로 반환합니다.
     * @return 플레이어 중심 좌표
     */
    public Point getCenter() { 
        return new Point(x_pos, y_pos); 
    }

    /**
     * (사용되지 않는 것으로 보임) 특정 좌표(예: 적 총알)가 플레이어 히트박스 내에 있는지 검사합니다.
     * 원형 충돌 판정 로직입니다.
     * @param bulletX 검사할 x 좌표
     * @param bulletY 검사할 y 좌표
     * @return 히트박스 내에 있으면 true, 아니면 false
     */
    public boolean isHitByCoordinates(int bulletX, int bulletY) {
        // 플레이어 중심(x_pos, y_pos)과 주어진 좌표(bulletX, bulletY) 사이의 거리 계산
        int dx = x_pos - bulletX;
        int dy = y_pos - bulletY;
        // 거리의 제곱과 반지름의 제곱을 비교 (제곱근 계산 회피)
        return (dx * dx + dy * dy) < (radius * radius);
    }
    
    // 아래 currentSpeed, speedBoostActive 관련 필드 및 메소드는
    // isSpeedBoosterActive, playerSpeedUnits, originalPlayerSpeedUnits 등과 기능이 중복되거나
    // 명확한 사용처가 보이지 않아 혼란을 줄 수 있습니다.
    // 만약 특정 의도가 없다면 제거하거나, 역할을 명확히 하는 것이 좋습니다.
    // 현재는 주석 처리하여 남겨두지만, 실제 사용되지 않는다면 제거 고려.
    /*
    private double currentSpeed = 1.0; // 이 필드의 용도가 playerSpeedUnits와 중복되어 보임
    public double getSpeed() {
        return currentSpeed;
    }
    public void setSpeed(double speed) {
        this.currentSpeed = speed;
    }

    private boolean speedBoostActive = false; // 이 필드의 용도가 isSpeedBoosterActive와 중복되어 보임
    public boolean isSpeedBoostActive() {
        return speedBoostActive;
    }
    public void setSpeedBoostActive(boolean active) {
        this.speedBoostActive = active;
    }
    */
}