package com.fiscalcheck.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.fiscalcheck.model.Category;
import com.fiscalcheck.model.Transaction;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

public class AnalysisServiceTest {

    private final AnalysisService analysisService = new AnalysisService();

    @Test
    public void testCalculateScorePerfect() {
        Map<Category, Double> percentages = Map.of(
            Category.NEEDS, 50.0,
            Category.WANTS, 30.0,
            Category.SAVINGS, 20.0
        );
        assertEquals(100, analysisService.calculateScore(percentages));
    }

    @Test
    public void testCalculateScoreImperfect() {
        Map<Category, Double> percentages = Map.of(
            Category.NEEDS, 60.0, // +10
            Category.WANTS, 25.0, // -5
            Category.SAVINGS, 15.0 // -5
        );
        // Variance = |60-50| + |25-30| + |15-20| = 10 + 5 + 5 = 20
        // Score = 100 - 20 = 80
        assertEquals(80, analysisService.calculateScore(percentages));
    }

    @Test
    public void testDetectAnomalies() {
        List<Transaction> transactions = List.of(
            new Transaction(LocalDate.now(), new BigDecimal("100"), "Groceries", Category.NEEDS),
            new Transaction(LocalDate.now(), new BigDecimal("100"), "Groceries", Category.NEEDS),
            new Transaction(LocalDate.now(), new BigDecimal("500"), "Luxury dinner", Category.NEEDS) // 5x average
        );
        
        List<String> anomalies = analysisService.detectAnomalies(transactions);
        assertEquals(1, anomalies.size());
        assertTrue(anomalies.get(0).contains("Luxury dinner"));
    }
}
