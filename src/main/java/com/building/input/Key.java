package com.building.input;

import java.awt.event.KeyEvent;

public enum Key {
    W(KeyEvent.VK_W),
    A(KeyEvent.VK_A),
    S(KeyEvent.VK_S),
    D(KeyEvent.VK_D),
    F(KeyEvent.VK_F),
    SPACE(KeyEvent.VK_SPACE),
    ENTER(KeyEvent.VK_ENTER),
    ESCAPE(KeyEvent.VK_ESCAPE),
    SHIFT(KeyEvent.VK_SHIFT);

    private final int keyCode;

    Key(int keyCode) {
        this.keyCode = keyCode;
    }

    public int getKeyCode() {
        return keyCode;
    }

    public static Key fromKeyCode(int keyCode) {
        for (Key key : values()) {
            if (key.getKeyCode() == keyCode) {
                return key;
            }
        }
        return null;
    }
}
