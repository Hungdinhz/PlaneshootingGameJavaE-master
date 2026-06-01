package main;

import base.Bullet;
import entities.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Objects;

public class GameManager implements KeyListener, MouseListener, MouseMotionListener {

    public static GameManager instance;

    // Trạng thái Game và Độ khó
    private GameState gameState = GameState.MENU;
    private Difficulty difficulty = Difficulty.MEDIUM;
    private WaveManager waveManager;

    private boolean checkWin = false;
    private boolean gameOver = false;
    private boolean isPaused = false;
    public int score = 0;
    JLabel label;

    private final GamePanel gamePanel;
    private graphics.Background background;

    // Background
    private static final int WIDTH = 700;
    private static final int HEIGHT = 800;
    private String bgPath = "/assets/images/background.jpg";

    // Player
    private Player player;
    private int playerWidth = 40;
    private int playerHeight = 46;
    private double playerX = (double) WIDTH / 2 - (double) playerWidth / 2;
    private double playerY = HEIGHT - 100;
    private final Image imagePlayer = new ImageIcon(Objects.requireNonNull(getClass().getResource("/assets/images/plane1.png"))).getImage();
    private double speedPlayer = 500;
    private int hpPlayer = 5;

    // Enemy
    private ArrayList<Enemy> enemys = new ArrayList<>();
    private int enemyWidth = 60;
    private int enemyHeight = 60;
    private double enemyX;
    private double enemyY = 0;
    private final Image imageEnemy = new ImageIcon(Objects.requireNonNull(getClass().getResource("/assets/images/enemy1.png"))).getImage();
    private double speedEnemy = 35;
    private int hpEnemy = 3;

    // BOSS
    private Boss boss;
    private boolean bossAppeared = false;
    private int bossWidth = WIDTH * 5 / 10;
    private int bossHeight = bossWidth * 8 / 10;
    private double bossX;
    private double bossY = - bossHeight;
    private final Image imageBoss = new ImageIcon(Objects.requireNonNull(getClass().getResource("/assets/images/boss.png"))).getImage();
    private double speedBoss = 30;
    private int hpBoss = 100;

    // Bullet Player
    private ArrayList<Bullet> playerBullets = new ArrayList<>();
    private int widthBulletPlayer = 15;
    private int heightBulletPlayer = 40;
    private double speedBulletPlayer = 800;
    private double oriSpeedBulletPlayer = speedBulletPlayer;
    private final Image imgBulletPlayer = new ImageIcon(Objects.requireNonNull(getClass().getResource("/assets/images/bullet1.png"))).getImage();
    private boolean multiBulletPlayer = false;

    // Bullet Enemy
    private ArrayList<Bullet> enemyBullets = new ArrayList<>();
    private int widthBulletEnemy = 20;
    private int heightBulletEnemy = 40;
    private double speedBulletEnemy = 450;
    private final Image imgBulletEnemy = new ImageIcon(Objects.requireNonNull(getClass().getResource("/assets/images/bullet3.png"))).getImage();

    // Bullet Boss
    private ArrayList<Bullet> bossBullets = new ArrayList<>();
    private int widthBulletboss = 20;
    private int heightBulletboss = 20;
    private double speedBulletboss = 500;
    private final Image imgBulletHoming = new ImageIcon(Objects.requireNonNull(getClass().getResource("/assets/images/bullet2.png"))).getImage();

    // damage
    private int damagePlayer = 1;
    private int damageBoss = 1;
    private int damageEnemy = 1;

    // Timer
    private double bulletTimerPlayer = 0;
    private double timePerShoot = 0.3;

    private double mBTimerPlayer = 0;
    private double timePerShootM = 0.75;

    private double timeCreateEnemy = 0.5;
    private double timerEnemy = 0;

    private double bulletTimerEnemy = 0;
    private double timePerShootE = 4.5;

    private double bulletTimerboss = 0;
    private double timePerShootBoss = 1;

    private double mBTimerBoss = 0;
    private double timePerShootMB = 5;

    // Hiệu ứng bom hủy diệt nhấp nháy màn hình
    private double flashTimer = 0;

    // Coordinates of mouse
    private int mouseX, mouseY;

    // Khu vực các nút bấm (Rectangles)
    // Main Menu Buttons
    private final Rectangle startBtn = new Rectangle(250, 300, 200, 50);
    private final Rectangle settingsBtn = new Rectangle(250, 370, 200, 50);
    private final Rectangle exitBtn = new Rectangle(250, 440, 200, 50);

    // Settings Menu Buttons
    private final Rectangle easyBtn = new Rectangle(250, 300, 200, 50);
    private final Rectangle mediumBtn = new Rectangle(250, 370, 200, 50);
    private final Rectangle hardBtn = new Rectangle(250, 440, 200, 50);
    private final Rectangle backBtn = new Rectangle(250, 530, 200, 50);

    // Pause Menu Buttons
    private final Rectangle resumeBtn = new Rectangle(250, 300, 200, 50);
    private final Rectangle restartBtn = new Rectangle(250, 370, 200, 50);
    private final Rectangle quitBtn = new Rectangle(250, 440, 200, 50);

    // Game Over Buttons
    private final Rectangle restartGObtn = new Rectangle(250, 400, 200, 50);
    private final Rectangle quitGObtn = new Rectangle(250, 470, 200, 50);

