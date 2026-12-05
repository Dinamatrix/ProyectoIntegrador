package main;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

/**
 * Gestiona las entradas del teclado para movimiento, acción e inicio/reinicio.
 */
public class KeyHandler implements KeyListener {

	// Declara las señales de input del teclado

    private boolean upPressed;
    private boolean downPressed;
    private boolean leftPressed;
    private boolean rightPressed;
    private boolean actionPressed;
    private boolean enterPressed;

    @Override
    public void keyTyped(KeyEvent e) {
    }

    // Guarda qué teclas siguen apretadas para consultarlas desde el loop.
    @Override
    public void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();
        if (code == KeyEvent.VK_W || code == KeyEvent.VK_UP) upPressed = true;
        if (code == KeyEvent.VK_S || code == KeyEvent.VK_DOWN) downPressed = true;
        if (code == KeyEvent.VK_A || code == KeyEvent.VK_LEFT) leftPressed = true;
        if (code == KeyEvent.VK_D || code == KeyEvent.VK_RIGHT) rightPressed = true;
        if (code == KeyEvent.VK_SPACE || code == KeyEvent.VK_E) actionPressed = true;
        if (code == KeyEvent.VK_ENTER) enterPressed = true;
    }

    // Al soltar una tecla se apaga su marca para detener esa acción.
    @Override
    public void keyReleased(KeyEvent e) {
        int code = e.getKeyCode();
        if (code == KeyEvent.VK_W || code == KeyEvent.VK_UP) upPressed = false;
        if (code == KeyEvent.VK_S || code == KeyEvent.VK_DOWN) downPressed = false;
        if (code == KeyEvent.VK_A || code == KeyEvent.VK_LEFT) leftPressed = false;
        if (code == KeyEvent.VK_D || code == KeyEvent.VK_RIGHT) rightPressed = false;
        if (code == KeyEvent.VK_SPACE || code == KeyEvent.VK_E) actionPressed = false;
        if (code == KeyEvent.VK_ENTER) enterPressed = false;
    }

    // Estos métodos permiten que el juego consulte el estado de cada tecla.
    public boolean isUpPressed() { return upPressed; }
    public boolean isDownPressed() { return downPressed; }
    public boolean isLeftPressed() { return leftPressed; }
    public boolean isRightPressed() { return rightPressed; }
    public boolean isActionPressed() { return actionPressed; }
    public boolean isEnterPressed() { return enterPressed; }
}
