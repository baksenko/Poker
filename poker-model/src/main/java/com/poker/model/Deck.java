package com.poker.model;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Represents a standard 52-card deck with shuffling capability.
 * The server holds the master deck and clients never shuffle or declare cards.
 */
public class Deck {
    private final List<Card> cards;
    private final SecureRandom random;
    private int nextCardIndex;
    
    public Deck() {
        this.cards = new ArrayList<>();
        this.random = new SecureRandom();
        initializeDeck();
        shuffle();
    }
    
    /**
     * Initializes the deck with all 52 cards.
     */
    private void initializeDeck() {
        cards.clear();
        for (Card.Suit suit : Card.Suit.values()) {
            for (Card.Rank rank : Card.Rank.values()) {
                cards.add(new Card(rank, suit));
            }
        }
    }
    
    /**
     * Shuffles the deck using SecureRandom.
     */
    public void shuffle() {
        Collections.shuffle(cards, random);
        nextCardIndex = 0;
    }
    
    /**
     * Deals a single card from the deck.
     * 
     * @return The next card
     * @throws IllegalStateException if deck is exhausted
     */
    public Card dealCard() {
        if (nextCardIndex >= cards.size()) {
            throw new IllegalStateException("Deck is exhausted");
        }
        return cards.get(nextCardIndex++);
    }
    
    /**
     * Deals multiple cards from the deck.
     * 
     * @param count Number of cards to deal
     * @return List of dealt cards
     */
    public List<Card> dealCards(int count) {
        List<Card> dealt = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            dealt.add(dealCard());
        }
        return dealt;
    }
    
    /**
     * Returns the number of cards remaining in the deck.
     * 
     * @return Number of remaining cards
     */
    public int remainingCards() {
        return cards.size() - nextCardIndex;
    }
    
    /**
     * Resets the deck and shuffles it.
     */
    public void reset() {
        nextCardIndex = 0;
        shuffle();
    }
    
    /**
     * Returns a copy of all cards in the deck (for testing purposes).
     * 
     * @return Copy of all cards
     */
    public List<Card> getAllCards() {
        return new ArrayList<>(cards);
    }
}

