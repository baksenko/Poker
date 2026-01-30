package com.poker.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CardTest {
    
    @Test
    void testCardCreation() {
        Card card = new Card(Card.Rank.ACE, Card.Suit.SPADES);
        assertEquals(Card.Rank.ACE, card.getRank());
        assertEquals(Card.Suit.SPADES, card.getSuit());
    }
    
    @Test
    void testProtocolString() {
        Card card = new Card(Card.Rank.KING, Card.Suit.HEARTS);
        String protocol = card.toProtocolString();
        assertEquals("KING_HEARTS", protocol);
    }
    
    @Test
    void testFromProtocolString() {
        Card card = Card.fromProtocolString("QUEEN_DIAMONDS");
        assertEquals(Card.Rank.QUEEN, card.getRank());
        assertEquals(Card.Suit.DIAMONDS, card.getSuit());
    }
    
    @Test
    void testFromProtocolStringInvalid() {
        assertThrows(IllegalArgumentException.class, () -> {
            Card.fromProtocolString("INVALID");
        });
    }
    
    @Test
    void testRankValues() {
        assertEquals(14, Card.Rank.ACE.getValue());
        assertEquals(2, Card.Rank.TWO.getValue());
        assertEquals("A", Card.Rank.ACE.getSymbol());
    }
    
    @Test
    void testSuitSymbols() {
        assertEquals("♥", Card.Suit.HEARTS.getSymbol());
        assertEquals("♠", Card.Suit.SPADES.getSymbol());
    }
}

