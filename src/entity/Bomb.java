package entity;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;

import main.GamePanel;

/**
 * Entidad Bomba.
 */
public class Bomb extends Entity {

    // El estado define si espera, la carga la rana, va en vuelo o explota.
    public enum State {
        IDLE,
        CARRIED,
        THROWN,
        EXPLODING
    }

    private final GamePanel gp;
    private State state = State.IDLE;
    private double fuseSeconds;
    private final double maxFuseSeconds = 2.75;
    private boolean fuseStarted = false;
    private double throwVelocity = 0.0;
    private final double throwDeceleration = 0.35;
    private int blinkCounter = 0;
    private boolean explosionApplied = false;
    private int explosionTimer = 0;
    private final int explosionDurationFrames = 20;

    public Bomb(GamePanel gp, int x, int y) {
        this.gp = gp;
        this.x = x;
        this.y = y;
        this.speed = 0;
        this.solid = false;
        this.active = true;
        this.fuseSeconds = maxFuseSeconds;
        int size = gp.getTileSize();
        this.solidArea = new Rectangle(10, 10, size - 20, size - 20);
    }
    
    // Inicia o reinicia la cuenta regresiva de la mecha cuando se recoge.
    public void startFuseIfNeeded() {
        if (!fuseStarted) {
            fuseStarted = true;
            fuseSeconds = maxFuseSeconds;
        }
    }

    // Coloca la bomba en estado CARRIED (cargada por la rana).
    public void pickUp() {
        this.state = State.CARRIED;
        this.throwVelocity = 0.0;
        startFuseIfNeeded();
    }

    // Lanza la bomba en la dirección indicada con impulso inicial y desacelera.
    public void launch(String launchDirection, double initialSpeed) {
        this.direction = launchDirection;
        this.throwVelocity = initialSpeed;
        this.state = State.THROWN;
        startFuseIfNeeded();
    }

    // Fuerza la transición inmediata a EXPLODING si otra explosión la alcanza.
    public void triggerExplosion() {
        this.state = State.EXPLODING;
        this.throwVelocity = 0.0;
        this.fuseSeconds = 0.0;
    }

    public State getState() {
        return state;
    }

    public void setState(State state) {
        this.state = state;
    }

    public double getFuseSeconds() {
        return fuseSeconds;
    }

    public double getMaxFuseSeconds() {
        return maxFuseSeconds;
    }

    public boolean isFuseStarted() {
        return fuseStarted;
    }

    public boolean isExplosionApplied() {
        return explosionApplied;
    }

    public void markExplosionApplied() {
        this.explosionApplied = true;
    }


    public double getExplosionRadius() {
        return gp.getTileSize() * 2.3;
    }

    // Avanza el vuelo, la mecha y la animación de explosión con el paso del juego.
    @Override
    public void update() {
        if (!active) {
            return;
        }

        if (state == State.EXPLODING) {
            explosionTimer++;
            if (explosionTimer >= explosionDurationFrames) {
                active = false;
            }
            return;
        }

        // El tiempo de mecha avanza usando el mismo ritmo de 60 actualizaciones por segundo.
        double dt = 1.0 / 60.0;

        if (state == State.THROWN) {
            // Redondea el impulso a píxeles enteros y frena la bomba gradualmente.
            int step = (int) Math.round(throwVelocity);
            if (step > 0) {
                switch (direction) {
                    case "up" -> y -= step;
                    case "down" -> y += step;
                    case "left" -> x -= step;
                    case "right" -> x += step;
                    default -> { }
                }
                int margin = gp.getTileSize();
                int maxX = gp.getScreenWidth() - margin - gp.getTileSize();
                int maxY = gp.getScreenHeight() - margin - gp.getTileSize();
                if (x < margin) {
                    x = margin;
                    throwVelocity = 0.0;
                }
                if (y < margin) {
                    y = margin;
                    throwVelocity = 0.0;
                }
                if (x > maxX) {
                    x = maxX;
                    throwVelocity = 0.0;
                }
                if (y > maxY) {
                    y = maxY;
                    throwVelocity = 0.0;
                }
            }

            throwVelocity = Math.max(0.0, throwVelocity - throwDeceleration);
        }

        if (fuseStarted && state != State.EXPLODING) {
            fuseSeconds -= dt;
            blinkCounter++;
            if (fuseSeconds <= 0.0) {
                fuseSeconds = 0.0;
                state = State.EXPLODING;
                throwVelocity = 0.0;
            }
        }
    }

    // Dibuja la bomba normal o el radio visual mientras explota.
    @Override
    public void draw(Graphics2D g2) {
        if (!active) {
            return;
        }

        int size = gp.getTileSize();

        if (state == State.EXPLODING) {

            // La explosión se dibuja como dos círculos con transparencia decreciente.
            int r = (int) getExplosionRadius();
            int centerX = x + size / 2;
            int centerY = y + size / 2;
            int fade = Math.max(0, 180 - (explosionTimer * 8));

            g2.setColor(new Color(255, 110, 20, fade));
            g2.fillOval(centerX - r, centerY - r, r * 2, r * 2);

            int innerR = r / 2;
            g2.setColor(new Color(255, 225, 80, Math.min(255, fade + 40)));
            g2.fillOval(centerX - innerR, centerY - innerR, innerR * 2, innerR * 2);
            return;
        }

        int bombSize = size - 16;
        int bx = x + 8;
        int by = y + 8;

        boolean urgent = fuseStarted && fuseSeconds <= 1.0;

        // Cuando queda poco tiempo, alterna el color para avisar al jugador.
        boolean blinkOn = !urgent || ((blinkCounter / 4) % 2 == 0);

        // Dibuja la bomba.
        g2.setColor(blinkOn ? new Color(36, 40, 48) : new Color(195, 55, 55));
        g2.fillOval(bx, by, bombSize, bombSize);

        g2.setColor(new Color(220, 225, 235));
        g2.setStroke(new BasicStroke(2f));
        g2.drawOval(bx, by, bombSize, bombSize);

        // Brillo superior
        g2.setColor(new Color(120, 130, 145));
        g2.fillOval(bx + 5, by + 5, 7, 7);

        // Mecha y chispa si ya está encendida
        int cx = bx + bombSize / 2;
        g2.setColor(new Color(210, 175, 110));
        g2.drawLine(cx, by, cx + 4, by - 6);

        if (fuseStarted) {
            g2.setColor(blinkOn ? new Color(255, 210, 50) : new Color(255, 90, 30));
            g2.fillOval(cx + 2, by - 10, 7, 7);
        }

        g2.setStroke(new BasicStroke(1f));
    }
}
