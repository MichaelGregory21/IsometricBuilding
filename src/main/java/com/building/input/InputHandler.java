package com.building.input;

import java.awt.KeyEventDispatcher;
import java.awt.KeyboardFocusManager;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.JPanel;


public class InputHandler {

    private final InputQueue inputQueue;

    public InputHandler(JPanel panel, InputQueue inputQueue) {
        this.inputQueue = inputQueue;
        setUpKeyboard(panel);
        setupMouse(panel);
        setupMouseWheel(panel);
    }

    private void setUpKeyboard(JPanel panel) {
        KeyEventDispatcher dispatcher = e -> {
            Key key = Key.fromKeyCode(e.getKeyCode());
            if (key == null) {
                return false;
            }
            if (e.getID() == KeyEvent.KEY_PRESSED) {
                inputQueue.publish(new InputEvent(InputEvent.Type.KEY_PRESSED, key));
            }
            else if (e.getID() == KeyEvent.KEY_RELEASED) {
                inputQueue.publish(new InputEvent(InputEvent.Type.KEY_RELEASED, key));
            }
            return false;
        };
        KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(dispatcher);
    }

    private void setupMouse(JPanel panel) {
        panel.addMouseListener(new MouseAdapter() {
            @Override 
            public void mousePressed(MouseEvent e) {
                switch (e.getButton()) {
                    case MouseEvent.BUTTON1 -> publishMouseEvent(InputEvent.Type.MOUSE_1_PRESSED, e);
                    case MouseEvent.BUTTON2 -> publishMouseEvent(InputEvent.Type.MOUSE_2_PRESSED, e);
                    case MouseEvent.BUTTON3 -> publishMouseEvent(InputEvent.Type.MOUSE_3_PRESSED, e);
                }
            }

            @Override 
            public void mouseReleased(MouseEvent e) {
                switch (e.getButton()) {
                    case MouseEvent.BUTTON1 -> publishMouseEvent(InputEvent.Type.MOUSE_1_RELEASED, e);
                    case MouseEvent.BUTTON2 -> publishMouseEvent(InputEvent.Type.MOUSE_2_RELEASED, e);
                    case MouseEvent.BUTTON3 -> publishMouseEvent(InputEvent.Type.MOUSE_3_RELEASED, e);
                }
            }

            @Override 
            public void mouseClicked(MouseEvent e) {
                switch (e.getButton()) {
                    case MouseEvent.BUTTON1 -> publishMouseEvent(InputEvent.Type.MOUSE_1_CLICKED, e);
                    case MouseEvent.BUTTON2 -> publishMouseEvent(InputEvent.Type.MOUSE_2_CLICKED, e);
                    case MouseEvent.BUTTON3 -> publishMouseEvent(InputEvent.Type.MOUSE_3_CLICKED, e);
                }
            }
        });

        panel.addMouseMotionListener(new MouseAdapter() {
            @Override 
            public void mouseMoved(MouseEvent e) {
                updateMousePosition(e);
            }

            @Override 
            public void mouseDragged(MouseEvent e) {
                updateMousePosition(e);
            }
        });
    }

    private void setupMouseWheel(JPanel panel) {
        panel.addMouseWheelListener(e -> {
            inputQueue.publish(new InputEvent(InputEvent.Type.MOUSE_WHEEL_MOVED, e.getWheelRotation()));
        });
    }

    private void publishMouseEvent(InputEvent.Type type, MouseEvent e) {
        inputQueue.publish(new InputEvent(type, e.getPoint()));
    }

    private void updateMousePosition(MouseEvent e) {
        inputQueue.setMousePosition(e.getPoint());
    }
}
