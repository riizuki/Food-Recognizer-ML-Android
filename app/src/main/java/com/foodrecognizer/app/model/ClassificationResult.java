package com.foodrecognizer.app.model;

public class ClassificationResult {
    private String label;
    private double score;

    public ClassificationResult(String label, double score) {
        this.label = label;
        this.score = score;
    }

    public String getLabel() { return label; }
    public double getScore() { return score; }

    public String getScorePercentage() {
        return String.format("%.2f%%", score * 100);
    }
}
