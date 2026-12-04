package entity;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import javax.imageio.ImageIO;

import main.GamePanel;
import main.KeyHandler;

/**
 * Rana protagonista con animación en 4 direcciones, colisiones sólidas y manejo de bombas.
 */
public class Player extends Entity {

    private final GamePanel gp;
    private final KeyHandler keyH;
    private Bomb carriedBomb;
    private int actionCooldown = 0;
    private final int maxHp = 3;
    private int hp;
    private int invincibleFrames = 0;

    public Player(GamePanel gp, KeyHandler keyH) {
        this.gp = gp;
        this.keyH = keyH;
        this.solidArea = new Rectangle(8, 16, 37, 33);
        setDefaultValues();
        getPlayerImage();
    }

    public void setDefaultValues() {
        this.x = (gp.getScreenWidth() - gp.getTileSize()) / 2;
        this.y = (gp.getScreenHeight() - gp.getTileSize()) / 2;
        this.speed = 4;
        this.direction = "down";
        this.spriteCounter = 0;
        this.spriteNum = 1;
        this.solid = true;
        this.active = true;
        this.carriedBomb = null;
        this.actionCooldown = 0;
        this.hp = maxHp;
        this.invincibleFrames = 0;
    }

    public void getPlayerImage() {
        up1 = loadSprite("/res/player/FrogBackside1.png");
        up2 = loadSprite("/res/player/FrogBackside2.png");
        down1 = loadSprite("/res/player/FrogFrontside1.png");
        down2 = loadSprite("/res/player/FrogFrontside2.png");
        left1 = loadSprite("/res/player/FrogLeftside1.png");
        left2 = loadSprite("/res/player/FrogLeftside2.png");
        right1 = loadSprite("/res/player/FrogRightside1.png");
        right2 = loadSprite("/res/player/FrogRightside2.png");
    }

    private BufferedImage loadSprite(String path) {
        try (InputStream is = getClass().getResourceAsStream(path)) {
            if (is == null) {
                System.err.println("No se encontro el sprite: " + path);
                return null;
            }
            return ImageIO.read(is);
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    public Bomb getCarriedBomb() {
        return carriedBomb;
    }

    public void setCarriedBomb(Bomb carriedBomb) {
        this.carriedBomb = carriedBomb;
    }

    public boolean hasCarriedBomb() {
        return carriedBomb != null && carriedBomb.isActive();
    }

    public void takeDamage(int amount) {
        if (invincibleFrames > 0 || hp <= 0) {
            return;
        }
        hp = Math.max(0, hp - amount);
        invincibleFrames = 60; // 1 segundo a 60 FPS
    }

    public int getHp() {
        return hp;
    }

    public int getMaxHp() {
        return maxHp;
    }

    public boolean isDead() {
        return hp <= 0;
    }

    private void handleBombAction() {
        if (actionCooldown > 0) {
            actionCooldown--;
            return;
        }

        if (!keyH.isActionPressed()) {
            return;
        }

        if (hasCarriedBomb()) {
            throwCarriedBomb();
            actionCooldown = 14;
        } else {
            tryPickUpBomb();
            actionCooldown = 14;
        }
    }

    private void tryPickUpBomb() {
        if (gp.getLevelManager() == null) {
            return;
        }

        List<Bomb> bombs = gp.getLevelManager().getBombs();
        int tileSize = gp.getTileSize();
        double maxPickupDist = tileSize * 1.25;

        Bomb nearest = null;
        double bestDist = Double.MAX_VALUE;

        for (Bomb b : bombs) {
            if (!b.isActive() || b.getState() != Bomb.State.IDLE) {
                continue;
            }
            double dist = Math.hypot(b.getX() - this.x, b.getY() - this.y);
            if (dist <= maxPickupDist && dist < bestDist) {
                bestDist = dist;
                nearest = b;
            }
        }

        if (nearest != null) {
            nearest.pickUp();
            this.carriedBomb = nearest;
            updateCarriedBombPosition();
        }
    }

    private void throwCarriedBomb() {
        if (!hasCarriedBomb()) {
            this.carriedBomb = null;
            return;
        }

        int tileSize = gp.getTileSize();
        int offset = tileSize / 2;
        int launchX = this.x;
        int launchY = this.y;

        switch (direction) {
            case "up" -> launchY -= offset;
            case "down" -> launchY += offset;
            case "left" -> launchX -= offset;
            case "right" -> launchX += offset;
            default -> { }
        }

        carriedBomb.setX(launchX);
        carriedBomb.setY(launchY);
        carriedBomb.launch(direction, 10.5);
        this.carriedBomb = null;
    }

    private void updateCarriedBombPosition() {
        if (!hasCarriedBomb()) {
            this.carriedBomb = null;
            return;
        }

        int offsetY = -gp.getTileSize() / 3;
        carriedBomb.setX(this.x);
        carriedBomb.setY(this.y + offsetY);
    }

    @Override
    public void update() {

        if (invincibleFrames > 0) {
            invincibleFrames--;
        }

        boolean moving = false;
        String candidateDir = null;

        if (keyH.isUpPressed()) {
            candidateDir = "up";
        } else if (keyH.isDownPressed()) {
            candidateDir = "down";
        } else if (keyH.isLeftPressed()) {
            candidateDir = "left";
        } else if (keyH.isRightPressed()) {
            candidateDir = "right";
        }

        if (candidateDir != null) {
            direction = candidateDir;
            boolean blocked = false;
            if (gp.getCollisionChecker() != null && gp.getLevelManager() != null) {
                blocked = gp.getCollisionChecker().checkTileAndTrashCollision(
                    this,
                    direction,
                    gp.getLevelManager().getTrashPiles()
                );
            }

            if (!blocked) {
                switch (direction) {
                    case "up" -> y -= speed;
                    case "down" -> y += speed;
                    case "left" -> x -= speed;
                    case "right" -> x += speed;
                    default -> { }
                }
                moving = true;
            }
        }

        if (moving) {
            spriteCounter++;
            if (spriteCounter > 10) {
                spriteNum = (spriteNum == 1) ? 2 : 1;
                spriteCounter = 0;
            }
        } else {
            spriteNum = 1;
            spriteCounter = 0;
        }

        handleBombAction();
        updateCarriedBombPosition();
    }

    @Override
    public void draw(Graphics2D g2) {

        if (invincibleFrames > 0 && (invincibleFrames / 5) % 2 == 0) {
            return;
        }
        
        BufferedImage image = switch (direction) {
            case "up" -> (spriteNum == 1) ? up1 : up2;
            case "down" -> (spriteNum == 1) ? down1 : down2;
            case "left" -> (spriteNum == 1) ? left1 : left2;
            case "right" -> (spriteNum == 1) ? right1 : right2;
            default -> down1;
        };

        if (image != null) {
            g2.drawImage(image, x, y, gp.getTileSize()+5, gp.getTileSize()+5, null);
        } else {
            g2.setColor(Color.GREEN);
            g2.fillRect(x, y, gp.getTileSize(), gp.getTileSize());
        }

        if (hasCarriedBomb()) {
            carriedBomb.draw(g2);
        }
    }
}
