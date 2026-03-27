package com.fiscalcheck;

import com.fiscalcheck.model.Category;
import com.fiscalcheck.model.Transaction;
import com.fiscalcheck.parser.CsvParser;
import com.fiscalcheck.parser.JsonParser;
import com.fiscalcheck.report.ReportGenerator;
import com.fiscalcheck.service.AnalysisService;
import com.fiscalcheck.util.FileValidator;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class App {
    private static final Logger logger = LoggerFactory.getLogger(App.class);
    private static final Scanner scanner = new Scanner(System.in);
    private static List<Transaction> allTransactions = new ArrayList<>();

    public static void main(String[] args) {
        displayWelcomeMessage();
        
        if (args.length > 0) {
            System.out.println("🔹 Processing files from command line arguments...");
            processFiles(Arrays.asList(args));
        }

        boolean running = true;
        while (running) {
            displayMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    handleAnalyzeFiles();
                    break;
                case "2":
                    handleViewTrends();
                    break;
                case "3":
                    handleExportReport();
                    break;
                case "4":
                    System.out.println("👋 Exiting Fiscal-Check. Goodbye!");
                    running = false;
                    break;
                default:
                    System.out.println("❌ Invalid choice. Please try again.");
            }
        }
    }

    private static void displayWelcomeMessage() {
        System.out.println("\n******************************************");
        System.out.println("*       FISCAL-CHECK PRO v2.0            *");
        System.out.println("******************************************");
    }

    private static void displayMenu() {
        System.out.println("\n--- MAIN MENU ---");
        System.out.println("1. Analyze CSV/JSON file(s)");
        System.out.println("2. View Trends");
        System.out.println("3. Export Report");
        System.out.println("4. Exit");
        System.out.print("Select an option: ");
    }

    private static void handleAnalyzeFiles() {
        System.out.print("Enter file path(s) separated by space (e.g., jan.csv feb.csv): ");
        String input = scanner.nextLine();
        List<String> paths = Arrays.asList(input.split("\\s+"));
        processFiles(paths);
    }

    private static void processFiles(List<String> paths) {
        CsvParser csvParser = new CsvParser();
        JsonParser jsonParser = new JsonParser();
        int loadedCount = 0;

        for (String path : paths) {
            if (!FileValidator.isValidFile(path)) {
                System.out.println("⚠️ Skipping invalid file: " + path);
                continue;
            }

            try {
                System.out.println("🔹 Parsing " + path + "...");
                List<Transaction> transactions;
                if (path.toLowerCase().endsWith(".json")) {
                    transactions = jsonParser.parseJson(path);
                } else {
                    transactions = csvParser.parseCsv(path);
                }
                
                if (transactions.isEmpty()) {
                    System.out.println("⚠️ No transactions found in " + path);
                    continue;
                }

                allTransactions.addAll(transactions);
                loadedCount++;
                logger.info("Successfully loaded {} transactions from {}", transactions.size(), path);
            } catch (Exception e) {
                System.out.println("❌ Error parsing " + path + ": " + e.getMessage());
                logger.error("Error processing file: {}", path, e);
            }
        }

        if (loadedCount > 0) {
            System.out.println("\n✅ " + loadedCount + " file(s) processed. Total transactions: " + allTransactions.size());
            performAnalysis();
        }
    }

    private static void performAnalysis() {
        if (allTransactions.isEmpty()) {
            System.out.println("❌ No data available to analyze.");
            return;
        }

        System.out.println("🔹 Analyzing dataset...");
        AnalysisService analysisService = new AnalysisService();
        
        Map<Category, BigDecimal> categoryTotals = analysisService.calculateCategoryTotals(allTransactions);
        BigDecimal totalSpent = analysisService.calculateTotalSpent(categoryTotals);
        Map<Category, Double> percentages = analysisService.calculateCategoryPercentages(categoryTotals, totalSpent);
        int score = analysisService.calculateScore(percentages);
        String rating = analysisService.getScoreRating(score);
        List<String> anomalies = analysisService.detectAnomalies(allTransactions);
        List<Transaction> topTransactions = analysisService.getTopTransactions(allTransactions, 3);
        
        Map<String, BigDecimal> monthlyTrends = analysisService.calculateMonthlyTrends(allTransactions);
        String trendSummary = analysisService.getTrendAnalysis(monthlyTrends);

        ReportGenerator reportGenerator = new ReportGenerator();
        reportGenerator.generateReport(totalSpent, percentages, score, rating, anomalies, topTransactions, trendSummary);
    }

    private static void handleViewTrends() {
        if (allTransactions.isEmpty()) {
            System.out.println("❌ No data available. Please analyze files first.");
            return;
        }

        AnalysisService analysisService = new AnalysisService();
        Map<String, BigDecimal> monthlyTrends = analysisService.calculateMonthlyTrends(allTransactions);
        
        System.out.println("\n--- MONTHLY SPENDING TRENDS ---");
        monthlyTrends.forEach((month, total) -> System.out.printf("%-15s : ₹%,.2f\n", month, total));
        
        System.out.println("\n" + analysisService.getTrendAnalysis(monthlyTrends));
    }

    private static void handleExportReport() {
        if (allTransactions.isEmpty()) {
            System.out.println("❌ No data available to export. Please analyze files first.");
            return;
        }
        performAnalysis();
        System.out.println("✅ Report exported successfully.");
    }
}
