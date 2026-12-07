package main;

import javax.swing.JFrame;

/**
* Punto de entrada de la aplicación.
*/
public class Main {

    // Prepara la ventana y arranca el ciclo del juego.
    public static void main(String[] args) {
                                                                               
    JFrame window = new JFrame();
    window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    // Mantiene fijo el tamaño que define el panel.
    window.setResizable(false);
    window.setTitle("Frog Garbage Dump");

    GamePanel gamePanel = new GamePanel();
    window.add(gamePanel);
    // Calcula el tamaño de ventana a partir del contenido.
    window.pack();

    // Centra la ventana y luego la hace visible.
    window.setLocationRelativeTo(null);
    window.setVisible(true);

    // El panel recibe el teclado y comienza a actualizar/dibujar el juego.
    gamePanel.requestFocusInWindow();
    gamePanel.startGameThread();

    }
}