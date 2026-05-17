package shootingspaceship.model; // 게임의 핵심 로직 및 데이터 모델 패키지

import shootingspaceship.Enemy; // 생성할 적의 기본 타입 (실제로는 AdvancedEnemy, BossEnemy 생성)

import java.util.ArrayList;
import java.util.List;
import java.awt.Image;    // 적 이미지 표현용
import javax.swing.ImageIcon; // 적 이미지 로딩용

/**
 * 게임의 각 스테이지별 구성 정보를 정의하는 클래스.
 * - 해당 스테이지의 일반 적 스펙(HP, 속도, 등장 수).
 * - 보스 등장 여부 및 보스 스펙(HP, 속도).
 * - 스테이지 클리어 여부 관리 (static 배열 사용, 사용자별 데이터는 AppFrame에서 관리 후 동기화).
 * - 특정 스테이지의 적들을 생성하여 리스트로 반환하는 기능.
 */
public class Stage {
    // --- 스테이지 구성 정보 필드 (각 스테이지 인스턴스별 설정값) ---
    private int enemyHp;            // 이 스테이지 일반 적의 기본 체력
    private float enemySpeed;         // 이 스테이지 일반 적의 기본 수직 이동 속도 (delta_y)
    private int maxEnemiesToSpawn;    // 이 스테이지에서 스폰될 일반 적의 최대 수

    private boolean hasBoss;            // 이 스테이지에 보스가 등장하는지 여부
    private int bossHp;                 // 보스의 체력 (hasBoss가 false면 무의미)
    private float bossSpeed;            // 보스의 기본 이동 속도 (hasBoss가 false면 무의미)
    
    // --- 스테이지 클리어 상태 관리 (static: 모든 Stage 객체가 공유) ---
    // 이 배열은 게임 전체의 스테이지 해금 상태를 나타냄.
    // AppFrame에서 사용자별 데이터를 로드하여 이 static 배열을 업데이트하고,
    // 게임 종료 시 이 static 배열의 현재 상태를 사용자별 데이터로 저장.
    // 배열 크기: {스테이지1, 스테이지2, 스테이지3, 스테이지4}의 클리어 여부
    private static boolean[] stageClear = {true, false, false, false}; // 기본: 스테이지 1만 해금

    /**
     * Stage 생성자.
     * @param enemyHp 일반 적 체력
     * @param enemySpeed 일반 적 수직 속도
     * @param maxEnemiesToSpawn 스폰될 일반 적 최대 수
     * @param hasBoss 보스 등장 여부
     * @param bossHp 보스 체력 (보스 없으면 0 또는 무관한 값)
     * @param bossSpeed 보스 속도 (보스 없으면 0 또는 무관한 값)
     */
    public Stage(int enemyHp, float enemySpeed, int maxEnemiesToSpawn,
                 boolean hasBoss, int bossHp, float bossSpeed) {
        this.enemyHp = enemyHp;
        this.enemySpeed = enemySpeed;
        this.maxEnemiesToSpawn = maxEnemiesToSpawn;
        this.hasBoss = hasBoss;
        this.bossHp = bossHp;
        this.bossSpeed = bossSpeed;
    }

    // --- Getter 메소드들 (스테이지 정보 조회용) ---
    public int getEnemyHp() { return enemyHp; }
    public float getEnemySpeed() { return enemySpeed; }
    public int getMaxEnemiesToSpawn() { return maxEnemiesToSpawn; }
    public boolean hasBoss() { return hasBoss; }
    public int getBossHp() { return bossHp; }
    public float getBossSpeed() { return bossSpeed; }

