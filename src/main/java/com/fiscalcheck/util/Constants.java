package com.fiscalcheck.util;

import com.fiscalcheck.model.Category;
import java.util.Map;
import java.util.Set;

public class Constants {
    // Keyword mappings for categorization
    public static final Map<Category, Set<String>> CATEGORY_KEYWORDS = Map.of(
        Category.NEEDS, Set.of("rent", "groceries", "electricity", "water", "gas", "internet", "insurance", "medical", "hospital"),
        Category.WANTS, Set.of("netflix", "zomato", "swiggy", "starbucks", "movie", "shopping", "clothes", "gaming", "dining"),
        Category.SAVINGS, Set.of("sip", "investment", "transfer", "savings", "mutual fund", "stock", "equity", "gold")
    );

    // Anomaly Detection
    public static final double ANOMALY_MEDIUM_THRESHOLD = 2.0;
    public static final double ANOMALY_HIGH_THRESHOLD = 3.0;

    // CLI Formatting
    public static final String DASHBOARD_HEADER = "==========================================\n" +
                                                  "FISCAL-CHECK HEALTH REPORT\n" +
                                                  "==========================";
    public static final String DASHBOARD_FOOTER = "==========================================";

    private Constants() {
        // Private constructor to prevent instantiation
    }
}
