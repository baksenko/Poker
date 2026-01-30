package com.poker.model;

/**
 * Enumeration representing the phases of the poker game state machine.
 * Implements the State pattern for game state management.
 */
public enum GamePhase {
    LOBBY("Lobby - Waiting for players"),
    ANTE("Ante - Collecting forced bets"),
    DEAL("Deal - Distributing cards"),
    BET1("Bet1 - First betting round"),
    DRAW("Draw - Card exchange phase"),
    BET2("Bet2 - Second betting round"),
    SHOWDOWN("Showdown - Comparing hands"),
    PAYOUT("Payout - Distributing pot"),
    END("End - Game finished");
    
    private final String description;
    
    GamePhase(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
    
    @Override
    public String toString() {
        return name();
    }
}