    // Pause Icon Button (In-Game)
    private final Rectangle pauseIconBtn = new Rectangle(WIDTH - 50, 20, 30, 30);

    // Skill Hotspots (In-Game HUD)
    private final Rectangle skill1Btn = new Rectangle(220, HEIGHT - 85, 60, 60);
    private final Rectangle skill2Btn = new Rectangle(320, HEIGHT - 85, 60, 60);
    private final Rectangle skill3Btn = new Rectangle(420, HEIGHT - 85, 60, 60);

    public GameManager() {
        instance = this;
        gamePanel = new GamePanel(this);
        waveManager = new WaveManager(this);
    }

    public void start() {
        gamePanel.init();
    }

    public void createObject() {
        background = new graphics.Background(bgPath);
        player = new Player(playerX, playerY, playerWidth, playerHeight, imagePlayer, speedPlayer, hpPlayer);
    }

    public void spawnBoss(int hp, double speedScale, double sizeScale) {
        bossAppeared = true;
        int w = (int)(bossWidth * sizeScale);
        int h = (int)(bossHeight * sizeScale);
        bossX = ((double) WIDTH / 2) - ((double) w / 2);
        bossY = - h;
        boss = new Boss(bossX, bossY, w, h, speedBoss * speedScale, imageBoss, hp);
    }

    public void spawnMiniBossConfig() {
        spawnBoss(40, 1.2, 1.0 / 1.5);
    }

    public void spawnUltimateBossConfig() {
        spawnBoss(120, 1.0, 1.0);
    }

    public void startGame() {
        // Dọn dẹp sạch sẽ các danh sách thực thể cũ tránh bị thừa kế
        enemys.clear();
        playerBullets.clear();
        enemyBullets.clear();
        bossBullets.clear();

        bossAppeared = false;
        boss = null;

        // Reset toàn bộ bộ đếm thời gian
        bulletTimerPlayer = 0;
        timerEnemy = 0;
        bulletTimerEnemy = 0;
        bulletTimerboss = 0;
        mBTimerBoss = 0;
        flashTimer = 0;

        // Áp dụng thông số theo độ khó
        int maxHp = 5;
        double speedP = 500;

        if (difficulty == Difficulty.EASY) {
            maxHp = 8;
            speedP = 550;
            damagePlayer = 2;
            speedEnemy = 25;
            timePerShootE = 5.5;
        } else if (difficulty == Difficulty.MEDIUM) {
            maxHp = 5;
            speedP = 500;
            damagePlayer = 1;
            speedEnemy = 35;
            timePerShootE = 4.5;
        } else if (difficulty == Difficulty.HARD) {
            maxHp = 3;
            speedP = 450;
            damagePlayer = 1;
            speedEnemy = 50;
            timePerShootE = 3.0;
        }

        hpPlayer = maxHp;
        speedPlayer = speedP;

        createObject();
        waveManager.reset();
        waveManager.startNextWave();

        score = 0;
        checkWin = false;
        gameOver = false;
        gameState = GameState.PLAYING;
        sound.SoundManager.playBackgroundMusic("assets/sounds/SoundBackground.wav");
    }

    public void resetGame() {
        startGame();
    }

    public void draw(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;

        if (gameState == GameState.MENU) {
            drawMainMenu(g2);
        } else if (gameState == GameState.SETTINGS) {
            drawSettingsMenu(g2);
        } else if (gameState == GameState.PLAYING || gameState == GameState.PAUSED || gameState == GameState.GAME_OVER) {
            // Vẽ game đang chạy
            background.draw(g2, WIDTH, HEIGHT);

            player.draw(g2);

            for (Enemy e : enemys) {
                e.draw(g2);
            }

            if (bossAppeared && boss != null) {
                boss.draw(g2);
                for (Bullet bullet : bossBullets) {
                    bullet.draw(g2);
                }
            }

            for (Bullet playerBullet : playerBullets) {
                playerBullet.draw(g2);
            }

            for (Bullet enemyBullet : enemyBullets) {
                enemyBullet.draw(g2);
            }

            // Vẽ hiệu ứng chuyển wave
            waveManager.drawTransition(g2);

            // Vẽ HUD UI
            drawHUD(g2);

            if (gameState == GameState.PAUSED) {
                drawPauseOverlay(g2);
            } else if (gameState == GameState.GAME_OVER) {
                drawGameOverOverlay(g2);
            }

            // Hiệu ứng chớp màn hình của Bom
            if (flashTimer > 0) {
                g2.setColor(new Color(255, 255, 255, (int) (flashTimer * 4.0 * 255)));
                g2.fillRect(0, 0, WIDTH, HEIGHT);
            }
        }
    }

