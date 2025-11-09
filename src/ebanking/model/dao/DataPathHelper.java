package ebanking.model.dao;

import java.io.File;
import java.nio.file.Files;

/**
 * Helper class to determine the correct data directory path
 * Works both in development (src/ebanking/data) and in packaged executable (./data)
 */
public class DataPathHelper {
    private static final String DEV_PATH = "src/ebanking/data/";
    private static final String PROD_PATH = "data/";
    private static String dataPath = null;

    /**
     * Get the appropriate data directory path based on the execution environment
     */
    public static String getDataPath(String filename) {
        if (dataPath == null) {
            initializeDataPath();
        }
        return dataPath + filename;
    }

    /**
     * Initialize the data path based on execution context
     */
    private static void initializeDataPath() {
        // Check if running from development (src folder exists)
        File devDir = new File(DEV_PATH);
        if (devDir.exists() && devDir.isDirectory()) {
            dataPath = DEV_PATH;
            System.out.println("Running in DEVELOPMENT mode. Using: " + DEV_PATH);
            return;
        }

        // Running from packaged executable - use data folder in working directory
        dataPath = PROD_PATH;
        File prodDir = new File(PROD_PATH);
        
        // Create data directory if it doesn't exist
        if (!prodDir.exists()) {
            prodDir.mkdirs();
            System.out.println("Created data directory: " + PROD_PATH);
        }
        
        System.out.println("Running in PRODUCTION mode. Using: " + PROD_PATH);
        
        // Copy default data files if they don't exist
        copyDefaultDataFiles();
    }

    /**
     * Copy default/initial data files to the data directory if they don't exist
     */
    private static void copyDefaultDataFiles() {
        String[] dataFiles = {"users.json", "accounts.json", "bills.json", "standingOrders.json"};
        
        for (String filename : dataFiles) {
            File targetFile = new File(PROD_PATH + filename);
            if (!targetFile.exists()) {
                // Try to copy from resources or create empty file
                try {
                    // Check if file exists in the JAR's resources
                    var resource = DataPathHelper.class.getResourceAsStream("/data/" + filename);
                    if (resource != null) {
                        Files.copy(resource, targetFile.toPath());
                        System.out.println("Copied default " + filename + " from resources");
                        resource.close();
                    } else {
                        // Create empty JSON array for new files
                        Files.writeString(targetFile.toPath(), "[]");
                        System.out.println("Created empty " + filename);
                    }
                } catch (Exception e) {
                    System.err.println("Could not create " + filename + ": " + e.getMessage());
                }
            }
        }
    }

    /**
     * Get the current data directory path
     */
    public static String getDataDirectory() {
        if (dataPath == null) {
            initializeDataPath();
        }
        return dataPath;
    }
}
