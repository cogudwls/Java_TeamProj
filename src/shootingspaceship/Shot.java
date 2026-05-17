package shootingspaceship; // 게임의 기본 패키지

import java.awt.Graphics; // AWT 그래픽 처리를 위한 클래스
import java.awt.Color;    // AWT 색상 처리를 위한 클래스

/**
 * 총알 기본 클래스 (교수님 제공 원본)
 * 수정 X
 * - 플레이어가 발사하는 총알의 기본적인 상태(위치, 생존 여부)와 동작(이동, 그리기, 충돌 처리)을 정의
 */
public class Shot {

    // --- 멤버 변수 (위치, 생존 여부, 크기 관련 값) ---
    protected int x_pos;    // 총알의 현재 x 좌표
    protected int y_pos;    // 총알의 현재 y 좌표
    protected boolean alive; // 총알의 생존 여부. true이면 활성(화면에 보이고 충돌 가능), false이면 소멸.
    protected final int radius = 3; // 총알의 크기(반지름) 또는 충돌 판정 시 사용될 수 있는 값.
                                  // 교수님 원본 drawShot에서는 타원의 너비/높이로 사용 (실제로는 지름처럼).

    /**
     * Shot 생성자.
     * 총알의 초기 위치를 설정하고, 생성 시 기본적으로 살아있는(alive=true) 상태로 만듦
     * @param x 총알이 생성될 초기 x 좌표
     * @param y 총알이 생성될 초기 y 좌표
     */
    public Shot(int x, int y) {
        this.x_pos = x;
        this.y_pos = y;
        this.alive = true; // 생성 시 기본적으로 살아있는 상태
    }

    /**
     * 총알의 현재 y 좌표를 반환
     * @return 현재 y 좌표
     */
    public int getY() {
        return y_pos;
    }

    /**
     * 총알의 현재 x 좌표를 반환
     * @return 현재 x 좌표
     */
    public int getX() {
        return x_pos;
    }

    /**
     * 총알을 y축 방향으로 speed만큼 이동
     * (보통 총알은 위로 올라가므로 speed는 음수 값을 가짐)
     * @param speed y축 이동 변화량
     */
    public void moveShot(int speed) {
        y_pos += speed; // y 좌표 업데이트
    }

    /**
     * 총알을 화면에 그림
     * 'alive' 필드가 true인 경우에만 그려짐
     * 기본적으로 노란색의 작은 타원(원형에 가까움)으로 그려짐
     * 하위 클래스에서 오버라이드하여 다른 모양, 색상, 이미지를 사용할 수 있음
     * @param g Graphics 객체 (그림을 그릴 컨텍스트)
     */
    public void drawShot(Graphics g) {
        if (!alive) { // 'alive' 필드가 false이면 (죽었으면) 그리지 않음
            return;
        }
        g.setColor(Color.yellow); // 총알의 기본 색상을 노란색으로 설정
        // (x_pos, y_pos) 위치에서 너비와 높이가 radius인 채워진 타원을 그림
        // (교수님 원본에서는 radius를 지름처럼 사용, 즉 반지름은 radius/2)
        g.fillOval(x_pos, y_pos, radius, radius); 
    }

    /**
     * 총알이 어딘가에 충돌했을 때 호출되는 메소드.
     * 이 메소드가 호출되면 총알의 'alive' 상태를 false로 변경하여 소멸 처리
     * (예: 적에게 맞았을 때 적 객체가 이 메소드를 호출)
     */
    public void collided() {
        alive = false; // 총알을 비활성(죽은) 상태로 만듦
    }
}