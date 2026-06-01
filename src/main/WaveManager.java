package main;

import entities.Enemy;
import entities.Enemy.Pattern;
import javax.swing.ImageIcon;
import java.awt.*;
import java.util.Objects;

public class WaveManager {
    private final GameManager gm;
    private int currentWave = 0;
    private boolean transitioning = false;
    private double transitionTimer = 0;
    private boolean bossSpawned = false;

    // Ảnh của Enemy thường
    private final Image imageEnemy;

    public WaveManager(GameManager gm) {
        this.gm = gm;
        this.imageEnemy = new ImageIcon(Objects.requireNonNull(getClass().getResource("/assets/images/enemy1.png"))).getImage();
    }

    public void reset() {
        currentWave = 0;
        transitioning = false;
        transitionTimer = 0;
        bossSpawned = false;
    }

    public void startNextWave() {
        currentWave++;
        transitioning = true;
        transitionTimer = 2.5; // 2.5 giây hiển thị thông báo chuyển đợt
        bossSpawned = false;
    }

    public void update(double delta) {
        if (transitioning) {
            transitionTimer -= delta;
            if (transitionTimer <= 0) {
                transitioning = false;
                spawnWave();
            }
            return;
        }

        // Kiểm tra xem đã diệt hết quái chưa để qua Wave mới
        boolean noEnemies = gm.getEnemies().isEmpty();
        boolean bossDeadOrNull = (gm.getBoss() == null || gm.getBoss().isDead() || !gm.isBossAppeared());

        if (noEnemies && bossDeadOrNull) {
            startNextWave();
        }
    }

    private void spawnWave() {
        // Điều chỉnh thông số theo độ khó
        double difficultySpeedMultiplier = 1.0;
        double difficultyHpMultiplier = 1.0;
        if (gm.getDifficulty() == Difficulty.EASY) {
            difficultySpeedMultiplier = 0.7;
            difficultyHpMultiplier = 0.7;
        } else if (gm.getDifficulty() == Difficulty.HARD) {
            difficultySpeedMultiplier = 1.4;
            difficultyHpMultiplier = 1.3;
        }

        int baseHp = (int) (3 * difficultyHpMultiplier);
        double baseSpeed = 40.0 * difficultySpeedMultiplier;

        switch (currentWave) {
            case 1:
                // Đội hình chữ V (5 con) bay thẳng xuống
                spawnVShape(5, baseHp, baseSpeed);
                break;
            case 2:
                // Đội hình càn quét Sweep (6 con)
                spawnSweeps(6, baseHp, baseSpeed);
                break;
            case 3:
                // Wave 3: Mini-Boss + 2 đệ tử hộ tống
                spawnMiniBoss();
                break;
            case 4:
                // Đội hình bao vây Circle (8 con) xoắn ốc
                spawnCircles(8, baseHp, baseSpeed);
                break;
            case 5:
                // Đội hình càn quét criss-cross nhanh hơn (8 con)
                spawnSweeps(8, (int)(baseHp * 1.2), baseSpeed * 1.2);
                break;
            case 6:
                // Wave 6: Elite Mini-Boss (mạnh hơn) + 4 đệ tử V-shape
                spawnEliteMiniBoss();
                break;
            case 7:
                // Đội hình bao vây Circle số lượng lớn (10 con)
                spawnCircles(10, (int)(baseHp * 1.2), baseSpeed * 1.2);
                break;
            case 8:
                // Đội hình kết hợp hỗn hợp V-shape và Sweep (11 con)
                spawnVShape(5, (int)(baseHp * 1.3), baseSpeed);
                spawnSweeps(6, baseHp, baseSpeed * 1.3);
                break;
            case 9:
                // Đội hình bao vây vòng tròn lớn sát thương cao (12 con)
                spawnCircles(12, (int)(baseHp * 1.3), baseSpeed * 1.3);
                break;
            case 10:
                // Wave 10: Ultimate Boss khổng lồ + 6 đệ tử càn quét bảo vệ
                spawnUltimateBoss();
                break;
            default:
                // Các wave sau vô hạn (từ Wave 11 trở đi), chọn ngẫu nhiên đội hình và tăng dần chỉ số
                int randomPattern = (int) (Math.random() * 3);
                int count = 6 + (currentWave - 10);
                if (count > 15) count = 15;
                int hp = (int) (baseHp + (currentWave - 10) * 0.7);
                double speed = baseSpeed + (currentWave - 10) * 4;

                if (randomPattern == 0) {
                    spawnVShape(count, hp, speed);
                } else if (randomPattern == 1) {
                    spawnSweeps(count, hp, speed);
                } else {
                    spawnCircles(count, hp, speed);
                }
                break;
        }
    }

