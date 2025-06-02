package it.polimi.ingsw.is25am09.Client.TUI;

import java.util.Scanner;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicBoolean;

public class TUIInputHandler {
    private final BlockingQueue<String> inputQueue;
    private final AtomicBoolean running;
    private final Thread inputThread;
    private final Scanner scanner;

    public TUIInputHandler() {
        this.inputQueue = new LinkedBlockingQueue<>();
        this.running = new AtomicBoolean(true);
        this.scanner = new Scanner(System.in);
        this.inputThread = new Thread(this::readInput);
        this.inputThread.setDaemon(true);
        this.inputThread.setName("TUI-InputHandler");
        this.inputThread.start();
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
            System.err.println("[ERROR] Input thread error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public String getInput() {
        String input = inputQueue.poll();
        if (input != null) {
        } else {
            // NON loggare questo sempre, solo ogni tanto
            if (Math.random() < 0.01) { // 1% delle volte
            }
        }
        return input;
    }

    public boolean hasInput() {
        return !inputQueue.isEmpty();
    }

    public void shutdown() {
        running.set(false);
        inputThread.interrupt();
        // Non chiudere lo scanner qui, potrebbe essere usato altrove
    }
}