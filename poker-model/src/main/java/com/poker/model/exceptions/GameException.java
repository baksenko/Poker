package com.poker.model.exceptions;

/**
 * Base exception for game-related errors.
 */
public class GameException extends Exception {
    
    public GameException(String message) {
        super(message);
    }
    
    public GameException(String message, Throwable cause) {
        super(message, cause);
    }
}