    private void drawMainMenu(Graphics2D g2) {
        background.draw(g2, WIDTH, HEIGHT);

        // Phủ lớp đen mờ cho menu
        g2.setColor(new Color(10, 15, 30, 210));
        g2.fillRect(0, 0, WIDTH, HEIGHT);

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Tiêu đề game phát sáng
        g2.setFont(new Font("Outfit", Font.BOLD, 54));
        String title = "AIR FORCE NEON";
        FontMetrics fm = g2.getFontMetrics();
        int tx = (WIDTH - fm.stringWidth(title)) / 2;

        g2.setColor(new Color(0, 255, 255, 80));
        g2.drawString(title, tx + 3, 160 + 3);
        g2.setColor(new Color(0, 255, 255));
        g2.drawString(title, tx, 160);

        // Phụ đề
        g2.setFont(new Font("Outfit", Font.PLAIN, 18));
        String subtitle = "Premium OOP Plane Shooting Game";
        FontMetrics fmSub = g2.getFontMetrics();
        int tsx = (WIDTH - fmSub.stringWidth(subtitle)) / 2;
        g2.setColor(new Color(180, 200, 240));
        g2.drawString(subtitle, tsx, 205);

        // Vẽ các nút menu
        boolean startHover = startBtn.contains(mouseX, mouseY);
        boolean settingsHover = settingsBtn.contains(mouseX, mouseY);
        boolean exitHover = exitBtn.contains(mouseX, mouseY);

        drawButton(g2, startBtn, "START GAME", startHover, new Color(0, 255, 128));
        drawButton(g2, settingsBtn, "SETTINGS", settingsHover, new Color(0, 255, 255));
        drawButton(g2, exitBtn, "EXIT", exitHover, new Color(255, 0, 128));
    }

    private void drawSettingsMenu(Graphics2D g2) {
        background.draw(g2, WIDTH, HEIGHT);
        g2.setColor(new Color(10, 15, 30, 210));
        g2.fillRect(0, 0, WIDTH, HEIGHT);

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setFont(new Font("Outfit", Font.BOLD, 36));
        String title = "GAME SETTINGS";
        FontMetrics fm = g2.getFontMetrics();
        int tx = (WIDTH - fm.stringWidth(title)) / 2;
        g2.setColor(new Color(0, 255, 255));
        g2.drawString(title, tx, 150);

        g2.setFont(new Font("Outfit", Font.PLAIN, 18));
        g2.setColor(Color.WHITE);
        String labelDiff = "Select Game Difficulty:";
        FontMetrics fmLab = g2.getFontMetrics();
        g2.drawString(labelDiff, (WIDTH - fmLab.stringWidth(labelDiff)) / 2, 230);

        boolean easyHover = easyBtn.contains(mouseX, mouseY);
        boolean mediumHover = mediumBtn.contains(mouseX, mouseY);
        boolean hardHover = hardBtn.contains(mouseX, mouseY);
        boolean backHover = backBtn.contains(mouseX, mouseY);

        drawButton(g2, easyBtn, "EASY" + (difficulty == Difficulty.EASY ? " [Active]" : ""), easyHover, new Color(0, 255, 128));
        drawButton(g2, mediumBtn, "MEDIUM" + (difficulty == Difficulty.MEDIUM ? " [Active]" : ""), mediumHover, new Color(255, 200, 0));
        drawButton(g2, hardBtn, "HARD" + (difficulty == Difficulty.HARD ? " [Active]" : ""), hardHover, new Color(255, 0, 128));
        drawButton(g2, backBtn, "BACK TO MENU", backHover, new Color(200, 200, 200));
    }

    private void drawPauseOverlay(Graphics2D g2) {
        g2.setColor(new Color(10, 15, 30, 180));
        g2.fillRect(0, 0, WIDTH, HEIGHT);

        g2.setFont(new Font("Outfit", Font.BOLD, 46));
        String title = "GAME PAUSED";
        FontMetrics fm = g2.getFontMetrics();
        int tx = (WIDTH - fm.stringWidth(title)) / 2;
        g2.setColor(new Color(0, 255, 255));
        g2.drawString(title, tx, 200);

        boolean resumeHover = resumeBtn.contains(mouseX, mouseY);
        boolean restartHover = restartBtn.contains(mouseX, mouseY);
        boolean quitHover = quitBtn.contains(mouseX, mouseY);

        drawButton(g2, resumeBtn, "RESUME", resumeHover, new Color(0, 255, 128));
        drawButton(g2, restartBtn, "RESTART", restartHover, new Color(0, 255, 255));
        drawButton(g2, quitBtn, "QUIT TO MENU", quitHover, new Color(255, 0, 128));
    }

    private void drawGameOverOverlay(Graphics2D g2) {
        g2.setColor(new Color(10, 15, 30, 200));
        g2.fillRect(0, 0, WIDTH, HEIGHT);

        String title = checkWin ? "VICTORY!" : "GAME OVER";
        Color titleColor = checkWin ? new Color(0, 255, 128) : new Color(255, 0, 128);

        g2.setFont(new Font("Outfit", Font.BOLD, 54));
        FontMetrics fm = g2.getFontMetrics();
        int tx = (WIDTH - fm.stringWidth(title)) / 2;

        g2.setColor(new Color(titleColor.getRed(), titleColor.getGreen(), titleColor.getBlue(), 80));
        g2.drawString(title, tx + 3, 200 + 3);
        g2.setColor(titleColor);
        g2.drawString(title, tx, 200);

        g2.setFont(new Font("Outfit", Font.BOLD, 24));
        String scoreStr = "FINAL SCORE: " + score;
        FontMetrics fmS = g2.getFontMetrics();
        g2.setColor(Color.WHITE);
        g2.drawString(scoreStr, (WIDTH - fmS.stringWidth(scoreStr)) / 2, 270);

        g2.setFont(new Font("Outfit", Font.PLAIN, 18));
        String progressStr = "Difficulty: " + difficulty.name() + " | Wave: " + waveManager.getCurrentWave();
        FontMetrics fmP = g2.getFontMetrics();
        g2.setColor(new Color(180, 200, 240));
        g2.drawString(progressStr, (WIDTH - fmP.stringWidth(progressStr)) / 2, 310);

        boolean restartHover = restartGObtn.contains(mouseX, mouseY);
        boolean quitHover = quitGObtn.contains(mouseX, mouseY);

        drawButton(g2, restartGObtn, "RESTART GAME", restartHover, new Color(0, 255, 255));
        drawButton(g2, quitGObtn, "QUIT TO MENU", quitHover, new Color(255, 0, 128));
    }

