package shootingspaceship; // 게임의 기본 패키지

import java.awt.Graphics; // AWT 그래픽 처리를 위한 클래스
import java.awt.Color;    // AWT 색상 처리를 위한 클래스

/**
 * 적 기본 클래스 (교수님 제공 원본)
 * 이 파일은 수정 X
 * - 모든 적 캐릭터의 기본적인 동작(이동, 충돌 판정, 그리기)을 정의
 */
public class Enemy {
    // --- 멤버 변수 (위치, 이동, 경계, 속도 증가량, 충돌 판정 거리) ---
    protected float x_pos;          // 적의 현재 x 좌표 
    protected float y_pos;          // 적의 현재 y 좌표
    protected float delta_x;        // x축 이동 변화량 (한 번에 이동할 x 거리)
    protected float delta_y;        // y축 이동 변화량 (한 번에 이동할 y 거리)
    protected int max_x;            // 이동 가능한 최대 x 좌표 (화면 너비 경계)
    protected int max_y;            // 이동 가능한 최대 y 좌표 (화면 높이 경계)
    protected float delta_y_inc;    // 적이 화면 아래를 벗어났다가 다시 나타날 때 y축 이동속도 증가량
    protected final int collision_distance = 10; // 플레이어 또는 총알과의 충돌 판정 시 사용되는 거리 임계값 (반지름 개념)

    /**
     * Enemy 생성자.
     * 적의 초기 위치, 이동 속도, 활동 영역(화면 크기), 속도 증가량을 설정
     * @param x 초기 x 좌표
     * @param y 초기 y 좌표
     * @param delta_x 수평 이동 속도 (변화량)
     * @param delta_y 수직 이동 속도 (변화량)
     * @param max_x 이동 가능한 최대 x 좌표 (화면 너비)
     * @param max_y 이동 가능한 최대 y 좌표 (화면 높이)
     * @param delta_y_inc 화면 아래 이탈 후 재등장 시 수직 속도 증가량
     */
    public Enemy(int x, int y, float delta_x, float delta_y, int max_x, int max_y, float delta_y_inc) {
        this.x_pos = x;
        this.y_pos = y;
        this.delta_x = delta_x;
        this.delta_y = delta_y;
        this.max_x = max_x;
        this.max_y = max_y;
        this.delta_y_inc = delta_y_inc;
    }

    /**
     * 적을 현재 설정된 delta_x, delta_y 만큼 이동시킴
     * 화면 경계를 벗어나는 경우 처리 로직을 포함
     * - 좌우 경계에서는 방향을 반전시킴
     * - 아래쪽 경계를 벗어나면 화면 상단에서 다시 나타나며, y축 이동 속도가 증가
     */
    public void move() {
        x_pos += delta_x; // x 좌표 업데이트
        y_pos += delta_y; // y 좌표 업데이트

        // 화면 좌우 경계 처리
        if (x_pos < 0) {        // 왼쪽 경계 벗어남
            x_pos = 0;          // 위치 보정
            delta_x = -delta_x; // x축 이동 방향 반전
        } else if (x_pos > max_x) { // 오른쪽 경계 벗어남
            x_pos = max_x;      // 위치 보정
            delta_x = -delta_x; // x축 이동 방향 반전
        }

        // 화면 아래쪽 경계 처리
        if (y_pos > max_y) {    // 아래쪽 경계 벗어남
            y_pos = 0;          // 화면 상단(y=0)에서 다시 나타남
            delta_y += delta_y_inc; // y축 이동 속도 증가
        }
    }

    /**
     * 플레이어가 발사한 총알(Shot 배열)과의 충돌 여부를 판정
     * 적의 중심과 각 총알의 중심 사이의 거리가 collision_distance 이내이면 충돌로 간주
     * (실제로는 각 x, y 좌표 차이가 collision_distance 이내인지로 사각형 충돌 판정에 가까움)
     * 충돌 시 해당 총알은 소멸 처리(collided() 호출)
     * @param shots 플레이어가 발사한 모든 총알 객체를 담고 있는 배열
     * @return 충돌이 발생하면 true, 아니면 false
     */
    public boolean isCollidedWithShot(Shot[] shots) {
        for (Shot shot : shots) { // 모든 총알에 대해 반복 검사
            if (shot == null) { // 총알이 없는 슬롯(null)이면 건너뜀
                continue;
            }
            // y좌표 차이가 충돌 거리 이내인지 확인
            if (-collision_distance <= (y_pos - shot.getY()) && (y_pos - shot.getY() <= collision_distance)) {
                // x좌표 차이가 충돌 거리 이내인지 확인
                if (-collision_distance <= (x_pos - shot.getX()) && (x_pos - shot.getX() <= collision_distance)) {
                    shot.collided(); // 총알에 충돌했음을 알림 (총알의 alive 상태 변경)
                    return true;     // 하나의 총알이라도 충돌하면 즉시 true 반환
                }
            }
        }
        return false; // 어떤 총알과도 충돌하지 않음
    }

    /**
     * 플레이어(Player 객체)와의 충돌 여부를 판정
     * 적의 중심과 플레이어의 중심 사이의 거리가 collision_distance 이내이면 충돌로 간주
     * (실제로는 각 x, y 좌표 차이가 collision_distance 이내인지로 사각형 충돌 판정에 가까움)
     * @param player 플레이어 객체
     * @return 충돌이 발생하면 true, 아니면 false
     */
    public boolean isCollidedWithPlayer(Player player) {
        // y좌표 차이가 충돌 거리 이내인지 확인
        if (-collision_distance <= (y_pos - player.getY()) && (y_pos - player.getY() <= collision_distance)) {
            // x좌표 차이가 충돌 거리 이내인지 확인
            if (-collision_distance <= (x_pos - player.getX()) && (x_pos - player.getX() <= collision_distance)) {
                return true; // 충돌 발생
            }
        }
        return false; // 충돌하지 않음
    }

    /**
     * 적을 화면에 그림
     * 기본적으로 노란색의 특정 다각형 모양으로 그려짐
     * 하위 클래스에서 이 메소드를 오버라이드하여 다른 모양이나 이미지를 사용할 수 있음
     * @param g Graphics 객체 (그림을 그릴 컨텍스트)
     */
    public void draw(Graphics g) {
        g.setColor(Color.yellow); // 적의 기본 색상을 노란색으로 설정
        // 다각형의 꼭짓점 좌표들을 정의 (x_pos, y_pos 기준 상대 좌표)
        int[] x_poly = {(int) x_pos, (int) x_pos - 10, (int) x_pos, (int) x_pos + 10};
        int[] y_poly = {(int) y_pos + 15, (int) y_pos, (int) y_pos + 10, (int) y_pos};
        g.fillPolygon(x_poly, y_poly, 4); // 채워진 다각형을 그림 (꼭짓점 4개)
    }
}