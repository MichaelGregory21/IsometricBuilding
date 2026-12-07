package com.building.input;

import java.awt.Point;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Predicate;

public class InputDispatcher {

    private final InputQueue inputQueue;
    private final int MAX_NUMBER_OF_EVENTS_PER_FRAME;
    private final Map<InputEvent.Type, List<InputSubscription>> subscribers = new HashMap<>();
    
    public InputDispatcher(InputQueue inputQueue, int MAX_NUMBER_OF_EVENTS_PER_FRAME) {
        this.inputQueue = inputQueue;
        this.MAX_NUMBER_OF_EVENTS_PER_FRAME = MAX_NUMBER_OF_EVENTS_PER_FRAME;
    }

    public void handleInputs() {
        for (InputEvent event : inputQueue.drainEvents(this.MAX_NUMBER_OF_EVENTS_PER_FRAME)) {
            List<InputSubscription> subscriptions = subscribers.get(event.getType());
            if (subscriptions == null) {continue;}
            for (InputSubscription subscription : subscriptions) {
                if (subscription.getFilter() == null) {
                    subscription.getCallback().accept(event);
                    continue;
                }
                if (subscription.getFilter().test(event.getData())) {
                    subscription.getCallback().accept(event);
                }
            }
        }
    }

    public InputSubscription subscribe(InputListener subscriber, InputEvent.Type eventType, Consumer<InputEvent> callback, Predicate<Object> filter) {
        InputSubscription subscription = new InputSubscription(subscriber, callback, filter);
        if (subscribers.get(eventType) == null) {
            subscribers.put(eventType, new ArrayList<>());
        }
        subscribers.get(eventType).add(subscription);
        return subscription;
    }

    public InputSubscription subscribe(InputListener subscriber, InputEvent.Type eventType, Consumer<InputEvent> callback) {
        return subscribe(subscriber, eventType, callback, null);
    }

    public void unsubscribe(InputSubscription subscription, InputEvent.Type eventType) {
        List<InputSubscription> subscriptions = subscribers.get(eventType);
        if (subscriptions != null) {
            subscriptions.remove(subscription);
        }
    }


    public Point getMousePosition() {
        return inputQueue.getMousePosition();
    }
}
