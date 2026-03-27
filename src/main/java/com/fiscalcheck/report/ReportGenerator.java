package com.fiscalcheck.report;

import com.fiscalcheck.model.Category;
import com.fiscalcheck.model.Config;
import com.fiscalcheck.model.Transaction;
import com.fiscalcheck.util.ConfigLoader;
import com.fiscalcheck.util.Constants;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ReportGenerator {
    private static final Logger logger = LoggerFactory.getLogger(ReportGenerator.class);
    private final Config config;
    private final NumberFormat currencyFormatter;

    public ReportGenerator() {
        this.config = ConfigLoader.loadConfig();
        this.currencyFormatter = NumberFormat.getCurrencyInstance(new Locale("en", "IN"));
    }

    public void generateReport(BigDecimal totalSpent, Map<Category, Double> percentages, int score, String rating,
            List<String> anomalies, List<Transaction> topTransactions, String trendSummary) {

        StringBuilder report = new StringBuilder();
        report.append(Constants.DASHBOARD_HEADER).append("\n");
        report.append("\n## FINANCIAL SUMMARY\n");
        report.append("Total Spent: ").append(currencyFormatter.format(totalSpent)).append("\n\n");

        report.append(formatCategoryRow("Needs", percentages.getOrDefault(Category.NEEDS, 0.0),
                config.getTargetNeedsPercent()));
        report.append(formatCategoryRow("Wants", percentages.getOrDefault(Category.WANTS, 0.0),
                config.getTargetWantsPercent()));
        report.append(formatCategoryRow("Savings", percentages.getOrDefault(Category.SAVINGS, 0.0),
                config.getTargetSavingsPercent()));

        report.append("\n----------------------------\n");
        report.append(String.format("## SCORE: %d/100 (%s)\n", score, rating));
        report.append("----------------------------\n");

        report.append("\n## TREND ANALYSIS\n");
        report.append(trendSummary).append("\n");

        report.append("\n## TOP 3 EXPENSES\n");
        for (Transaction t : topTransactions) {
            report.append(
                    String.format("* %s: %s (%s)\n", t.date(), t.description(), currencyFormatter.format(t.amount())));
        }

        if (!anomalies.isEmpty()) {
            report.append("\n## ⚠️ ANOMALIES DETECTED\n");
            anomalies.forEach(anomaly -> report.append("* ").append(anomaly).append("\n"));
        } else {
            report.append("\n✅ No major anomalies detected.\n");
        }

        report.append("\n").append(Constants.DASHBOARD_FOOTER);

        String finalReport = report.toString();
        System.out.println(finalReport);

        exportToFile(finalReport);
    }

    private String formatCategoryRow(String label, Double actual, Double target) {
        String status;
        if (label.equals("Savings")) {
            status = actual >= target ? "PERFECT" : "UNDER";
        } else {
            status = actual > target ? "OVER" : (actual < target ? "UNDER" : "PERFECT");
        }
        return String.format("%-10s: %5.1f%% (Target: %4.0f%%) [%s]\n", label, actual, target, status);
    }

    private void exportToFile(String content) {
        String fileName = config.getReportFileName();
        try (FileWriter writer = new FileWriter(fileName)) {
            writer.write(content);
            System.out.println("\n📂 Report exported to: " + fileName);
            logger.info("Report exported to {}", fileName);
        } catch (IOException e) {
            System.err.println("❌ Error exporting report: " + e.getMessage());
            logger.error("Failed to export report to {}", fileName, e);
        }
    }
}
