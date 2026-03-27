package com.fiscalcheck.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.fiscalcheck.model.Category;
import org.junit.jupiter.api.Test;

public class CategorizerTest {

    private final Categorizer categorizer = new Categorizer();

    @Test
    public void testCategorizeNeeds() {
        assertEquals(Category.NEEDS, categorizer.categorize("Monthly Rent Payment"));
        assertEquals(Category.NEEDS, categorizer.categorize("GROCERIES STORE NY"));
    }

    @Test
    public void testCategorizeWants() {
        assertEquals(Category.WANTS, categorizer.categorize("Netflix Subscription"));
        assertEquals(Category.WANTS, categorizer.categorize("Starbucks Coffee"));
    }

    @Test
    public void testCategorizeSavings() {
        assertEquals(Category.SAVINGS, categorizer.categorize("Mutual Fund SIP"));
        assertEquals(Category.SAVINGS, categorizer.categorize("Stock Investment"));
    }

    @Test
    public void testCategorizeUnknown() {
        assertEquals(Category.UNKNOWN, categorizer.categorize("Random unknown transaction"));
    }
}
