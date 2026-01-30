package com.poker.server;

/**
 * Observer interface for game events.
 * Implements the Observer design pattern.
 */
public interface GameObserver {
    /**
     * Notifies the observer of a game event.
     * 
     * @param event The event message
     */
    void onGameEvent(String event);
}

