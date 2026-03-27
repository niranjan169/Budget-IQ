package com.fiscalcheck.service;

import com.fiscalcheck.model.Category;
import com.fiscalcheck.util.Constants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Categorizer {
    private static final Logger logger = LoggerFactory.getLogger(Categorizer.class);

    public Category categorize(String description) {
        if (description == null || description.isEmpty()) {
            return Category.UNKNOWN;
        }

        String lowerCaseDesc = description.toLowerCase();

        for (var entry : Constants.CATEGORY_KEYWORDS.entrySet()) {
            Category category = entry.getKey();
            for (String keyword : entry.getValue()) {
                if (lowerCaseDesc.contains(keyword)) {
                    return category;
                }
            }
        }

        logger.info("Category unknown for description: {}", description);
        return Category.UNKNOWN;
    }
}
