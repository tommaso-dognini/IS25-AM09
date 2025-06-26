package it.polimi.ingsw.is25am09.Client.TUI.Utils;

import java.util.Scanner;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * The type Global input handler.
 */
public class GlobalInputHandler {
    private static GlobalInputHandler instance = null;
    private static final Object lock = new Object();

    private final BlockingQueue<String> inputQueue;
    private final AtomicBoolean running;
    private final Thread inputThread;
    private final Scanner scanner;

    private GlobalInputHandler() {
        this.inputQueue = new LinkedBlockingQueue<>();
        this.running = new AtomicBoolean(true);
        this.scanner = new Scanner(System.in);
        this.inputThread = new Thread(this::readInput, "Global-InputHandler");
        this.inputThread.setDaemon(true);
        this.inputThread.start();
    }

    /**
     * Gets instance.
     *
     * @return the instance
     */
    public static GlobalInputHandler getInstance() {
        if (instance == null) {
            synchronized (lock) {
                if (instance == null) {
                    instance = new GlobalInputHandler();
                }
            }
        }
        return instance;
    }

    private void readInput() {
        try {
            while (running.get()) {
                if (scanner.hasNextLine()) {
                    String line = scanner.nextLine();
                    if (line != null) {
                        inputQueue.offer(line);
                    }
                } else {
                    Thread.sleep(100);
                }
            }
        } catch (Exception e) {
            System.err.println("[ERROR] Global input thread error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Gets input.
     *
     * @return the input
     */
    public String getInput() {
        String input = inputQueue.poll();
        return input;
    }

    /**
     * Has input boolean.
     *
     * @return the boolean
     */
    public boolean hasInput() {
        return !inputQueue.isEmpty();
    }

    /**
     * Shutdown.
     */
    public void shutdown() {
        running.set(false);
        inputThread.interrupt();
    }
}