    private void drawButton(Graphics2D g2, Rectangle rect, String text, boolean isHovered, Color neonColor) {
        if (isHovered) {
            g2.setColor(new Color(neonColor.getRed(), neonColor.getGreen(), neonColor.getBlue(), 40));
            g2.fillRoundRect(rect.x - 4, rect.y - 4, rect.width + 8, rect.height + 8, 15, 15);
        }

        g2.setColor(new Color(15, 25, 45, 230));
        g2.fillRoundRect(rect.x, rect.y, rect.width, rect.height, 15, 15);

        if (isHovered) {
            g2.setColor(neonColor);
            g2.setStroke(new BasicStroke(2.5f));
        } else {
            g2.setColor(new Color(neonColor.getRed(), neonColor.getGreen(), neonColor.getBlue(), 120));
            g2.setStroke(new BasicStroke(1.5f));
        }
        g2.drawRoundRect(rect.x, rect.y, rect.width, rect.height, 15, 15);

        g2.setFont(new Font("Outfit", Font.BOLD, 18));
        FontMetrics fm = g2.getFontMetrics();
        int tx = rect.x + (rect.width - fm.stringWidth(text)) / 2;
        int ty = rect.y + (rect.height + fm.getAscent() - fm.getDescent()) / 2;

        g2.setColor(isHovered ? Color.WHITE : new Color(200, 220, 255));
        g2.drawString(text, tx, ty);
    }

