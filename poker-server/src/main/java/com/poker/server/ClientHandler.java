package com.poker.server;

import com.poker.common.Constants;
import com.poker.common.ProtocolHelper;
import com.poker.model.Game;
import com.poker.model.GameCommand;
import com.poker.model.GamePhase;
import com.poker.model.ActionType;
import com.poker.model.exceptions.NotEnoughChipsException;
import com.poker.model.exceptions.OutOfTurnException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.net.Socket;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Handles communication with a single client.
 * Implements the GameObserver interface for receiving game events.
 */
public class ClientHandler implements GameObserver, Runnable {
    private static final Logger logger = LoggerFactory.getLogger(ClientHandler.class);
    
    private final Socket socket;
    private final GameManager gameManager;
    private final BufferedReader reader;
    private final PrintWriter writer;
    private String playerId;
    private String gameId;
    private boolean connected;
    
    public ClientHandler(Socket socket, GameManager gameManager) throws IOException {
        this.socket = socket;
        this.gameManager = gameManager;
        this.reader = new BufferedReader(new InputStreamReader(socket.getInputStream(), Constants.CHARSET));
        this.writer = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), Constants.CHARSET), true);
        this.connected = true;
        this.playerId = UUID.randomUUID().toString();
    }
    
    @Override
    public void run() {
        try {
            // Handle commands
            String line;
            while (connected && (line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                
                try {
                    handleCommand(line);
                } catch (Exception e) {
                    logger.error("Error handling command: {}", line, e);
                    sendError(Constants.ERR_INVALID_COMMAND, "Error processing command: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            logger.error("Error in client handler for player {}", playerId, e);
        } finally {
            disconnect();
        }
    }
    
    /**
     * Handles a command from the client.
     * 
     * @param commandString The command string
     */
    private void handleCommand(String commandString) {
        GameCommand command = GameCommand.parse(commandString);
        
        switch (command.getAction()) {
            case Constants.CMD_HELLO:
                handleHello();
                break;
                
            case Constants.CMD_CREATE:
                handleCreate(command);
                break;
                
            case Constants.CMD_JOIN:
                handleJoin(command);
                break;
                
            case Constants.CMD_START:
                handleStart();
                break;
                
            case Constants.CMD_BET:
                handleBet(command);
                break;
                
            case Constants.CMD_CALL:
                handleCall();
                break;
                
            case Constants.CMD_CHECK:
                handleCheck();
                break;
                
            case Constants.CMD_FOLD:
                handleFold();
                break;
                
            case Constants.CMD_DRAW:
                handleDraw(command);
                break;
                
            case Constants.CMD_STATUS:
                handleStatus();
                break;
                
            case Constants.CMD_QUIT:
                disconnect();
                break;
                
            default:
                sendError(Constants.ERR_INVALID_COMMAND, "Unknown command: " + command.getAction());
        }
    }
    
    private void handleHello() {

        this.playerId = gameManager.generatePlayerId();
        logger.debug("HELLO from player {}", playerId);
    }
    
    private void handleCreate(GameCommand command) {
        int ante = command.getIntParam(Constants.PARAM_ANTE, Constants.DEFAULT_ANTE);
        int betLimit = command.getIntParam(Constants.PARAM_BET, Constants.DEFAULT_BET_LIMIT);

        
        Game game = gameManager.createGame(this.playerId, ante, betLimit);
        this.gameId = game.getId();
        
        game.addPlayer(this.playerId, "Player_" + this.playerId.substring(0, 8));
        gameManager.registerObserver(gameId, this.playerId, this);
        
        sendMessage(Constants.EVT_WELCOME, createParams(
                Constants.PARAM_GAME, gameId,
                Constants.PARAM_PLAYER, this.playerId
        ));
        
        logger.info("Player {} created game {}", this.playerId, gameId);
    }
    
    private void handleJoin(GameCommand command) {
        String targetGameId = command.getStringParam(Constants.PARAM_GAME);
        String name = command.getStringParam(Constants.PARAM_NAME);
        
        if (targetGameId == null) {
            sendError(Constants.ERR_INVALID_GAME, "Game ID required");
            return;
        }
        
        Game game = gameManager.getGame(targetGameId);
        if (game == null) {
            sendError(Constants.ERR_INVALID_GAME, "Game not found: " + targetGameId);
            return;
        }
        
        this.gameId = targetGameId;
        
        try {
            game.addPlayer(this.playerId, name != null ? name : "Player_" + this.playerId.substring(0, 8));
            gameManager.registerObserver(gameId, this.playerId, this);
            
            sendMessage(Constants.EVT_WELCOME, createParams(
                    Constants.PARAM_GAME, gameId,
                    Constants.PARAM_PLAYER, this.playerId
            ));
            
            // Broadcast lobby update
            gameManager.broadcastLobby(gameId);
            
            logger.info("Player {} joined game {}", this.playerId, gameId);
        } catch (Exception e) {
            sendError(Constants.ERR_GAME_FULL, e.getMessage());
        }
    }
    
    private void handleStart() {
        Game game = gameManager.getGame(gameId);
        if (game == null) {
            sendError(Constants.ERR_INVALID_GAME, "Game not found");
            return;
        }
        
        if (!game.getHostId().equals(playerId)) {
            sendError(Constants.ERR_INVALID_COMMAND, "Only host can start the game");
            return;
        }
        
        try {
            game.start();
            
            // Broadcast STARTED event
            Map<String, String> params = new HashMap<>();
            params.put(Constants.PARAM_DEALER, game.getPlayers().get(game.getDealerIndex()).getId());
            gameManager.broadcast(gameId, ProtocolHelper.buildEvent(Constants.EVT_STARTED, params));
            
            gameManager.broadcastGameState(gameId);
            logger.info("Game {} started by player {}", gameId, playerId);
        } catch (Exception e) {
            sendError(Constants.ERR_INVALID_STATE, e.getMessage());
        }
    }
    
    private void handleBet(GameCommand command) {
        Integer amount = command.getIntParam(Constants.PARAM_AMOUNT);
        if (amount == null) {
            sendError(Constants.ERR_INVALID_COMMAND, "Bet amount required");
            return;
        }
        
        processAction(ActionType.BET, amount);
    }
    
    private void handleCall() {
        processAction(ActionType.CALL, null);
    }
    
    private void handleCheck() {
        processAction(ActionType.CHECK, null);
    }
    
    private void handleFold() {
        processAction(ActionType.FOLD, null);
    }
    
    private void handleDraw(GameCommand command) {
        Game game = gameManager.getGame(gameId);
        if (game == null) {
            sendError(Constants.ERR_INVALID_GAME, "Game not found");
            return;
        }
        
        // Validate that we're in DRAW phase
        if (game.getPhase() != GamePhase.DRAW) {
            sendError(Constants.ERR_INVALID_STATE, "Cannot draw in " + game.getPhase() + " phase");
            return;
        }
        
        List<Integer> cardIndices = command.getIntListParam(Constants.PARAM_CARDS);
        
        try {
            GamePhase phaseBeforeDraw = game.getPhase();
            game.processDraw(playerId, cardIndices);
            GamePhase phaseAfterDraw = game.getPhase();
            
            // If phase changed from DRAW to BET2, broadcast the updated cards
            if (phaseBeforeDraw == GamePhase.DRAW && phaseAfterDraw != GamePhase.DRAW) {
                gameManager.broadcastCardsAfterDraw(gameId);
            }
            
            gameManager.broadcastGameState(gameId);
        } catch (Exception e) {
            sendError(Constants.ERR_INVALID_CARDS, e.getMessage());
        }
    }
    
    private void handleStatus() {
        Game game = gameManager.getGame(gameId);
        if (game == null) {
            sendError(Constants.ERR_INVALID_GAME, "Game not found");
            return;
        }
        
        gameManager.broadcastGameState(gameId);
    }
    
    private void processAction(ActionType actionType, Integer amount) {
        Game game = gameManager.getGame(gameId);
        if (game == null) {
            sendError(Constants.ERR_INVALID_GAME, "Game not found");
            return;
        }
        
        // Validate that we're in a betting phase
        GamePhase currentPhase = game.getPhase();
        if (currentPhase != GamePhase.BET1 && currentPhase != GamePhase.BET2) {
            sendError(Constants.ERR_INVALID_STATE, "Cannot act in " + currentPhase + " phase");
            return;
        }
        
        try {
            game.processAction(playerId, actionType, amount);
            gameManager.broadcastGameState(gameId);
        } catch (OutOfTurnException e) {
            sendError(Constants.ERR_OUT_OF_TURN, e.getMessage());
            // Send turn event again so player can retry
            gameManager.broadcastGameState(gameId);
        } catch (NotEnoughChipsException e) {
            sendError(Constants.ERR_NOT_ENOUGH_CHIPS, e.getMessage());
            // Send turn event again so player can retry
            gameManager.broadcastGameState(gameId);
        } catch (Exception e) {
            sendError(Constants.ERR_INVALID_COMMAND, e.getMessage());
            // Send turn event again so player can retry
            gameManager.broadcastGameState(gameId);
        }
    }
    
    @Override
    public void onGameEvent(String event) {
        // Send the event as-is (already formatted by the broadcaster)
        sendRawMessage(event);
    }
    
    /**
     * Sends a protocol message to the client.
     */
    private void sendMessage(String action, Map<String, String> params) {
        // Include gameId and playerId in the message format
        String message = ProtocolHelper.buildMessage(
            gameId != null ? gameId : "NULL",
            playerId != null ? playerId : "NULL",
            action,
            params
        );
        sendRawMessage(message);
    }
    
    /**
     * Sends a raw message to the client.
     */
    private void sendRawMessage(String message) {
        if (connected && writer != null) {
            writer.println(message);
            writer.flush();
        }
    }
    
    /**
     * Sends an error message to the client.
     */
    private void sendError(String code, String reason) {
        sendMessage(Constants.EVT_ERR, createParams(
                Constants.PARAM_CODE, code,
                Constants.PARAM_REASON, reason
        ));
    }
    
    /**
     * Creates a parameters map.
     */
    private Map<String, String> createParams(String... keyValues) {
        Map<String, String> params = new HashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            if (i + 1 < keyValues.length) {
                params.put(keyValues[i], keyValues[i + 1]);
            }
        }
        return params;
    }
    
    /**
     * Disconnects the client.
     */
    public void disconnect() {
        connected = false;
        if (gameId != null) {
            gameManager.unregisterObserver(gameId, this);
        }
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException e) {
            logger.error("Error closing socket", e);
        }
    }

    public String getGameId() {
        return gameId;
    }
}

