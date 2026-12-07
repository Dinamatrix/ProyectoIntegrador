package logic;

import java.awt.Rectangle;
import java.util.List;

import entity.Entity;
import entity.TrashPile;
import main.GamePanel;

/**
 * Verifica colisiones con los bordes de la arena y con entidades sólidas como TrashPile.
 */
public class CollisionChecker {

    private final GamePanel gp;

    public CollisionChecker(GamePanel gp) {
        this.gp = gp;
    }

    // Comprueba si una entidad colisiona con los límites de pantalla o con pilas de basura sólidas
    // al moverse en la dirección indicada. Retorna true si hay bloqueo.
    public boolean checkTileAndTrashCollision(Entity entity, String nextDirection, List<TrashPile> trashPiles) {
        int nextX = entity.getX();
        int nextY = entity.getY();
        int speed = entity.getSpeed();

        switch (nextDirection) {
            case "up" -> nextY -= speed;
            case "down" -> nextY += speed;
            case "left" -> nextX -= speed;
            case "right" -> nextX += speed;
            default -> { }
        }

        // Calcula la caja de colisión en la posición futura, sin mover aún la entidad.
        Rectangle solid = entity.getSolidArea();
        Rectangle entityBox = new Rectangle(
            nextX + solid.x,
            nextY + solid.y,
            solid.width,
            solid.height
        );

        // Verificar bordes de la arena
        int arenaMargin = gp.getTileSize();
        int maxRight = gp.getScreenWidth() - arenaMargin;
        int maxBottom = gp.getScreenHeight() - arenaMargin;

        if (entityBox.x < arenaMargin || entityBox.y < arenaMargin || (entityBox.x + entityBox.width) > maxRight || (entityBox.y + entityBox.height) > maxBottom) {
            return true;
        }

        // Verificar colisión contra pilas de basura activas y sólidas
        if (trashPiles != null) {
            for (TrashPile pile : trashPiles) {
                if (!pile.isActive() || pile.isDestroyed() || !pile.isSolid()) {
                    continue;
                }
                Rectangle pileSolid = pile.getSolidArea();
                Rectangle pileBox = new Rectangle(
                    pile.getX() + pileSolid.x,
                    pile.getY() + pileSolid.y,
                    pileSolid.width,
                    pileSolid.height
                );

                if (entityBox.intersects(pileBox)) {
                    return true;
                }
            }
        }

        return false;
    }
}
