package shootingspaceship.ui; // UI 관련 클래스들을 모아두는 패키지

import shootingspaceship.model.AdvancedPlayer; // 우주선 타입 정보 참조
import shootingspaceship.model.AdvancedShot;   // 미사일 레벨 정보 참조
import shootingspaceship.model.Item;          // 아이템 데이터 모델
import shootingspaceship.model.ItemStorage;   // 아이템 목록 제공 객체
import shootingspaceship.model.Stage;         // 스테이지 클리어 정보 (디버깅용 출력에 사용)

import javax.swing.*;         // Swing GUI 컴포넌트
import javax.swing.border.Border; // 테두리 스타일링
import java.awt.*;          // AWT 그래픽, 레이아웃, 이벤트 등
import java.awt.event.*;      // ActionListener 등 이벤트 리스너 (현재는 람다식으로 대부분 처리)
import java.util.ArrayList;   // 가변 크기 리스트 (아이템 선택, 체크박스 목록)
import java.util.HashMap;     // 키-값 쌍 데이터 구조 (체크박스와 아이템 매핑)

/**
 * 게임 시작 전 아이템 구매, 우주선 및 미사일 선택/구매를 위한 설정 페이지 JPanel.
 * - 탭(JTabbedPane)을 사용하여 아이템, 우주선, 미사일 설정 영역을 구분.
 * - 플레이어의 현재 골드를 표시하고, 아이템/우주선/미사일 구매 시 골드 차감.
 * - 아이템은 카드형 UI로 표시되며, 체크박스를 통해 여러 개 선택 가능.
 * - 우주선과 미사일은 라디오 버튼으로 하나만 선택 가능하며, 잠금 해제된 것만 선택/구매 가능.
 * - "다음" 버튼 클릭 시 선택/구매한 내용을 AppFrame에 반영하고 스테이지 선택 페이지로 이동.
 * - "메인으로" 버튼 클릭 시 변경사항 저장 없이 메인 페이지로 복귀.
 */
public class GameSetupPage extends JPanel {
    // --- 멤버 변수 ---
    private AppFrame parentFrame; // 부모 AppFrame 참조 (골드 정보, 선택/언락 상태 접근 및 업데이트)

    // 이 페이지 내에서 임시로 관리하는 선택/언락 상태 (AppFrame의 값으로 초기화)
    private int currentSelectedShipType;    // 현재 이 페이지에서 선택된 우주선 타입
    private boolean[] currentUnlockedShips; // 현재 이 페이지에서 반영된 우주선 언락 상태
    private int currentSelectedMissileType; // 현재 이 페이지에서 선택된 미사일 레벨
    private boolean[] currentUnlockedMissiles; // 현재 이 페이지에서 반영된 미사일 언락 상태

    private ItemStorage itemStorageInstance; // 상점에서 판매할 아이템 목록을 제공하는 객체
    private JLabel goldDisplayLabel;      // 플레이어 보유 골드 표시용 레이블
    
    // 아이템 선택 UI 관련
    private ArrayList<JCheckBox> itemCheckBoxes; // 아이템 선택용 JCheckBox 목록
    private HashMap<JCheckBox, Item> checkBoxToItemMap; // JCheckBox와 해당 Item 객체를 매핑

    // 아이템 및 미사일 아이콘 표시 크기 상수
    private static final int ICON_DISPLAY_SIZE = 48; // 정사각형 아이콘 가정

