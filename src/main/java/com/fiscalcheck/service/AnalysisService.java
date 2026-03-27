package com.fiscalcheck.service;

import com.fiscalcheck.model.Category;
import com.fiscalcheck.model.Transaction;
import com.fiscalcheck.util.Constants;
import com.fiscalcheck.model.Config;
import com.fiscalcheck.util.ConfigLoader;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AnalysisService {
    private static final Logger logger = LoggerFactory.getLogger(AnalysisService.class);
    private final Config config;

    public AnalysisService() {
        this.config = ConfigLoader.loadConfig();
    }

    public AnalysisService(Config config) {
        this.config = config;
    }

    /**
     * Calculates the total amount spent for each category.
     * @param transactions Total transactions list.
     * @return Map of Category to BigDecimal total.
     */
    public Map<Category, BigDecimal> calculateCategoryTotals(List<Transaction> transactions) {
        if (transactions == null || transactions.isEmpty()) {
            logger.debug("Provided transactions list is null or empty");
            return Collections.emptyMap();
        }

        logger.info("Calculating category totals for {} transactions", transactions.size());

        return transactions.stream()
            .collect(Collectors.groupingBy(
                Transaction::category,
                Collectors.reducing(BigDecimal.ZERO, Transaction::amount, BigDecimal::add)
            ));
    }

    /**
     * Calculates the sum of all category totals.
     */
    public BigDecimal calculateTotalSpent(Map<Category, BigDecimal> categoryTotals) {
        return categoryTotals.values().stream()
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Calculates the percentage distribution for each category.
     */
    public Map<Category, Double> calculateCategoryPercentages(Map<Category, BigDecimal> categoryTotals, BigDecimal totalSpent) {
        if (totalSpent.compareTo(BigDecimal.ZERO) == 0) {
            return Collections.emptyMap();
        }

        Map<Category, Double> percentages = new HashMap<>();
        for (var entry : categoryTotals.entrySet()) {
            double percentage = entry.getValue()
                .divide(totalSpent, 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100))
                .doubleValue();
            percentages.put(entry.getKey(), percentage);
        }
        return percentages;
    }

    /**
     * Calculates the financial health score based on target percentages.
     */
    public int calculateScore(Map<Category, Double> percentages) {
        double needs = percentages.getOrDefault(Category.NEEDS, 0.0);
        double wants = percentages.getOrDefault(Category.WANTS, 0.0);
        double savings = percentages.getOrDefault(Category.SAVINGS, 0.0);

        double totalVariance = Math.abs(needs - config.getTargetNeedsPercent()) +
                               Math.abs(wants - config.getTargetWantsPercent()) +
                               Math.abs(savings - config.getTargetSavingsPercent());

        return (int) Math.max(0, 100 - totalVariance);
    }

    /**
     * Maps the numeric score to a rating.
     */
    public String getScoreRating(int score) {
        if (score >= 80) return "EXCELLENT";
        if (score >= 60) return "GOOD";
        return "POOR";
    }

    /**
     * Detects spending anomalies based on multipliers of average spending in each category.
     * Includes severity levels: MEDIUM (>2x) and HIGH (>3x).
     */
    public List<String> detectAnomalies(List<Transaction> transactions) {
        if (transactions == null || transactions.isEmpty()) {
            return Collections.emptyList();
        }

        Map<Category, List<Transaction>> groupedTransactions = transactions.stream()
            .collect(Collectors.groupingBy(Transaction::category));

        Map<Category, BigDecimal> categoryAverages = new HashMap<>();
        for (var entry : groupedTransactions.entrySet()) {
            Category cat = entry.getKey();
            List<Transaction> catTxns = entry.getValue();
            BigDecimal sum = catTxns.stream()
                .map(Transaction::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal avg = sum.divide(BigDecimal.valueOf(catTxns.size()), 2, RoundingMode.HALF_UP);
            categoryAverages.put(cat, avg);
        }

        List<String> anomalies = new ArrayList<>();
        for (Transaction t : transactions) {
            BigDecimal average = categoryAverages.get(t.category());
            if (t.amount().compareTo(average.multiply(BigDecimal.valueOf(Constants.ANOMALY_HIGH_THRESHOLD))) > 0) {
                anomalies.add(String.format("[HIGH] %s: %s (Amount: %s) - Reason: > 3x average in %s",
                    t.date(), t.description(), t.amount(), t.category()));
            } else if (t.amount().compareTo(average.multiply(BigDecimal.valueOf(Constants.ANOMALY_MEDIUM_THRESHOLD))) > 0) {
                anomalies.add(String.format("[MEDIUM] %s: %s (Amount: %s) - Reason: > 2x average in %s",
                    t.date(), t.description(), t.amount(), t.category()));
            }
        }

        if (!anomalies.isEmpty()) {
            logger.warn("Detected {} spending anomalies", anomalies.size());
        }

        return anomalies;
    }

    /**
     * Returns the highest spending transactions.
     */
    public List<Transaction> getTopTransactions(List<Transaction> transactions, int limit) {
        return transactions.stream()
            .sorted(Comparator.comparing(Transaction::amount).reversed())
            .limit(limit)
            .collect(Collectors.toList());
    }

    /**
     * Groups transactions by Month Year for trend analysis.
     */
    public Map<String, BigDecimal> calculateMonthlyTrends(List<Transaction> transactions) {
        DateTimeFormatter monthFormatter = DateTimeFormatter.ofPattern("MMMM yyyy");
        return transactions.stream()
            .collect(Collectors.groupingBy(
                t -> t.date().format(monthFormatter),
                LinkedHashMap::new,
                Collectors.reducing(BigDecimal.ZERO, Transaction::amount, BigDecimal::add)
            ));
    }

    /**
     * Calculates the percentage change between the last two months.
     */
    public String getTrendAnalysis(Map<String, BigDecimal> monthlyTotals) {
        if (monthlyTotals.size() < 2) {
            return "Not enough data for trend analysis.";
        }

        List<Map.Entry<String, BigDecimal>> entries = new ArrayList<>(monthlyTotals.entrySet());
        Map.Entry<String, BigDecimal> lastMonth = entries.get(entries.size() - 1);
        Map.Entry<String, BigDecimal> previousMonth = entries.get(entries.size() - 2);

        BigDecimal diff = lastMonth.getValue().subtract(previousMonth.getValue());
        if (previousMonth.getValue().compareTo(BigDecimal.ZERO) == 0) return "Spending increased from 0.";
        
        BigDecimal percentChange = diff.divide(previousMonth.getValue(), 4, RoundingMode.HALF_UP)
                                      .multiply(BigDecimal.valueOf(100));

        String direction = diff.compareTo(BigDecimal.ZERO) > 0 ? "increased" : "decreased";
        return String.format("Spending %s by %.2f%% from previous month (%s to %s)",
            direction, percentChange.abs(), previousMonth.getKey(), lastMonth.getKey());
    }
}
