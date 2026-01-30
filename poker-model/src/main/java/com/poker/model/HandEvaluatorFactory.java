package com.poker.model;

/**
 * Factory for creating HandEvaluator instances.
 * Implements the Factory design pattern.
 */
public class HandEvaluatorFactory {
    
    private HandEvaluatorFactory() {
        // Utility class
    }
    
    /**
     * Creates a default hand evaluator.
     * 
     * @return Default HandEvaluator instance
     */
    public static HandEvaluator createDefault() {
        return new DefaultHandEvaluator();
    }
}

