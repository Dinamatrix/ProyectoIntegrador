package entity;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

import main.GamePanel;

/**
 * Pila de basura destruible ubicada en la arena de juego.
 */
public class TrashPile extends Entity {

    private final GamePanel gp;
    private BufferedImage trashImage;
    private boolean destroyed = false;

    public TrashPile(GamePanel gp, int col, int row) {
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
     * Marca la pila de basura como destruida y desactiva su colisión sólida.
     */
    public void destroy() {
        this.destroyed = true;
        this.solid = false;
        this.active = false;
    }

    public boolean isDestroyed() {
        return destroyed;
    }

    @Override
    public void update() {
        // Las pilas de basura estáticas no requieren actualización por frame
    }

    @Override
    public void draw(Graphics2D g2) {
        if (!active || destroyed) {
            return;
        }

        int size = gp.getTileSize();
        if (trashImage != null) {
            g2.drawImage(trashImage, x, y, size, size, null);
            return;
        }

        // Gráfico provisional estilo arcade con Graphics2D
        g2.setColor(new Color(92, 64, 51));
        g2.fillRoundRect(x + 6, y + 10, size - 12, size - 14, 10, 10);

        g2.setColor(new Color(120, 130, 68));
        g2.fillOval(x + 8, y + 6, 16, 14);
        g2.fillOval(x + size - 24, y + 8, 16, 14);

        g2.setColor(new Color(210, 215, 220));
        g2.fillRect(x + 14, y + 16, size - 28, 8);

        g2.setColor(new Color(45, 32, 26));
        g2.drawRoundRect(x + 6, y + 10, size - 12, size - 14, 10, 10);
    }
}
