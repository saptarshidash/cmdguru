package com.saptarshi.cmdguru.utils;

import java.util.concurrent.atomic.AtomicBoolean;

public class Spinner {

    private static final char[] FRAMES = {'|', '/', '-', '\\'};
    private final AtomicBoolean running = new AtomicBoolean(false);
    private Thread spinnerThread;

    public void start(String message) {
        if (running.get()) return;

        running.set(true);

        spinnerThread = new Thread(() -> {
            int i = 0;
            while (running.get()) {
                System.err.print("\r" + message + " " + FRAMES[i % FRAMES.length]);
                System.err.flush();
                i++;
                try {
                    Thread.sleep(120);
                } catch (InterruptedException ignored) {}
            }
        });

        spinnerThread.setDaemon(true);
        spinnerThread.start();
    }

    public void stop() {
        running.set(false);
        if (spinnerThread != null) {
            try {
                spinnerThread.join();
            } catch (InterruptedException ignored) {}
        }
        // Clear line
        System.err.print("\r");
        System.err.print(" ".repeat(80));
        System.err.print("\r");
        System.err.flush();
    }
}

