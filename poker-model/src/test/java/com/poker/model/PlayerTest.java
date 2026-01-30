package com.poker.model;

import com.poker.model.exceptions.NotEnoughChipsException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PlayerTest {
    
    @Test
    void testPlayerCreation() {
        Player player = new Player("P1", "Alice", 1000);
        assertEquals("P1", player.getId());
        assertEquals("Alice", player.getName());
        assertEquals(1000, player.getChips());
        assertEquals(0, player.getCurrentBet());
        assertFalse(player.isFolded());
    }
    
    @Test
    void testBet() {
        Player player = new Player("P1", "Alice", 1000);
        player.bet(100);
        assertEquals(900, player.getChips());
        assertEquals(100, player.getCurrentBet());
    }
    
    @Test
    void testBetAllIn() {
        Player player = new Player("P1", "Alice", 1000);
        player.bet(1000);
        assertEquals(0, player.getChips());
        assertTrue(player.isAllIn());
    }
    
    @Test
    void testBetInvalid() {
        Player player = new Player("P1", "Alice", 1000);
        assertThrows(IllegalArgumentException.class, () -> {
            player.bet(1500);
        });
    }
    
    @Test
    void testAddChips() {
        Player player = new Player("P1", "Alice", 1000);
        player.addChips(500);
        assertEquals(1500, player.getChips());
    }
    
    @Test
    void testResetBet() {
        Player player = new Player("P1", "Alice", 1000);
        player.bet(100);
        player.resetBet();
        assertEquals(0, player.getCurrentBet());
    }
    
    @Test
    void testResetHand() {
        Player player = new Player("P1", "Alice", 1000);
        player.getHand().add(new Card(Card.Rank.ACE, Card.Suit.SPADES));
        player.setFolded(true);
        player.resetHand();
        
        assertTrue(player.getHand().isEmpty());
        assertFalse(player.isFolded());
    }
    
    @Test
    void testCanAct() {
        Player player = new Player("P1", "Alice", 1000);
        assertTrue(player.canAct());
        
        player.setFolded(true);
        assertFalse(player.canAct());
        
        player.setFolded(false);
        player.setAllIn(true);
        assertFalse(player.canAct());
    }
}

