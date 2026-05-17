package shootingspaceship.model; // 게임의 핵심 로직 및 데이터 모델 패키지

// import java.util.Timer;        // Java 기본 타이머 (Swing 타이머와 다름, GUI 스레드 문제 유의)
// import java.util.TimerTask;    // Java 기본 타이머 작업
// UsingItem의 use 메소드에서 Swing Timer를 사용하는 것이 UI 업데이트에 더 안전함.
// 현재 코드에서는 use 메소드가 Runnable을 받아 외부(AdvancedShootingspaceship)에서 Timer를 관리.

import javax.swing.ImageIcon; // 부모 Item 클래스에서 이미지를 다루므로, 여기선 직접 사용 안 할 수 있음

/**
 * Item 클래스를 상속받아 '사용' 시 특정 효과를 발동하는 아이템을 나타내는 클래스.
 * - 효과의 종류(EffectType)를 정의하여 구분.
 * - use() 메소드를 통해 효과 발동 및 복구 로직을 실행 (Runnable을 인자로 받음).
 * - Item 클래스의 usable 필드를 true로 설정하여 '사용 가능한' 아이템임을 표시 가능.
 */
public class UsingItem extends Item { // Item 클래스를 상속
    
    /**
     * 사용형 아이템의 효과 종류를 나타내는 열거형(enum).
     * 예: 플레이어 속도 증가, 적 속도 감소 등.
     */
    public enum EffectType {
        PLAYER_SPEED_UP,  // 플레이어 이동 속도 증가 효과
        ENEMY_SPEED_DOWN  // 적 이동 속도 감소 효과
        // 필요에 따라 다른 효과 타입 추가 가능
    }

    private EffectType effectType; // 이 아이템의 구체적인 효과 타입

    /**
     * UsingItem 생성자.
     * 부모 Item 생성자를 호출하고, 이 아이템의 효과 타입을 설정.
     * @param name 아이템 이름
     * @param describe 아이템 설명
     * @param imagePath 아이템 이미지 리소스 경로
     * @param price 아이템 가격
     * @param effectType 이 아이템의 효과 종류 (EffectType enum)
     */
    public UsingItem(String name, String describe, String imagePath, int price, EffectType effectType) {
        super(name, describe, imagePath, price); // 부모 Item 생성자 호출
        this.effectType = effectType;
        super.setUsable(true); // UsingItem은 기본적으로 사용 가능한 아이템으로 설정
    }

    /**
     * 아이템 사용 시 호출되는 메소드. (Item 클래스의 use 메소드를 오버라이드)
     * 실제 효과 적용(effectAction)과 일정 시간 후 효과 복구(restoreAction) 로직을
     * 외부에서 Runnable 형태로 받아 실행.
     * 타이머 관리는 이 메소드를 호출하는 쪽(예: AdvancedShootingspaceship)에서 담당.
     * (이전 코드의 new Timer().schedule() 부분은 외부로 이전되었거나, 다른 방식으로 관리됨)
     * @param effectAction 아이템 효과를 즉시 적용하는 Runnable
     * @param restoreAction 일정 시간 후 아이템 효과를 복구하는 Runnable
     */
    @Override
    public void use(AdvancedPlayer player) { // 매개변수 player는 Item의 use와 동일하게 유지 (AdvancedPlayer 타입)
        // 이 use(AdvancedPlayer player) 메소드는 Item의 use를 오버라이드 하는 형태.
        // 실제 Q, W 키를 통한 아이템 사용 로직은 AdvancedShootingspaceship에서
        // 이 UsingItem 객체를 직접 참조하여 effectType을 확인하고,
        // 해당 플레이어나 적들에게 직접 효과를 적용하는 방식으로 구현되어 있음.
        // 따라서 이 use(AdvancedPlayer) 메소드가 직접적으로 호출되지 않을 수 있음.
        // 만약 이 메소드를 통해 효과를 발동시키려면, effectType에 따라 분기하는 로직 필요.

        System.out.println(getName() + " 아이템 사용 시도 (구체적 효과는 외부에서 effectType 기반으로 처리).");
        // 예시: effectType에 따른 분기 (실제로는 AdvancedShootingspaceship에서 이뤄짐)
        /*
        if (player != null) { // 플레이어 대상 아이템일 경우
            switch (this.effectType) {
                case PLAYER_SPEED_UP:
                    // player.activateSpeedBooster(600); // 예시: 600프레임(10초)
                    // new javax.swing.Timer(10000, e -> player.deactivateSpeedBooster()).start(); // Swing Timer 사용
                    System.out.println("UsingItem.use(): PLAYER_SPEED_UP 효과 직접 발동 (예시)");
                    break;
                // 다른 플레이어 대상 효과들...
                default:
                    break;
            }
        }
        // 적 대상 아이템 효과는 여기서 직접 처리하기 어려움 (모든 적 리스트 필요)
        */
    }

    /**
     * 아이템 효과를 발동시키고, 지정된 시간 후에 복구시키는 로직 (외부 타이머 사용).
     * 이 메소드는 현재 AdvancedShootingspaceship의 키 입력 핸들러에서 직접
     * 플레이어나 적 객체의 메소드를 호출하는 방식으로 대체된 것으로 보임.
     * 만약 이 메소드를 사용한다면, 타이머 로직(Swing Timer 권장)이 여기에 포함되어야 함.
     * @param effectAction 효과 적용 로직
     * @param restoreAction 효과 복구 로직
     * @param durationMillis 효과 지속 시간 (밀리초)
     */
    public void activateTimedEffect(Runnable effectAction, Runnable restoreAction, int durationMillis) {
        effectAction.run(); // 즉시 효과 적용
        System.out.println(getName() + " 아이템 효과 발동 (" + durationMillis/1000 + "초 지속)");

        // Swing Timer를 사용하여 지정된 시간 후 복구 로직 실행 (GUI 스레드 안전)
        javax.swing.Timer timer = new javax.swing.Timer(durationMillis, e -> {
            restoreAction.run(); // 효과 복구
            System.out.println(getName() + " 아이템 효과 복구 완료");
            ((javax.swing.Timer)e.getSource()).stop(); // 타이머 자신을 중지
        });
        timer.setRepeats(false); // 한 번만 실행
        timer.start();
    }


    /**
     * 이 아이템의 효과 타입을 반환.
     * @return EffectType enum 값
     */
    public EffectType getEffectType() {
        return effectType;
    }
}