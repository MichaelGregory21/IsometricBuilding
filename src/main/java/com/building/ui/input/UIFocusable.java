package com.building.ui.input;

import com.building.input.InputEvent;

public interface UIFocusable {
    default void onKeyPressed(InputEvent event) {}
    default void onKeyReleased(InputEvent event) {}
    default void onKeyTyped(char character) {}
    default void onFocusGained() {}
    default void onFocusLost() {}
}
