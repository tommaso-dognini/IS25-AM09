package it.polimi.ingsw.is25am09.Model.Game;

import java.io.File;
import java.io.FileFilter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Utility methods for game state persistence.
 */
public class PersistenceUtils {
    private static final String DEFAULT_SAVE_DIR = "saves";
    private static final int MAX_AUTO_SAVES = 5;
    private static final int MAX_ERROR_SAVES = 10;

    /**
     * Ensures the save directory exists.
     *
     * @param directory The directory to ensure exists
     * @return The Path to the directory
     */
    public static Path ensureSaveDirectory(String directory) {
        Path dirPath = Paths.get(directory);
        try {
            if (!Files.exists(dirPath)) {
                Files.createDirectories(dirPath);
            }
            return dirPath;
        } catch (IOException e) {
            System.err.println("Failed to create save directory: " + e.getMessage());
            return null;
        }
    }

    /**
     * Get the default save directory.
     *
     * @return The default save directory
     */
    public static String getDefaultSaveDirectory() {
        return DEFAULT_SAVE_DIR;
    }

    /**
     * Creates a backup of a save file.
     *
     * @param filePath The file to backup
     * @return The path to the backup file, or null if backup failed
     */
    public static Path createBackup(String filePath) {
        try {
            Path source = Paths.get(filePath);
            String fileName = source.getFileName().toString();
            String backupName = fileName.replace(".json", "_backup_" +
                    new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date()) + ".json");
            Path backupDir = source.getParent().resolve("backups");

            if (!Files.exists(backupDir)) {
                Files.createDirectories(backupDir);
            }

            Path target = backupDir.resolve(backupName);
            Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);
            return target;
        } catch (IOException e) {
            System.err.println("Failed to create backup: " + e.getMessage());
            return null;
        }
    }

    /**
     * Manage save files by cleaning up old files when there are too many.
     *
     * @param saveDir The save directory
     */
    public static void manageSaveFiles(String saveDir) {
        // Clean up auto saves
        cleanupSaveFiles(saveDir, "auto_", MAX_AUTO_SAVES);

        // Clean up error saves
        cleanupSaveFiles(saveDir, "error_", MAX_ERROR_SAVES);
    }

    /**
     * Clean up old save files of a specific type when there are too many.
     *
     * @param saveDir The save directory
     * @param prefix The prefix of save files to clean up
     * @param maxFiles The maximum number of files to keep
     */
    private static void cleanupSaveFiles(String saveDir, String prefix, int maxFiles) {
        File dir = new File(saveDir);

        // Filter files by prefix
        File[] files = dir.listFiles(new FileFilter() {
            @Override
            public boolean accept(File file) {
                return file.isFile() && file.getName().startsWith(prefix) && file.getName().endsWith(".json");
            }
        });

        if (files != null && files.length > maxFiles) {
            // Sort files by last modified date
            Arrays.sort(files, new Comparator<File>() {
                @Override
                public int compare(File f1, File f2) {
                    return Long.compare(f1.lastModified(), f2.lastModified());
                }
            });

            // Delete oldest files to stay under limit
            for (int i = 0; i < files.length - maxFiles; i++) {
                if (!files[i].delete()) {
                    System.err.println("Failed to delete old save file: " + files[i].getPath());
                }
            }
        }
    }

    /**
     * Extract the state name from a save file name.
     *
     * @param fileName The save file name
     * @return The state name, or null if it couldn't be extracted
     */
    public static String extractStateName(String fileName) {
        Pattern pattern = Pattern.compile("gamestate_(.+)_\\d{8}_\\d{6}\\.json");
        Matcher matcher = pattern.matcher(fileName);

        if (matcher.matches()) {
            return matcher.group(1);
        }

        return null;
    }

    /**
     * Extract the timestamp from a save file name.
     *
     * @param fileName The save file name
     * @return The timestamp as a string, or null if it couldn't be extracted
     */
    public static String extractTimestamp(String fileName) {
        Pattern pattern = Pattern.compile("gamestate_.+_(\\d{8}_\\d{6})\\.json");
        Matcher matcher = pattern.matcher(fileName);

        if (matcher.matches()) {
            return matcher.group(1);
        }

        return null;
    }

    /**
     * Format a timestamp from a save file for display.
     *
     * @param timestamp The timestamp from a save file
     * @return A formatted timestamp string for display
     */
    public static String formatTimestamp(String timestamp) {
        if (timestamp == null) return null;

        try {
            String year = timestamp.substring(0, 4);
            String month = timestamp.substring(4, 6);
            String day = timestamp.substring(6, 8);
            String hour = timestamp.substring(9, 11);
            String minute = timestamp.substring(11, 13);
            String second = timestamp.substring(13, 15);

            return year + "-" + month + "-" + day + " " + hour + ":" + minute + ":" + second;
        } catch (IndexOutOfBoundsException e) {
            return timestamp;
        }
    }

    /**
     * Get information about a save file.
     *
     * @param fileName The save file name
     * @return A string with information about the save file
     */
    public static String getSaveFileInfo(String fileName) {
        String stateName = extractStateName(fileName);
        String timestamp = extractTimestamp(fileName);
        String formattedTimestamp = formatTimestamp(timestamp);

        return "Save: " + (stateName != null ? stateName : "Unknown") +
                " (" + (formattedTimestamp != null ? formattedTimestamp : "Unknown time") + ")";
    }
}