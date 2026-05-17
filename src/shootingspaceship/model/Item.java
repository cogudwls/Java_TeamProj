package shootingspaceship.model; // 게임의 핵심 로직 및 데이터 모델 패키지

import javax.swing.ImageIcon; // 아이템 이미지를 표현하기 위한 Swing 클래스

/**
 * 게임 내 아이템의 기본 정보를 나타내는 클래스.
 * - 아이템의 이름(고유 식별자), 설명, 이미지, 가격을 가짐.
 * - 'usable' 필드를 통해 사용 가능한 아이템인지 구분 (UsingItem 등에서 활용).
 * - equals()와 hashCode()는 아이템 이름(name)을 기준으로 오버라이드되어,
 *   컬렉션(Set, Map 등)에서 아이템을 동일성 기준으로 다룰 때 유용.
 * - use() 메소드는 기본적으로 아무 동작도 하지 않으며, UsingItem 같은 하위 클래스에서 오버라이드하여
 *   실제 아이템 사용 효과를 구현.
 */
public class Item {
    // --- 아이템 기본 정보 필드 ---
    private String name;     // 아이템 이름 (고유 식별자로 사용될 수 있음)
    private String describe; // 아이템에 대한 설명
    private ImageIcon image; // 아이템을 나타내는 썸네일 이미지
    private int price;       // 아이템 구매 시 필요한 가격 (골드)
    
    // --- 아이템 상태 필드 ---
    private boolean usable = false; // 이 아이템이 '사용(use)' 가능한 종류인지 여부 (예: 소비형 아이템)
                                   // 기본값은 false, UsingItem 등에서 true로 설정 가능.
    private boolean consumedThisStage = false; // 현재 스테이지에서 이 아이템이 소모(사용)되었는지 여부
    
    /**
     * Item 생성자.
     * 아이템의 이름, 설명, 이미지 경로, 가격을 받아 초기화.
     * 이미지 경로를 통해 ImageIcon을 로드 시도.
     * @param name 아이템 이름
     * @param describe 아이템 설명
     * @param imagePath 아이템 이미지 파일의 리소스 경로 (예: "/img/item/item_name.png")
     * @param price 아이템 가격
     */
    public Item(String name, String describe, String imagePath, int price) {
        this.name = name;
        this.describe = describe;
        this.price = price;
        try {
            // 이미지 경로가 유효한 경우에만 ImageIcon 로드
            if (imagePath != null && !imagePath.isEmpty()) {
                java.net.URL imgUrl = getClass().getResource(imagePath);
                if (imgUrl != null) {
                    this.image = new ImageIcon(imgUrl);
                } else {
                    System.err.println("아이템 이미지 리소스를 찾을 수 없음: " + name + " (" + imagePath + ")");
                    this.image = null; // 경로가 있지만 파일을 못찾으면 null
                }
            } else {
                this.image = null; // 이미지 경로가 제공되지 않으면 null
            }
        } catch (Exception e) { // 이미지 로딩 중 발생할 수 있는 모든 예외 처리
            System.err.println("아이템 이미지 로딩 실패: " + name + " (" + imagePath + ") - " + e.getMessage());
            this.image = null; // 로딩 실패 시 null로 설정
        }
    }

    // --- Getter 메소드들 (아이템 정보 조회용) ---
    public String getName() { return name; }
    public String getDescribe() { return describe; }
    public ImageIcon getImage() { return image; }
    public int getPrice() { return price; }
    public boolean isUsable() { return usable; } // 사용 가능 여부 반환
    public boolean isConsumedThisStage() {
        return consumedThisStage;
    }
    
    /**
     * 이 아이템의 현재 스테이지 사용 상태를 설정.
     * 주로 아이템 사용 직후 true로 설정.
     * @param consumed 사용되었으면 true
     */
    public void setConsumedThisStage(boolean consumed) {
        this.consumedThisStage = consumed;
    }

    /**
     * 새 스테이지 시작 시 아이템 사용 상태를 초기화(재사용 가능하도록).
     * AdvancedShootingspaceship 생성 시 activeItems 목록의 각 아이템에 대해 호출될 수 있음.
     */
    public void resetConsumedState() {
        this.consumedThisStage = false;
    }
    
    /**
     * 아이템의 사용 가능 상태를 설정.
     * @param usable true면 사용 가능, false면 사용 불가
     */
    public void setUsable(boolean usable) {
        this.usable = usable;
    }

    /**
     * 아이템을 사용하는 기본 메소드.
     * Item 클래스 자체에서는 특별한 동작을 하지 않음. (템플릿 메소드 패턴의 기초)
     * 실제 사용 효과는 이 메소드를 오버라이드하는 하위 클래스(예: UsingItem)에서 구현.
     * @param player 아이템을 사용하는 플레이어 객체 (AdvancedPlayer 타입으로 전달될 것을 예상)
     */
    public void use(shootingspaceship.model.AdvancedPlayer player) {
        // 기본 Item 클래스에서는 아무런 효과 없음.
        // 하위 클래스에서 이 메소드를 오버라이드하여 구체적인 아이템 효과 구현.
        // System.out.println(this.name + " 아이템은 기본적으로 사용할 수 없습니다.");
    }
    
    /**
     * 객체 동등성 비교 메소드. 아이템의 이름(name)을 기준으로 비교.
     * @param obj 비교할 객체
     * @return 이름이 같으면 true, 아니면 false
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true; // 동일 참조면 true
        if (obj == null || getClass() != obj.getClass()) return false; // null이거나 클래스 타입 다르면 false
        Item item = (Item) obj; // Item 타입으로 형변환
        return name.equals(item.name); // 이름(String)의 equals로 비교
    }

    /**
     * 객체의 해시코드 생성 메소드. 아이템의 이름(name)을 기준으로 해시코드 생성.
     * equals()를 오버라이드했으므로, 일관성을 위해 hashCode()도 오버라이드.
     * @return 이름을 기반으로 생성된 해시코드 값
     */
    @Override
    public int hashCode() {
        return name.hashCode(); // 이름(String)의 hashCode 사용
    }
}