    private void drawHUD(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // --- HEALTH & SCORE (Top Left Box) ---
        g2.setColor(new Color(15, 25, 45, 180));
        g2.fillRoundRect(15, 15, 240, 75, 15, 15);
        g2.setColor(new Color(0, 255, 255, 50));
        g2.setStroke(new BasicStroke(1.0f));
        g2.drawRoundRect(15, 15, 240, 75, 15, 15);

        int hp = player.getHp();
        int maxHp = (difficulty == Difficulty.EASY) ? 8 : ((difficulty == Difficulty.HARD) ? 3 : 5);
        if (hp < 0) hp = 0;
        if (hp > maxHp) hp = maxHp;
        double hpPercent = (double) hp / maxHp;

        g2.setFont(new Font("Outfit", Font.BOLD, 14));
        g2.setColor(new Color(200, 220, 255));
        g2.drawString("HP: " + hp + " / " + maxHp, 30, 35);

        g2.setColor(new Color(40, 45, 55));
        g2.fillRoundRect(30, 42, 210, 12, 6, 6);

        if (hpPercent > 0) {
            Color hpColor = hpPercent > 0.5 ? new Color((int)((1 - hpPercent)*2*255), 255, 0) : new Color(255, (int)(hpPercent*2*255), 0);
            g2.setColor(hpColor);
            g2.fillRoundRect(30, 42, (int)(210 * hpPercent), 12, 6, 6);
        }

        g2.setFont(new Font("Outfit", Font.BOLD, 14));
        g2.setColor(Color.WHITE);
        g2.drawString("SCORE: " + score, 30, 75);

        // --- WAVE DISPLAY (Top Center Box) ---
        g2.setColor(new Color(15, 25, 45, 180));
        g2.fillRoundRect(WIDTH / 2 - 60, 15, 120, 40, 12, 12);
        g2.setColor(new Color(0, 255, 255, 50));
        g2.drawRoundRect(WIDTH / 2 - 60, 15, 120, 40, 12, 12);

        g2.setFont(new Font("Outfit", Font.BOLD, 16));
        String waveText = "WAVE " + waveManager.getCurrentWave();
        FontMetrics fmWave = g2.getFontMetrics();
        g2.setColor(new Color(0, 255, 255));
        g2.drawString(waveText, WIDTH / 2 - fmWave.stringWidth(waveText) / 2, 40);

        // --- BOSS HP BAR (Top Center, below Wave Display) ---
        if (bossAppeared && boss != null) {
            int bossHp = boss.getHp();
            int maxBossHp = boss.getMaxHp();
            if (bossHp < 0) bossHp = 0;
            if (bossHp > maxBossHp) bossHp = maxBossHp;
            double bossHpPercent = (double) bossHp / maxBossHp;

            int barWidth = 360;
            int barHeight = 12;
            int barX = WIDTH / 2 - barWidth / 2;
            int barY = 68;

            // Container
            g2.setColor(new Color(15, 25, 45, 180));
            g2.fillRoundRect(barX - 10, barY - 18, barWidth + 20, barHeight + 26, 8, 8);
            g2.setColor(new Color(255, 0, 100, 60));
            g2.setStroke(new BasicStroke(1.0f));
            g2.drawRoundRect(barX - 10, barY - 18, barWidth + 20, barHeight + 26, 8, 8);

            // HP text
            g2.setFont(new Font("Outfit", Font.BOLD, 11));
            g2.setColor(new Color(255, 100, 150));
            String bossHpStr = "BOSS HP: " + bossHp + " / " + maxBossHp;
            FontMetrics fmBoss = g2.getFontMetrics();
            g2.drawString(bossHpStr, WIDTH / 2 - fmBoss.stringWidth(bossHpStr) / 2, barY - 5);

            // Bar background
            g2.setColor(new Color(40, 30, 35));
            g2.fillRoundRect(barX, barY, barWidth, barHeight, 6, 6);

            // Bar fill (glowing pink-red gradient shine)
            if (bossHpPercent > 0) {
                g2.setColor(new Color(255, 0, 100));
                g2.fillRoundRect(barX, barY, (int)(barWidth * bossHpPercent), barHeight, 6, 6);

                g2.setColor(new Color(255, 150, 180, 180));
                g2.fillRect(barX, barY + 2, (int)(barWidth * bossHpPercent), 2);
            }
        }

        // --- PAUSE ICON BUTTON (Top Right) ---
        boolean pauseHover = pauseIconBtn.contains(mouseX, mouseY);
        g2.setColor(new Color(15, 25, 45, 200));
        g2.fillOval(pauseIconBtn.x, pauseIconBtn.y, pauseIconBtn.width, pauseIconBtn.height);

        g2.setColor(pauseHover ? new Color(0, 255, 255) : new Color(0, 255, 255, 120));
        g2.setStroke(new BasicStroke(pauseHover ? 2.0f : 1.2f));
        g2.drawOval(pauseIconBtn.x, pauseIconBtn.y, pauseIconBtn.width, pauseIconBtn.height);

        g2.setColor(pauseHover ? Color.WHITE : new Color(200, 220, 255));
        g2.fillRect(pauseIconBtn.x + 9, pauseIconBtn.y + 9, 3, 12);
        g2.fillRect(pauseIconBtn.x + 18, pauseIconBtn.y + 9, 3, 12);

        // --- SKILL BAR HUD (Bottom Center) ---
        drawSkillIcon(g2, skill1Btn, "1", "SPREAD", player.getSpreadCooldown(), Player.SPREAD_COOLDOWN_MAX, new Color(0, 255, 128));
        drawSkillIcon(g2, skill2Btn, "2", "SHIELD", player.getShieldCooldown(), Player.SHIELD_COOLDOWN_MAX, new Color(0, 255, 255));
        drawSkillIcon(g2, skill3Btn, "3", "BOMB", player.getBombCooldown(), Player.BOMB_COOLDOWN_MAX, new Color(255, 0, 128));
    }

    private void drawSkillIcon(Graphics2D g2, Rectangle rect, String key, String name, double currentCd, double maxCd, Color themeColor) {
        boolean hover = rect.contains(mouseX, mouseY);

        g2.setColor(new Color(15, 25, 45, 220));
        g2.fillRoundRect(rect.x, rect.y, rect.width, rect.height, 12, 12);

        boolean onCd = currentCd > 0;
        if (onCd) {
            double cdPct = currentCd / maxCd;
            g2.setColor(new Color(10, 12, 18, 180));
            g2.fillRoundRect(rect.x, rect.y, rect.width, rect.height, 12, 12);

            g2.setColor(new Color(themeColor.getRed(), themeColor.getGreen(), themeColor.getBlue(), 60));
            g2.fillArc(rect.x + 5, rect.y + 5, rect.width - 10, rect.height - 10, 90, (int) (-360 * cdPct));

            g2.setFont(new Font("Outfit", Font.BOLD, 15));
            String cdStr = String.format("%.1fs", currentCd);
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(Color.YELLOW);
            g2.drawString(cdStr, rect.x + (rect.width - fm.stringWidth(cdStr)) / 2, rect.y + (rect.height + fm.getAscent() - fm.getDescent()) / 2 + 5);
        } else {
            g2.setColor(hover ? themeColor : new Color(themeColor.getRed(), themeColor.getGreen(), themeColor.getBlue(), 120));
            g2.setStroke(new BasicStroke(hover ? 2.5f : 1.2f));
            g2.drawRoundRect(rect.x, rect.y, rect.width, rect.height, 12, 12);

            g2.setColor(themeColor);
            g2.fillOval(rect.x + rect.width - 12, rect.y + 6, 6, 6);
        }

        g2.setFont(new Font("Outfit", Font.BOLD, 10));
        FontMetrics fmName = g2.getFontMetrics();
        g2.setColor(onCd ? new Color(130, 140, 160) : new Color(200, 220, 255));
        g2.drawString(name, rect.x + (rect.width - fmName.stringWidth(name)) / 2, rect.y + 20);

        g2.setFont(new Font("Outfit", Font.BOLD, 12));
        FontMetrics fmKey = g2.getFontMetrics();
        g2.setColor(onCd ? new Color(130, 140, 160) : Color.WHITE);
        g2.drawString("[" + key + "]", rect.x + (rect.width - fmKey.stringWidth("[" + key + "]")) / 2, rect.y + 45);
    }

