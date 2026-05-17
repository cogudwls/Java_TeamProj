package shootingspaceship.ui;

import javax.swing.JFrame;
import javax.swing.JPanel;
import shootingspaceship.model.Item;
import shootingspaceship.model.ItemStorage;
import shootingspaceship.model.Stage;
import shootingspaceship.model.UsingItemStorage;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
// Properties 관련 import는 이제 필요 없습니다.
// import java.util.Properties;
// import java.io.FileInputStream;
// import java.io.FileOutputStream;
// import java.io.InputStream;
// import java.io.OutputStream;
// --- 새로 필요한 import ---
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * 게임의 전체 창(Frame) 역할을 하며, 다양한 페이지(Panel) 전환을 관리.
 * 사용자 ID를 기반으로 플레이어의 골드, 우주선/미사일 언락 상태, 스테이지 클리어 등의
 * 게임 진행 데이터를 텍스트 파일(.txt)을 통해 로컬에 저장하고 로드함. // <-- 설명 변경
 * (나머지 설명은 동일)
 */
public class AppFrame extends JFrame {
    // --- 의존 객체 및 데이터 필드는 기존과 동일 ---
    private ItemStorage itemStorageInstance = new ItemStorage();
    private UsingItemStorage usingItemStorage;
    private String currentUserId;
    private static final String SAVE_DATA_DIRECTORY = "game_data";
    private static final String SAVE_FILE_SUFFIX = ".txt";
    private static final int TOTAL_STAGES = 4;
    private int gold = 100;
    private int selectedShipType = 0;
    private boolean[] unlockedShips = {true, false, false};
    private int selectedMissileType = 0;
    private boolean[] unlockedMissiles = {true, false, false};
    private int selectedStageIndex = 0;
    private boolean[] clearedStages = new boolean[TOTAL_STAGES];
    private ArrayList<Item> activeItemsForNextStage = new ArrayList<>();

