package com.poker.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import java.util.List;

class HandEvaluatorTest {
    
    private final HandEvaluator evaluator = HandEvaluatorFactory.createDefault();
    
    @Test
    void testRoyalFlush() {
        List<Card> cards = Arrays.asList(
            new Card(Card.Rank.ACE, Card.Suit.SPADES),
            new Card(Card.Rank.KING, Card.Suit.SPADES),
            new Card(Card.Rank.QUEEN, Card.Suit.SPADES),
            new Card(Card.Rank.JACK, Card.Suit.SPADES),
            new Card(Card.Rank.TEN, Card.Suit.SPADES)
        );
        
        HandEvaluation result = evaluator.evaluate(cards);
        assertEquals(HandRank.ROYAL_FLUSH, result.getRank());
    }
    
    @Test
    void testStraightFlush() {
        List<Card> cards = Arrays.asList(
            new Card(Card.Rank.NINE, Card.Suit.HEARTS),
            new Card(Card.Rank.EIGHT, Card.Suit.HEARTS),
            new Card(Card.Rank.SEVEN, Card.Suit.HEARTS),
            new Card(Card.Rank.SIX, Card.Suit.HEARTS),
            new Card(Card.Rank.FIVE, Card.Suit.HEARTS)
        );
        
        HandEvaluation result = evaluator.evaluate(cards);
        assertEquals(HandRank.STRAIGHT_FLUSH, result.getRank());
    }
    
    @Test
    void testFourOfAKind() {
        List<Card> cards = Arrays.asList(
            new Card(Card.Rank.ACE, Card.Suit.SPADES),
            new Card(Card.Rank.ACE, Card.Suit.HEARTS),
            new Card(Card.Rank.ACE, Card.Suit.DIAMONDS),
            new Card(Card.Rank.ACE, Card.Suit.CLUBS),
            new Card(Card.Rank.KING, Card.Suit.SPADES)
        );
        
        HandEvaluation result = evaluator.evaluate(cards);
        assertEquals(HandRank.FOUR_OF_A_KIND, result.getRank());
    }
    
    @Test
    void testFullHouse() {
        List<Card> cards = Arrays.asList(
            new Card(Card.Rank.KING, Card.Suit.SPADES),
            new Card(Card.Rank.KING, Card.Suit.HEARTS),
            new Card(Card.Rank.KING, Card.Suit.DIAMONDS),
            new Card(Card.Rank.QUEEN, Card.Suit.CLUBS),
            new Card(Card.Rank.QUEEN, Card.Suit.SPADES)
        );
        
        HandEvaluation result = evaluator.evaluate(cards);
        assertEquals(HandRank.FULL_HOUSE, result.getRank());
    }
    
    @Test
    void testFlush() {
        List<Card> cards = Arrays.asList(
            new Card(Card.Rank.ACE, Card.Suit.HEARTS),
            new Card(Card.Rank.TEN, Card.Suit.HEARTS),
            new Card(Card.Rank.SEVEN, Card.Suit.HEARTS),
            new Card(Card.Rank.FOUR, Card.Suit.HEARTS),
            new Card(Card.Rank.TWO, Card.Suit.HEARTS)
        );
        
        HandEvaluation result = evaluator.evaluate(cards);
        assertEquals(HandRank.FLUSH, result.getRank());
    }
    
    @Test
    void testStraight() {
        List<Card> cards = Arrays.asList(
            new Card(Card.Rank.TEN, Card.Suit.SPADES),
            new Card(Card.Rank.NINE, Card.Suit.HEARTS),
            new Card(Card.Rank.EIGHT, Card.Suit.DIAMONDS),
            new Card(Card.Rank.SEVEN, Card.Suit.CLUBS),
            new Card(Card.Rank.SIX, Card.Suit.SPADES)
        );
        
        HandEvaluation result = evaluator.evaluate(cards);
        assertEquals(HandRank.STRAIGHT, result.getRank());
    }
    