    private void spawnVShape(int count, int hp, double speed) {
        int width = GameManager.getWidth();
        int enemyWidth = 60;
        int enemyHeight = 60;

        // Đảm bảo số lượng lẻ để V-shape cân đối
        if (count % 2 == 0) count++;

        int midIndex = count / 2;
        double spacingX = (double) (width - 100) / (count - 1);

        for (int i = 0; i < count; i++) {
            double x = 50 + i * spacingX;
            // Y tạo hình chữ V: vị trí ở giữa cao hơn (ít âm hơn) hoặc thấp hơn các vị trí 2 bên
            double distanceFromMid = Math.abs(i - midIndex);
            double y = -50 - (distanceFromMid * 60);

            gm.getEnemies().add(new Enemy(x, y, enemyWidth, enemyHeight, speed, imageEnemy, hp, Pattern.DOWN));
        }
    }

    private void spawnSweeps(int count, int hp, double speed) {
        int enemyWidth = 60;
        int enemyHeight = 60;

        for (int i = 0; i < count; i++) {
            if (i % 2 == 0) {
                // Xuất hiện bên trái chéo sang phải
                double x = -100 - (i * 80);
                double y = 40 + (i * 30);
                gm.getEnemies().add(new Enemy(x, y, enemyWidth, enemyHeight, speed, imageEnemy, hp, Pattern.SWEEP_LEFT_RIGHT));
            } else {
                // Xuất hiện bên phải chéo sang trái
                double x = GameManager.getWidth() + (i * 80);
                double y = 40 + (i * 30);
                gm.getEnemies().add(new Enemy(x, y, enemyWidth, enemyHeight, speed, imageEnemy, hp, Pattern.SWEEP_RIGHT_LEFT));
            }
        }
    }

    private void spawnCircles(int count, int hp, double speed) {
        int width = GameManager.getWidth();
        int enemyWidth = 60;
        int enemyHeight = 60;
        double spacingX = (double) (width - 200) / (count - 1);

        for (int i = 0; i < count; i++) {
            // X đều, Y ngẫu nhiên âm hoặc so le để tạo vòng cung
            double x = 100 + i * spacingX;
            double y = -80 - (i % 2 == 0 ? 0 : 50);
            gm.getEnemies().add(new Enemy(x, y, enemyWidth, enemyHeight, speed, imageEnemy, hp, Pattern.CIRCLE));
        }
    }

    private void spawnMiniBoss() {
        bossSpawned = true;
        // Mini Boss HP 40, kích thước nhỏ 0.7
        gm.spawnBoss(40, 1.2, 0.7);

        // Sinh thêm 2 đệ tử hộ tống bay thẳng xuống
        int enemyWidth = 60;
        int enemyHeight = 60;
        gm.getEnemies().add(new Enemy(150, -100, enemyWidth, enemyHeight, 35, imageEnemy, 3, Pattern.DOWN));
        gm.getEnemies().add(new Enemy(GameManager.getWidth() - 210, -100, enemyWidth, enemyHeight, 35, imageEnemy, 3, Pattern.DOWN));
    }

