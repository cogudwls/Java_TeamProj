package shootingspaceship; // 게임의 기본 패키지

import java.awt.Graphics; // AWT 그래픽 처리를 위한 클래스
import java.awt.Color;    // AWT 색상 처리를 위한 클래스

/**
 * 플레이어 기본 클래스 (교수님 제공 원본)
 * 이 파일은 수정 X
 * - 플레이어 캐릭터의 기본적인 동작(이동, 총알 발사, 그리기)과 상태(위치)를 정의
 */
public class Player {
    // --- 멤버 변수 (위치, 이동 가능 범위) ---
    protected int x_pos;    // 플레이어의 현재 x 좌표
    protected int y_pos;    // 플레이어의 현재 y 좌표 (교수님 코드에서는 y축 이동 기능 없음, 고정값으로 사용됨)
    protected int min_x;    // 이동 가능한 최소 x 좌표 (화면 왼쪽 경계)
    protected int max_x;    // 이동 가능한 최대 x 좌표 (화면 오른쪽 경계)

    /**
     * Player 생성자.
     * 플레이어의 초기 위치와 좌우 이동 가능 범위를 설정
     * @param x 초기 x 좌표
     * @param y 초기 y 좌표
     * @param min_x 이동 가능한 최소 x 좌표
     * @param max_x 이동 가능한 최대 x 좌표
     */
    public Player(int x, int y, int min_x, int max_x) {
        this.x_pos = x;
        this.y_pos = y;
        this.min_x = min_x;
        this.max_x = max_x;
    }

    /**
     * 플레이어를 x축 방향으로 speed만큼 이동시킴
     * 이동 후 화면 경계를 벗어나지 않도록 위치를 보정
     * @param speed 이동할 속도 및 방향 (양수면 오른쪽, 음수면 왼쪽)
     */
    public void moveX(int speed) {
        x_pos += speed; // x 좌표 업데이트
        // 화면 경계 처리
        if( x_pos < min_x) x_pos = min_x; // 왼쪽 경계 벗어남 보정
        if( x_pos > max_x) x_pos = max_x; // 오른쪽 경계 벗어남 보정
    }

    /**
     * 플레이어의 현재 x 좌표를 반환
     * @return 현재 x 좌표
     */
    public int getX() {
        return x_pos;
    }

    /**
     * 플레이어의 현재 y 좌표를 반환
     * @return 현재 y 좌표
     */
    public int getY() {
        return y_pos;
    }

    /**
     * 현재 플레이어의 위치에서 새로운 총알(Shot 객체)을 생성하여 반환
     * 하위 클래스에서 이 메소드를 오버라이드하여 다른 종류의 총알(예: AdvancedShot)을 생성할 수 있음
     * @return 생성된 Shot 객체
     */
    public Shot generateShot() {
        Shot shot = new Shot(x_pos, y_pos); // 플레이어의 현재 위치(x_pos, y_pos)에서 총알 생성
        return shot;
    }

    /**
     * 플레이어를 화면에 그림
     * 기본적으로 빨간색의 특정 다각형 모양으로 그려짐
     * 하위 클래스에서 이 메소드를 오버라이드하여 다른 모양이나 이미지를 사용할 수 있음
     * @param g Graphics 객체 (그림을 그릴 컨텍스트)
     */
    public void drawPlayer(Graphics g) {
        g.setColor(Color.red); // 플레이어의 기본 색상을 빨간색으로 설정
        // 다각형의 꼭짓점 좌표들을 정의 (x_pos, y_pos 기준 상대 좌표)
        int[] x_poly = {x_pos, x_pos - 10, x_pos, x_pos + 10};
        int[] y_poly = {y_pos, y_pos + 15, y_pos + 10, y_pos + 15};
        g.fillPolygon(x_poly, y_poly, 4); // 채워진 다각형을 그림 (꼭짓점 4개)
    }
}