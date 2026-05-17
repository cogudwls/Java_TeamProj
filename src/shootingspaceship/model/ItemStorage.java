package shootingspaceship.model; // 게임의 핵심 로직 및 데이터 모델 패키지

import java.util.ArrayList;
// import java.util.Collections; // 읽기 전용 리스트 반환 시 사용 가능 (현재는 사용 안 함)

/**
 * 게임 내에서 사용(구매 또는 선택) 가능한 모든 아이템 객체를 보관하고 관리하는 클래스.
 * - 생성 시 기본 아이템들을 `availableItems` 리스트에 추가.
 * - 아이템 이름으로 특정 아이템을 검색하거나, 모든 아이템 목록을 제공하는 기능.
 * - (주의) 현재 `addItem` 메소드는 외부에서 명시적으로 호출되지 않으면,
 *   생성자에서 추가된 아이템 외에는 동적으로 아이템이 추가되지 않음.
 *   GameSetupPage에서 구매한 아이템을 여기에 저장하는 로직은 현재 없음.
 *   (AppFrame의 activeItemsForNextStage가 그 역할을 하고 있음)
 *   만약 '상점의 모든 판매 아이템 목록' 역할이라면 현재 구조 유지.
 */
public class ItemStorage {
    // 게임 내에서 구매 또는 선택 가능한 모든 아이템의 목록을 저장하는 리스트
    protected ArrayList<Item> availableItems; // 하위 클래스(UsingItemStorage)에서 접근 가능하도록 protected

    /**
     * ItemStorage 생성자.
     * 기본 아이템들을 생성하여 `availableItems` 리스트에 추가.
     * 아이템 정보: 이름(ID), 설명, 이미지 경로, 가격.
     */
    public ItemStorage() {
        availableItems = new ArrayList<>(); // 아이템 리스트 초기화

        // --- 기본 제공 아이템 목록 정의 ---
        // 1. 더블 미사일 아이템 (지속 효과 아이템)
        availableItems.add(new Item(
            "더블미사일", 
            "미사일이 한 번에 두 개씩 발사됩니다. 강력한 화력을 느껴보세요!",
            "/img/item/item_doubleMissle.png",
            50  // 가격
        ));

        // 2. 골드 2배 아이템 (스테이지 클리어 시 정산 효과 아이템)
        availableItems.add(new Item(
            "부자가 될거야",
            "스테이지 클리어 시 획득하는 골드가 2배가 됩니다. 부자가 될 기회!",
            "/img/item/item_gold_doubler.png", 
            50  // 가격
        ));

        // 3. 체력 1 증가 아이템 (스테이지 시작 시 적용되는 지속 효과 아이템)
        availableItems.add(new Item(
            "박카스",
            "이번 스테이지에서 최대 체력과 현재 체력이 1 증가합니다. 생존률 UP!",
            "/img/item/item_extra_hp.jpg", 
            50  // 가격
        ));
        
        // 4. 플레이어 속도 증가 아이템 (사용형 아이템, UsingItem으로 만들어야 효과 구현 용이)
        // ItemStorage에는 모든 종류의 아이템(기본 Item, UsingItem 등)이 들어갈 수 있음.
        // 실제 사용 로직은 instanceof 등으로 구분하거나, Item의 use()를 오버라이드하여 구현.
        // UsingItemStorage에서 별도 관리한다면 여기에는 UsingItem 인스턴스를 직접 넣지 않을 수도 있음.
        // 현재 ItemStorage는 모든 아이템 '정보'를 제공하는 역할로 보임.
        // --- 사용 효과 아이템 (특수 목적인 UsingItem 클래스로 생성) ---
        availableItems.add(new UsingItem(
            "스피드 업",
            "10초간 플레이어의 속도가 2배가 됩니다. 민첩한 플레이를 즐겨보세요!",
            "/img/item/usingItem_speed_doubler.png",
            50,
            UsingItem.EffectType.PLAYER_SPEED_UP // 효과 타입 명시
        ));
        availableItems.add(new UsingItem(
            "슬로우 모션",
            "10초간 적의 속도가 1/2배가 됩니다. 빠르게 적을 해치울 수 있는 기회!",
            "/img/item/usingItem_speed_halver.jpg",
            50,
            UsingItem.EffectType.ENEMY_SPEED_DOWN // 효과 타입 명시
        ));
        // 여기에 더 많은 아이템 추가 가능
    }

    /**
     * 아이템 이름(고유 ID)으로 `availableItems` 리스트에서 Item 객체를 찾아 반환.
     * @param name 검색할 아이템의 이름(ID)
     * @return 찾은 Item 객체. 해당 이름의 아이템이 없으면 null 반환.
     */
    public Item getItemByName(String name) {
        for (Item item : availableItems) {
            if (item.getName().equals(name)) {
                return item;
            }
        }
        return null; // 해당 이름의 아이템을 찾지 못한 경우
    }

    /**
     * 구매 또는 선택 가능한 모든 아이템의 리스트를 반환.
     * 반환된 리스트는 원본 리스트의 참조이므로, 외부에서 수정 시 `availableItems` 자체가 변경됨.
     * (외부 수정을 막고 싶다면 `new ArrayList<>(availableItems)`로 복사본을 반환하거나,
     * `Collections.unmodifiableList(availableItems)`로 읽기 전용 리스트 반환 가능)
     * @return 사용 가능한 아이템들이 담긴 ArrayList (원본 참조)
     */
    public ArrayList<Item> getAllItems() {
        return availableItems;
    }

    /**
     * `availableItems` 리스트에 새로운 아이템을 추가.
     * (현재 게임 흐름에서는 명시적으로 호출되지 않는 것으로 보임.
     *  만약 게임 도중 새로운 아이템이 상점에 추가되는 기능이 있다면 사용될 수 있음.)
     * @param item 추가할 Item 객체
     */
    public void addItem(Item item) {
        if (item == null) return; // null 아이템은 추가하지 않음
        if (availableItems == null) { // 혹시 모를 NullPointerException 방지
            availableItems = new ArrayList<>();
        }
        if (!availableItems.contains(item)) { // 중복 추가 방지 (Item의 equals 기준)
            availableItems.add(item);
        }
    }
}