    public void update(double delta) {
        if (gameState != GameState.PLAYING) return;

        if (flashTimer > 0) {
            flashTimer -= delta;
            if (flashTimer < 0) flashTimer = 0;
        }

        checkCollisions();

        player.update(delta);

        // Wave Manager update
        waveManager.update(delta);

        for (Enemy enemy : enemys) {
            enemy.update(delta);
        }

        if (bossAppeared && boss != null) {
            boss.update(delta);
        }

        // Tự động bắn đạn của player
        bulletTimerPlayer += delta;
        if (bulletTimerPlayer >= timePerShoot) {
            bulletTimerPlayer = 0;
            playerBullets.add(player.shoot(widthBulletPlayer, heightBulletPlayer, speedBulletPlayer, imgBulletPlayer, damagePlayer));
        }

        // Địch bắn đạn tự động (Chỉ bắn khi đã vào màn hình)
        bulletTimerEnemy += delta;
        if (bulletTimerEnemy >= timePerShootE) {
            bulletTimerEnemy = 0;
            for (Enemy enemy : enemys) {
                if (enemy.getY() > 0) {
                    enemyBullets.add(enemy.shoot(widthBulletEnemy, heightBulletEnemy, speedBulletEnemy, imgBulletEnemy, damageEnemy));
                }
            }
        }

        // Boss bắn đạn tự động
        if (bossAppeared && boss != null) {
            bulletTimerboss += delta;
            if (bulletTimerboss >= timePerShootBoss) {
                bulletTimerboss = 0;
                bossBullets.add(boss.shootNormal(boss.getX() + (double) boss.getWidth() / 2 - (double) widthBulletboss / 2, boss.getY() + boss.getHeight(), widthBulletEnemy, heightBulletEnemy, speedBulletboss, imgBulletEnemy, damageBoss));
                bossBullets.add(boss.shootHoming(boss.getX() - (double) widthBulletboss / 2, boss.getY() + boss.getHeight(), widthBulletboss, heightBulletboss, speedBulletboss, imgBulletHoming, damageBoss));
                bossBullets.add(boss.shootHoming(boss.getX() + boss.getWidth() - (double) widthBulletboss / 2, boss.getY() + boss.getHeight(), widthBulletboss, heightBulletboss, speedBulletboss, imgBulletHoming, damageBoss));
            }

            mBTimerBoss += delta;
            if (mBTimerBoss >= timePerShootMB) {
                MultiBullet mBBoss = new MultiBullet(boss.getX() + (double) boss.getWidth() / 2 - (double) widthBulletboss / 2, boss.getY() + boss.getHeight(), widthBulletEnemy, heightBulletEnemy, speedBulletboss / 2, imgBulletEnemy, damageBoss, 4, "enemy");
                bossBullets.addAll(mBBoss.getBullets());
                mBTimerBoss = 0;
            }
        }

        // Cập nhật đạn của Player
        for (int i = 0; i < playerBullets.size(); i++) {
            Bullet bullet = playerBullets.get(i);
            if (bullet instanceof HomingBullet homingBullet) {
                if (!enemys.isEmpty()) {
                    homingBullet.update(enemys.getFirst(), delta);
                } else if (bossAppeared && boss != null) {
                    homingBullet.update(boss, delta);
                } else {
                    homingBullet.update(delta);
                }
            } else {
                bullet.update(delta);
            }

            if (bullet.isOutOfScreen()) {
                playerBullets.remove(i);
                i--;
            }
        }

        // Cập nhật đạn của Enemy
        for (int i = 0; i < enemyBullets.size(); i++) {
            Bullet bullet = enemyBullets.get(i);
            if (bullet instanceof HomingBullet homingBullet) {
                homingBullet.update(player, delta);
            } else {
                bullet.update(delta);
            }

            if (bullet.isOutOfScreen()) {
                enemyBullets.remove(i);
                i--;
            }
        }

        // Cập nhật đạn của Boss
        for (int i = bossBullets.size() - 1; i >= 0; i--) {
            Bullet bullet = bossBullets.get(i);
            if (bullet instanceof HomingBullet homingBullet) {
                homingBullet.update(player, delta);
            } else {
                bullet.update(delta);
            }

            if (bullet.isOutOfScreen()) {
                bossBullets.remove(i);
            }
        }
    }

    public void triggerGameOver(boolean win) {
        checkWin = win;
        gameState = GameState.GAME_OVER;
        gameOver = true;
        sound.SoundManager.stopBackgroundMusic();
        if (!win) {
            sound.SoundManager.playSoundEffect("assets/sounds/gameOver.wav");
        }
    }

