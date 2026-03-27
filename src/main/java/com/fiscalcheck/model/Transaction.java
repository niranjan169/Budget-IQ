package com.fiscalcheck.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Represents a single bank transaction.
 * Using Java Record for immutability and clean code.
 */
public record Transaction(
    LocalDate date,
    BigDecimal amount,
    String description,
    Category category
) {}
