package main;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JPanel;

import entity.Bomb;
import entity.Player;
import logic.CollisionChecker;
import logic.LevelManager;

/**
 * Panel principal del juego: mantiene el loop de 60 FPS y coordina entidades y lógica.
 */
public class GamePanel extends JPanel implements Runnable {

    private final int originalTileSize = 16;
    private final int scale = 3;
    private final int tileSize = originalTileSize * scale;

    private final int maxScreenCol = 16;
    private final int maxScreenRow = 12;
    private final int screenWidth = tileSize * maxScreenCol;
    private final int screenHeight = tileSize * maxScreenRow;

    private final int fps = 60;

    private final KeyHandler keyH = new KeyHandler();
    private Thread gameThread;
    private final LevelManager levelManager;
    private final CollisionChecker collisionChecker;
    private final Player player;

    public GamePanel() {
        this.setPreferredSize(new Dimension(screenWidth, screenHeight));
        this.setBackground(new Color(38, 44, 54));
        this.setDoubleBuffered(true);
        this.addKeyListener(keyH);
        this.setFocusable(true);

        this.levelManager = new LevelManager(this);
        this.collisionChecker = new CollisionChecker(this);
        this.player = new Player(this, keyH);
    }

    public void startGameThread() {
        gameThread = new Thread(this);
        gameThread.start();
    }

    @Override
    public void run() {
        double drawInterval = 1_000_000_000.0 / fps;
        double delta = 0;
        long lastTime = System.nanoTime();
        long currentTime;

        while (gameThread != null) {
            currentTime = System.nanoTime();
            delta += (currentTime - lastTime) / drawInterval;
            lastTime = currentTime;

            if (delta >= 1) {
                update();
                repaint();
                delta--;
            }
        }
    }

    public void update() {
        levelManager.update();
        player.update();
        if (player.hasCarriedBomb() && player.getCarriedBomb().getState() == Bomb.State.EXPLODING) {
            player.setCarriedBomb(null);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        levelManager.draw(g2);
        player.draw(g2);

        g2.dispose();
    }

    public int getTileSize() { return tileSize; }
    public int getScreenWidth() { return screenWidth; }
    public int getScreenHeight() { return screenHeight; }
    public int getMaxScreenCol() { return maxScreenCol; }
    public int getMaxScreenRow() { return maxScreenRow; }
    public LevelManager getLevelManager() { return levelManager; }
    public CollisionChecker getCollisionChecker() { return collisionChecker; }
    public Player getPlayer() { return player; }
}