    public void checkCollisions() {
        // Đạn player trúng địch thường
        Iterator<Bullet> bulletPlayer = playerBullets.iterator();
        while (bulletPlayer.hasNext()) {
            Bullet playerBullet = bulletPlayer.next();
            Iterator<Enemy> enemyIterator = enemys.iterator();
            while (enemyIterator.hasNext()) {
                Enemy e = enemyIterator.next();
                if (playerBullet.getBounds().intersects(e.getBounds())) {
                    e.takeDamage(playerBullet.getDamage());
                    bulletPlayer.remove();

                    if (e.isDead()) {
                        enemyIterator.remove();
                        score += 10;
                        sound.SoundManager.playSoundEffect("assets/sounds/explosion.wav");
                    }
                    break;
                }
            }
        }

        // Địch thường đâm trúng player
        Iterator<Enemy> enemyIterator = enemys.iterator();
        while (enemyIterator.hasNext()) {
            Enemy e = enemyIterator.next();
            if (e.getBounds().intersects(player.getBounds())) {
                player.takeDamage(damageEnemy * 2);
                enemyIterator.remove();
                score += 20;
                sound.SoundManager.playSoundEffect("assets/sounds/explosion.wav");
                if (player.isDead()) {
                    triggerGameOver(false);
                    return;
                }
            }
        }

        // Đạn địch trúng player
        Iterator<Bullet> bulletEIterator = enemyBullets.iterator();
        while (bulletEIterator.hasNext()) {
            Bullet eb = bulletEIterator.next();
            if (eb.getBounds().intersects(player.getBounds())) {
                player.takeDamage(eb.getDamage());
                bulletEIterator.remove();
                if (player.isDead()) {
                    sound.SoundManager.playSoundEffect("assets/sounds/explosion.wav");
                    triggerGameOver(false);
                    return;
                }
            }
        }

        // Va chạm liên quan tới Boss
        if (bossAppeared && boss != null) {
            // Đạn player trúng Boss
            Iterator<Bullet> bulletP = playerBullets.iterator();
            while (bulletP.hasNext()) {
                Bullet pb = bulletP.next();
                if (pb.getBounds().intersects(boss.getBounds())) {
                    boss.takeDamage(pb.getDamage());
                    bulletP.remove();
                    if (boss.isDead()) {
                        sound.SoundManager.playSoundEffect("assets/sounds/explosion.wav");
                        if (waveManager.getCurrentWave() == 3) {
                            boss = null;
                            bossAppeared = false;
                            score += 150;
                        } else if (waveManager.getCurrentWave() == 6) {
                            boss = null;
                            bossAppeared = false;
                            score += 300;
                        } else if (waveManager.getCurrentWave() >= 10) {
                            triggerGameOver(true);
                            score += 1000;
                        } else {
                            boss = null;
                            bossAppeared = false;
                            score += 200;
                        }
                        return;
                    }
                }
            }

            // Đạn Boss trúng player
            Iterator<Bullet> bulletB = bossBullets.iterator();
            while (bulletB.hasNext()) {
                Bullet bb = bulletB.next();
                if (bb.getBounds().intersects(player.getBounds())) {
                    player.takeDamage(bb.getDamage());
                    bulletB.remove();
                    if (player.isDead()) {
                        sound.SoundManager.playSoundEffect("assets/sounds/explosion.wav");
                        triggerGameOver(false);
                        return;
                    }
                }
            }

            // Boss đâm trúng player
            if (boss.getBounds().intersects(player.getBounds())) {
                player.takeDamage(player.getHp());
                sound.SoundManager.playSoundEffect("assets/sounds/explosion.wav");
                triggerGameOver(false);
                return;
            }
        }
    }

    public void useSkill1() {
        if (gameState != GameState.PLAYING) return;
        if (player.activateSpreadShot()) {
            double baseAngleSpeed = speedBulletPlayer;
            Bullet b1 = new PlayerBullet(player.getX() + (double) player.getWidth() / 2 - 5, player.getY(), widthBulletPlayer, heightBulletPlayer, baseAngleSpeed, imgBulletPlayer, damagePlayer);
            Bullet b2 = new PlayerBullet(player.getX() + (double) player.getWidth() / 2 - 5, player.getY(), widthBulletPlayer, heightBulletPlayer, baseAngleSpeed, imgBulletPlayer, damagePlayer);
            b2.setDx(-120);
            Bullet b3 = new PlayerBullet(player.getX() + (double) player.getWidth() / 2 - 5, player.getY(), widthBulletPlayer, heightBulletPlayer, baseAngleSpeed, imgBulletPlayer, damagePlayer);
            b3.setDx(120);
            Bullet b4 = new PlayerBullet(player.getX() + (double) player.getWidth() / 2 - 5, player.getY(), widthBulletPlayer, heightBulletPlayer, baseAngleSpeed, imgBulletPlayer, damagePlayer);
            b4.setDx(-240);
            Bullet b5 = new PlayerBullet(player.getX() + (double) player.getWidth() / 2 - 5, player.getY(), widthBulletPlayer, heightBulletPlayer, baseAngleSpeed, imgBulletPlayer, damagePlayer);
            b5.setDx(240);

            playerBullets.add(b1);
            playerBullets.add(b2);
            playerBullets.add(b3);
            playerBullets.add(b4);
            playerBullets.add(b5);
        }
    }

    public void useSkill2() {
        if (gameState != GameState.PLAYING) return;
        player.activateShield();
    }

