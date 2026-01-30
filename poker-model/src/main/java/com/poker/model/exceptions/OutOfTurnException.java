package com.poker.model.exceptions;

/**
 * Exception thrown when a player attempts an action out of turn.
 */
public class OutOfTurnException extends GameException {
    
    public OutOfTurnException(String message) {
        super(message);
    }
    
    public OutOfTurnException(String message, Throwable cause) {
        super(message, cause);
    }
}

