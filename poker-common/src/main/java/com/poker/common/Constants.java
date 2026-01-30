package com.poker.common;

/**
 * Common constants used across the poker game application.
 */
public final class Constants {
    
    private Constants() {
        // Utility class
    }
    
    // Game Configuration
    public static final int MIN_PLAYERS = 2;
    public static final int MAX_PLAYERS = 4;
    public static final int CARDS_PER_PLAYER = 5;
    public static final int MAX_DRAW_CARDS = 3;
    
    // Default Values
    public static final int DEFAULT_ANTE = 10;
    public static final int DEFAULT_BET_LIMIT = 20;
    public static final int DEFAULT_STARTING_CHIPS = 1000;
    
    // Protocol Delimiters
    public static final String PROTOCOL_DELIMITER = " ";
    public static final String PARAM_DELIMITER = "=";
    public static final String LIST_DELIMITER = ",";
    public static final String CARD_DELIMITER = ",";
    
    // Protocol Commands - Client to Server
    public static final String CMD_HELLO = "HELLO";
    public static final String CMD_CREATE = "CREATE";
    public static final String CMD_JOIN = "JOIN";
    public static final String CMD_START = "START";
    public static final String CMD_BET = "BET";
    public static final String CMD_CALL = "CALL";
    public static final String CMD_CHECK = "CHECK";
    public static final String CMD_FOLD = "FOLD";
    public static final String CMD_DRAW = "DRAW";
    public static final String CMD_STATUS = "STATUS";
    public static final String CMD_QUIT = "QUIT";
    
    // Protocol Events - Server to Client
    public static final String EVT_WELCOME = "WELCOME";
    public static final String EVT_LOBBY = "LOBBY";
    public static final String EVT_STARTED = "STARTED";
    public static final String EVT_STATUS = "STATUS";
    public static final String EVT_DEAL = "DEAL";
    public static final String EVT_TURN = "TURN";
    public static final String EVT_ACTION = "ACTION";
    public static final String EVT_SHOWDOWN = "SHOWDOWN";
    public static final String EVT_WINNER = "WINNER";
    public static final String EVT_ERR = "ERR";
    
    // Protocol Parameters
    public static final String PARAM_GAME = "GAME";
    public static final String PARAM_PLAYER = "PLAYER";
    public static final String PARAM_NAME = "NAME";
    public static final String PARAM_ANTE = "ANTE";
    public static final String PARAM_BET = "BET";
    public static final String PARAM_AMOUNT = "AMOUNT";
    public static final String PARAM_CARDS = "CARDS";
    public static final String PARAM_PHASE = "PHASE";
    public static final String PARAM_MINRAISE = "MINRAISE";
    public static final String PARAM_TYPE = "TYPE";
    public static final String PARAM_HAND = "HAND";
    public static final String PARAM_RANK = "RANK";
    public static final String PARAM_POT = "POT";
    public static final String PARAM_CODE = "CODE";
    public static final String PARAM_REASON = "REASON";
    public static final String PARAM_PLAYERS = "PLAYERS";
    public static final String PARAM_DEALER = "DEALER";
    public static final String PARAM_CURRENT_PLAYER = "CURRENT_PLAYER";
    public static final String PARAM_CHIPS = "CHIPS";
    
    // Error Codes
    public static final String ERR_INVALID_COMMAND = "INVALID_COMMAND";
    public static final String ERR_OUT_OF_TURN = "OUT_OF_TURN";
    public static final String ERR_NOT_ENOUGH_CHIPS = "NOT_ENOUGH_CHIPS";
    public static final String ERR_INVALID_GAME = "INVALID_GAME";
    public static final String ERR_INVALID_PLAYER = "INVALID_PLAYER";
    public static final String ERR_GAME_FULL = "GAME_FULL";
    public static final String ERR_GAME_STARTED = "GAME_STARTED";
    public static final String ERR_INVALID_STATE = "INVALID_STATE";
    public static final String ERR_INVALID_CARDS = "INVALID_CARDS";
    
    // Network Configuration
    public static final int DEFAULT_SERVER_PORT = 8888;
    public static final String DEFAULT_HOST = "localhost";
    
    // Encoding
    public static final String CHARSET = "UTF-8";
}

