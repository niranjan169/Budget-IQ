package com.fiscalcheck.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fiscalcheck.model.Config;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;

public class ConfigLoader {
    private static final Logger logger = LoggerFactory.getLogger(ConfigLoader.class);
    private static final String CONFIG_FILE = "config.json";
    private static final ObjectMapper mapper = new ObjectMapper();

    public static Config loadConfig() {
        File file = new File(CONFIG_FILE);
        if (file.exists()) {
            try {
                logger.info("Loading configuration from {}", CONFIG_FILE);
                return mapper.readValue(file, Config.class);
            } catch (IOException e) {
                logger.error("Error loading config.json, using defaults.", e);
            }
        } else {
            logger.info("config.json not found, creating default configuration.");
            Config defaultConfig = new Config();
            saveConfig(defaultConfig);
            return defaultConfig;
        }
        return new Config();
    }

    public static void saveConfig(Config config) {
        try {
            mapper.writerWithDefaultPrettyPrinter().writeValue(new File(CONFIG_FILE), config);
            logger.info("Configuration saved to {}", CONFIG_FILE);
        } catch (IOException e) {
            logger.error("Error saving config.json", e);
        }
    }
}
