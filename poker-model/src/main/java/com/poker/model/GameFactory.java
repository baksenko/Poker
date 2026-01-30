package com.poker.model;

import com.poker.common.Constants;
import java.util.UUID;

/**
 * Factory for creating Game instances.
 * Implements the Factory design pattern.
 */
public class GameFactory {
    
    private GameFactory() {
        // Utility class
    }
    
    /**
     * Creates a new game with default settings.
     * 
     * @param hostId The host player ID
     * @return New game instance
     */
    public static Game createGame(String hostId) {
        return createGame(hostId, Constants.DEFAULT_ANTE, Constants.DEFAULT_BET_LIMIT);
    }
    
    /**
     * Creates a new game with specified settings.
     * 
     * @param hostId The host player ID
     * @param ante The ante amount
     * @param betLimit The bet limit
     * @return New game instance
     */
    public static Game createGame(String hostId, int ante, int betLimit) {
        String gameId = UUID.randomUUID().toString();
        return new Game(gameId, hostId, ante, betLimit);
    }
}

