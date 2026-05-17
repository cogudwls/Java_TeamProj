package shootingspaceship.model; // 게임의 핵심 로직 및 데이터 모델 패키지

/**
 * 플레이어의 게임 점수를 관리하는 클래스.
 * - 현재 점수를 저장하고, 점수 증가 및 초기화 기능을 제공.
 * - 간단한 점수 로직에 사용.
 */
public class Score {
    private int currentScore = 0; // 현재 누적된 점수

    /**
     * 점수를 초기화 (0점으로 설정).
     * 게임 오버 또는 새 게임 시작 시 사용.
     */
    public void reset() { // resetScore와 기능 동일, reset이 더 일반적인 명칭
        this.currentScore = 0;
    }

    /**
     * 지정된 포인트만큼 점수를 증가시킴.
     * 점수가 음수가 되지 않도록 방어 로직 포함.
     * @param points 증가시킬 점수 (양수 값)
     */
    public void increaseScore(int points) {
        if (points < 0) return; // 음수 포인트로 점수 감소 방지 (필요시 이 조건 제거)
        currentScore += points;
        // currentScore가 int의 최대값을 넘을 경우 오버플로우 발생 가능성은 있으나,
        // 일반적인 슈팅 게임 점수로는 드문 경우. 필요시 long 타입 사용 고려.
    }

    /**
     * 점수를 기본값(1점)만큼 증가시킴. (increaseScore(1) 호출)
     */
    public void increaseScore() { // 오버로딩된 메소드
        increaseScore(1); // 기본 1점 증가
    }

    /**
     * 현재 누적된 점수를 반환.
     * @return 현재 점수
     */
    public int getCurrentScore() {
        return currentScore;
    }

    /**
     * (reset 메소드와 중복) 점수를 0으로 초기화.
     * 혼란을 피하기 위해 reset() 메소드 사용을 권장.
     */
    public void resetScore() {
        currentScore = 0;
    }
}