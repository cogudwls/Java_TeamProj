package shootingspaceship.model; // 게임의 핵심 로직 및 데이터 모델을 담는 패키지

import shootingspaceship.Enemy;   // 상속받을 교수님의 Enemy 클래스
import shootingspaceship.Player;  // isCollidedWithPlayer 메소드 오버라이드를 위해 Player 타입 필요
import shootingspaceship.Shot;    // isCollidedWithShot 메소드 오버라이드를 위해 Shot 타입 필요

import java.awt.Graphics; // 그래픽 처리를 위한 AWT 클래스
import java.awt.Image;    // 이미지 표시를 위한 AWT 클래스
import java.awt.Point;    // 중심 좌표 표현을 위한 AWT 클래스
import java.awt.Color;    // HP 바 등 디버깅 및 시각적 요소에 사용될 수 있는 색상 클래스

/**
 * 교수님의 Enemy 클래스를 확장하여 추가 기능을 구현한 적 클래스.
 * - HP(체력) 개념을 도입하여 여러 번 공격해야 죽도록 설정.
 * - 사망 판정(isDead) 및 관련 처리 로직 추가.
 * - 원형 히트박스를 사용하여 좀 더 정교한 충돌 판정 (오버라이드된 메소드).
 * - 적 이미지를 사용하여 시각적 표현 다양화.
 * - 아이템 효과(예: 속도 감소)를 받을 수 있는 기능 추가.
 * 일반 적 캐릭터들의 기반 클래스로 사용될 수 있습니다.
 */
public class AdvancedEnemy extends Enemy { // shootingspaceship.Enemy 클래스를 상속

    // --- 추가된 핵심 멤버 변수 ---
    protected int hp;           // 적의 현재 체력
    protected int maxHp;        // 적의 최대 체력 (HP 바 표시 등에 사용)
    protected boolean isDead;   // 적의 생존 여부 (true면 사망 처리됨)
    protected int radius;       // 적의 원형 히트박스 반지름 (충돌 판정용)

    // --- 이미지 및 아이템 효과 관련 멤버 변수 ---
    protected Image enemyImage;     // 적을 표시할 이미지
    protected int imageWidth;       // 로드된 이미지의 너비 (그리기 시 중심점 계산에 사용)
    protected int imageHeight;      // 로드된 이미지의 높이
    
    protected boolean isSpeedHalved = false; // 현재 속도 감소 아이템 효과 적용 여부
    protected int speedHalvedTimer = 0;      // 속도 감소 효과의 남은 지속 시간 (프레임 단위)
    private float originalDeltaX;            // 속도 감소 효과 적용 전 원래 x축 이동 속도
    private float originalDeltaY;            // 속도 감소 효과 적용 전 원래 y축 이동 속도
    private float verticalSpeedMultiplier = 1.0f; // 수직 이동 속도 배율 (아이템 등으로 조절 가능)


    /**
     * AdvancedEnemy 생성자.
     * 부모 Enemy 클래스의 생성자를 호출하고, 추가된 멤버 변수(HP, 반지름, 이미지 등)를 초기화
     * @param x 초기 x 좌표
     * @param y 초기 y 좌표
     * @param delta_x 초기 수평 이동 속도 (부모 클래스 필드)
     * @param delta_y 초기 수직 이동 속도 (부모 클래스 필드)
     * @param max_x 이동 가능한 최대 x 좌표 (화면 너비, 부모 클래스 필드)
     * @param max_y 이동 가능한 최대 y 좌표 (화면 높이, 부모 클래스 필드)
     * @param delta_y_inc 부모 클래스에서 사용되던 y축 속도 증가량 (AdvancedEnemy에서는 사용 방식이 다를 수 있음)
     * @param initialHp 초기 최대 체력
     * @param hitRadius 원형 히트박스의 반지름
     * @param enemyImage 적을 표시할 이미지 객체
     */
    public AdvancedEnemy(int x, int y, float delta_x, float delta_y, int max_x, int max_y, float delta_y_inc,
                         int initialHp, int hitRadius, Image enemyImage) {
        // 부모 Enemy 클래스의 생성자 호출
        super(x, y, delta_x, delta_y, max_x, max_y, delta_y_inc);
        
        this.maxHp = initialHp;
        this.hp = initialHp;        // 현재 체력을 최대 체력으로 초기화
        this.isDead = false;        // 생성 시에는 살아있는 상태
        this.radius = hitRadius;    // 히트박스 반지름 설정
        this.enemyImage = enemyImage; // 이미지 할당

        if (this.enemyImage != null) { // 이미지가 유효한 경우 너비와 높이 저장
            this.imageWidth = enemyImage.getWidth(null); // null은 ImageObserver, 즉시 반환
            this.imageHeight = enemyImage.getHeight(null);
        } else { // 이미지가 없는 경우 기본값 설정 (오류 방지)
            this.imageWidth = 20; // 예시 기본 너비
            this.imageHeight = 20; // 예시 기본 높이
        }
        
        // 아이템 효과를 위한 원래 속도 저장
        this.originalDeltaX = delta_x;
        this.originalDeltaY = delta_y;
    }

