package main;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Font;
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
        
        if (player.isDead()) {
            if (keyH.isEnterPressed()) {
                levelManager.setupArena();
                player.setDefaultValues();
            }
            return;
        }
        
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
        drawHud(g2);
        g2.dispose();
    }

    private void drawHud(Graphics2D g2) {
        g2.setFont(new Font("Pixeled Regular", Font.BOLD, 16));
        g2.setColor(Color.WHITE);
        g2.drawString("HP:", 16, 30);

        for (int i = 0; i < player.getMaxHp(); i++) {
            if (i < player.getHp()) {
                g2.setColor(new Color(220, 50, 50));
            } else {
                g2.setColor(new Color(90, 95, 105));
            }
            g2.fillRoundRect(56 + i * 28, 14, 22, 20, 6, 6);
        }

        if (player.isDead()) {
            g2.setColor(new Color(0, 0, 0, 170));
            g2.fillRect(0, 0, screenWidth, screenHeight);

            g2.setFont(new Font("Pixeled Regular", Font.BOLD, 42));
            g2.setColor(new Color(235, 70, 70));
            g2.drawString("GAME OVER", screenWidth / 2 - 190, screenHeight / 2 - 10);

            g2.setFont(new Font("Pixeled Regular", Font.BOLD, 18));
            g2.setColor(Color.WHITE);
            g2.drawString("Presiona ENTER para reiniciar", screenWidth / 2 - 235, screenHeight / 2 + 30);
        }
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
