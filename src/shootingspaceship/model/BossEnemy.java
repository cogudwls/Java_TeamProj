package shootingspaceship.model; // 게임의 핵심 로직 및 데이터 모델 패키지

// import shootingspaceship.Enemy; // AdvancedEnemy의 부모 클래스 (직접 상속은 AdvancedEnemy)
                                 // BossEnemy에서는 직접 Enemy 타입을 사용하지 않으므로 제거 가능.

import java.awt.Graphics; // 그래픽 처리 AWT 클래스
import java.awt.Image;    // 이미지 표현 AWT 클래스
import java.awt.Color;    // 색상 표현 AWT 클래스
import java.awt.Point;    // 좌표 표현 AWT 클래스
import java.awt.Font;     // <<< Font 클래스 사용을 위한 import 추가

import java.util.List;    // Java 유틸리티 - 리스트 인터페이스 (적 총알 목록 타입)
// import java.util.ArrayList; // List 인터페이스로 충분하므로 특정 구현체 import는 필요 X

/**
 * AdvancedEnemy를 상속받아 보스 몬스터의 고유 행동 및 외형을 구현한 클래스.
 * - 고유한 이동 패턴 (초기 강하 후 좌우 이동).
 * - 주기적인 총알 발사 기능 (기본 단일 발사).
 * - 스테이지 번호에 따른 추가 공격 패턴 (대각선, 파도 등).
 * - 화면 상단에 고정된 HP 바 표시.
 */
public class BossEnemy extends AdvancedEnemy { // AdvancedEnemy 클래스를 상속

    // --- 보스 공격 패턴 관련 필드 ---
    private int shootCooldownCount;
    private final int shootCooldownMax = 90; 
    
    private int diagonalCooldownCount = 0;
    private static final int DIAGONAL_COOLDOWN_MAX = 120; 

    private int waveCooldownCount = 0;
    private static final int WAVE_COOLDOWN_MAX = 360; 

    // --- 보스 이동 패턴 관련 필드 ---
    private boolean landed = false;
    private final int landingY = 150;

    // --- 보스 정보 관련 필드 ---
    private int stageNumber;

    /**
     * BossEnemy 생성자.
     * AdvancedEnemy의 생성자를 호출하고, 보스 고유의 필드를 초기화함.
     * @param x 초기 x 좌표
     * @param y 초기 y 좌표
     * @param delta_x 초기 수평 이동 속도
     * @param delta_y 초기 수직 이동 속도
     * @param max_x 이동 가능한 최대 x 좌표
     * @param max_y 이동 가능한 최대 y 좌표
     * @param delta_y_inc 부모 클래스 필드
     * @param initialHp 보스 초기 체력
     * @param hitRadius 보스 히트박스 반지름
     * @param bossImage 보스 이미지
     * @param stageNumber 보스가 속한 스테이지 번호
     */
    public BossEnemy(int x, int y, float delta_x, float delta_y, int max_x, int max_y, float delta_y_inc,
                     int initialHp, int hitRadius, Image bossImage, int stageNumber) {
        super(x, y, delta_x, delta_y, max_x, max_y, delta_y_inc, initialHp, hitRadius, bossImage);
        this.shootCooldownCount = 0;
        this.stageNumber  = stageNumber;
    }

	/**
     * 보스 몬스터의 행동(이동 및 총알 발사)을 업데이트함.
     * 게임 루프에서 주기적으로 호출됨.
     * @param enemyBulletsList 게임 내 모든 적 총알을 담는 리스트 (보스가 발사한 총알이 여기에 추가됨)
     */
    public void updateBehavior(List<EnemyBullet> enemyBulletsList) {
        if (isDead()) return;

        move(); 

        if (++shootCooldownCount >= shootCooldownMax) {
            Point center = getCenter(); 
            enemyBulletsList.add(new EnemyBullet(
                center.x,
                center.y + radius + 5,
                0,      
                5,      
                max_x   
            ));
            shootCooldownCount = 0;
        }

        if (stageNumber >= 3) { 
            if (--diagonalCooldownCount <= 0) { 
                EnemyBullet.spawnDiagonal( 
                    enemyBulletsList,          
                    (int)x_pos,                
                    (int)y_pos + radius + 5,   
                    4,                         
                    max_x                      
                );
                diagonalCooldownCount = DIAGONAL_COOLDOWN_MAX;
            }
        }

        if (stageNumber >= 4) { 
            if (--waveCooldownCount <= 0) { 
                EnemyBullet.spawnWave( 
                	enemyBulletsList,              
                    (int)y_pos + radius + 5,   
                    5,                         
                    max_x,                     
                    5                          
                );
                waveCooldownCount = WAVE_COOLDOWN_MAX; 
            }
        }
    }

    /**
     * 보스 몬스터의 이동 로직을 오버라이드함.
     * - 초기 강하 후 좌우 반복 이동.
     */
    @Override
    public void move() {
        if (!landed) { 
            y_pos += delta_y; 
            if (y_pos >= landingY) { 
                y_pos = landingY;   
                landed = true;      
            }
        }

        x_pos += delta_x;
        // 이미지 너비(imageWidth)를 고려한 경계 처리
        if (x_pos - imageWidth / 2 < 0) { 
            x_pos = imageWidth / 2;
            delta_x = -delta_x; 
        } else if (x_pos + imageWidth / 2 > max_x) { 
            x_pos = max_x - imageWidth / 2;
            delta_x = -delta_x; 
        }
    }
    
    /**
     * 보스 몬스터를 화면에 그림. AdvancedEnemy의 draw 메소드를 오버라이드.
     * - 보스 이미지, (선택적) 히트박스, HP 바 표시.
     * @param g Graphics 객체
     */
    @Override
    public void draw(Graphics g) {
        if (isDead()) return; 

        if (enemyImage != null) {
            g.drawImage(enemyImage, 
                        (int)x_pos - imageWidth / 2, 
                        (int)y_pos - imageHeight / 2, 
                        imageWidth, imageHeight, null);
        }
        
        // (디버깅용) 히트박스 그리기 (주석 처리)
        // g.setColor(new Color(0, 255, 0, 80));
        // g.drawOval((int)x_pos - radius, (int)y_pos - radius, radius * 2, radius * 2);

        if (maxHp > 0) {
            int barWidth = Math.min(super.max_x - 40, 300); 
            int barHeight = 20; 
            int gameScreenWidth = super.max_x; 
            int barX = (gameScreenWidth - barWidth) / 2; 
            int barY = 15; 
            double hpRatio = (double)hp / maxHp; 

            g.setColor(Color.DARK_GRAY);
            g.fillRect(barX, barY, barWidth, barHeight);
            g.setColor(Color.RED); 
            g.fillRect(barX, barY, (int)(barWidth * hpRatio), barHeight);
            g.setColor(Color.WHITE);
            g.drawRect(barX, barY, barWidth, barHeight);
            
            g.setColor(Color.WHITE);
            // Font 클래스 사용을 위해 import java.awt.Font; 필요 (상단에 추가됨)
            g.setFont(new Font("Arial", Font.BOLD, 14)); // 오류 발생 지점 -> 수정됨
            String hpText = "BOSS HP: " + hp + "/" + maxHp;
            // FontMetrics를 사용하여 텍스트 너비 계산 (선택적, 좀 더 정확한 중앙 정렬 시)
            // java.awt.FontMetrics fm = g.getFontMetrics();
            // int textWidth = fm.stringWidth(hpText);
            g.drawString(hpText, barX + barWidth + 10, barY + barHeight - 5); 
        }
    }
}