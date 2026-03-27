package com.fiscalcheck.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Config {
    private double targetNeedsPercent = 50.0;
    private double targetWantsPercent = 30.0;
    private double targetSavingsPercent = 20.0;
    private double anomalyThresholdMultiplier = 2.0;
    private String reportFileName = "report.txt";
    private String logFileName = "logs/app.log";
}
