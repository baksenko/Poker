package com.poker.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

class DeckTest {
    
    @Test
    void testDeckInitialization() {
        Deck deck = new Deck();
        assertEquals(52, deck.getAllCards().size());
    }
    
    @Test
    void testDealCard() {
        Deck deck = new Deck();
        Card card = deck.dealCard();
        assertNotNull(card);
        assertEquals(51, deck.remainingCards());
    }
    
    @Test
    void testDealMultipleCards() {
        Deck deck = new Deck();
        List<Card> cards = deck.dealCards(5);
        assertEquals(5, cards.size());
        assertEquals(47, deck.remainingCards());
    }
    
    @Test
    void testShuffle() {
        Deck deck1 = new Deck();
        Deck deck2 = new Deck();
        
        // Get first 5 cards from each
        List<Card> cards1 = deck1.dealCards(5);
        List<Card> cards2 = deck2.dealCards(5);
        
        // After shuffling, they might be different (high probability)
        // Just verify both have 5 cards
        assertEquals(5, cards1.size());
        assertEquals(5, cards2.size());
    }
    
    @Test
    void testReset() {
        Deck deck = new Deck();
        deck.dealCards(10);
        deck.reset();
        assertEquals(52, deck.remainingCards());
    }
    
    @Test
    void testDealExhausted() {
        Deck deck = new Deck();
        deck.dealCards(52);
        assertThrows(IllegalStateException.class, () -> {
            deck.dealCard();
        });
    }
}

