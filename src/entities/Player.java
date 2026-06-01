package entities;

import base.Bullet;
import base.Plane;
import main.GameManager;

import java.awt.*;
import java.awt.event.KeyEvent;

public class Player extends Plane {
    private boolean movingLeft, movingRight, movingUp, movingDown;

    // Cooldown constants
    public static final double SPREAD_COOLDOWN_MAX = 5.0;
    public static final double SHIELD_COOLDOWN_MAX = 12.0;
    public static final double BOMB_COOLDOWN_MAX = 20.0;
    public static final double SHIELD_DURATION_MAX = 4.0;

    // Cooldown timers
    private double spreadCooldown = 0;
    private double shieldCooldown = 0;
    private double bombCooldown = 0;
    private double shieldTimeRemaining = 0;
    private boolean isShieldActive = false;

    public Player(double x, double y, int width, int height, Image image, double speed, int hp) {
        super(x, y, width, height, speed, image, hp);
    }

    private void move(double dx, double dy) {
        double newX = getX() + dx * getSpeed();
        double newY = getY() + dy * getSpeed();

        // Giới hạn trong màn hình
        if (newX < 0) newX = 0;
        if (newX + getWidth() > GameManager.getWidth())
            newX = GameManager.getWidth() - getWidth();

        if (newY < 0) newY = 0;
        if (newY + getHeight() > GameManager.getHeight())
            newY = GameManager.getHeight() - getHeight();

        setX(newX);
        setY(newY);
    }

    private void updateMovement(double delta) {
        double dx = 0, dy = 0;
        if (movingLeft) dx = -1;
        if (movingRight) dx = 1;
        if (movingUp) dy = -1;
        if (movingDown) dy = 1;

        move(dx * delta, dy * delta);
    }

    @Override
    public void update(double delta) {
        updateMovement(delta);

        // Cập nhật thời gian hồi chiêu
        if (spreadCooldown > 0) {
            spreadCooldown -= delta;
            if (spreadCooldown < 0) spreadCooldown = 0;
        }
        if (shieldCooldown > 0) {
            shieldCooldown -= delta;
            if (shieldCooldown < 0) shieldCooldown = 0;
        }
        if (bombCooldown > 0) {
            bombCooldown -= delta;
            if (bombCooldown < 0) bombCooldown = 0;
        }

        // Cập nhật khiên bảo vệ
        if (isShieldActive) {
            shieldTimeRemaining -= delta;
            if (shieldTimeRemaining <= 0) {
                shieldTimeRemaining = 0;
                isShieldActive = false;
            }
        }
    }

    @Override
    public void draw(Graphics g) {
        g.drawImage(getImage(), (int) getX(), (int) getY(), getWidth(), getHeight(), null);

        if (isShieldActive) {
            // Vẽ vòng khiên neon phát sáng xung quanh player
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int centerX = (int) (getX() + getWidth() / 2);
            int centerY = (int) (getY() + getHeight() / 2);
            int radius = (int) (Math.max(getWidth(), getHeight()) * 0.85);

            // Hiệu ứng nhấp nháy neon dựa trên thời gian còn lại
            float alphaPulse = (float) (0.2 + 0.15 * Math.sin(shieldTimeRemaining * 12));
            if (alphaPulse < 0) alphaPulse = 0f;
            if (alphaPulse > 1) alphaPulse = 1f;

            g2.setColor(new Color(0, 255, 255, (int)(alphaPulse * 255)));
            g2.setStroke(new BasicStroke(4.0f));
            g2.drawOval(centerX - radius, centerY - radius, radius * 2, radius * 2);

            // Lớp fill mờ bên trong
            g2.setColor(new Color(0, 255, 255, 40));
            g2.fillOval(centerX - radius, centerY - radius, radius * 2, radius * 2);
            g2.dispose();
        }
    }

    @Override
    public void takeDamage(int damage) {
        if (isShieldActive) {
            return; // Khiên đang hoạt động, chặn mọi sát thương
        }
        super.takeDamage(damage);
    }

    // Kích hoạt các kỹ năng
    public boolean activateSpreadShot() {
        if (spreadCooldown <= 0) {
            spreadCooldown = SPREAD_COOLDOWN_MAX;
            return true;
        }
        return false;
    }

    public boolean activateShield() {
        if (shieldCooldown <= 0) {
            shieldCooldown = SHIELD_COOLDOWN_MAX;
            shieldTimeRemaining = SHIELD_DURATION_MAX;
            isShieldActive = true;
            return true;
        }
        return false;
    }

    public boolean activateBomb() {
        if (bombCooldown <= 0) {
            bombCooldown = BOMB_COOLDOWN_MAX;
            return true;
        }
        return false;
    }

    // Getters cho thời gian hồi chiêu
    public double getSpreadCooldown() { return spreadCooldown; }
    public double getShieldCooldown() { return shieldCooldown; }
    public double getBombCooldown() { return bombCooldown; }
    public boolean isShieldActive() { return isShieldActive; }
    public double getShieldTimeRemaining() { return shieldTimeRemaining; }

    public Bullet shoot(int widthB, int heightB, double speedB, Image imageB, int dame) {
        return new PlayerBullet(getX() + (double) getWidth() / 2 - 5, getY(), widthB, heightB, speedB, imageB, dame);
    }

    public boolean isOutOfScreen() {
        return getX() < 0 || getX() + getWidth() > GameManager.getWidth()
                || getY() < 0 || getY() + getHeight() > GameManager.getHeight();
    }

    public void keyPressed(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_LEFT -> movingLeft = true;
            case KeyEvent.VK_RIGHT -> movingRight = true;
            case KeyEvent.VK_UP -> movingUp = true;
            case KeyEvent.VK_DOWN -> movingDown = true;
        }
    }

    public void keyReleased(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_LEFT -> movingLeft = false;
            case KeyEvent.VK_RIGHT -> movingRight = false;
            case KeyEvent.VK_UP -> movingUp = false;
            case KeyEvent.VK_DOWN -> movingDown = false;
        }
    }

}