    // --- Public Getter 메소드들 (외부에서 적의 상태를 조회하기 위함) ---
    public int getHp() { return hp; }
    public int getMaxHp() { return maxHp; }
    public boolean isDead() { return isDead; }
    public int getRadius() { return radius; }

    /**
     * (주의) 이 메소드는 현재 로직상 HP를 "증가"시키는 것처럼 보이지만,
     * 의도상 "감소"시키는 메소드였다면 매개변수명을 damageAmount 등으로 하고
     * this.hp -= damageAmount; 로직이 되어야 합니다.
     * 현재는 decreaseHp(음수값) 형태로 호출되어야 HP가 감소합니다.
     * 명확성을 위해 takeDamage 메소드를 사용하는 것을 권장합니다.
     * @param hp 변경할 HP 값 (양수면 증가, 음수면 감소)
     */
    public void decreaseHp(int hp) { // 메소드명과 동작이 일치하지 않을 수 있음에 유의
        this.hp += hp;
        if (this.hp <= 0) {
            this.hp = 0;
            setDead(true);
        } else if (this.hp > this.maxHp) {
            this.hp = this.maxHp; // 체력이 최대치를 넘지 않도록
        }
    }

    /**
     * 적의 중심 좌표를 Point 객체로 반환합니다.
     * x_pos, y_pos는 부모 클래스 Enemy의 protected 필드로, 적의 (주로 왼쪽 상단 또는 중심) 기준점입니다.
     * 이 메소드는 해당 기준점을 중심으로 하는 좌표를 반환합니다.
     * (만약 x_pos, y_pos가 이미지의 중심을 의미한다면 그대로 사용, 아니라면 imageWidth/2, imageHeight/2를 고려해야 할 수 있음)
     * 현재는 x_pos, y_pos를 중심으로 가정합니다.
     * @return 적의 중심 좌표 Point 객체 (x_pos, y_pos)
     */
    public Point getCenter() {
        return new Point((int)x_pos, (int)y_pos);
    }

    /**
     * 적의 현재 x 좌표(x_pos)를 float 타입으로 반환합니다.
     * @return 현재 x 좌표
     */
    public float getXPos() { return this.x_pos; }

    /**
     * 적의 현재 y 좌표(y_pos)를 float 타입으로 반환합니다.
     * @return 현재 y 좌표
     */
    public float getYPos() { return this.y_pos; }


    // --- Public Setter / 상태 변경 메소드들 ---
    /**
     * 적의 사망 상태를 명시적으로 설정합니다.
     * @param deadStatus true로 설정 시 사망 처리 (hp=0 포함)
     */
    public void setDead(boolean deadStatus) {
        this.isDead = deadStatus;
        if (this.isDead) {
            this.hp = 0; // 사망 시 HP를 0으로 확실히 설정
        }
    }

    /**
     * 적에게 데미지를 입히고, HP가 0 이하가 되면 사망 처리(isDead = true)합니다.
     * @param damageAmount 입힐 데미지의 양 (양수 값)
     */
    public void takeDamage(int damageAmount) {
        if (isDead()) return; // 이미 죽은 적은 데미지를 받지 않음

        this.hp -= damageAmount; // HP 감소
        if (this.hp <= 0) {
            this.hp = 0;       // HP가 음수가 되지 않도록 0으로 설정
            setDead(true);     // HP가 0 이하이면 사망 처리
        }
    }

