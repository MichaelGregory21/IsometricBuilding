package com.building.input;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedDeque;


public class InputQueue {

    private final Queue<InputEvent> events = new ConcurrentLinkedDeque<>();
    private volatile Point mousePosition = new Point();

    public void publish(InputEvent event) {
        events.add(event);
    }

    public List<InputEvent> drainEvents(int maxEvents) {
        List<InputEvent> drained = new ArrayList<>();

        while (drained.size() < maxEvents) {
            InputEvent event = events.poll();

            if (event == null) {
                break;
            }

            drained.add(event);
        }

        return drained;
    }

    public void setMousePosition(Point position) {
        mousePosition = position;
    }

    public Point getMousePosition() {
        return new Point(mousePosition);
    }
}
