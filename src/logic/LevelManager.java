package logic;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import entity.TrashPile;
import main.GamePanel;

/**
 * Construye la arena con bloques de basura y marcas doradas óptimas para bombas.
 */
public class LevelManager {

    private final GamePanel gp;
    private final List<TrashPile> trashPiles = new ArrayList<>();
    private final List<Point> goldenMarks = new ArrayList<>();

    public LevelManager(GamePanel gp) {
        this.gp = gp;
        setupArena();
    }

    /**
     * Configura bloques de pilas de basura y puntos dorados sugeridos en el suelo.
     */
    public void setupArena() {
        trashPiles.clear();
        goldenMarks.clear();

        int[][] trashCoords = {
            {2, 2}, {3, 2}, {2, 3}, {3, 3},
            {12, 2}, {13, 2}, {12, 3}, {13, 3},
            {2, 8}, {3, 8}, {2, 9}, {3, 9},
            {12, 8}, {13, 8}, {12, 9}, {13, 9},
            {6, 2}, {9, 2}, {6, 9}, {9, 9}
        };

        for (int[] pos : trashCoords) {
            trashPiles.add(new TrashPile(gp, pos[0], pos[1]));
        }

        int[][] markTiles = {
            {4, 3}, {11, 3},
            {4, 8}, {11, 8},
            {7, 3}, {8, 8}
        };

        int tileSize = gp.getTileSize();
        for (int[] mark : markTiles) {
            goldenMarks.add(new Point(mark[0] * tileSize, mark[1] * tileSize));
        }
    }

    public void update() {
        for (TrashPile pile : trashPiles) {
            pile.update();
        }
    }

    /**
     * Dibuja el piso de la arena, las marcas doradas en el suelo y las pilas de basura.
     */
    public void draw(Graphics2D g2) {
        drawArenaFloor(g2);
        drawGoldenMarks(g2);

        for (TrashPile pile : trashPiles) {
            pile.draw(g2);
        }
    }

    private void drawArenaFloor(Graphics2D g2) {
        int tileSize = gp.getTileSize();
        int cols = gp.getMaxScreenCol();
        int rows = gp.getMaxScreenRow();

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                boolean isBorder = (row == 0 || row == rows - 1 || col == 0 || col == cols - 1);
                if (isBorder) {
                    g2.setColor(new Color(62, 72, 88));
                } else if ((row + col) % 2 == 0) {
                    g2.setColor(new Color(52, 62, 76));
                } else {
                    g2.setColor(new Color(46, 55, 68));
                }
                g2.fillRect(col * tileSize, row * tileSize, tileSize, tileSize);

                g2.setColor(new Color(34, 41, 52));
                g2.drawRect(col * tileSize, row * tileSize, tileSize, tileSize);
            }
        }
    }

    private void drawGoldenMarks(Graphics2D g2) {
        int size = gp.getTileSize();
        g2.setColor(new Color(245, 196, 48));
        g2.setStroke(new BasicStroke(2f));

        for (Point mark : goldenMarks) {
            int cx = mark.x + size / 2;
            int cy = mark.y + size / 2;
            g2.drawOval(mark.x + 10, mark.y + 10, size - 20, size - 20);
            g2.drawLine(cx - 6, cy, cx + 6, cy);
            g2.drawLine(cx, cy - 6, cx, cy + 6);
        }

        g2.setStroke(new BasicStroke(1f));
    }

    public int getRemainingTrashCount() {
        int count = 0;
        for (TrashPile pile : trashPiles) {
            if (!pile.isDestroyed() && pile.isActive()) {
                count++;
            }
        }
        return count;
    }

    public int getTotalTrashCount() {
        return trashPiles.size();
    }

    public List<TrashPile> getTrashPiles() {
        return Collections.unmodifiableList(trashPiles);
    }

    public List<Point> getGoldenMarks() {
        return Collections.unmodifiableList(goldenMarks);
    }
}