    @Test
    void testThreeOfAKind() {
        List<Card> cards = Arrays.asList(
            new Card(Card.Rank.JACK, Card.Suit.SPADES),
            new Card(Card.Rank.JACK, Card.Suit.HEARTS),
            new Card(Card.Rank.JACK, Card.Suit.DIAMONDS),
            new Card(Card.Rank.TEN, Card.Suit.CLUBS),
            new Card(Card.Rank.NINE, Card.Suit.SPADES)
        );
        
        HandEvaluation result = evaluator.evaluate(cards);
        assertEquals(HandRank.THREE_OF_A_KIND, result.getRank());
    }
    
    @Test
    void testTwoPair() {
        List<Card> cards = Arrays.asList(
            new Card(Card.Rank.TEN, Card.Suit.SPADES),
            new Card(Card.Rank.TEN, Card.Suit.HEARTS),
            new Card(Card.Rank.NINE, Card.Suit.DIAMONDS),
            new Card(Card.Rank.NINE, Card.Suit.CLUBS),
            new Card(Card.Rank.EIGHT, Card.Suit.SPADES)
        );
        
        HandEvaluation result = evaluator.evaluate(cards);
        assertEquals(HandRank.TWO_PAIR, result.getRank());
    }
    
    @Test
    void testOnePair() {
        List<Card> cards = Arrays.asList(
            new Card(Card.Rank.ACE, Card.Suit.SPADES),
            new Card(Card.Rank.ACE, Card.Suit.HEARTS),
            new Card(Card.Rank.KING, Card.Suit.DIAMONDS),
            new Card(Card.Rank.QUEEN, Card.Suit.CLUBS),
            new Card(Card.Rank.JACK, Card.Suit.SPADES)
        );
        
        HandEvaluation result = evaluator.evaluate(cards);
        assertEquals(HandRank.ONE_PAIR, result.getRank());
    }
    
    @Test
    void testHighCard() {
        List<Card> cards = Arrays.asList(
            new Card(Card.Rank.ACE, Card.Suit.SPADES),
            new Card(Card.Rank.KING, Card.Suit.HEARTS),
            new Card(Card.Rank.QUEEN, Card.Suit.DIAMONDS),
            new Card(Card.Rank.JACK, Card.Suit.CLUBS),
            new Card(Card.Rank.NINE, Card.Suit.SPADES)
        );
        
        HandEvaluation result = evaluator.evaluate(cards);
        assertEquals(HandRank.HIGH_CARD, result.getRank());
    }
    
    @Test
    void testInvalidCardCount() {
        List<Card> cards = Arrays.asList(
            new Card(Card.Rank.ACE, Card.Suit.SPADES),
            new Card(Card.Rank.KING, Card.Suit.HEARTS)
        );
        
        assertThrows(IllegalArgumentException.class, () -> {
            evaluator.evaluate(cards);
        });
    }
    
    @Test
    void testHandComparison() {
        HandEvaluation highPair = evaluator.evaluate(Arrays.asList(
            new Card(Card.Rank.ACE, Card.Suit.SPADES),
            new Card(Card.Rank.ACE, Card.Suit.HEARTS),
            new Card(Card.Rank.KING, Card.Suit.DIAMONDS),
            new Card(Card.Rank.QUEEN, Card.Suit.CLUBS),
            new Card(Card.Rank.JACK, Card.Suit.SPADES)
        ));
        
        HandEvaluation lowPair = evaluator.evaluate(Arrays.asList(
            new Card(Card.Rank.TWO, Card.Suit.SPADES),
            new Card(Card.Rank.TWO, Card.Suit.HEARTS),
            new Card(Card.Rank.KING, Card.Suit.DIAMONDS),
            new Card(Card.Rank.QUEEN, Card.Suit.CLUBS),
            new Card(Card.Rank.JACK, Card.Suit.SPADES)
        ));
        
        assertTrue(highPair.compareTo(lowPair) > 0);
    }
}