    public void useSkill3() {
        if (gameState != GameState.PLAYING) return;
        if (player.activateBomb()) {
            enemyBullets.clear();
            bossBullets.clear();
            for (Enemy e : enemys) {
                e.takeDamage(15);
            }
            if (bossAppeared && boss != null) {
                boss.takeDamage(15);
            }
            flashTimer = 0.25;
        }
    }

    @Override
    public void keyPressed(KeyEvent e) {
        if (gameState == GameState.PLAYING) {
            player.keyPressed(e);

            if (e.getKeyCode() == KeyEvent.VK_1 || e.getKeyCode() == KeyEvent.VK_J) {
                useSkill1();
            }
            if (e.getKeyCode() == KeyEvent.VK_2 || e.getKeyCode() == KeyEvent.VK_K) {
                useSkill2();
            }
            if (e.getKeyCode() == KeyEvent.VK_3 || e.getKeyCode() == KeyEvent.VK_L) {
                useSkill3();
            }

            if (e.getKeyCode() == KeyEvent.VK_SPACE && multiBulletPlayer) {
                MultiBullet mBPlayer = new MultiBullet(player.getX(), player.getY(), widthBulletPlayer, heightBulletPlayer, speedBulletPlayer, imgBulletPlayer, damagePlayer, 6, "player");
                playerBullets.addAll(mBPlayer.getBullets());
                multiBulletPlayer = false;
            }
        }

        // Tạm dừng game bằng ESC hoặc P
        if (e.getKeyCode() == KeyEvent.VK_ESCAPE || e.getKeyCode() == KeyEvent.VK_P) {
            if (gameState == GameState.PLAYING) {
                gameState = GameState.PAUSED;
            } else if (gameState == GameState.PAUSED) {
                gameState = GameState.PLAYING;
            }
        }

        // Reset game bằng phím R khi Game Over
        if (gameState == GameState.GAME_OVER && e.getKeyCode() == KeyEvent.VK_R) {
            resetGame();
        }
    }

    @Override
    public void keyTyped(KeyEvent e) {}

    @Override
    public void keyReleased(KeyEvent e) {
        if (player != null) {
            player.keyReleased(e);
        }
    }

    // --- MOUSE LISTENERS ---
    @Override
    public void mousePressed(MouseEvent e) {
        if (e.getSource() instanceof Component comp) {
            comp.requestFocusInWindow();
        }

        int mx = e.getX();
        int my = e.getY();

        if (gameState == GameState.MENU) {
            if (startBtn.contains(mx, my)) {
                startGame();
            } else if (settingsBtn.contains(mx, my)) {
                gameState = GameState.SETTINGS;
            } else if (exitBtn.contains(mx, my)) {
                System.exit(0);
            }
        } else if (gameState == GameState.SETTINGS) {
            if (easyBtn.contains(mx, my)) {
                difficulty = Difficulty.EASY;
            } else if (mediumBtn.contains(mx, my)) {
                difficulty = Difficulty.MEDIUM;
            } else if (hardBtn.contains(mx, my)) {
                difficulty = Difficulty.HARD;
            } else if (backBtn.contains(mx, my)) {
                gameState = GameState.MENU;
            }
        } else if (gameState == GameState.PAUSED) {
            if (resumeBtn.contains(mx, my)) {
                gameState = GameState.PLAYING;
            } else if (restartBtn.contains(mx, my)) {
                resetGame();
            } else if (quitBtn.contains(mx, my)) {
                gameState = GameState.MENU;
            }
        } else if (gameState == GameState.GAME_OVER) {
            if (restartGObtn.contains(mx, my)) {
                resetGame();
            } else if (quitGObtn.contains(mx, my)) {
                gameState = GameState.MENU;
                sound.SoundManager.playBackgroundMusic("assets/sounds/SoundBackground.wav");
            }
        } else if (gameState == GameState.PLAYING) {
            if (pauseIconBtn.contains(mx, my)) {
                gameState = GameState.PAUSED;
            } else if (skill1Btn.contains(mx, my)) {
                useSkill1();
            } else if (skill2Btn.contains(mx, my)) {
                useSkill2();
            } else if (skill3Btn.contains(mx, my)) {
                useSkill3();
            }
        }
    }

    @Override
    public void mouseClicked(MouseEvent e) {}
    @Override
    public void mouseReleased(MouseEvent e) {}
    @Override
    public void mouseEntered(MouseEvent e) {}
    @Override
    public void mouseExited(MouseEvent e) {}

    @Override
    public void mouseDragged(MouseEvent e) {
        mouseX = e.getX();
        mouseY = e.getY();
    }

    @Override
    public void mouseMoved(MouseEvent e) {
        mouseX = e.getX();
        mouseY = e.getY();
    }

    // --- GETTERS & SETTERS ---
    public static int getWidth() { return WIDTH; }
    public static int getHeight() { return HEIGHT; }
    public boolean isGameOver() { return gameOver; }
    public boolean isCheckWin() { return checkWin; }
    public Player getPlayer() { return player; }
    public Difficulty getDifficulty() { return difficulty; }
    public Image getImgBulletHoming() { return imgBulletHoming; }
    public ArrayList<Enemy> getEnemies() { return enemys; }
    public Boss getBoss() { return boss; }
    public boolean isBossAppeared() { return bossAppeared; }
    public boolean isPaused() { return gameState == GameState.PAUSED; }
}
