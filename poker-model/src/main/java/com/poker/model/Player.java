package com.poker.model;

import lombok.Getter;
import lombok.Setter;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a player in the poker game.
 */
@Getter
@Setter
public class Player {
    private String id;
    private String name;
    private int chips;
    private int currentBet;
    private List<Card> hand;
    private boolean folded;
    private boolean allIn;
    private HandEvaluation handEvaluation;
    
    public Player(String id, String name, int startingChips) {
        this.id = id;
        this.name = name;
        this.chips = startingChips;
        this.currentBet = 0;
        this.hand = new ArrayList<>();
        this.folded = false;
        this.allIn = false;
    }
    
    /**
     * Places a bet, reducing chips.
     * 
     * @param amount The amount to bet
     * @throws IllegalArgumentException if amount is negative or exceeds chips
     */
    public void bet(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Bet amount cannot be negative");
        }
        if (amount > chips) {
            throw new IllegalArgumentException("Not enough chips");
        }
        chips -= amount;
        currentBet += amount;
        if (chips == 0) {
            allIn = true;
        }
    }
    
    /**
     * Adds chips (e.g., from winning).
     * 
     * @param amount The amount to add
     */
    public void addChips(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Amount cannot be negative");
        }
        chips += amount;
    }
    
    /**
     * Resets the player's bet for a new betting round.
     */
    public void resetBet() {
        currentBet = 0;
    }
    
    /**
     * Resets player state for a new hand.
     */
    public void resetHand() {
        hand.clear();
        folded = false;
        allIn = false;
        currentBet = 0;
        handEvaluation = null;
    }
    
    /**
     * Checks if the player can act (not folded and not all-in).
     * 
     * @return true if player can act
     */
    public boolean canAct() {
        return !folded && !allIn;
    }
    
    /**
     * Returns the player's hand as a protocol string.
     * 
     * @return Comma-separated card strings
     */
    public String getHandProtocolString() {
        return hand.stream()
                .map(Card::toProtocolString)
                .reduce((a, b) -> a + "," + b)
                .orElse("");
    }
}

