package com.fiscalcheck.util;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

class FileValidatorTest {

    @TempDir
    Path tempDir;

    @Test
    void testIsValidCsvFile_NullOrEmpty() {
        assertFalse(FileValidator.isValidFile(null), "Should return false for null path");
        assertFalse(FileValidator.isValidFile(""), "Should return false for empty path");
    }

    @Test
    void testIsValidCsvFile_NonExistent() {
        Path nonExistent = tempDir.resolve("nonexistent.csv");
        assertFalse(FileValidator.isValidFile(nonExistent.toString()), "Should return false for non-existent file");
    }

    @Test
    void testIsValidCsvFile_Directory() {
        assertFalse(FileValidator.isValidFile(tempDir.toString()), "Should return false if path is a directory");
    }

    @Test
    void testIsValidCsvFile_ValidCsv() throws IOException {
        Path csvFile = tempDir.resolve("data.csv");
        Files.writeString(csvFile, "date,amount,category\n2023-01-01,100,Food");
        
        assertTrue(FileValidator.isValidFile(csvFile.toString()), "Should return true for valid .csv file");
    }

    @Test
    void testIsValidCsvFile_CaseInsensitiveExtension() throws IOException {
        Path csvFile = tempDir.resolve("DATA.CSV");
        Files.writeString(csvFile, "date,amount,category\n2023-01-01,100,Food");
        
        assertTrue(FileValidator.isValidFile(csvFile.toString()), "Should return true for .CSV extension");
    }

    @Test
    void testIsValidCsvFile_NoExtensionButAllowed() throws IOException {
        // Based on current implementation, it warns but returns true if it doesn't end with .csv
        Path plainFile = tempDir.resolve("data_without_extension");
        Files.writeString(plainFile, "some content");
        
        assertTrue(FileValidator.isValidFile(plainFile.toString()), "Current implementation returns true even without .csv extension after warning");
    }
}