    /**
     * 플레이어의 총알(Shot 배열)과의 충돌을 감지하고 처리합니다.
     * 교수님 Enemy 클래스의 isCollidedWithShot 메소드를 오버라이드하여 원형 히트박스 기반으로 변경.
     * 총알이 AdvancedShot 타입일 것으로 가정하고, 해당 총알의 데미지만큼 피해를 입습니다.
     * @param shots 플레이어가 발사한 Shot 타입의 배열 (내부적으로 AdvancedShot으로 형변환 시도)
     * @return 충돌 발생 시 true, 아니면 false
     */
    @Override
    public boolean isCollidedWithShot(Shot[] shots) { // 매개변수는 교수님의 Shot[] 타입 유지
        if (isDead()) return false; // 이미 죽은 적은 충돌 판정 안 함

        for (Shot baseShot : shots) { // 배열의 각 요소는 기본적으로 교수님의 Shot 타입
            if (baseShot == null) continue;

            // 플레이어가 발사한 총알은 AdvancedShot 타입일 것으로 간주하고 형변환 시도
            if (baseShot instanceof AdvancedShot) {
                AdvancedShot advShot = (AdvancedShot) baseShot;
                if (!advShot.isAlive()) continue; // AdvancedShot의 isAlive()를 사용하여 살아있는 총알만 판정

                // 원형 충돌 감지: 적 중심과 총알 중심 사이의 거리를 사용
                Point shotCenter = new Point(advShot.getX(), advShot.getY()); // AdvancedShot의 getX/Y는 중심 좌표로 가정
                double distance = getCenter().distance(shotCenter);

                // 각 객체의 반지름 합보다 거리가 작으면 충돌로 간주
                if (distance < (this.radius + advShot.getRadius())) {
                    this.takeDamage(advShot.getDamage()); // AdvancedShot의 데미지만큼 HP 감소
                    advShot.collided(); // 총알 소멸 처리 (내부적으로 alive = false 설정)
                    // isDead 상태는 takeDamage 메소드 내부에서 변경됨
                    return true; // 충돌이 발생했으므로 true 반환
                }
            } else { // 만약 배열에 교수님의 원본 Shot 타입 객체가 들어있다면 (일반적이지 않음)
                // 교수님 Enemy 클래스의 원래 충돌 판정 로직(사각형 기반)을 유사하게 처리
                // collision_distance는 부모 Enemy 클래스의 protected final 필드
                if (Math.abs(y_pos - baseShot.getY()) <= collision_distance &&
                    Math.abs(x_pos - baseShot.getX()) <= collision_distance) {
                    this.takeDamage(1); // 기본 Shot에 의한 데미지는 1로 가정
                    baseShot.collided(); // 총알 소멸 처리
                    return true; // 충돌 발생
                }
            }
        }
        return false; // 어떤 총알과도 충돌하지 않음
    }

    /**
     * 플레이어(Player)와의 충돌을 감지합니다.
     * 교수님 Enemy 클래스의 isCollidedWithPlayer 메소드를 오버라이드하여 원형 히트박스 기반으로 판정합니다.
     * 플레이어가 AdvancedPlayer 타입일 것으로 가정하고 처리합니다.
     * @param playerObject 플레이어 객체 (Player 타입이지만, 내부에서 AdvancedPlayer로 형변환 시도)
     * @return 충돌 시 true, 아니면 false
     */
    @Override
    public boolean isCollidedWithPlayer(Player playerObject) { // 매개변수는 교수님의 Player 타입 유지
        if (isDead()) return false; // 이미 죽은 적은 플레이어와 충돌하지 않음

        // 전달된 playerObject가 AdvancedPlayer의 인스턴스인지 확인
        if (playerObject instanceof AdvancedPlayer) {
            AdvancedPlayer advPlayer = (AdvancedPlayer) playerObject;
            if (advPlayer.isDead()) return false; // 플레이어가 이미 죽었다면 충돌 판정 무의미

            // 두 객체(적과 AdvancedPlayer)의 중심점 간 거리를 계산
            double distance = getCenter().distance(advPlayer.getCenter()); // AdvancedPlayer에도 getCenter()가 있다고 가정
            // 거리가 두 객체의 반지름 합보다 작으면 충돌로 판정
            return distance < (this.radius + advPlayer.getRadius());
        } else {
            // 만약 전달된 객체가 교수님의 원본 Player 타입이라면,
            // 부모 클래스(Enemy)의 충돌 판정 로직(사각형 기반)을 그대로 사용
            return super.isCollidedWithPlayer(playerObject);
        }
    }

