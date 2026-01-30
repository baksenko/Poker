package com.poker.common;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Utility class for parsing and building protocol messages.
 */
public final class ProtocolHelper {
    
    private ProtocolHelper() {
        // Utility class
    }
    
    /**
     * Parses a protocol message into tokens.
     * Format: GAME_ID PLAYER_ID ACTION [PARAMS...]
     * 
     * @param message The protocol message string
     * @return Parsed protocol message
     */
    public static ProtocolMessage parseMessage(String message) {
        if (message == null || message.trim().isEmpty()) {
            throw new IllegalArgumentException("Message cannot be null or empty");
        }
        
        String[] tokens = message.trim().split(Constants.PROTOCOL_DELIMITER);
        if (tokens.length <= 2) {
            throw new IllegalArgumentException("Invalid message format: " + message);
        }
        
        String gameId = tokens[0];
        String playerId = tokens[1];
        String action = tokens[2];
        Map<String, String> params = new HashMap<>();
        
        // Parse parameters (KEY=VALUE format)
        for (int i = 3; i < tokens.length; i++) {
            String token = tokens[i];
            int equalIndex = token.indexOf(Constants.PARAM_DELIMITER);
            if (equalIndex > 0) {
                String key = token.substring(0, equalIndex);
                String value = token.substring(equalIndex + 1);
                params.put(key, value);
            }
        }
        
        return new ProtocolMessage(gameId, playerId, action, params);
    }
    
    /**
     * Parses a simple command (without game/player prefix).
     * Format: COMMAND [PARAMS...]
     * 
     * @param command The command string
     * @return Parsed command
     */
    public static Command parseCommand(String command) {
        if (command == null || command.trim().isEmpty()) {
            throw new IllegalArgumentException("Command cannot be null or empty");
        }
        
        String[] tokens = command.trim().split(Constants.PROTOCOL_DELIMITER);
        String action = tokens[0];
        Map<String, String> params = new HashMap<>();
        
        // Parse parameters
        for (int i = 1; i < tokens.length; i++) {
            String token = tokens[i];
            int equalIndex = token.indexOf(Constants.PARAM_DELIMITER);
            if (equalIndex > 0) {
                String key = token.substring(0, equalIndex);
                String value = token.substring(equalIndex + 1);
                params.put(key, value);
            }
        }
        
        return new Command(action, params);
    }
    
    /**
     * Builds a protocol message string.
     * 
     * @param gameId The game ID
     * @param playerId The player ID
     * @param action The action
     * @param params The parameters map
     * @return Formatted protocol message
     */
    public static String buildMessage(String gameId, String playerId, String action, Map<String, String> params) {
        StringBuilder sb = new StringBuilder();
        sb.append(gameId).append(Constants.PROTOCOL_DELIMITER);
        sb.append(playerId).append(Constants.PROTOCOL_DELIMITER);
        sb.append(action);
        
        if (params != null) {
            for (Map.Entry<String, String> entry : params.entrySet()) {
                sb.append(Constants.PROTOCOL_DELIMITER);
                sb.append(entry.getKey()).append(Constants.PARAM_DELIMITER).append(entry.getValue());
            }
        }
        
        return sb.toString();
    }
    
    /**
     * Builds a simple event message.
     * 
     * @param action The action
     * @param params The parameters map
     * @return Formatted event message
     */
    public static String buildEvent(String action, Map<String, String> params) {
        StringBuilder sb = new StringBuilder();
        sb.append(action);
        
        if (params != null) {
            for (Map.Entry<String, String> entry : params.entrySet()) {
                sb.append(Constants.PROTOCOL_DELIMITER);
                sb.append(entry.getKey()).append(Constants.PARAM_DELIMITER).append(entry.getValue());
            }
        }
        
        return sb.toString();
    }
    
    /**
     * Parses a comma-separated list of values.
     * 
     * @param listStr The list string
     * @return List of values
     */
    public static List<String> parseList(String listStr) {
        List<String> result = new ArrayList<>();
        if (listStr != null && !listStr.isEmpty()) {
            String[] tokens = listStr.split(Constants.LIST_DELIMITER);
            for (String token : tokens) {
                result.add(token.trim());
            }
        }
        return result;
    }
    
    /**
     * Builds a comma-separated list string.
     * 
     * @param list The list of values
     * @return Comma-separated string
     */
    public static String buildList(List<String> list) {
        if (list == null || list.isEmpty()) {
            return "";
        }
        return String.join(Constants.LIST_DELIMITER, list);
    }
    
    /**
     * Converts a string to bytes using UTF-8 encoding.
     * 
     * @param message The message string
     * @return UTF-8 encoded bytes
     */
    public static byte[] toBytes(String message) {
        return message.getBytes(StandardCharsets.UTF_8);
    }
    
    /**
     * Converts bytes to string using UTF-8 encoding.
     * 
     * @param bytes The byte array
     * @return Decoded string
     */
    public static String fromBytes(byte[] bytes) {
        return new String(bytes, StandardCharsets.UTF_8);
    }
    
    /**
     * Represents a parsed protocol message.
     */
    public static class ProtocolMessage {
        private final String gameId;
        private final String playerId;
        private final String action;
        private final Map<String, String> params;
        
        public ProtocolMessage(String gameId, String playerId, String action, Map<String, String> params) {
            this.gameId = gameId;
            this.playerId = playerId;
            this.action = action;
            this.params = params != null ? new HashMap<>(params) : new HashMap<>();
        }
        
        public String getGameId() {
            return gameId;
        }
        
        public String getPlayerId() {
            return playerId;
        }
        
        public String getAction() {
            return action;
        }
        
        public Map<String, String> getParams() {
            return new HashMap<>(params);
        }
        
        public String getParam(String key) {
            return params.get(key);
        }
        
        public String getParam(String key, String defaultValue) {
            return params.getOrDefault(key, defaultValue);
        }
    }
    
    /**
     * Represents a parsed command.
     */
    public static class Command {
        private final String action;
        private final Map<String, String> params;
        
        public Command(String action, Map<String, String> params) {
            this.action = action;
            this.params = params != null ? new HashMap<>(params) : new HashMap<>();
        }
        
        public String getAction() {
            return action;
        }
        
        public Map<String, String> getParams() {
            return new HashMap<>(params);
        }
        
        public String getParam(String key) {
            return params.get(key);
        }
        
        public String getParam(String key, String defaultValue) {
            return params.getOrDefault(key, defaultValue);
        }
    }
}

