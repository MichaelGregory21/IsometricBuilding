package com.building.core;

import java.util.function.DoubleConsumer;

public class GameLoop {
    private Thread thread;
    private volatile boolean running;

    private static final double UPDATES_PER_SECOND = 60.0;
    private static final int MAX_CATCH_UP_UPDATES = 5;

    private final DoubleConsumer update;
    private final Runnable render;
    private final Runnable processInput;

    private double fps = 0;

    private int frameCount = 0;
    private double fpsTimer = 0;

    public GameLoop(DoubleConsumer update, Runnable processInput, Runnable render) {
        this.update = update;
        this.render = render;
        this.processInput = processInput;
    }

    public void start() {
        running = true;
        thread = new Thread(() -> runLoop(), "Game Loop");
        thread.start();
    }

    public void stop() {
        running = false;
        if (thread != null) {
            thread.interrupt();
        }
    }

    private void runLoop() {
        final long fixedDeltaNanos = (long) (1_000_000_000.0 / UPDATES_PER_SECOND);

        long previousTime = System.nanoTime();
        long accumulator = 0;
        fpsTimer = previousTime;

        while (running) {
            long currentTime = System.nanoTime();
            long elapsedTime = currentTime - previousTime;
            previousTime = currentTime;

            accumulator += elapsedTime;

            int updates = 0;

            processInput.run();

            while (accumulator >= fixedDeltaNanos && updates < MAX_CATCH_UP_UPDATES) {
                update.accept(fixedDeltaNanos / 1_000_000_000.0);

                accumulator -= fixedDeltaNanos;
                updates++;
            }

            if (updates == MAX_CATCH_UP_UPDATES && accumulator >= fixedDeltaNanos) {
                accumulator = 0;
            }

            render.run();
            frameCount++;

            long fpsCurrentTime = System.nanoTime();

            if (fpsCurrentTime - fpsTimer >= 1_000_000_000L) {
                fps = frameCount;
                frameCount = 0;
                fpsTimer = fpsCurrentTime;
            }
            processInput.run();

            long remainingTime = fixedDeltaNanos - accumulator;

            if (remainingTime > 0) {
                try {
                    long millis = remainingTime / 1_000_000;
                    int nano = (int) (remainingTime % 1_000_000);
                    Thread.sleep(millis, nano);
                } catch (InterruptedException e) {
                    break;
                }
            }
        }
    }

    public double getFPS() {
        return fps;
    }
}
