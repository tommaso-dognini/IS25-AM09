package it.polimi.ingsw.is25am09.Client;

/**
 * Standalone launcher for JavaFX application in fat JAR.
 * This wrapper is needed because JavaFX Application classes cannot be 
 * used directly as main class in executable JARs.
 */
public class StandaloneMain {
    public static void main(String[] args) {
        // Launch the actual JavaFX Application
        AppLauncher.main(args);
    }
}