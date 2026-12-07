
package com.building;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

import com.building.core.Game;

public class App {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {

            Game game = new Game();

            JFrame window = new JFrame("Isometric Building");
            window.add(game.getGamePanel().getPanel());
            window.addWindowListener(new WindowAdapter() {
                @Override 
                public void windowClosing(WindowEvent e) {
                    game.stop();
                }
            });

            window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            window.setSize(1000, 700);
            window.setLocationRelativeTo(null);

            window.setVisible(true);

            game.start();
        });
    }
}