package shootingspaceship.model; // 게임의 핵심 로직 및 데이터 모델 패키지

import java.awt.Graphics; // 그래픽 처리 AWT 클래스
import java.awt.Color;    // 색상 표현 AWT 클래스
import java.awt.Point;    // 플레이어 중심 좌표 타입
import java.util.List;    // Java 유틸리티 - 리스트 인터페이스

/**
 * 적(특히 보스 몬스터)이 발사하는 총알 하나를 나타내는 클래스.
 * - 자체적인 위치, 속도, 생존 상태 가짐.
 * - 화면 경계 처리 (좌우 벽 튕김, 하단 이탈 시 소멸).
 * - 플레이어(AdvancedPlayer)와의 충돌 판정 로직 포함.
 * - 다양한 발사 패턴(대각선, 파도)을 생성하는 static 팩토리 메소드 제공.
 */
public class EnemyBullet {
    // --- 총알 상태 및 속성 ---
    private int x, y;
    private int speedY;
    private int speedX;
    private boolean alive = true;
    private final int radius = 5;   // 각 총알 인스턴스의 반지름
    private int maxX;
    
    // 총알의 기본 반지름을 상수로 정의 (static 메소드에서 사용 가능)
    public static final int DEFAULT_BULLET_RADIUS = 5; 

    /**
     * EnemyBullet 생성자.
     * @param startX 총알이 생성될 초기 x 좌표
     * @param startY 총알이 생성될 초기 y 좌표
     * @param speedX 초기 x축 이동 속도
     * @param speedY 초기 y축 이동 속도
     * @param gameWidth 게임 화면의 너비
     */
    public EnemyBullet(int startX, int startY, int speedX, int speedY, int gameWidth) {
    	this.x = startX;
    	this.y = startY;
    	this.speedX = speedX;
    	this.speedY = speedY;
    	this.maxX = gameWidth;
    	this.alive = true;
    }

    /**
     * 총알을 현재 속도만큼 이동시키고 경계 처리.
     * @param gameHeight 게임 화면의 높이
     */
    public void move(int gameHeight) {
        if (!alive) return;

        x += speedX;
        y += speedY;

        if (speedX != 0) { 
            if (x - radius < 0) { 
                x = radius;       
                speedX = -speedX; 
            } else if (x + radius > maxX) { 
                x = maxX - radius; 
                speedX = -speedX;  
            }
        }
        
        if (y - radius > gameHeight) { 
            alive = false;
        }
    }

    /**
     * 대각선 공격 패턴 생성.
     * @param list 총알 추가될 리스트
     * @param originX 발사 기준 X
     * @param originY 발사 기준 Y
     * @param diagonalSpeed 대각선 속도 크기
     * @param gameWidth 게임 화면 너비
     */
    public static void spawnDiagonal(List<EnemyBullet> list, int originX, int originY, int diagonalSpeed, int gameWidth) {
        list.add(new EnemyBullet(originX, originY, -diagonalSpeed, diagonalSpeed, gameWidth));
        list.add(new EnemyBullet(originX, originY,  diagonalSpeed, diagonalSpeed, gameWidth));
    }
    
    /**
     * 파도(Wave) 공격 패턴 생성.
     * @param list 총알 추가될 리스트
     * @param originY 발사 기준 Y
     * @param count 발사할 총알 수
     * @param gameWidth 게임 화면 너비
     * @param verticalSpeed 각 총알의 수직 이동 속도
     */
    public static void spawnWave(List<EnemyBullet> list, int originY, int count, int gameWidth, int verticalSpeed) {
        if (count < 1) return;
        if (count == 1) { 
            list.add(new EnemyBullet(gameWidth / 2, originY, 0, verticalSpeed, gameWidth));
            return;
        }
        
        int spacing = gameWidth / (count - 1); 
        for (int i = 0; i < count; ++i) {
            int xPos = i * spacing;
            // xPos 경계 보정 시 인스턴스 필드 'radius' 대신 상수 'DEFAULT_BULLET_RADIUS' 사용
            if (i == count -1) xPos = gameWidth - 1 - DEFAULT_BULLET_RADIUS; // 오류 수정: radius -> DEFAULT_BULLET_RADIUS
            else if (i == 0) xPos = DEFAULT_BULLET_RADIUS;                   // 오류 수정: radius -> DEFAULT_BULLET_RADIUS
            
            list.add(new EnemyBullet(xPos, originY, 0, verticalSpeed, gameWidth));
        }
    }
    
    /**
     * 총알을 화면에 그림.
     * @param g Graphics 객체
     */
    public void draw(Graphics g) {
        if (alive) {
            g.setColor(Color.CYAN); 
            g.fillOval(x - radius, y - radius, radius * 2, radius * 2);
        }
    }

    /**
     * 플레이어와의 충돌 검사.
     * @param player 검사 대상 플레이어
     * @return 충돌 시 true
     */
    public boolean checkCollisionWithPlayer(AdvancedPlayer player) {
        if (!alive || player == null || player.isDead()) {
            return false;
        }

        Point playerCenter = player.getCenter(); 
        int dx = playerCenter.x - this.x;
        int dy = playerCenter.y - this.y;
        
        double distanceSquared = dx * dx + dy * dy;
        double radiiSum = player.getRadius() + this.radius;
        double radiiSumSquared = radiiSum * radiiSum;

        if (distanceSquared < radiiSumSquared) { 
            alive = false;      
            player.damage(1);   
            return true;        
        }
        return false; 
    }

    /**
     * 총알 생존 여부 반환.
     * @return 살아있으면 true
     */
    public boolean isAlive() {
        return alive;
    }

    public int getX() { return x; }
    public int getY() { return y; }
}