    /**
     * 적을 화면에 그립니다. 교수님 Enemy의 draw 메소드를 오버라이드합니다.
     * 지정된 이미지를 사용하여 적을 그리고, (선택적으로) HP 바와 히트박스를 표시합니다.
     * @param g Graphics 객체
     */
    @Override
    public void draw(Graphics g) {
        if (isDead()) return; // 죽은 적은 화면에 그리지 않음

        // super.draw(g); // 부모의 draw 메소드(삼각형 그리기)를 호출하지 않고 이미지로 대체

        // 이미지 그리기: x_pos, y_pos를 이미지의 중심으로 하여 그린다.
        if (enemyImage != null) {
            g.drawImage(enemyImage, 
                        (int)x_pos - imageWidth / 2, 
                        (int)y_pos - imageHeight / 2, 
                        imageWidth, imageHeight, null);
        } else { // 이미지가 없다면 부모의 draw를 호출하거나, 기본 도형을 그릴 수 있음
            super.draw(g); // 예: 이미지가 없으면 노란 삼각형을 그림
        }
        
        // (디버깅/시각화 옵션) 히트박스를 원형으로 표시
        // g.setColor(new Color(0, 255, 0, 80)); // 반투명 초록색
        // g.drawOval((int)x_pos - radius, (int)y_pos - radius, radius * 2, radius * 2);
         
        // (디버깅/시각화 옵션) HP 바를 적 위에 표시
        if (maxHp > 0 && hp < maxHp) { // 최대 체력보다 적고, 0 이상일 때만 표시 (항상 표시해도 무방)
            int barWidth = Math.max(radius * 2, imageWidth); // HP 바 너비는 히트박스나 이미지 너비 중 큰 값 기준
            if (barWidth == 0) barWidth = 30; // 너비가 0일 경우 대비 기본 너비
            int barHeight = 5;
            // HP 바 위치: 적 이미지 상단 또는 히트박스 상단에서 약간 위에
            int barX = (int)x_pos - barWidth / 2;
            int barY = (int)y_pos - (imageHeight / 2) - barHeight - 5; // 이미지 상단 기준

            double hpRatio = (double)hp / maxHp;
        
            g.setColor(Color.GRAY); // HP 바 배경
            g.fillRect(barX, barY, barWidth, barHeight);
            // HP 비율에 따라 색상 변경 (초록 -> 주황 -> 빨강)
            g.setColor(hpRatio > 0.6 ? Color.GREEN : (hpRatio > 0.3 ? Color.ORANGE : Color.RED));
            g.fillRect(barX, barY, (int)(barWidth * hpRatio), barHeight);
            g.setColor(Color.BLACK); // HP 바 테두리
            g.drawRect(barX, barY, barWidth, barHeight);
        }
    }
    
    /**
     * 적의 이동 로직을 오버라이드합니다.
     * - 수직 이동 시 verticalSpeedMultiplier를 적용합니다.
     * - 화면 아래로 벗어날 경우, 교수님 코드와 달리 화면 상단(-radius)에서 다시 나타나도록 수정.
     *   (delta_y_inc에 의한 속도 증가는 현재 로직에서는 명시적으로 사용되지 않음, 필요시 추가 구현)
     * - 아이템 효과(isSpeedHalved)에 따른 속도 변경을 반영합니다.
     */
    @Override
    public void move() {
        // 아이템 효과 등으로 인해 속도가 변경된 경우 해당 속도(delta_x, delta_y)를 사용.
        // 그렇지 않으면 originalDeltaX, originalDeltaY를 사용해야 하지만,
        // 현재 activateSpeedHalver에서 delta_x, delta_y를 직접 변경하므로 추가 로직 불필요.

        // 수직 이동: 기본 delta_y에 verticalSpeedMultiplier 적용
        y_pos += delta_y * verticalSpeedMultiplier;
        // 수평 이동
        x_pos += delta_x;

        // 화면 좌우 경계 처리 (부모 클래스와 유사)
        if (x_pos < radius) { // 왼쪽 경계 (이미지 너비 고려 시 x_pos - imageWidth/2 < 0)
            x_pos = radius;   // (또는 x_pos = imageWidth/2)
            delta_x = -delta_x;
        } else if (x_pos > max_x - radius) { // 오른쪽 경계 (이미지 너비 고려 시 x_pos + imageWidth/2 > max_x)
            x_pos = max_x - radius;          // (또는 x_pos = max_x - imageWidth/2)
            delta_x = -delta_x;
        }

        // 화면 아래쪽 경계 처리: 화면을 완전히 벗어나면(y_pos > max_y + radius) 화면 상단(-radius)에서 재등장
        if (y_pos > max_y + radius) { // 적의 아랫부분이 화면을 완전히 벗어났을 때
        	y_pos = -radius;          // 화면 상단 바로 위에서 다시 나타남 (이미지가 자연스럽게 내려오도록)
            // delta_y += delta_y_inc; // 부모의 속도 증가 로직. 만약 사용한다면 주석 해제.
                                      // 현재는 AdvancedShootingspaceship의 Stage 설정을 따름.
        }
        // 화면 위쪽 경계 처리 (선택적): 만약 적이 위로도 이동할 수 있다면 필요
        // if (y_pos < -radius) { y_pos = max_y + radius; }
    }
    
