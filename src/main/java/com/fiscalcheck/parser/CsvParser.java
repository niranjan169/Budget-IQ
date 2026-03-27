package com.fiscalcheck.parser;

import com.fiscalcheck.model.Category;
import com.fiscalcheck.model.Transaction;
import com.fiscalcheck.service.Categorizer;
import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvValidationException;
import java.io.FileReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CsvParser {
    private static final Logger logger = LoggerFactory.getLogger(CsvParser.class);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public List<Transaction> parseCsv(String filePath) {
        List<Transaction> transactions = new ArrayList<>();
        Categorizer categorizer = new Categorizer();

        try (CSVReader reader = new CSVReader(new FileReader(filePath))) {
            String[] nextLine;
            // Skip header if it exists
            String[] header = reader.readNext();
            if (header != null && !header[0].equalsIgnoreCase("date")) {
                // If the first row is not a header, process it as data
                processLine(header, transactions, categorizer);
            }

            while ((nextLine = reader.readNext()) != null) {
                processLine(nextLine, transactions, categorizer);
            }
        } catch (IOException | CsvValidationException e) {
            logger.error("Error reading CSV file: {}", e.getMessage());
        }

        return transactions;
    }

    private void processLine(String[] line, List<Transaction> transactions, Categorizer categorizer) {
        if (line.length < 3) {
            logger.warn("Skipping invalid row: {}", String.join(",", line));
            return;
        }

        try {
            LocalDate date = LocalDate.parse(line[0].trim(), DATE_FORMATTER);
            BigDecimal amount = new BigDecimal(line[1].trim());
            String description = line[2].trim();

            Category category = categorizer.categorize(description);
            transactions.add(new Transaction(date, amount, description, category));
        } catch (DateTimeParseException | NumberFormatException e) {
            logger.warn("Skipping malformed row: {} - {}", String.join(",", line), e.getMessage());
        }
    }
}
