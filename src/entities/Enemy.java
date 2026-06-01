package entities;

import base.Bullet;
import base.Plane;
import main.GameManager;

import java.awt.*;

public class Enemy extends Plane {
    public enum Pattern {
        DEFAULT,
        DOWN,
        SWEEP_LEFT_RIGHT,
        SWEEP_RIGHT_LEFT,
        CIRCLE
    }

    private boolean moveRight;
    private Pattern pattern = Pattern.DEFAULT;
    private double centerX, centerY;
    private double angle = 0;

    public Enemy(double x, double y, int width, int height, double speed, Image image, int hp) {
        super(x, y, width, height, speed, image, hp);
        this.centerX = x;
        this.centerY = y;
    }

    public Enemy(double x, double y, int width, int height, double speed, Image image, int hp, Pattern pattern) {
        super(x, y, width, height, speed, image, hp);
        this.pattern = pattern;
        this.centerX = x;
        this.centerY = y;
        this.angle = x * 0.05; // Khởi tạo góc lệch ngẫu nhiên dựa trên X
    }

    private void move(double dx, double dy) {
        setX(getX() + dx * getSpeed());
        setY(getY() + dy * getSpeed());
    }

    private void updateMovement(double delta) {
        switch (pattern) {
            case DOWN:
                // Bay thẳng xuống dưới
                setY(getY() + getSpeed() * delta);
                break;

            case SWEEP_LEFT_RIGHT:
                // Càn quét xéo từ trái sang phải
                setX(getX() + getSpeed() * 1.5 * delta);
                setY(getY() + getSpeed() * 0.7 * delta);
                break;

            case SWEEP_RIGHT_LEFT:
                // Càn quét xéo từ phải sang trái
                setX(getX() - getSpeed() * 1.5 * delta);
                setY(getY() + getSpeed() * 0.7 * delta);
                break;

            case CIRCLE:
                // Di chuyển xoắn ốc đi xuống
                angle += delta * 3.0; // Tốc độ xoay
                centerY += delta * getSpeed() * 0.8; // Tốc độ rơi xuống
                double radius = 70.0;
                setX(centerX + radius * Math.cos(angle));
                setY(centerY + radius * Math.sin(angle));
                break;

            case DEFAULT:
            default:
                // Logic đi dích dắc của game gốc
                if (getY() > (double) GameManager.getHeight() / 3) {
                    if (getX() < 0) {
                        moveRight = true;
                    }
                    if (getX() + getWidth() > GameManager.getWidth()) {
                        moveRight = false;
                    }
                    if (moveRight) {
                        move(delta, 0);
                    } else {
                        move(-delta, 0);
                    }
                } else {
                    if (getX() < 0) {
                        moveRight = true;
                    }
                    if (getX() + getWidth() > GameManager.getWidth()) {
                        moveRight = false;
                    }
                    if (moveRight) {
                        move(delta, delta);
                    } else {
                        move(-delta, delta);
                    }
                }
                break;
        }
    }

    @Override
    public void update(double delta) {
        updateMovement(delta);
    }

    @Override
    public void draw(Graphics g) {
        g.drawImage(getImage(), (int) getX(), (int) getY(), getWidth(), getHeight(), null);
    }

    public Bullet shoot(int widthB, int heightB, double speedB, Image imageB, int dame) {
        // Nếu ở độ khó HARD, có 35% khả năng bắn đạn đuổi (HomingBullet)
        if (GameManager.instance != null && GameManager.instance.getDifficulty() == main.Difficulty.HARD && Math.random() < 0.35) {
            Image homingImg = GameManager.instance.getImgBulletHoming();
            return new HomingBullet(getX() + (double) getWidth() / 2 - 10, getY() + getHeight(), 20, 20, speedB * 0.8, homingImg, dame, "enemy");
        }
        return new EnemyBullet(getX() + (double) getWidth() / 2 - 10, getY() + getHeight(), widthB, heightB, speedB, imageB, dame);
    }

}