    /**
     * GameSetupPage 생성자.
     * UI 컴포넌트들을 초기화하고 배치. AppFrame으로부터 현재 플레이어 상태를 가져와 UI에 반영.
     * @param parent 부모 AppFrame 객체
     */
    public GameSetupPage(AppFrame parent) {
        this.parentFrame = parent;
        // ItemStorage는 AppFrame의 것을 공유하거나, 여기서 새로 생성할 수 있음.
        // 현재는 여기서 new ItemStorage()로 새 인스턴스를 만들어 사용.
        // 만약 AppFrame에서 관리하는 ItemStorage를 쓰고 싶다면 parentFrame.getItemStorage() 사용.
        this.itemStorageInstance = new ItemStorage(); 
        this.itemCheckBoxes = new ArrayList<>();
        this.checkBoxToItemMap = new HashMap<>();

        // AppFrame에 저장된 현재 선택/언락 상태를 이 페이지의 로컬 변수로 복사하여 시작
        // (페이지 내에서 변경 후 "다음" 버튼 시 AppFrame에 최종 반영)
        this.currentSelectedShipType = parent.getSelectedShipType();
        this.currentUnlockedShips = parent.getUnlockedShips().clone(); // 배열은 깊은 복사(clone)로 가져옴
        this.currentSelectedMissileType = parent.getSelectedMissileType();
        this.currentUnlockedMissiles = parent.getUnlockedMissiles().clone(); // 배열 깊은 복사

        // --- 기본 레이아웃 및 스타일 설정 ---
        setLayout(new BorderLayout(10, 10)); // 전체 레이아웃: BorderLayout
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10)); // 패널 전체 내부 여백
        setPreferredSize(new Dimension(650, 550)); // 패널 선호 크기

        // 1. 상단 골드 표시 패널
        goldDisplayLabel = new JLabel("내 골드: " + parentFrame.getGold() + " G");
        goldDisplayLabel.setFont(new Font("Malgun Gothic", Font.BOLD, 18));
        JPanel goldPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT)); // 오른쪽 정렬
        goldPanel.add(goldDisplayLabel);
        add(goldPanel, BorderLayout.NORTH); // 패널 상단에 추가

        // 2. 중앙 탭 패널 (아이템, 우주선, 미사일)
        JTabbedPane tabPane = new JTabbedPane();
        tabPane.setFont(new Font("Malgun Gothic", Font.BOLD, 14)); // 탭 제목 폰트
        tabPane.addTab("스테이지 아이템", createItemSelectionPanel()); // "스테이지 아이템" 탭 추가
        tabPane.addTab("우주선 강화", createShipSelectionPanel());    // "우주선 강화" 탭 추가
        tabPane.addTab("미사일 강화", createMissileSelectionPanel());  // "미사일 강화" 탭 추가
        add(tabPane, BorderLayout.CENTER); // 패널 중앙에 추가

        // 3. 하단 네비게이션 버튼 패널
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10)); // 가운데 정렬, 버튼 간 간격, 상하 여백
        
        JButton nextButton = new JButton("다음 (스테이지 선택)");
        nextButton.setFont(new Font("Malgun Gothic", Font.BOLD, 16));
        nextButton.setToolTipText("선택한 아이템을 구매하고 스테이지를 선택합니다.");
        nextButton.addActionListener(e -> handleNextButtonAction()); // "다음" 버튼 액션

        JButton backButton = new JButton("메인으로 돌아가기");
        backButton.setFont(new Font("Malgun Gothic", Font.PLAIN, 16));
        backButton.setToolTipText("아이템 구매 없이 메인 화면으로 돌아갑니다.");
        backButton.addActionListener(e -> { // "메인으로" 버튼 액션
            parentFrame.clearActiveItemsForNextStage(); // 선택했던 아이템 목록 초기화
            parentFrame.showMainPage(); // 메인 페이지로 전환
        });

        buttonPanel.add(nextButton);
        buttonPanel.add(backButton);
        add(buttonPanel, BorderLayout.SOUTH); // 패널 하단에 추가
    }

    /**
     * "다음 (스테이지 선택)" 버튼 클릭 시 호출되는 액션 핸들러.
     * - 선택된 아이템들의 총 가격 계산.
     * - 보유 골드와 비교하여 구매 가능 여부 판단.
     * - 구매 가능 시 골드 차감, 선택된 아이템/우주선/미사일 정보를 AppFrame에 저장.
     * - 스테이지 선택 페이지로 전환.
     * - 골드 부족 시 경고 메시지 표시.
     */
    private void handleNextButtonAction() {
    	// 디버깅용: 현재 Stage 클래스의 static 클리어 정보 출력
    	System.out.println("Stage 0 Clear: " + Stage.getStageClear(0));
    	System.out.println("Stage 1 Clear: " + Stage.getStageClear(1));
    	System.out.println("Stage 2 Clear: " + Stage.getStageClear(2));
    	System.out.println("Stage 3 Clear: " + Stage.getStageClear(3));
        
        ArrayList<Item> selectedItemsForPurchase = new ArrayList<>(); // 구매할 아이템 목록
        int totalItemCost = 0; // 총 구매 비용

        // 선택된 아이템(체크된 JCheckBox)들을 순회하며 구매 목록 및 비용 계산
        for (JCheckBox checkBox : itemCheckBoxes) {
            if (checkBox.isSelected()) { // 체크박스가 선택되었다면
                Item item = checkBoxToItemMap.get(checkBox); // 해당 체크박스에 매핑된 Item 객체 가져오기
                if (item != null) {
                    selectedItemsForPurchase.add(item); // 구매 목록에 추가
                    totalItemCost += item.getPrice();  // 총 비용에 아이템 가격 누적
                }
            }
        }

        // 보유 골드로 구매 가능한지 확인
        if (parentFrame.getGold() >= totalItemCost) { // 구매 가능
            if (totalItemCost > 0) { // 구매할 아이템이 하나라도 있다면
                 if (!parentFrame.spendGold(totalItemCost)) { // 골드 차감 시도
                    // 골드 차감 실패 시 (이론상 발생하기 어려우나 방어 코드)
                    JOptionPane.showMessageDialog(this, "알 수 없는 오류로 골드 차감에 실패했습니다.", "오류", JOptionPane.ERROR_MESSAGE);
                    return; // 진행 중단
                 }
            }
            updateGoldDisplay(); // 화면의 골드 표시 갱신

            // AppFrame에 다음 스테이지에 적용될 아이템 목록 설정
            parentFrame.setActiveItemsForNextStage(selectedItemsForPurchase);
            
            // (주석 처리된 코드에 대한 설명)
            // 아래 for문은 selectedItemsForPurchase 목록을 parentFrame.getItemStorage().addItem(item)으로
            // 다시 추가하려는 의도로 보이지만, ItemStorage는 '상점에서 제공하는 모든 아이템 목록'을 의미하고,
            // 구매한 아이템은 activeItemsForNextStage로 관리되므로, 중복 추가는 불필요하거나 의도와 다를 수 있음.
            // 만약 '플레이어가 소유한 아이템 목록'을 ItemStorage가 관리한다면 이 코드가 유효할 수 있으나,
            // 현재 ItemStorage의 역할은 '판매 목록 제공'으로 보임. 따라서 이 부분은 주석처리하거나 제거하는 것이 적절.
            /*
            for (Item item : selectedItemsForPurchase) {
                parentFrame.getItemStorage().addItem(item); // 이 부분의 역할 재고 필요
            }
            */

            // 현재 페이지에서 선택된 우주선/미사일 타입 및 언락 상태를 AppFrame에 최종 반영
            parentFrame.setSelectedShipType(currentSelectedShipType);
            parentFrame.setSelectedMissileType(currentSelectedMissileType);
            
            // AppFrame의 unlockedShips/Missiles 배열에 현재 페이지의 변경사항(currentUnlockedShips/Missiles)을 복사
            // (unlockShip/Missile 메소드가 AppFrame의 배열을 직접 변경하므로,
            //  여기서 System.arraycopy는 사실상 불필요할 수 있으나, 명시적으로 상태를 전달하는 의미는 있음.
            //  또는, 구매 성공 시 AppFrame의 unlockShip/Missile을 호출하는 것이 더 직접적일 수 있음.)
            boolean[] shipsToUpdateInFrame = parentFrame.getUnlockedShips();
            System.arraycopy(currentUnlockedShips, 0, shipsToUpdateInFrame, 0, currentUnlockedShips.length);
            boolean[] missilesToUpdateInFrame = parentFrame.getUnlockedMissiles();
            System.arraycopy(currentUnlockedMissiles, 0, missilesToUpdateInFrame, 0, currentUnlockedMissiles.length);

            parentFrame.showStageSelectPage(); // 스테이지 선택 페이지로 전환
        } else { // 골드 부족으로 구매 불가
            JOptionPane.showMessageDialog(this,
                "선택한 아이템을 구매하기 위한 골드가 부족합니다.\n" +
                "총 필요 골드: " + totalItemCost + " G\n" +
                "현재 보유 골드: " + parentFrame.getGold() + " G",
                "골드 부족",
                JOptionPane.WARNING_MESSAGE);
        }
    }

    /**
     * "스테이지 아이템" 탭의 내부 UI 패널을 생성하여 반환.
     * 아이템들은 스크롤 가능한 목록 형태로, 각 아이템은 카드(아이콘, 이름, 가격, 설명, 선택 체크박스)로 표시됨.
     * @return 아이템 선택 UI가 구성된 JPanel
     */
    private JPanel createItemSelectionPanel() {
        ArrayList<Item> items = itemStorageInstance.getAllItems(); // ItemStorage에서 모든 판매 아이템 목록 가져오기
        JPanel itemsListPanel = new JPanel(); // 모든 아이템 카드를 담을 패널 (세로 정렬)
        itemsListPanel.setLayout(new BoxLayout(itemsListPanel, BoxLayout.Y_AXIS));
        itemsListPanel.setBackground(Color.WHITE); // 목록 패널 배경색

        // AppFrame에 이전에 선택된 아이템이 있다면 해당 아이템들은 체크된 상태로 표시하기 위함
        ArrayList<Item> previouslySelectedItems = parentFrame.getActiveItemsForNextStage();
        itemCheckBoxes.clear(); // 이전 페이지 방문 시 생성된 체크박스 목록 초기화
        checkBoxToItemMap.clear(); // 이전 매핑 정보 초기화

        // 아이템 카드 스타일용 테두리
        Border itemCardBorder = BorderFactory.createCompoundBorder(
            BorderFactory.createEtchedBorder(), // 외부 음각 테두리
            BorderFactory.createEmptyBorder(8, 8, 8, 8) // 내부 여백
        );

        // 각 아이템에 대해 카드 UI 생성
        for (Item item : items) {
            JPanel itemCardPanel = new JPanel(new BorderLayout(10, 0)); // 아이콘(WEST), 정보(CENTER), 체크박스(EAST)
            itemCardPanel.setBorder(itemCardBorder);
            itemCardPanel.setBackground(new Color(245, 245, 245)); // 카드 배경색 (밝은 회색)
            // 카드의 최대 높이를 제한하여 너무 길어지는 것 방지 (내용이 많을 경우 스크롤바는 설명 JTextArea에)
            itemCardPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100)); 

            // 1. 아이콘 표시 영역 (JLabel)
            JLabel imageLabel = new JLabel();
            Dimension iconDimension = new Dimension(ICON_DISPLAY_SIZE, ICON_DISPLAY_SIZE); // 고정 아이콘 크기
            imageLabel.setPreferredSize(iconDimension);
            imageLabel.setMinimumSize(iconDimension);
            imageLabel.setMaximumSize(iconDimension);
            imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
            imageLabel.setVerticalAlignment(SwingConstants.CENTER);

            if (item.getImage() != null && item.getImage().getImage() != null &&
                item.getImage().getImageLoadStatus() == MediaTracker.COMPLETE && // 이미지 로딩 완료 확인
                item.getImage().getIconWidth() > 0) { // 유효한 이미지인지 확인
                // 이미지를 ICON_DISPLAY_SIZE에 맞게 스케일링하여 표시
                Image scaledImage = item.getImage().getImage().getScaledInstance(ICON_DISPLAY_SIZE, ICON_DISPLAY_SIZE, Image.SCALE_SMOOTH);
                imageLabel.setIcon(new ImageIcon(scaledImage));
            } else { // 이미지가 없거나 로드 실패 시 대체 텍스트 "X" 표시
                imageLabel.setText("X");
                imageLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
                imageLabel.setOpaque(true);
                imageLabel.setBackground(Color.DARK_GRAY);
                imageLabel.setForeground(Color.WHITE);
            }
            itemCardPanel.add(imageLabel, BorderLayout.WEST); // 카드 왼쪽에 아이콘 추가

            // 2. 아이템 정보 표시 영역 (이름, 가격, 설명)
            JPanel itemInfoPanel = new JPanel();
            itemInfoPanel.setLayout(new BoxLayout(itemInfoPanel, BoxLayout.Y_AXIS)); // 정보들을 수직으로 나열
            itemInfoPanel.setOpaque(false); // 배경 투명하게 하여 itemCardPanel의 배경색이 보이도록

            JLabel itemNameLabel = new JLabel(item.getName()); // 아이템 이름
            itemNameLabel.setFont(new Font("Malgun Gothic", Font.BOLD, 16));
            itemInfoPanel.add(itemNameLabel);

            JLabel itemPriceLabel = new JLabel("가격: " + item.getPrice() + " G"); // 아이템 가격
            itemPriceLabel.setFont(new Font("Malgun Gothic", Font.PLAIN, 13));
            itemInfoPanel.add(itemPriceLabel);

            // 아이템 설명 (JTextArea 사용하여 여러 줄 자동 줄바꿈)
            JTextArea itemDescArea = new JTextArea(item.getDescribe());
            itemDescArea.setFont(new Font("Malgun Gothic", Font.PLAIN, 12));
            itemDescArea.setWrapStyleWord(true); // 단어 단위로 줄바꿈
            itemDescArea.setLineWrap(true);      // 자동 줄바꿈 활성화
            itemDescArea.setEditable(false);     // 편집 불가
            itemDescArea.setFocusable(false);    // 포커스 안 받도록 (스크롤 등 방해 방지)
            itemDescArea.setBackground(itemCardPanel.getBackground()); // 카드 배경색과 동일하게 (setOpaque(false)와 유사 효과)
            // itemDescArea.setOpaque(false); // 만약 카드 배경색과 다른 배경색을 JTextArea가 가진다면 이 설정 필요
            itemInfoPanel.add(Box.createRigidArea(new Dimension(0, 5))); // 가격과 설명 사이 간격
            itemInfoPanel.add(itemDescArea); // 설명 JTextArea 추가
            // JScrollPane을 itemDescArea에 직접 추가하면 카드 레이아웃이 복잡해질 수 있음.
            // 설명이 매우 길 경우, 카드 높이 제한과 함께 itemDescArea 자체 스크롤을 고려하거나,
            // 툴팁으로 전체 설명을 보여주는 방식도 가능. 현재는 카드 높이 제한으로 내용 일부만 보일 수 있음.

            itemCardPanel.add(itemInfoPanel, BorderLayout.CENTER); // 카드 중앙에 정보 패널 추가

            // 3. 구매/선택 체크박스 영역
            JCheckBox checkBox = new JCheckBox("선택");
            checkBox.setFont(new Font("Malgun Gothic", Font.BOLD, 14));
            checkBox.setOpaque(false); // 배경 투명
            // 이전에 선택했던 아이템이라면 체크된 상태로 설정
            if (previouslySelectedItems != null && previouslySelectedItems.contains(item)) {
                checkBox.setSelected(true);
            }
            itemCheckBoxes.add(checkBox); // 관리용 리스트에 추가
            checkBoxToItemMap.put(checkBox, item); // 체크박스와 아이템 객체 매핑
            itemCardPanel.add(checkBox, BorderLayout.EAST); // 카드 오른쪽에 체크박스 추가

            itemsListPanel.add(itemCardPanel); // 완성된 아이템 카드를 전체 목록 패널에 추가
            itemsListPanel.add(Box.createRigidArea(new Dimension(0, 8))); // 아이템 카드 간 수직 간격
        }

        // 아이템 목록 패널(itemsListPanel)을 JScrollPane에 넣어 스크롤 가능하게 만듦
        JScrollPane scrollPane = new JScrollPane(itemsListPanel);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED); // 필요할 때만 수직 스크롤바 표시
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER); // 수평 스크롤바는 항상 숨김
        scrollPane.getVerticalScrollBar().setUnitIncrement(16); // 마우스 휠 스크롤 단위 조절 (기본값보다 부드럽게)
        scrollPane.setBorder(BorderFactory.createEmptyBorder()); // 스크롤 패널 자체의 테두리 제거

        // JScrollPane을 담을 최종 래퍼 패널 (탭에 추가될 패널)
        JPanel wrapperPanel = new JPanel(new BorderLayout());
        wrapperPanel.add(scrollPane, BorderLayout.CENTER); // 중앙에 스크롤 패널 배치
        return wrapperPanel;
    }

    /**
     * "우주선 강화" 탭의 내부 UI 패널을 생성하여 반환.
     * 우주선 목록을 라디오 버튼으로 표시하고, 선택/구매 기능 제공.
     * @return 우주선 선택/구매 UI가 구성된 JPanel
     */
    private JPanel createShipSelectionPanel() {
        // GridLayout: AdvancedPlayer.SHIP_TYPE_COUNT 개의 행, 1개의 열로 컴포넌트 배치
        JPanel panel = new JPanel(new GridLayout(AdvancedPlayer.SHIP_TYPE_COUNT, 1, 10, 10)); // 행, 열, 수평간격, 수직간격
        panel.setBorder(BorderFactory.createEmptyBorder(15,15,15,15)); // 패널 내부 여백
        
        ButtonGroup shipGroup = new ButtonGroup(); // 우주선 선택 라디오 버튼 그룹 (하나만 선택 가능)
        int[] shipPrices = {0, 200, 500}; // 우주선 가격 (0:기본, 1:업글1, 2:업글2) - 실제 가격은 조절 필요

        // 각 우주선 타입에 대해 UI 요소 생성
        for (int i = 0; i < AdvancedPlayer.SHIP_TYPE_COUNT; ++i) {
            JPanel shipRowPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5)); // 각 우주선 정보 한 줄 (왼쪽 정렬)
            
            // 우주선 이미지 표시 레이블
            JLabel imgLabel = new JLabel();
            Dimension shipIconDim = new Dimension(64, 64); // 우주선 아이콘 표시 크기
            imgLabel.setPreferredSize(shipIconDim);
            imgLabel.setMinimumSize(shipIconDim);
            imgLabel.setMaximumSize(shipIconDim);
            imgLabel.setBorder(BorderFactory.createEtchedBorder()); // 이미지 테두리
            imgLabel.setHorizontalAlignment(SwingConstants.CENTER);

            if (AdvancedPlayer.shipImages[i] != null && AdvancedPlayer.shipImages[i].getWidth(null) > 0) {
                ImageIcon icon = new ImageIcon(AdvancedPlayer.shipImages[i].getScaledInstance(64, 64, Image.SCALE_SMOOTH));
                imgLabel.setIcon(icon);
            } else { // 이미지 로드 실패 시 대체 텍스트
                imgLabel.setText("우주선 "+(i+1));
                imgLabel.setFont(new Font("SansSerif", Font.BOLD,12));
            }
            shipRowPanel.add(imgLabel); // 행 패널에 이미지 추가

            // 우주선 선택 라디오 버튼 (이름, 스탯 정보 포함)
            JRadioButton radioButton = new JRadioButton("우주선 " + (i + 1) +
                " (체력:"+AdvancedPlayer.SHIP_MAX_HP[i]+
                ", 속도:"+AdvancedPlayer.SHIP_SPEED_UNITS[i]+")");
            radioButton.setFont(new Font("Malgun Gothic", Font.PLAIN, 12));
            radioButton.setEnabled(currentUnlockedShips[i]); // 언락된 우주선만 활성화
            radioButton.setSelected(i == currentSelectedShipType); // 현재 선택된 우주선이면 체크된 상태

            final int shipIndex = i; // 람다식에서 사용하기 위한 final 변수
            radioButton.addActionListener(e -> currentSelectedShipType = shipIndex); // 선택 시 currentSelectedShipType 업데이트
            shipGroup.add(radioButton); // 라디오 버튼 그룹에 추가
            shipRowPanel.add(radioButton); // 행 패널에 라디오 버튼 추가

            // 가격 표시 레이블 및 구매 버튼
            JLabel priceLabel = new JLabel();
            priceLabel.setFont(new Font("Malgun Gothic", Font.PLAIN, 12));
            JButton buyButton = new JButton("구매하기");
            buyButton.setFont(new Font("Malgun Gothic", Font.BOLD, 12));

            if (currentUnlockedShips[i]) { // 이미 언락된 우주선이면
                priceLabel.setText("보유 중");
                buyButton.setEnabled(false); // 구매 버튼 비활성화
            } else { // 아직 언락되지 않은 우주선이면
                priceLabel.setText("가격: " + shipPrices[i] + " G");
                buyButton.setEnabled(true); // 구매 버튼 활성화
                buyButton.addActionListener(e -> { // 구매 버튼 클릭 시
                    if (parentFrame.spendGold(shipPrices[shipIndex])) { // 골드 충분하여 구매 성공 시
                        currentUnlockedShips[shipIndex] = true; // 해당 우주선 언락 상태로 변경 (이 페이지 내 임시 상태)
                        // AppFrame의 실제 unlockShip도 호출해야 함 (handleNextButtonAction에서 최종 반영 또는 여기서 직접)
                        // parentFrame.unlockShip(shipIndex); // AppFrame의 상태도 즉시 변경하려면 호출
                        
                        priceLabel.setText("구매 완료!");
                        buyButton.setEnabled(false); // 구매 버튼 비활성화
                        radioButton.setEnabled(true); // 라디오 버튼 활성화
                        radioButton.setSelected(true); // 구매한 우주선을 현재 선택으로
                        currentSelectedShipType = shipIndex;
                        updateGoldDisplay(); // 골드 표시 갱신
                    } else { // 골드 부족 시
                        JOptionPane.showMessageDialog(this, "골드가 부족합니다!", "구매 실패", JOptionPane.WARNING_MESSAGE);
                    }
                });
            }
            shipRowPanel.add(priceLabel); // 가격 레이블 추가
            if (!currentUnlockedShips[i]) shipRowPanel.add(buyButton); // 언락 안됐으면 구매 버튼 추가
            
            panel.add(shipRowPanel); // 전체 패널에 이 우주선 정보 행 추가
        }
        return panel;
    }

    /**
     * "미사일 강화" 탭의 내부 UI 패널을 생성하여 반환.
     * 미사일 레벨 목록을 라디오 버튼으로 표시하고, 선택/업그레이드 기능 제공.
     * @return 미사일 선택/업그레이드 UI가 구성된 JPanel
     */
    private JPanel createMissileSelectionPanel() {
        // GridLayout: AdvancedShot.MISSILE_DAMAGE.length 개의 행, 1개의 열
        JPanel panel = new JPanel(new GridLayout(AdvancedShot.MISSILE_DAMAGE.length, 1, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15,15,15,15));
        
        ButtonGroup missileGroup = new ButtonGroup(); // 미사일 선택 라디오 버튼 그룹
        // 미사일 레벨별 업그레이드 가격 (0:기본, 1:업글1, 2:업글2, ...)
        // AdvancedShot.MISSILE_DAMAGE 배열 크기에 맞춰 설정 필요
        int[] missilePrices = {0, 100, 200}; // MISSILE_DAMAGE 길이 5 기준 예시 가격
        if (missilePrices.length < AdvancedShot.MISSILE_DAMAGE.length) {
            // 가격 배열이 미사일 레벨 수보다 작으면 오류 발생 가능성 있음. 적절히 조절.
            System.err.println("경고: missilePrices 배열 크기가 미사일 레벨 수보다 작습니다.");
        }


        // 각 미사일 레벨에 대해 UI 요소 생성
        for (int i = 0; i < AdvancedShot.MISSILE_DAMAGE.length; ++i) {
            JPanel missileRowPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5)); // 각 미사일 정보 한 줄
            
            // 미사일 이미지 표시 레이블
            Image missileImg = AdvancedShot.getMissileImage(i); // 해당 레벨의 미사일 이미지 가져오기
            JLabel imgLabel = new JLabel();
            Dimension missileIconDim = new Dimension(ICON_DISPLAY_SIZE, ICON_DISPLAY_SIZE); // 아이콘 크기
            imgLabel.setPreferredSize(missileIconDim);
            imgLabel.setMinimumSize(missileIconDim);
            imgLabel.setMaximumSize(missileIconDim);
            imgLabel.setBorder(BorderFactory.createEtchedBorder());
            imgLabel.setHorizontalAlignment(SwingConstants.CENTER);

            if (missileImg != null && missileImg.getWidth(null) > 0) {
                ImageIcon icon = new ImageIcon(missileImg.getScaledInstance(ICON_DISPLAY_SIZE, ICON_DISPLAY_SIZE, Image.SCALE_SMOOTH));
                imgLabel.setIcon(icon);
            } else { // 이미지 로드 실패 시 대체 텍스트
                imgLabel.setText("Lv."+(i+1));
                imgLabel.setFont(new Font("SansSerif", Font.BOLD,12));
            }
            missileRowPanel.add(imgLabel); // 행 패널에 이미지 추가

            // 미사일 선택 라디오 버튼 (레벨, 데미지 정보 포함)
            JRadioButton radioButton = new JRadioButton("미사일 Lv." + (i + 1) +
                " (데미지:"+AdvancedShot.MISSILE_DAMAGE[i]+")");
            radioButton.setFont(new Font("Malgun Gothic", Font.PLAIN, 12));
            radioButton.setEnabled(currentUnlockedMissiles[i]); // 언락된 미사일만 활성화
            radioButton.setSelected(i == currentSelectedMissileType); // 현재 선택된 미사일이면 체크

            final int missileIndex = i; // 람다식용 final 변수
            radioButton.addActionListener(e -> currentSelectedMissileType = missileIndex); // 선택 시 업데이트
            missileGroup.add(radioButton); // 그룹에 추가
            missileRowPanel.add(radioButton); // 행 패널에 추가

            // 가격 표시 레이블 및 업그레이드 버튼
            JLabel priceLabel = new JLabel();
            priceLabel.setFont(new Font("Malgun Gothic", Font.PLAIN, 12));
            JButton buyButton = new JButton("업그레이드");
            buyButton.setFont(new Font("Malgun Gothic", Font.BOLD, 12));

            if (currentUnlockedMissiles[i]) { // 이미 언락된 레벨이면
                priceLabel.setText("보유 중");
                buyButton.setEnabled(false); // 업글 버튼 비활성화
            } else { // 아직 언락 안 된 레벨이면
                // 이전 레벨이 언락되어 있어야 다음 레벨 구매 가능하도록 로직 추가 (선택적)
                boolean canUnlock = (i == 0 || currentUnlockedMissiles[i-1]); // 첫 레벨이거나 이전 레벨이 언락됨
                
                // missilePrices 배열 범위 체크
                int currentPrice = (i < missilePrices.length) ? missilePrices[i] : 9999; // 범위 넘어가면 매우 비싼 가격(구매불가 유도)
                priceLabel.setText("가격: " + currentPrice + " G");
                
                buyButton.setEnabled(canUnlock); // 구매 가능 조건에 따라 버튼 활성화
                if (!canUnlock) priceLabel.setText("이전 레벨 필요");

                buyButton.addActionListener(e -> { // 업글 버튼 클릭 시
                    if (parentFrame.spendGold(currentPrice)) { // 골드 충분하여 구매 성공
                        currentUnlockedMissiles[missileIndex] = true; // 해당 미사일 레벨 언락 (이 페이지 내 임시 상태)
                        // parentFrame.unlockMissile(missileIndex); // AppFrame 상태도 즉시 변경하려면 호출

                        priceLabel.setText("업그레이드 완료!");
                        buyButton.setEnabled(false);
                        radioButton.setEnabled(true);
                        radioButton.setSelected(true);
                        currentSelectedMissileType = missileIndex;
                        updateGoldDisplay(); // 골드 표시 갱신

                        // 다음 레벨이 있다면, 해당 레벨의 구매 버튼 활성화 로직 필요 (선택적 UI 개선)
                        if (missileIndex + 1 < AdvancedShot.MISSILE_DAMAGE.length && 
                            missileIndex + 1 < panel.getComponentCount()) {
                            // 이 부분은 UI 컴포넌트를 직접 찾아 상태를 변경해야 하므로 복잡할 수 있음.
                            // 간단하게는 페이지를 다시 그리거나, 다음 방문 시 반영됨.
                        }

                    } else { // 골드 부족
                        JOptionPane.showMessageDialog(this, "골드가 부족합니다!", "업그레이드 실패", JOptionPane.WARNING_MESSAGE);
                    }
                });
            }
            missileRowPanel.add(priceLabel);
            if(!currentUnlockedMissiles[i] && (i == 0 || currentUnlockedMissiles[i-1])) {
                 missileRowPanel.add(buyButton); // 조건 맞으면 업글 버튼 추가
            }
            
            panel.add(missileRowPanel); // 전체 패널에 이 미사일 정보 행 추가
        }
        return panel;
    }

    /**
     * 화면 상단의 골드 표시 레이블을 현재 AppFrame의 골드 값으로 갱신.
     */
    private void updateGoldDisplay() {
        if (goldDisplayLabel != null) {
            goldDisplayLabel.setText("내 골드: " + parentFrame.getGold() + " G");
        }
    }

    /**
     * (현재 미사용, 참고용) 현재 페이지에서 사용자가 선택한 (체크된) 아이템들의 목록을 반환.
     * @return 선택된 Item 객체들이 담긴 ArrayList
     */
    public ArrayList<Item> getSelectedItems() {
        ArrayList<Item> selectedItems = new ArrayList<>();
        for (JCheckBox checkBox : itemCheckBoxes) {
            if (checkBox.isSelected()) {
                selectedItems.add(checkBoxToItemMap.get(checkBox));
            }
        }
        return selectedItems;
    }
}