    /**
     * 현재 스테이지 설정에 따라 일반 적과 (필요시) 보스를 생성하여 리스트로 반환.
     * AdvancedShootingspaceship의 EnemySpawner에서 호출되어 실제 적 객체들을 게임에 추가.
     * @param stageNumber 현재 스테이지 번호 (1부터 시작, 이미지 경로 등에 사용)
     * @param gameWidth   게임 화면의 가로 폭 (적 생성 시 max_x 값으로 전달)
     * @param gameHeight  게임 화면의 세로 높이 (적 생성 시 max_y 값으로 전달)
     * @return 생성된 Enemy 인스턴스(AdvancedEnemy 또는 BossEnemy)들을 담은 List
     */
    public List<Enemy> spawnEnemies(int stageNumber, int gameWidth, int gameHeight) {
        List<Enemy> list = new ArrayList<>();
        Image normalEnemyImg = null; // 일반 적 이미지
        Image bossImg = null;        // 보스 이미지

        // 1. 일반 적 이미지 로드 (스테이지 번호에 따라 다른 이미지 사용 시도)
        try {
            // 예: "/img/normal_stage1.png", "/img/normal_stage2.png" 등
            java.net.URL imgUrl = getClass().getResource("/img/normal_stage" + stageNumber + ".png");
            if (imgUrl != null) {
                normalEnemyImg = new ImageIcon(imgUrl).getImage();
            } else { // 해당 스테이지 이미지가 없으면 기본 이미지나 null 처리
                System.err.println("일반 적 이미지 로드 실패: /img/normal_stage" + stageNumber + ".png");
            }
        } catch (Exception e) {
            System.err.println("일반 적 이미지 로딩 중 예외: " + e.getMessage());
        }
        
        // 2. 일반 적 생성 (maxEnemiesToSpawn 만큼)
        for (int i = 0; i < maxEnemiesToSpawn; ++i) {
            // 적 생성 위치, 수평 속도 등은 AdvancedShootingspaceship의 EnemySpawner에서 더 자세히 결정.
            // 여기서는 Stage 클래스가 제공하는 기본 스펙(HP, 수직속도)과 이미지만 사용.
            // delta_x (수평이동)는 0으로 고정하고, delta_y_inc (하강 가속도)도 0으로 고정하여
            // EnemySpawner에서 랜덤하게 설정하도록 유도 가능.
            // 여기서는 예시로 간단한 x 위치와 delta_x=0으로 설정.
            int x = 50 + i * 60; // 예시: 일렬로 배치
            int y = 50;          // 예시: 화면 상단에서 등장
            AdvancedEnemy enemy = new AdvancedEnemy(
                x, y,
                0,                  // delta_x: 0 (수직으로만 내려옴을 가정, 스포너에서 변경 가능)
                this.enemySpeed,    // delta_y: 스테이지별 기본 수직 속도
                gameWidth, gameHeight, // max_x, max_y
                0,                  // delta_y_inc: 0 (등속 하강 가정)
                this.enemyHp,       // 체력
                18,                 // 히트박스 반지름 (예시값, AdvancedEnemy 생성자에서 조절)
                normalEnemyImg      // 일반 적 이미지
            );
            list.add(enemy);
        }

        // 3. 보스 생성 (hasBoss 플래그가 true인 경우)
        if (hasBoss) {
            try { // 보스 이미지 로드
                java.net.URL imgUrl = getClass().getResource("/img/boss_stage" + stageNumber + ".png");
                if (imgUrl != null) {
                    bossImg = new ImageIcon(imgUrl).getImage();
                } else {
                    System.err.println("보스 이미지 로드 실패: /img/boss_stage" + stageNumber + ".png");
                }
            } catch (Exception e) {
                System.err.println("보스 이미지 로딩 중 예외: " + e.getMessage());
            }

            if (bossImg != null) { // 보스 이미지가 성공적으로 로드된 경우에만 보스 생성
                BossEnemy boss = new BossEnemy(
                    gameWidth / 2, -100,        // x: 화면 중앙, y: 화면 상단 외부에서 등장 시작
                    1.0f, this.bossSpeed,       // delta_x: 1.0 (느린 좌우이동), delta_y: 스테이지별 보스 강하 속도
                    gameWidth, gameHeight,      // max_x, max_y
                    0f,                         // delta_y_inc: 0 (보스는 자체 이동 패턴 가짐)
                    this.bossHp,                // 보스 체력
                    70,                         // 보스 히트박스 반지름 (예시값)
                    bossImg,                    // 보스 이미지
                    stageNumber                 // 현재 스테이지 번호 (보스 공격 패턴 분기용)
                );
                list.add(boss);
            } else { // 보스 이미지가 없으면 보스를 생성하지 않거나, 기본 모양 보스 생성 가능
                System.out.println("스테이지 " + stageNumber + " 보스 이미지가 없어 보스를 생성하지 않습니다.");
            }
        }
        return list; // 생성된 적(들)을 담은 리스트 반환
    }
    
    /**
     * 특정 인덱스의 스테이지 클리어 상태를 설정 (static 배열에 적용).
     * AppFrame에서 사용자 데이터 로드 시 또는 게임 내에서 스테이지 클리어 시 호출됨.
     * @param isClear 해당 스테이지를 클리어했으면 true, 아니면 false
     * @param index 스테이지 인덱스 (0부터 시작)
     */
    public static void setStageClear(boolean isClear, int index) {
        if (index >= 0 && index < stageClear.length) {
            stageClear[index] = isClear;
        } else {
            System.err.println("잘못된 스테이지 인덱스(" + index + ")로 클리어 상태 설정 시도.");
        }
    }

    /**
     * 특정 인덱스의 스테이지 클리어 상태를 반환 (static 배열에서 조회).
     * StageSelectPage 등에서 스테이지 해금 여부 판단 시 사용.
     * @param index 스테이지 인덱스 (0부터 시작)
     * @return 해당 스테이지가 클리어(해금)되었으면 true, 아니면 false
     */
    public static boolean getStageClear(int index) {
        if (index >= 0 && index < stageClear.length) {
            return stageClear[index];
        }
        System.err.println("잘못된 스테이지 인덱스(" + index + ")로 클리어 상태 조회 시도. 기본 false 반환.");
        return false; // 유효하지 않은 인덱스면 기본적으로 잠금 상태(false)로 간주
    }
}