    // 생성자 및 다른 메소드들은 대부분 동일합니다.
    // loadGameData()와 saveGameData()만 아래와 같이 변경됩니다.
    public AppFrame(String userId) {
        this.currentUserId = userId;
        if (this.currentUserId == null || this.currentUserId.trim().isEmpty()) {
            this.currentUserId = "default_player";
            System.out.println("경고: 유효하지 않은 사용자 ID. 'default_player'를 사용합니다.");
        }
            for (int i = 0; i < TOTAL_STAGES; ++i) {
            	clearedStages[i] = (i == 0);
        }
        setTitle("지구방위대 - " + this.currentUserId);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        loadGameData(); // 변경된 loadGameData() 호출
        for(int i=0; i < TOTAL_STAGES; ++i){
            Stage.setStageClear(clearedStages[i], i);
        }
        usingItemStorage = new UsingItemStorage();
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                performShutdownTasks();
            }
        });
        Runtime.getRuntime().addShutdownHook(new Thread(this::performShutdownTasksNonDisplayable));
        setFocusable(true);
        requestFocusInWindow();
        showMainPage();
    }

    private void performShutdownTasks() {
        saveGameData(); // 변경된 saveGameData() 호출
        System.out.println("게임 데이터 저장 완료 (사용자: " + currentUserId + ")");
        dispose();
        System.exit(0);
    }

    private void performShutdownTasksNonDisplayable() {
        saveGameData(); // 변경된 saveGameData() 호출
    }

    /**
     * --- 변경된 부분 2: loadGameData() 메소드 전체 변경 ---
     * 현재 사용자 ID에 해당하는 텍스트 파일에서 게임 데이터를 로드.
     * 한 줄씩 순서대로 읽어와 각 변수에 할당.
     */
    private void loadGameData() {
        File dataDir = new File(SAVE_DATA_DIRECTORY);
        if (!dataDir.exists()) {
            dataDir.mkdirs();
        }

        File dataFile = new File(dataDir, currentUserId + SAVE_FILE_SUFFIX);

        if (dataFile.exists() && dataFile.isFile()) {
            // try-with-resources 구문으로 BufferedReader 자동 종료
            try (BufferedReader reader = new BufferedReader(new FileReader(dataFile))) {
                // 저장된 순서와 정확히 일치하게 한 줄씩 읽어와서 파싱
                this.gold = Integer.parseInt(reader.readLine());
                this.selectedShipType = Integer.parseInt(reader.readLine());
                this.selectedMissileType = Integer.parseInt(reader.readLine());
                this.selectedStageIndex = Integer.parseInt(reader.readLine());

                for (int i = 0; i < unlockedShips.length; ++i) {
                    unlockedShips[i] = Boolean.parseBoolean(reader.readLine());
                }
                for (int i = 0; i < unlockedMissiles.length; ++i) {
                    unlockedMissiles[i] = Boolean.parseBoolean(reader.readLine());
                }
                for (int i = 0; i < TOTAL_STAGES; ++i) {
                    clearedStages[i] = Boolean.parseBoolean(reader.readLine());
                }
                System.out.println("게임 데이터 로드 성공 (사용자: " + currentUserId + ")");
            } catch (IOException | NumberFormatException | NullPointerException e) {
                // 파일 읽기 오류, 숫자 변환 오류, 또는 파일 내용이 부족할 경우(NullPointerException)
                System.err.println("게임 데이터 파일이 손상되었거나 형식이 맞지 않습니다. 기본값으로 시작합니다. 오류: " + e.getMessage());
                initializeDefaultValuesForNewUser(); // 문제가 있으면 기본값으로 초기화
            }
        } else {
            System.out.println("저장된 데이터 없음 (사용자: " + currentUserId + "). 기본값으로 시작.");
            initializeDefaultValuesForNewUser();
        }
    }

    private void initializeDefaultValuesForNewUser() {
        this.gold = 100;
        this.unlockedShips = new boolean[]{true, false, false};
        this.unlockedMissiles = new boolean[]{true, false, false};
        this.clearedStages = new boolean[TOTAL_STAGES];
        for (int i = 0; i < TOTAL_STAGES; ++i) {
            this.clearedStages[i] = (i == 0);
        }
        for(int i=0; i < TOTAL_STAGES; ++i){
            Stage.setStageClear(this.clearedStages[i], i);
        }
    }

    /**
     * --- 변경된 부분 3: saveGameData() 메소드 전체 변경 ---
     * 현재 게임 상태를 텍스트 파일에 저장.
     * 각 데이터를 한 줄에 하나씩 순서대로 기록.
     */
    private void saveGameData() {
        File dataDir = new File(SAVE_DATA_DIRECTORY);
        if (!dataDir.exists()) {
            if (!dataDir.mkdirs()) {
                System.err.println("데이터 저장 폴더 생성 실패: " + dataDir.getAbsolutePath());
                return;
            }
        }

        File dataFile = new File(dataDir, currentUserId + SAVE_FILE_SUFFIX);
        
        // try-with-resources 구문으로 PrintWriter 자동 종료
        try (PrintWriter writer = new PrintWriter(new BufferedWriter(new FileWriter(dataFile)))) {
            // 각 데이터를 순서대로 한 줄에 하나씩 저장
            writer.println(this.gold);
            writer.println(this.selectedShipType);
            writer.println(this.selectedMissileType);
            writer.println(this.selectedStageIndex);

            for (boolean unlocked : unlockedShips) {
                writer.println(unlocked);
            }
            for (boolean unlocked : unlockedMissiles) {
                writer.println(unlocked);
            }
            // 스테이지 클리어 정보는 Stage 클래스의 static 배열에서 읽어와 저장
            for (int i = 0; i < TOTAL_STAGES; ++i) {
                writer.println(Stage.getStageClear(i));
            }
        } catch (IOException e) {
            System.err.println("게임 데이터 저장 중 오류 (사용자: " + currentUserId + "): " + e.getMessage());
        }
    }

    // --- 나머지 Getter/Setter 및 페이지 전환 메소드들은 기존과 동일 ---
    public int getGold() { return gold; }
    public void addGold(int amount) { this.gold += amount; }
    public boolean spendGold(int amount) {
        if (gold >= amount) {
            gold -= amount;
            return true;
        }
        return false;
    }
    public int getSelectedShipType() { return selectedShipType; }
    public void setSelectedShipType(int type) { this.selectedShipType = type; }
    public boolean[] getUnlockedShips() { return unlockedShips; }
    public void unlockShip(int type) {
        if(type >=0 && type < unlockedShips.length) unlockedShips[type] = true;
    }
    public int getSelectedMissileType() { return selectedMissileType; }
    public void setSelectedMissileType(int type) { this.selectedMissileType = type; }
    public boolean[] getUnlockedMissiles() { return unlockedMissiles; }
    public void unlockMissile(int type) {
        if(type >=0 && type < unlockedMissiles.length) unlockedMissiles[type] = true;
    }
    public int getSelectedStageIndex() { return selectedStageIndex; }
    public void setSelectedStageIndex(int stageIndex) { this.selectedStageIndex = stageIndex; }
    public boolean[] getClearedStages() { return clearedStages; }
    public void setClearedStage(int index, boolean status) {
        if (index >=0 && index < TOTAL_STAGES) {
            clearedStages[index] = status;
            Stage.setStageClear(status, index);
        }
    }
    public ArrayList<Item> getActiveItemsForNextStage() { return activeItemsForNextStage; }
    public void setActiveItemsForNextStage(ArrayList<Item> items) {
        this.activeItemsForNextStage.clear();
        if (items != null) this.activeItemsForNextStage.addAll(items);
    }
    public void clearActiveItemsForNextStage() { this.activeItemsForNextStage.clear(); }
    public void showMainPage() { switchPanel(new MainPage(this)); }
    public ItemStorage getItemStorage() { return this.itemStorageInstance; }
    public void showGameSetupPage() { switchPanel(new GameSetupPage(this)); }
    public void showStageSelectPage() { switchPanel(new StageSelectPage(this)); }
    public void showGameStage() {
        for(int i=0; i < TOTAL_STAGES; ++i){
            Stage.setStageClear(this.clearedStages[i], i);
        }
        ArrayList<Item> itemsForThisStage = new ArrayList<>(activeItemsForNextStage);
        AdvancedShootingspaceship gamePanel = new AdvancedShootingspaceship(
            this, selectedShipType, selectedMissileType, selectedStageIndex, itemsForThisStage
        );
        switchPanel(gamePanel);
        gamePanel.start();
    }
    private void switchPanel(JPanel panel) {
        setContentPane(panel);
        pack();
        setLocationRelativeTo(null);
        revalidate();
        repaint();
        this.requestFocusInWindow();
        if (panel != null && panel.isDisplayable()) {
            panel.requestFocusInWindow();
        }
    }
}