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

    //Configura la pantalla

    private final int originalTileSize = 16;                    // Tile de 16 x 16.
    private final int scale = 3;
    private final int tileSize = originalTileSize * scale;      // Tile de 18 x 18.

    private final int maxScreenCol = 16;
    private final int maxScreenRow = 12;
    private final int screenWidth = tileSize * maxScreenCol;    // 768 px
    private final int screenHeight = tileSize * maxScreenRow;   // 576 px

    private final int fps = 60; // FPS

    // Instanciamos todas las clases que compone y administra GamePanel
    private final KeyHandler keyH = new KeyHandler();   
    private Thread gameThread;                          // Thread es el hilo especial de Java Swing que se encarga exclusivamente de
                                                        // dibujar interfaz gráfica y responder a los eventos
    private final LevelManager levelManager;            
    private final CollisionChecker collisionChecker;    
    private final Player player;

    // Secuencia inicial y temporizador
    private final double matchDurationSeconds = 35.0; // 
    private double remainingTime = matchDurationSeconds;
    private int introTimer = 0;
    private final int introHoldFrames = 70; 
    private final int introMoveFrames = 45; 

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

    // El loop corre en un hilo aparte para no bloquear la ventana.
    public void startGameThread() {
        gameThread = new Thread(this);
        gameThread.start();
    }

    @Override
    public void run() {
        //GameLoop

        // Convierte el tiempo transcurrido en actualizaciones de juego pendientes.

        double drawInterval = 1000000000.0 / fps;   //0.01666 por cada segundo para generar 60 FPS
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

    // Avanza una partida activa; al terminar, ENTER permite empezar de nuevo.
    public void update() {
    if (player.isDead() || remainingTime <= 0.0 || hasWon()) {
            if (keyH.isEnterPressed()) {
                resetGame();
            }
            return;
        }

        // Mantiene el juego pausado durante la animación inicial del temporizador
        if (isIntroActive()) {
            introTimer++;
            return;
        }

        // Resta por frame mantiene el temporizador ligado a los 60 FPS.
        remainingTime = Math.max(0.0, remainingTime - (1.0 / fps));

        // Actualiza al jugador y al resto del nivel individualmente
        levelManager.update();
        player.update();

        // Si el jugador está cargando una bomba y esta explota se elimina de la posesión del jugador
        if (player.hasCarriedBomb() && player.getCarriedBomb().getState() == Bomb.State.EXPLODING) {
            player.setCarriedBomb(null);
        }
    }

    private boolean isIntroActive() {
        return introTimer < introHoldFrames + introMoveFrames;
    }

    // Se gana cuando ya no queda basura y la rana sigue viva.
    private boolean hasWon() {
        return !player.isDead() && levelManager.getRemainingTrashCount() == 0;
    }

    // Reinicia el escenario, al jugador y la secuencia de inicio.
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

        // Dibuja primero el escenario y encima el jugador y la interfaz.
        levelManager.draw(g2);
        player.draw(g2);
        drawHud(g2);
        g2.dispose();
    }

    // Pinta la vida y los mensajes de victoria o derrota sobre el juego.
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

            String youWon = "GANASTE!";
            g2.setFont(new Font("Pixeled Regular", Font.PLAIN, 28));
            FontMetrics fmTitle = g2.getFontMetrics();
            g2.setColor(new Color(245, 196, 48));
            g2.drawString(youWon, (screenWidth - fmTitle.stringWidth(youWon)) / 2, screenHeight / 2 - 30);

            int totalSeconds = (int) Math.ceil(remainingTime);
            String remainingTime = String.format("Tiempo restante: %02d:%02d", totalSeconds / 60, totalSeconds % 60);
            g2.setFont(new Font("Pixeled Regular", Font.PLAIN, 12));
            FontMetrics fmStats = g2.getFontMetrics();
            g2.setColor(new Color(140, 230, 140));
            g2.drawString(remainingTime, (screenWidth - fmStats.stringWidth(remainingTime)) / 2, screenHeight / 2 + 12);

            String resetMessage = "Presiona ENTER para jugar de nuevo";
            FontMetrics fmSub = g2.getFontMetrics();
            g2.setColor(Color.WHITE);
            g2.drawString(resetMessage, (screenWidth - fmSub.stringWidth(resetMessage)) / 2, screenHeight / 2 + 52);
        } else if (player.isDead() || remainingTime <= 0.0) {
            g2.setColor(new Color(0, 0, 0, 170));
            g2.fillRect(0, 0, screenWidth, screenHeight);

            String youLost = player.isDead() ? "GAME OVER" : "TIEMPO AGOTADO";
            g2.setFont(new Font("Pixeled Regular", Font.PLAIN, 26));
            FontMetrics fmTitle = g2.getFontMetrics();
            g2.setColor(new Color(235, 70, 70));
            g2.drawString(youLost, (screenWidth - fmTitle.stringWidth(youLost)) / 2, screenHeight / 2 - 10);

            String resetMessage = "Presiona ENTER para reiniciar";
            g2.setFont(new Font("Pixeled Regular", Font.PLAIN, 12));
            FontMetrics fmSub = g2.getFontMetrics();
            g2.setColor(Color.WHITE);
            g2.drawString(resetMessage, (screenWidth - fmSub.stringWidth(resetMessage)) / 2, screenHeight / 2 + 36);
        }
    }

    // Anima el temporizador y lo cambia a rojo cuando queda poco.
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

        // Oscurecimiento inicial que se desvanece mientras sube el temporizador.
        if (progress < 1.0) {
            int bgFade = (int) Math.round(130 * (1.0 - progress));
            g2.setColor(new Color(0, 0, 0, bgFade));
            g2.fillRect(0, 0, screenWidth, screenHeight);
        }

        // Movimiento vertical del temporizador y tamaño de fuente.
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

        // Sombra del texto.
        g2.setColor(new Color(0, 0, 0, 180));
        g2.drawString(timeText, textX + 2, textY + 2);

        // En los últimos 10 segundos el texto se vuelve rojo.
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
