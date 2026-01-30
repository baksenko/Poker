package com.poker.model;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Strategy interface for evaluating poker hands.
 * This implements the Strategy design pattern.
 */
public interface HandEvaluator {
    /**
     * Evaluates a poker hand.
     * 
     * @param cards The cards to evaluate (must be 5 cards)
     * @return Hand evaluation result
     */
    HandEvaluation evaluate(List<Card> cards);
}

/**
 * Default implementation of HandEvaluator using standard poker rules.
 */
class DefaultHandEvaluator implements HandEvaluator {
    public DefaultHandEvaluator() {}
    
    @Override
    public HandEvaluation evaluate(List<Card> cards) {
        if (cards == null || cards.size() != 5) {
            throw new IllegalArgumentException("Must have exactly 5 cards to evaluate");
        }
        
        // Sort cards by rank (descending)
        List<Card> sortedCards = new ArrayList<>(cards);
        sortedCards.sort((a, b) -> Integer.compare(b.getRank().getValue(), a.getRank().getValue()));
        
        // Check for flush
        boolean isFlush = sortedCards.stream()
                .map(Card::getSuit)
                .distinct()
                .count() == 1;
        
        // Check for straight
        boolean isStraight = isStraight(sortedCards);
        
        // Check for royal flush
        if (isFlush && isStraight && sortedCards.get(0).getRank() == Card.Rank.ACE) {
            return new HandEvaluation(HandRank.ROYAL_FLUSH, sortedCards, calculateScore(HandRank.ROYAL_FLUSH, sortedCards));
        }
        
        // Check for straight flush
        if (isFlush && isStraight) {
            return new HandEvaluation(HandRank.STRAIGHT_FLUSH, sortedCards, calculateScore(HandRank.STRAIGHT_FLUSH, sortedCards));
        }
        
        // Group by rank
        Map<Integer, Long> rankCounts = sortedCards.stream()
                .collect(Collectors.groupingBy(c -> c.getRank().getValue(), Collectors.counting()));
        
        List<Long> counts = new ArrayList<>(rankCounts.values());
        counts.sort(Collections.reverseOrder());
        
        // Check for four of a kind
        if (counts.get(0) == 4) {
            return new HandEvaluation(HandRank.FOUR_OF_A_KIND, sortedCards, calculateScore(HandRank.FOUR_OF_A_KIND, sortedCards, rankCounts));
        }
        
        // Check for full house
        if (counts.get(0) == 3 && counts.get(1) == 2) {
            return new HandEvaluation(HandRank.FULL_HOUSE, sortedCards, calculateScore(HandRank.FULL_HOUSE, sortedCards, rankCounts));
        }
        
        // Check for flush
        if (isFlush) {
            return new HandEvaluation(HandRank.FLUSH, sortedCards, calculateScore(HandRank.FLUSH, sortedCards));
        }
        
        // Check for straight
        if (isStraight) {
            return new HandEvaluation(HandRank.STRAIGHT, sortedCards, calculateScore(HandRank.STRAIGHT, sortedCards));
        }
        
        // Check for three of a kind
        if (counts.get(0) == 3) {
            return new HandEvaluation(HandRank.THREE_OF_A_KIND, sortedCards, calculateScore(HandRank.THREE_OF_A_KIND, sortedCards, rankCounts));
        }
        
        // Check for two pair
        if (counts.get(0) == 2 && counts.get(1) == 2) {
            return new HandEvaluation(HandRank.TWO_PAIR, sortedCards, calculateScore(HandRank.TWO_PAIR, sortedCards, rankCounts));
        }
        
        // Check for one pair
        if (counts.get(0) == 2) {
            return new HandEvaluation(HandRank.ONE_PAIR, sortedCards, calculateScore(HandRank.ONE_PAIR, sortedCards, rankCounts));
        }
        
        // High card
        return new HandEvaluation(HandRank.HIGH_CARD, sortedCards, calculateScore(HandRank.HIGH_CARD, sortedCards));
    }
    
    private boolean isStraight(List<Card> sortedCards) {
        // Check for regular straight
        boolean regularStraight = true;
        for (int i = 0; i < sortedCards.size() - 1; i++) {
            int current = sortedCards.get(i).getRank().getValue();
            int next = sortedCards.get(i + 1).getRank().getValue();
            if (current - next != 1) {
                regularStraight = false;
                break;
            }
        }
        
        if (regularStraight) {
            return true;
        }
        
        // Check for A-2-3-4-5 straight (wheel)
        if (sortedCards.get(0).getRank() == Card.Rank.ACE &&
            sortedCards.get(1).getRank() == Card.Rank.FIVE &&
            sortedCards.get(2).getRank() == Card.Rank.FOUR &&
            sortedCards.get(3).getRank() == Card.Rank.THREE &&
            sortedCards.get(4).getRank() == Card.Rank.TWO) {
            // Rearrange for wheel (A at the end)
            Collections.rotate(sortedCards, -1);
            return true;
        }
        
        return false;
    }
    
    private int calculateScore(HandRank rank, List<Card> cards) {
        return calculateScore(rank, cards, null);
    }
    
    private int calculateScore(HandRank rank, List<Card> cards, Map<Integer, Long> rankCounts) {
        int baseScore = rank.getValue() * 1000000;
        int cardScore = 0;
        
        if (rankCounts != null) {
            // Sort by count (descending) then by rank (descending)
            List<Map.Entry<Integer, Long>> sortedEntries = rankCounts.entrySet().stream()
                    .sorted((a, b) -> {
                        int countCompare = Long.compare(b.getValue(), a.getValue());
                        if (countCompare != 0) return countCompare;
                        return Integer.compare(b.getKey(), a.getKey());
                    })
                    .collect(Collectors.toList());
            
            int multiplier = 1;
            for (Map.Entry<Integer, Long> entry : sortedEntries) {
                cardScore += entry.getKey() * multiplier;
                multiplier *= 100;
            }
        } else {
            // For straight/flush, use highest card
            int multiplier = 1;
            for (Card card : cards) {
                cardScore += card.getRank().getValue() * multiplier;
                multiplier *= 100;
            }
        }
        
        return baseScore + cardScore;
    }
}

