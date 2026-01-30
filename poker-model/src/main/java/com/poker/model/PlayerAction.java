package com.poker.model;

import lombok.Value;

/**
 * Represents a player action in the game.
 */
@Value
public class PlayerAction {
    String playerId;
    ActionType type;
    Integer amount; // null for CHECK, CALL, FOLD
}

