package com.fiscalcheck.util;


import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class FileValidator {
    private static final Logger logger = LoggerFactory.getLogger(FileValidator.class);

    public static boolean isValidFile(String filePath) {
        if (filePath == null || filePath.isEmpty()) {
            logger.error("File path is null or empty");
            return false;
        }

        Path path = Paths.get(filePath);

        if (!Files.exists(path)) {
            logger.error("File does not exist: {}", filePath);
            return false;
        }

        if (!Files.isRegularFile(path)) {
            logger.error("Not a regular file: {}", filePath);
            return false;
        }

        String lowerPath = filePath.toLowerCase();
        if (lowerPath.endsWith(".csv") || lowerPath.endsWith(".json")) {
            return true;
        }

        logger.warn("File {} does not have a supported extension (.csv, .json)", filePath);
        return true; 
    }

    private FileValidator() {
        // Private constructor to prevent instantiation
    }
}
