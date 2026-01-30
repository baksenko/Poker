package com.poker.model.exceptions;

/**
 * Exception thrown when a player attempts an action but doesn't have enough chips.
 */
public class NotEnoughChipsException extends GameException {
    
    public NotEnoughChipsException(String message) {
        super(message);
    }
    
    public NotEnoughChipsException(String message, Throwable cause) {
        super(message, cause);
    }
}

