package com.fiscalcheck.parser;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fiscalcheck.model.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class JsonParser {
    private static final Logger logger = LoggerFactory.getLogger(JsonParser.class);
    private final ObjectMapper mapper;

    public JsonParser() {
        this.mapper = new ObjectMapper();
        this.mapper.registerModule(new JavaTimeModule());
    }

    public List<Transaction> parseJson(String filePath) {
        try {
            return mapper.readValue(new File(filePath), new TypeReference<List<Transaction>>() {});
        } catch (IOException e) {
            logger.error("Error parsing JSON file: {}", filePath, e);
            return new ArrayList<>();
        }
    }
}
