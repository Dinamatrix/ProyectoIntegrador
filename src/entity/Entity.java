package entity;

import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

/**
 * Clase base abstracta para todas las entidades del juego.
 */
public abstract class Entity {

    protected int x;
    protected int y;
    protected int speed;

    protected BufferedImage up1;
    protected BufferedImage up2;
    protected BufferedImage down1;
    protected BufferedImage down2;
    protected BufferedImage left1;
    protected BufferedImage left2;
    protected BufferedImage right1;
    protected BufferedImage right2;

    protected String direction = "down";
    protected int spriteCounter = 0;
    protected int spriteNum = 1;

    // Área de colisión relativa a x/y; puede ser menor que el dibujo.
    protected Rectangle solidArea = new Rectangle(0, 0, 48, 48);
    
    // active controla si participa en el juego; solid controla si bloquea movimiento.
    protected boolean solid = true;
    protected boolean active = true;

    // Cada entidad define su propia actualización y forma de dibujarse.
    public abstract void update();

    public abstract void draw(Graphics2D g2);

    public int getX() { return x; }
    public void setX(int x) { this.x = x; }

    public int getY() { return y; }
    public void setY(int y) { this.y = y; }

    public int getSpeed() { return speed; }
    public void setSpeed(int speed) { this.speed = speed; }

    public String getDirection() { return direction; }
    public void setDirection(String direction) { this.direction = direction; }

    public Rectangle getSolidArea() { return solidArea; }
    public boolean isSolid() { return solid; }
    public void setSolid(boolean solid) { this.solid = solid; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
