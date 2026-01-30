package com.poker.model;

import lombok.Value;
import java.util.List;

/**
 * Represents the result of evaluating a poker hand.
 */
@Value
public class HandEvaluation {
    HandRank rank;
    List<Card> cards;
    int score; // Used for comparison (higher is better)
    
    /**
     * Compares two hand evaluations.
     * 
     * @param other The other hand evaluation
     * @return Negative if this is worse, positive if better, 0 if equal
     */
    public int compareTo(HandEvaluation other) {
        // First compare by rank
        int rankComparison = Integer.compare(this.rank.getValue(), other.rank.getValue());
        if (rankComparison != 0) {
            return rankComparison;
        }
        
        // If ranks are equal, compare by score
        return Integer.compare(this.score, other.score);
    }
}

