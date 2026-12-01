package entity;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.List;

import main.GamePanel;

/**
 * Dispensador fijo en la arena que genera una bomba automáticamente cuando no hay una disponible.
 */
public class BombDispenser extends Entity {

    private final GamePanel gp;
    private int respawnCooldown = 0;
    private final int respawnDelayFrames = 45;

    public BombDispenser(GamePanel gp, int col, int row) {
        this.gp = gp;
        int tileSize = gp.getTileSize();
        this.x = col * tileSize;
        this.y = row * tileSize;
        this.speed = 0;
        this.solid = true;
        this.active = true;
        this.solidArea = new Rectangle(4, 4, tileSize - 8, tileSize - 8);
    }

    /**
     * Genera una nueva bomba en este dispensador si no hay otra activa cerca o en espera.
     */
    public void trySpawnBomb(List<Bomb> bombs) {
        if (!active || bombs == null) {
            return;
        }

        if (respawnCooldown > 0) {
            respawnCooldown--;
            return;
        }

        int tileSize = gp.getTileSize();
        for (Bomb b : bombs) {
            if (!b.isActive() || b.getState() == Bomb.State.EXPLODING) {
                continue;
            }
            double dist = Math.hypot(b.getX() - this.x, b.getY() - this.y);
            if (dist < tileSize * 1.25) {
                return;
            }
        }

        bombs.add(new Bomb(gp, this.x, this.y));
        respawnCooldown = respawnDelayFrames;
    }

    @Override
    public void update() {
        if (respawnCooldown > 0) {
            respawnCooldown--;
        }
    }

    @Override
    public void draw(Graphics2D g2) {
        if (!active) {
            return;
        }

        int size = gp.getTileSize();
        g2.setColor(new Color(85, 98, 118));
        g2.fillRoundRect(x + 4, y + 4, size - 8, size - 8, 8, 8);

        g2.setColor(new Color(235, 165, 45));
        g2.setStroke(new BasicStroke(2f));
        g2.drawRoundRect(x + 4, y + 4, size - 8, size - 8, 8, 8);

        // Indicador central del dispensador
        g2.setColor(new Color(255, 215, 90));
        g2.fillOval(x + size / 2 - 6, y + size / 2 - 6, 12, 12);
        g2.setStroke(new BasicStroke(1f));
    }
}