    private void spawnEliteMiniBoss() {
        bossSpawned = true;
        // Elite Mini-Boss HP 75, tốc độ 1.3, kích thước trung bình 0.85
        gm.spawnBoss(75, 1.3, 0.85);

        // Sinh thêm 4 đệ tử hộ tống hình chữ V bảo vệ
        int enemyWidth = 60;
        int enemyHeight = 60;
        gm.getEnemies().add(new Enemy(100, -120, enemyWidth, enemyHeight, 40, imageEnemy, 4, Pattern.DOWN));
        gm.getEnemies().add(new Enemy(200, -80, enemyWidth, enemyHeight, 40, imageEnemy, 4, Pattern.DOWN));
        gm.getEnemies().add(new Enemy(GameManager.getWidth() - 260, -80, enemyWidth, enemyHeight, 40, imageEnemy, 4, Pattern.DOWN));
        gm.getEnemies().add(new Enemy(GameManager.getWidth() - 160, -120, enemyWidth, enemyHeight, 40, imageEnemy, 4, Pattern.DOWN));
    }

    private void spawnUltimateBoss() {
        bossSpawned = true;
        // Ultimate Boss HP 180, kích thước khổng lồ 1.15
        gm.spawnBoss(180, 1.0, 1.15);

        // Sinh thêm 6 đệ tử càn quét chéo quấy rối người chơi
        int enemyWidth = 60;
        int enemyHeight = 60;
        for (int i = 0; i < 6; i++) {
            double x = (i % 2 == 0) ? -100 - (i * 60) : GameManager.getWidth() + (i * 60);
            Pattern p = (i % 2 == 0) ? Pattern.SWEEP_LEFT_RIGHT : Pattern.SWEEP_RIGHT_LEFT;
            gm.getEnemies().add(new Enemy(x, -50 - (i * 40), enemyWidth, enemyHeight, 45, imageEnemy, 5, p));
        }
    }

    public void drawTransition(Graphics g) {
        if (!transitioning) return;

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Nền mờ dải băng ngang màn hình
        g2.setColor(new Color(0, 0, 0, 150));
        g2.fillRect(0, GameManager.getHeight() / 2 - 80, GameManager.getWidth(), 160);

        // Viền neon kép cho dải băng
        g2.setColor(new Color(0, 255, 255, 200));
        g2.setStroke(new BasicStroke(3.0f));
        g2.drawLine(0, GameManager.getHeight() / 2 - 80, GameManager.getWidth(), GameManager.getHeight() / 2 - 80);
        g2.drawLine(0, GameManager.getHeight() / 2 + 80, GameManager.getWidth(), GameManager.getHeight() / 2 + 80);

        // Chữ WAVE X
        g2.setFont(new Font("Outfit", Font.BOLD, 46));
        String text = "WAVE " + currentWave;
        if (currentWave == 3) text = "WAVE 3: MINI-BOSS!";
        else if (currentWave == 6) text = "WAVE 6: ELITE MINI-BOSS!";
        else if (currentWave == 10) text = "WAVE 10: ULTIMATE BOSS!";
        
        FontMetrics fm = g2.getFontMetrics();
        int x = (GameManager.getWidth() - fm.stringWidth(text)) / 2;
        int y = GameManager.getHeight() / 2 + 15;

        // Vẽ đổ bóng chữ
        g2.setColor(new Color(0, 0, 0, 200));
        g2.drawString(text, x + 3, y + 3);

        // Vẽ chữ chính phát sáng màu cyan
        g2.setColor(new Color(0, 255, 255));
        g2.drawString(text, x, y);

        // Mô tả nhỏ dưới wave
        g2.setFont(new Font("Outfit", Font.PLAIN, 16));
        String desc = "Prepare yourself...";
        if (currentWave == 3 || currentWave == 6 || currentWave == 10) desc = "Warning! Extremely dangerous entity detected.";
        FontMetrics fmDesc = g2.getFontMetrics();
        int xDesc = (GameManager.getWidth() - fmDesc.stringWidth(desc)) / 2;
        int yDesc = y + 35;
        g2.setColor(new Color(200, 200, 200));
        g2.drawString(desc, xDesc, yDesc);

        g2.dispose();
    }

    public int getCurrentWave() { return currentWave; }
    public boolean isTransitioning() { return transitioning; }
}
