package logic;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import entity.Bomb;
import entity.BombDispenser;
import entity.TrashPile;
import entity.Player;
import main.GamePanel;

/**
 * Construye la arena con bloques de basura, marcas doradas y dispensadores de bombas.
 */
public class LevelManager {

    // Se instancia GamePanel y se generan listas para almacenar los objetos del nivel.
    private final GamePanel gp;
    private final List<TrashPile> trashPiles = new ArrayList<>();
    private final List<Point> goldenMarks = new ArrayList<>();
    private final List<BombDispenser> dispensers = new ArrayList<>();
    private final List<Bomb> bombs = new ArrayList<>();

    public LevelManager(GamePanel gp) {
        this.gp = gp;
        setupArena();
    }

    // Configura bloques de pilas de basura, puntos dorados y dispensadores de bombas.
    public void setupArena() {
        trashPiles.clear();
        goldenMarks.clear();
        dispensers.clear();
        bombs.clear();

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

        // Dispensadores en bordes accesibles de la arena
        int[][] dispenserTiles = {
            {1, 1}, {14, 1},
            {1, 10}, {14, 10}
        };

        for (int[] dPos : dispenserTiles) {
            BombDispenser disp = new BombDispenser(gp, dPos[0], dPos[1]);
            dispensers.add(disp);
            disp.trySpawnBomb(bombs);
        }
    }

    // Actualiza objetos y procesa cada explosión sola una vez.
    public void update() {
        
        for (TrashPile pile : trashPiles) {
            pile.update();
        }

        for (BombDispenser disp : dispensers) {
            disp.update();
            disp.trySpawnBomb(bombs);
        }

        for (Bomb bomb : bombs) {
            bomb.update();
            // Aplica los efectos una sola vez aunque la animación dure varios frames.
            if (bomb.isActive() && bomb.getState() == Bomb.State.EXPLODING && !bomb.isExplosionApplied()) {
                detonateBomb(bomb);
                bomb.markExplosionApplied();
            }
        }

        bombs.removeIf(b -> !b.isActive());
    }

    // Aplica el radio de la explosión a basura, bombas cercanas y jugador.
    private void detonateBomb(Bomb bomb) {
        int tileSize = gp.getTileSize();
        double bombCenterX = bomb.getX() + tileSize / 2.0;
        double bombCenterY = bomb.getY() + tileSize / 2.0;
        double radius = bomb.getExplosionRadius();

        // Se compara la distancia entre centros, no solo si las casillas se tocan.
        // Destruir bloques de basura dentro del radio
        for (TrashPile pile : trashPiles) {
            if (!pile.isActive() || pile.isDestroyed()) {
                continue;
            }

            double pileCenterX = pile.getX() + tileSize / 2.0;
            double pileCenterY = pile.getY() + tileSize / 2.0;
            double dist = Math.hypot(pileCenterX - bombCenterX, pileCenterY - bombCenterY);

            if (dist <= radius) {
                pile.destroy();
            }
        }

        // Detonación en cadena para otras bombas cercanas
        for (Bomb other : bombs) {
            if (other == bomb || !other.isActive() || other.getState() == Bomb.State.EXPLODING) {
                continue;
            }

            double otherCenterX = other.getX() + tileSize / 2.0;
            double otherCenterY = other.getY() + tileSize / 2.0;
            double dist = Math.hypot(otherCenterX - bombCenterX, otherCenterY - bombCenterY);

            if (dist <= radius) {
                other.triggerExplosion();
            }
        }

        // Dañar al jugador si está dentro del radio de la explosión
        Player player = gp.getPlayer();
        if (player != null && !player.isDead()) {
            double playerCenterX = player.getX() + tileSize / 2.0;
            double playerCenterY = player.getY() + tileSize / 2.0;
            double distToPlayer = Math.hypot(playerCenterX - bombCenterX, playerCenterY - bombCenterY);

            if (distToPlayer <= radius) {
                player.takeDamage(1);
            }
        }
    }

    // Dibuja el piso de la arena, marcas doradas, dispensadores, bombas y pilas de basura.
    public void draw(Graphics2D g2) {
        drawArenaFloor(g2);
        drawGoldenMarks(g2);

        for (BombDispenser disp : dispensers) {
            disp.draw(g2);
        }

        for (Bomb bomb : bombs) {
            bomb.draw(g2);
        }

        for (TrashPile pile : trashPiles) {
            pile.draw(g2);
        }

        for (TrashPile pile : trashPiles) {
            pile.draw(g2);
        }

        for (Bomb bomb : bombs) {
            bomb.draw(g2);
        }
    }

    private void drawArenaFloor(Graphics2D g2) {
        int tileSize = gp.getTileSize();
        int cols = gp.getMaxScreenCol();
        int rows = gp.getMaxScreenRow();

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                // Alterna tonos para dar textura.
                // El borde se pinta distinto al piso.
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
        // Evita que quien consulta la lista modifique directamente el escenario.
        return Collections.unmodifiableList(trashPiles);
    }

    public List<Point> getGoldenMarks() {
        return Collections.unmodifiableList(goldenMarks);
    }

    public List<BombDispenser> getDispensers() {
        return Collections.unmodifiableList(dispensers);
    }

    public List<Bomb> getBombs() {
        return bombs;
    }
}
