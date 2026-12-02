package com.building.input;

import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.KeyStroke;

public class InputHandler {

    private final InputQueue inputQueue;

    public InputHandler(JPanel panel, InputQueue inputQueue) {
        this.inputQueue = inputQueue;
        setUpKeyboard(panel);
        setupMouse(panel);
    }

    private void setUpKeyboard(JPanel panel) {
        InputMap inputMap = panel.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap actionMap = panel.getActionMap();

        for (Key key : Key.values()) {
            String pressedName = key.name() + "_PRESSED";
            String releasedName = key.name() + "_RELEASED";

            inputMap.put(KeyStroke.getKeyStroke(key.getKeyCode(), 0, false), pressedName);
            inputMap.put(KeyStroke.getKeyStroke(key.getKeyCode(), 0, true), releasedName);

            actionMap.put(pressedName, new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    inputQueue.publish(new InputEvent(InputEvent.Type.KEY_PRESSED, key));
                }
            });

            actionMap.put(releasedName, new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    inputQueue.publish(new InputEvent(InputEvent.Type.KEY_RELEASED, key));
                }
            });
        }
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

    private void publishMouseEvent(InputEvent.Type type, MouseEvent e) {
        inputQueue.publish(new InputEvent(type, e.getPoint()));
    }

    private void updateMousePosition(MouseEvent e) {
        inputQueue.setMousePosition(e.getPoint());
    }
}
