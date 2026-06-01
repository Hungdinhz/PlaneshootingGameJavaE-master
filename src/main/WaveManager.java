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
                // Đội hình càn quét Sweep (6 con): 3 con từ trái sang, 3 con từ phải sang
                spawnSweeps(6, baseHp, baseSpeed);
                break;
            case 3:
                // Wave 3: Mini-Boss xuất hiện
                spawnMiniBoss();
                break;
            case 4:
                // Đội hình bao vây Circle xoắn ốc (8 con)
                spawnCircles(8, baseHp, baseSpeed);
                break;
            case 5:
                // Wave 5: Ultimate Boss xuất hiện
                spawnUltimateBoss();
                break;
            default:
                // Các wave sau là vô hạn, chọn ngẫu nhiên đội hình và tăng dần chỉ số
                int randomPattern = (int) (Math.random() * 3);
                int count = 5 + (currentWave - 5);
                if (count > 12) count = 12; // giới hạn số lượng quái
                int hp = (int) (baseHp + (currentWave - 5) * 0.5);
                double speed = baseSpeed + (currentWave - 5) * 3;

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
        // Mini boss là một con Boss nhưng nhỏ hơn và ít máu hơn
        gm.spawnMiniBossConfig();
    }

    private void spawnUltimateBoss() {
        bossSpawned = true;
        gm.spawnUltimateBossConfig();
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
        if (currentWave == 3) text = "WAVE 3: MINI-BOSS APPEARS!";
        else if (currentWave == 5) text = "WAVE 5: ULTIMATE BOSS!";
        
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
        if (currentWave == 3 || currentWave == 5) desc = "Warning! Extremely dangerous entity detected.";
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
