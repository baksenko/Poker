package com.poker.model;

import com.poker.common.Constants;
import com.poker.common.ProtocolHelper;
import lombok.Value;

import java.util.List;
import java.util.Map;

/**
 * Represents a game command parsed from protocol.
 * Implements the Command design pattern.
 */
@Value
public class GameCommand {
    String action;
    Map<String, String> params;
    
    /**
     * Parses a command string into a GameCommand.
     * 
     * @param commandString The command string
     * @return Parsed GameCommand
     */
    public static GameCommand parse(String commandString) {
        ProtocolHelper.Command cmd = ProtocolHelper.parseCommand(commandString);
        return new GameCommand(cmd.getAction(), cmd.getParams());
    }
    
    /**
     * Gets an integer parameter.
     * 
     * @param key Parameter key
     * @return Integer value or null
     */
    public Integer getIntParam(String key) {
        String value = params.get(key);
        if (value == null) {
            return null;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }
    
    /**
     * Gets an integer parameter with default value.
     * 
     * @param key Parameter key
     * @param defaultValue Default value
     * @return Integer value or default
     */
    public int getIntParam(String key, int defaultValue) {
        Integer value = getIntParam(key);
        return value != null ? value : defaultValue;
    }
    
    /**
     * Gets a string parameter.
     * 
     * @param key Parameter key
     * @return String value or null
     */
    public String getStringParam(String key) {
        return params.get(key);
    }
    
    /**
     * Gets a list of integers from a comma-separated parameter.
     * 
     * @param key Parameter key
     * @return List of integers
     */
    public List<Integer> getIntListParam(String key) {
        String value = params.get(key);
        if (value == null || value.isEmpty()) {
            return List.of();
        }
        
        List<String> stringList = ProtocolHelper.parseList(value);
        return stringList.stream()
                .map(s -> {
                    try {
                        return Integer.parseInt(s.trim());
                    } catch (NumberFormatException e) {
                        return null;
                    }
                })
                .filter(i -> i != null)
                .toList();
    }
    
    /**
     * Checks if this is a CREATE command.
     * 
     * @return true if CREATE command
     */
    public boolean isCreate() {
        return Constants.CMD_CREATE.equals(action);
    }
    
    /**
     * Checks if this is a JOIN command.
     * 
     * @return true if JOIN command
     */
    public boolean isJoin() {
        return Constants.CMD_JOIN.equals(action);
    }
    
    /**
     * Checks if this is a START command.
     * 
     * @return true if START command
     */
    public boolean isStart() {
        return Constants.CMD_START.equals(action);
    }
    
    /**
     * Checks if this is a BET command.
     * 
     * @return true if BET command
     */
    public boolean isBet() {
        return Constants.CMD_BET.equals(action);
    }
    
    /**
     * Checks if this is a DRAW command.
     * 
     * @return true if DRAW command
     */
    public boolean isDraw() {
        return Constants.CMD_DRAW.equals(action);
    }
}

