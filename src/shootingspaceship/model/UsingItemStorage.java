package shootingspaceship.model; // 게임의 핵심 로직 및 데이터 모델 패키지

import java.util.ArrayList;

/**
 * 사용형 아이템(UsingItem)만을 전문적으로 보관하고 관리하는 클래스.
 * ItemStorage를 상속받지만, UsingItem 타입의 객체들을 별도의 리스트(`availableUsingItems`)로 관리.
 * - 생성자에서 특정 UsingItem들을 직접 추가하거나, 외부에서 추가 가능.
 * - 이름으로 UsingItem을 검색하거나, 모든 UsingItem 목록을 제공.
 * - (주의) 현재 `useItem` 메소드는 인덱스를 받아 사용하는데, 실제 아이템 사용 로직은
 *   AdvancedShootingspaceship에서 아이템 이름을 기반으로 `activeItems` 리스트를 순회하며 처리.
 *   이 클래스의 `useItem`이 직접적으로 게임 흐름에 사용되는지는 확인 필요.
 *   주로 GameSetupPage에서 '사용형 아이템' 목록을 보여주거나, 특정 사용형 아이템 정보를
 *   가져오는 용도로 활용될 수 있음.
 */
public class UsingItemStorage extends ItemStorage { // ItemStorage 클래스를 상속

    // 사용 가능한 'UsingItem' 타입의 아이템들만 담는 리스트
    private ArrayList<UsingItem> availableUsingItems;

    /**
     * UsingItemStorage 생성자.
     * availableUsingItems 리스트를 초기화.
     * (선택적) 여기에 기본 UsingItem들을 생성하여 추가할 수 있음.
     * 또는 ItemStorage에서 생성된 아이템 중 UsingItem 타입만 필터링하여 추가할 수도 있음.
     * 현재는 비어있는 리스트로 시작.
     */
    public UsingItemStorage() {
        super(); // 부모 ItemStorage 생성자 호출 (부모의 availableItems도 초기화됨)
        availableUsingItems = new ArrayList<>();

        // 만약 ItemStorage에 이미 UsingItem 정보가 Item 타입으로 들어있다면,
        // 여기서 필터링해서 availableUsingItems에 추가할 수 있음.
        // 예시:
        // for (Item item : super.getAllItems()) {
        //     if (item instanceof UsingItem) {
        //         availableUsingItems.add((UsingItem) item);
        //     } else if (item.getName().equals("usingItem_playerSpeedUp")) {
        //          // ItemStorage에 Item으로 등록된 것을 여기서 UsingItem으로 변환하여 추가 (정보가 동일하다면)
        //          availableUsingItems.add(new UsingItem(item.getName(), item.getDescribe(), 
        //                                                (item.getImage()!=null?item.getImage().toString():null), // 이미지 경로 추출 어려움
        //                                                item.getPrice(), UsingItem.EffectType.PLAYER_SPEED_UP));
        //     } // ... 이런 방식은 이미지 경로 등의 문제로 복잡. ItemStorage에 처음부터 UsingItem으로 넣는게 나음.
        // }

        // 또는 여기에 직접 UsingItem들을 생성하여 추가.
        // (ItemStorage의 availableItems와 중복될 수 있으므로 역할 분담 명확히 필요)
        // 예시: ItemStorage는 '구매 가능한 모든 아이템 정보', UsingItemStorage는 '현재 소지한 사용형 아이템'
        // 현재는 GameSetupPage에서 구매한 아이템이 AppFrame의 activeItemsForNextStage에 들어감.
        // 그 activeItemsForNextStage에 있는 UsingItem들을 여기에 등록하는 방식도 가능.
    }

    /**
     * 이름으로 `availableUsingItems` 리스트에서 UsingItem 객체를 찾아 반환.
     * @param name 검색할 사용형 아이템의 이름(ID)
     * @return 찾은 UsingItem 객체. 없으면 null.
     */
    public UsingItem getUsingItemByName(String name) {
        for (UsingItem usingItem : availableUsingItems) {
            if (usingItem.getName().equals(name)) {
                return usingItem;
            }
        }
        return null;
    }

    /**
     * 지정된 인덱스의 사용형 아이템을 사용 (UsingItem의 use 메소드 호출).
     * (현재 게임 로직에서는 이 메소드가 직접 사용되지 않을 가능성이 높음.
     *  AdvancedShootingspaceship에서 직접 아이템 효과를 처리함.)
     * @param index 사용할 아이템의 availableUsingItems 리스트 내 인덱스
     * @param effectAction 아이템 효과 적용 Runnable (UsingItem의 activateTimedEffect와 유사)
     * @param restoreAction 아이템 효과 복구 Runnable
     * @deprecated 현재 게임 로직에서는 AdvancedShootingspaceship에서 아이템 사용을 직접 처리.
     *             이 메소드는 UsingItem.activateTimedEffect와 유사한 역할을 하려 했으나,
     *             실제 사용 흐름과 다를 수 있음.
     */
    @Deprecated
    public void useItem(int index, Runnable effectAction, Runnable restoreAction) {
        if (index >= 0 && index < availableUsingItems.size()) {
            UsingItem itemToUse = availableUsingItems.get(index);
            // itemToUse.use(...); // UsingItem의 use 메소드 시그니처가 AdvancedPlayer를 받으므로,
                                 // 이 형태로는 직접 호출하기 어려움.
                                 // activateTimedEffect와 같은 별도 메소드가 필요했거나,
                                 // AdvancedShootingspaceship의 방식을 따라야 함.
            System.out.println(itemToUse.getName() + " 아이템 사용 시도 (useItem 메소드, 현재 미사용 가능성 높음)");
            // itemToUse.activateTimedEffect(effectAction, restoreAction, 10000); // 예시
        } else {
            System.out.println("잘못된 사용형 아이템 인덱스: " + index);
        }
    }

    /**
     * `availableUsingItems` 리스트에 새로운 UsingItem을 추가.
     * (예: 플레이어가 사용형 아이템을 획득/구매했을 때 호출 가능)
     * @param usingItem 추가할 UsingItem 객체
     */
    public void addUsingItem(UsingItem usingItem) {
        if (usingItem == null) return;
        if (availableUsingItems == null) {
            availableUsingItems = new ArrayList<>();
        }
        if (!availableUsingItems.contains(usingItem)) { // 중복 추가 방지
            availableUsingItems.add(usingItem);
        }
    }

    /**
     * 현재 보유 중인 모든 사용형 아이템의 리스트를 반환.
     * @return 사용 가능한 UsingItem들이 담긴 ArrayList
     */
    public ArrayList<UsingItem> getAllUsingItems() {
        return availableUsingItems;
    }
}