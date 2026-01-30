package com.poker.model;

import lombok.Value;

/**
 * Represents a playing card with rank and suit.
 */
@Value
public class Card {
    Rank rank;
    Suit suit;
    
    /**
     * Creates a card representation string.
     * Format: RANK_SUIT (e.g., "ACE_SPADES", "TWO_HEARTS")
     */
    public String toProtocolString() {
        return rank.name() + "_" + suit.name();
    }
    
    /**
     * Parses a card from protocol string format.
     * 
     * @param cardStr Card string in format "RANK_SUIT"
     * @return Card instance
     */
    public static Card fromProtocolString(String cardStr) {
        if (cardStr == null || cardStr.isEmpty()) {
            throw new IllegalArgumentException("Card string cannot be null or empty");
        }
        
        String[] parts = cardStr.split("_");
        if (parts.length != 2) {
            throw new IllegalArgumentException("Invalid card format: " + cardStr);
        }
        
        Rank rank = Rank.valueOf(parts[0]);
        Suit suit = Suit.valueOf(parts[1]);
        return new Card(rank, suit);
    }
    
    @Override
    public String toString() {
        return rank.getSymbol() + suit.getSymbol();
    }
    
    /**
     * Card rank enumeration.
     */
    public enum Rank {
        TWO(2, "2"), THREE(3, "3"), FOUR(4, "4"), FIVE(5, "5"),
        SIX(6, "6"), SEVEN(7, "7"), EIGHT(8, "8"), NINE(9, "9"),
        TEN(10, "T"), JACK(11, "J"), QUEEN(12, "Q"), KING(13, "K"), ACE(14, "A");
        
        private final int value;
        private final String symbol;
        
        Rank(int value, String symbol) {
            this.value = value;
            this.symbol = symbol;
        }
        
        public int getValue() {
            return value;
        }
        
        public String getSymbol() {
            return symbol;
        }
    }
    
    /**
     * Card suit enumeration.
     */
    public enum Suit {
        HEARTS("♥"), DIAMONDS("♦"), CLUBS("♣"), SPADES("♠");
        
        private final String symbol;
        
        Suit(String symbol) {
            this.symbol = symbol;
        }
        
        public String getSymbol() {
            return symbol;
        }
    }
}

