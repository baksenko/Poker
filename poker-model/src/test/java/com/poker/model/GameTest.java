package com.poker.model;

import com.poker.common.Constants;
import com.poker.model.exceptions.NotEnoughChipsException;
import com.poker.model.exceptions.OutOfTurnException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GameTest {
    
    private Game game;
    private String player1Id;
    private String player2Id;
    
    @BeforeEach
    void setUp() {
        player1Id = "P1";
        player2Id = "P2";
        game = GameFactory.createGame(player1Id, 10, 20);
        // Add the host as a player
        game.addPlayer(player1Id, "Player1");
    }
    
    @Test
    void testGameCreation() {
        assertNotNull(game.getId());
        assertEquals(player1Id, game.getHostId());
        assertEquals(GamePhase.LOBBY, game.getPhase());
        assertEquals(10, game.getAnte());
        assertEquals(20, game.getBetLimit());
    }
    
    @Test
    void testAddPlayer() {
        Player player = game.addPlayer(player2Id, "Player2");
        assertNotNull(player);
        assertEquals(2, game.getPlayers().size()); // Host + new player
        assertEquals(player2Id, player.getId());
    }
    
    @Test
    void testAddPlayerGameFull() {
        // Host (P1) is already added in setUp, so add 3 more to reach MAX_PLAYERS (4)
        game.addPlayer("P2", "Player2");
        game.addPlayer("P3", "Player3");
        game.addPlayer("P4", "Player4");
        
        // Now game is full (4 players), adding 5th should fail
        assertThrows(IllegalStateException.class, () -> {
            game.addPlayer("P5", "Player5");
        });
    }
    
    @Test
    void testStartGame() {
        game.addPlayer(player2Id, "Player2");
        game.start();
        
        assertEquals(GamePhase.ANTE, game.getPhase());
        // Game should advance to DEAL after ANTE
        // (This happens in nextPhase, but we'll test the flow)
    }
    
    @Test
    void testStartGameNotEnoughPlayers() {
        // Remove the host player to test not enough players
        Game emptyGame = GameFactory.createGame("H1", 10, 20);
        assertThrows(IllegalStateException.class, () -> {
            emptyGame.start();
        });
    }
    
    @Test
    void testProcessActionCall() throws OutOfTurnException, NotEnoughChipsException {
        game.addPlayer(player2Id, "Player2");
        game.start(); // Goes to ANTE, then DEAL, then BET1
        
        // Skip to BET1 phase - add safety limit to prevent infinite loop
        int maxIterations = 10;
        int iterations = 0;
        while (game.getPhase() != GamePhase.BET1 && iterations < maxIterations) {
            GamePhase previousPhase = game.getPhase();
            game.nextPhase();
            // Safety check: if phase didn't change, break to prevent infinite loop
            if (game.getPhase() == previousPhase) {
                break;
            }
            iterations++;
        }
        
        // Verify we reached BET1 phase
        assertEquals(GamePhase.BET1, game.getPhase(), "Should be in BET1 phase");
        
        Player currentPlayer = game.getCurrentPlayer();
        assertNotNull(currentPlayer, "Should have a current player");
        game.processAction(currentPlayer.getId(), ActionType.CHECK, null);
        // Should advance to next player or phase
    }
    
    @Test
    void testProcessActionOutOfTurn() {
        game.addPlayer(player2Id, "Player2");
        game.start();
        
        // Try to act when not player's turn
        assertThrows(OutOfTurnException.class, () -> {
            game.processAction(player2Id, ActionType.BET, 10);
        });
    }
    
    @Test
    void testProcessDraw() {
        game.addPlayer(player2Id, "Player2");
        game.start();
        
        // Advance to DRAW phase
        while (game.getPhase() != GamePhase.DRAW) {
            game.nextPhase();
        }
        
        game.processDraw(player1Id, List.of(0, 1));
        Player player = game.getPlayer(player1Id);
        assertEquals(5, player.getHand().size()); // Should still have 5 cards
    }
    
    @Test
    void testProcessDrawTooManyCards() {
        game.addPlayer(player2Id, "Player2");
        game.start();
        
        while (game.getPhase() != GamePhase.DRAW) {
            game.nextPhase();
        }
        
        assertThrows(IllegalArgumentException.class, () -> {
            game.processDraw(player1Id, List.of(0, 1, 2, 3)); // 4 cards, max is 3
        });
    }
    
    @Test
    void testGetPlayer() {
        Player player = game.addPlayer(player2Id, "Player2");
        Player found = game.getPlayer(player2Id);
        assertEquals(player, found);
        
        assertNull(game.getPlayer("NONEXISTENT"));
    }
}

