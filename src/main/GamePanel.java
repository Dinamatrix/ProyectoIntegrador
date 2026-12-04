package main;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Font;
import java.awt.FontMetrics;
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

    // Secuencia inicial y temporizador
    private final double matchDurationSeconds = 35.0; // 01:30 (cambia este valor si quieres otro tiempo)
    private double remainingTime = matchDurationSeconds;
    private int introTimer = 0;
    private final int introHoldFrames = 70; // ~1.15 s detenido en el centro
    private final int introMoveFrames = 45; // ~0.75 s subiendo al centro arriba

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
    if (player.isDead() || remainingTime <= 0.0 || hasWon()) {
            if (keyH.isEnterPressed()) {
                resetGame();
            }
            return;
        }

        // Mantener el juego pausado durante la animación inicial del temporizador
        if (isIntroActive()) {
            introTimer++;
            return;
        }

        remainingTime = Math.max(0.0, remainingTime - (1.0 / fps));

        levelManager.update();
        player.update();
        if (player.hasCarriedBomb() && player.getCarriedBomb().getState() == Bomb.State.EXPLODING) {
            player.setCarriedBomb(null);
        }
    }

    private boolean isIntroActive() {
        return introTimer < introHoldFrames + introMoveFrames;
    }

    private boolean hasWon() {
        return !player.isDead() && levelManager.getRemainingTrashCount() == 0;
    }

    private void resetGame() {
        levelManager.setupArena();
        player.setDefaultValues();
        remainingTime = matchDurationSeconds;
        introTimer = 0;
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

        drawTimer(g2);

        if (hasWon()) {
            g2.setColor(new Color(0, 0, 0, 175));
            g2.fillRect(0, 0, screenWidth, screenHeight);

            String title = "GANASTE!";
            g2.setFont(new Font("Pixeled Regular", Font.PLAIN, 28));
            FontMetrics fmTitle = g2.getFontMetrics();
            g2.setColor(new Color(245, 196, 48));
            g2.drawString(title, (screenWidth - fmTitle.stringWidth(title)) / 2, screenHeight / 2 - 30);

            int totalSeconds = (int) Math.ceil(remainingTime);
            String stats = String.format("Tiempo restante: %02d:%02d", totalSeconds / 60, totalSeconds % 60);
            g2.setFont(new Font("Pixeled Regular", Font.PLAIN, 12));
            FontMetrics fmStats = g2.getFontMetrics();
            g2.setColor(new Color(140, 230, 140));
            g2.drawString(stats, (screenWidth - fmStats.stringWidth(stats)) / 2, screenHeight / 2 + 12);

            String subtitle = "Presiona ENTER para jugar de nuevo";
            FontMetrics fmSub = g2.getFontMetrics();
            g2.setColor(Color.WHITE);
            g2.drawString(subtitle, (screenWidth - fmSub.stringWidth(subtitle)) / 2, screenHeight / 2 + 52);
        } else if (player.isDead() || remainingTime <= 0.0) {
            g2.setColor(new Color(0, 0, 0, 170));
            g2.fillRect(0, 0, screenWidth, screenHeight);

            String title = player.isDead() ? "GAME OVER" : "TIEMPO AGOTADO";
            g2.setFont(new Font("Pixeled Regular", Font.PLAIN, 26));
            FontMetrics fmTitle = g2.getFontMetrics();
            g2.setColor(new Color(235, 70, 70));
            g2.drawString(title, (screenWidth - fmTitle.stringWidth(title)) / 2, screenHeight / 2 - 10);

            String subtitle = "Presiona ENTER para reiniciar";
            g2.setFont(new Font("Pixeled Regular", Font.PLAIN, 12));
            FontMetrics fmSub = g2.getFontMetrics();
            g2.setColor(Color.WHITE);
            g2.drawString(subtitle, (screenWidth - fmSub.stringWidth(subtitle)) / 2, screenHeight / 2 + 36);
        }
    }

    private void drawTimer(Graphics2D g2) {
        double progress;
        if (introTimer < introHoldFrames) {
            progress = 0.0;
        } else if (introTimer < introHoldFrames + introMoveFrames) {
            double t = (double) (introTimer - introHoldFrames) / introMoveFrames;
            // Curva suave para arrancar y frenar sin cortes bruscos
            progress = t * t * (3.0 - 2.0 * t);
        } else {
            progress = 1.0;
        }

        // Oscurecimiento inicial que se desvanece mientras sube el temporizador
        if (progress < 1.0) {
            int bgAlpha = (int) Math.round(130 * (1.0 - progress));
            g2.setColor(new Color(0, 0, 0, bgAlpha));
            g2.fillRect(0, 0, screenWidth, screenHeight);
        }

        // Posición vertical (centro -> centro del borde superior) y tamaño de fuente
        double startY = screenHeight / 2.0;
        double endY = tileSize / 2.0;
        double currentY = startY + (endY - startY) * progress;
        int fontSize = (int) Math.round(56 + (22 - 56) * progress);

        int totalSeconds = (int) Math.ceil(remainingTime);
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        String timeText = String.format("%02d:%02d", minutes, seconds);

        g2.setFont(new Font("Pixeled Regular", Font.BOLD, fontSize));
        FontMetrics fm = g2.getFontMetrics();
        int textX = (screenWidth - fm.stringWidth(timeText)) / 2;
        int textY = (int) Math.round(currentY + (fm.getAscent() - fm.getDescent()) / 2.0);

        // Sombra
        g2.setColor(new Color(0, 0, 0, 180));
        g2.drawString(timeText, textX + 2, textY + 2);

        // Color del texto (rojo en los últimos 10 segundos)
        if (remainingTime <= 10.0 && !isIntroActive()) {
            g2.setColor(new Color(245, 80, 80));
        } else {
            g2.setColor(Color.WHITE);
        }
        g2.drawString(timeText, textX, textY);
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
