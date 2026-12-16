package com.building.input;

import java.util.function.Consumer;
import java.util.function.Predicate;

public class InputSubscription {
    private InputListener listener;
    private Consumer<InputEvent> callback;
    private Predicate<InputEvent> filter;

    public InputSubscription(InputListener listener, Consumer<InputEvent> callback, Predicate<InputEvent> filter) {
        this.listener = listener;
        this.callback = callback;
        this.filter = filter;
    }

    public InputListener getListener() {
        return listener;
    }

    public Consumer<InputEvent> getCallback() {
        return callback;
    }

    public Predicate<InputEvent> getFilter() {
        return filter;
    }
}
