package com.building.input;

public class InputEvent {

    public enum Type {
        KEY_PRESSED,
        KEY_RELEASED,
        KEY_TYPED,
        KEY_CLICKED,
        MOUSE_1_PRESSED,
        MOUSE_2_PRESSED,
        MOUSE_3_PRESSED,
        MOUSE_1_RELEASED,
        MOUSE_2_RELEASED,
        MOUSE_3_RELEASED,
        MOUSE_1_CLICKED,
        MOUSE_2_CLICKED,
        MOUSE_3_CLICKED,
        MOUSE_WHEEL_MOVED,
        MOUSE_MOVED
    }

    private final Type type;
    private final Object data;

    public InputEvent(Type type, Object data) {
        this.type = type;
        this.data = data;
    }

    public Type getType() {
        return type;
    }

    public Object getData() {
        return data;
    }
    
}