    /**
     * 적의 속도 감소 아이템 효과를 활성화합니다.
     * 지정된 시간(프레임) 동안 적의 x, y 이동 속도를 절반으로 줄입니다.
     * 이미 효과가 적용 중이면 다시 적용되지 않습니다.
     * @param durationFrames 효과 지속 시간 (게임 루프의 프레임 수 기준)
     */
    public void activateSpeedHalver(int durationFrames) {
        if (!isSpeedHalved) { // 효과가 적용 중이 아닐 때만
            // 현재 속도(delta_x, delta_y)가 아닌, "원래 속도"(originalDeltaX/Y)를 기준으로 절반으로 줄여야 함.
            // 만약 중첩 효과를 허용하지 않고, 항상 원래 속도의 절반으로 만들고 싶다면 아래와 같이.
            // 이미 delta_x, delta_y가 다른 효과로 변경되었을 수 있으므로,
            // originalDeltaX/Y는 "최초의 기본 속도"를 의미해야 함.
            
            // 현재 delta_x, delta_y는 어떤 상태일지 모르므로,
            // 이 메소드 호출 시점의 delta_x, delta_y를 original로 임시 저장하고 변경하는 것이
            // 중첩 아이템 효과를 고려한다면 더 복잡해질 수 있음.
            // 여기서는 "최초의 원래 속도" originalDeltaX/Y를 사용한다고 가정.
            delta_x = originalDeltaX / 2f;
            delta_y = originalDeltaY / 2f;
            
            speedHalvedTimer = durationFrames; // 지속 시간 설정
            isSpeedHalved = true;              // 효과 활성화 상태로 변경
            System.out.println("아이템 효과: 적 속도 1/2배!");
        }
        // else { // 이미 효과 적용 중이라면 타이머만 연장할 수도 있음 (선택적)
        //    speedHalvedTimer = Math.max(speedHalvedTimer, durationFrames);
        // }
    }
    
    /**
     * 적에게 적용된 아이템 효과들의 타이머를 업데이트합니다.
     * 속도 감소 효과의 경우, 타이머가 0이 되면 원래 속도로 복구합니다.
     * 이 메소드는 게임 루프에서 주기적으로 호출되어야 합니다.
     */
    public void updateEffectTimers() {
        if (isSpeedHalved) { // 속도 감소 효과가 활성화된 경우
            --speedHalvedTimer; // 타이머 감소
            if (speedHalvedTimer <= 0) { // 타이머가 다 되면
                // 원래 속도로 복구 (originalDeltaX/Y는 최초의 기본 속도)
                delta_x = originalDeltaX;
                delta_y = originalDeltaY;
                isSpeedHalved = false; // 효과 비활성화
                System.out.println("적 속도 1/2배 효과 종료, 원래 속도로 복귀");
            }
        }
        // 다른 아이템 효과 타이머가 있다면 여기에 추가
    }

    /**
     * 현재 수직 이동 속도 배율을 반환합니다.
     * @return 수직 이동 속도 배율
     */
    public float getVerticalSpeedMultiplier() { // 메소드명 변경 (getVerticalSpeed -> getVerticalSpeedMultiplier)
        return verticalSpeedMultiplier;
    }

    /**
     * 수직 이동 속도 배율을 설정합니다.
     * @param speedMultiplier 새로운 수직 이동 속도 배율 (예: 1.0은 기본, 0.5는 절반)
     */
    public void setVerticalSpeedMultiplier(float speedMultiplier) { // 메소드명 변경 (setVerticalSpeed -> setVerticalSpeedMultiplier)
        this.verticalSpeedMultiplier = speedMultiplier;
    }
}