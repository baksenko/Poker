package com.poker.server;

import com.poker.common.Constants;
import com.poker.model.Game;
import com.poker.model.GameFactory;
import com.poker.model.Player;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Manages all active games and their observers.
 * Implements the Observer pattern for broadcasting events.
 */
public class GameManager {
    private static final Logger logger = LoggerFactory.getLogger(GameManager.class);
    
    private final Map<String, Game> games;
    private final Map<String, Set<GameObserver>> gameObservers;
    private final Map<String, Map<String, GameObserver>> playerObservers; // gameId -> playerId -> observer
    private final ExecutorService broadcastExecutor;

    public GameManager() {
        this.games = new ConcurrentHashMap<>();
        this.gameObservers = new ConcurrentHashMap<>();
        this.playerObservers = new ConcurrentHashMap<>();
        this.broadcastExecutor = Executors.newVirtualThreadPerTaskExecutor();
    }
    
    /**
     * Creates a new game.
     * 
     * @param hostId The host player ID
     * @param ante The ante amount
     * @param betLimit The bet limit
     * @return Created game
     */
    public Game createGame(String hostId, int ante, int betLimit) {
        Game game = GameFactory.createGame(hostId, ante, betLimit);
        games.put(game.getId(), game);
        gameObservers.put(game.getId(), ConcurrentHashMap.newKeySet());
        logger.info("Created game {}", game.getId());
        return game;
    }
    
    /**
     * Gets a game by ID.
     * 
     * @param gameId Game ID
     * @return Game or null if not found
     */
    public Game getGame(String gameId) {
        return games.get(gameId);
    }
    
    /**
     * Registers an observer for a game and tracks which player it belongs to.
     * 
     * @param gameId Game ID
     * @param playerId Player ID
     * @param observer The observer
     */
    public void registerObserver(String gameId, String playerId, GameObserver observer) {
        gameObservers.computeIfAbsent(gameId, k -> ConcurrentHashMap.newKeySet()).add(observer);
        playerObservers.computeIfAbsent(gameId, k -> new ConcurrentHashMap<>()).put(playerId, observer);
    }
    
    /**
     * Registers an observer for a game (legacy method for backward compatibility).
     * 
     * @param gameId Game ID
     * @param observer The observer
     */
    public void registerObserver(String gameId, GameObserver observer) {
        gameObservers.computeIfAbsent(gameId, k -> ConcurrentHashMap.newKeySet()).add(observer);
    }
    
    /**
     * Unregisters an observer from a game.
     * 
     * @param gameId Game ID
     * @param observer The observer
     */
    public void unregisterObserver(String gameId, GameObserver observer) {
        Set<GameObserver> observers = gameObservers.get(gameId);
        if (observers != null) {
            observers.remove(observer);
        }
        
        Map<String, GameObserver> playerObs = playerObservers.get(gameId);
        if (playerObs != null) {
            playerObs.values().remove(observer);
        }
    }
    
    /**
     * Broadcasts a message to all observers of a game.
     * 
     * @param gameId Game ID
     * @param message The message to broadcast
     */
    public void broadcast(String gameId, String message) {
        Set<GameObserver> observers = gameObservers.get(gameId);
        if (observers != null) {
            broadcastExecutor.submit(() -> {
                for (GameObserver observer : observers) {
                    try {
                        observer.onGameEvent(message);
                    } catch (Exception e) {
                        logger.error("Error broadcasting to observer", e);
                    }
                }
            });
        }
    }
    
    /**
     * Broadcasts a message to a specific player only.
     * 
     * @param gameId Game ID
     * @param playerId Player ID
     * @param message The message to send
     */
    public void broadcastToPlayer(String gameId, String playerId, String message) {
        Map<String, GameObserver> playerObs = playerObservers.get(gameId);
        if (playerObs != null) {
            GameObserver observer = playerObs.get(playerId);
            if (observer != null) {
                broadcastExecutor.submit(() -> {
                    try {
                        observer.onGameEvent(message);
                    } catch (Exception e) {
                        logger.error("Error broadcasting to player {}", playerId, e);
                    }
                });
            }
        }
    }
    
    /**
     * Broadcasts the current game state to all observers.
     * 
     * @param gameId Game ID
     */
    public void broadcastGameState(String gameId) {
        Game game = getGame(gameId);
        if (game == null) {
            return;
        }
        
        // Handle phase transitions first
        switch (game.getPhase()) {
            case ANTE:
                // After ANTE is done, move to DEAL
                game.nextPhase();
                // Broadcast DEAL cards to all players (synchronous to ensure delivery before next phase)
                broadcastDealSync(gameId);
                // After DEAL is broadcast, move to BET1 and broadcast turn
                game.nextPhase();
                broadcastStatus(gameId);
                broadcastTurn(gameId);
                break;
            case DEAL:
                // This case should not normally be reached due to above transition
                // But if it is, move to BET1
                game.nextPhase();
                broadcastStatus(gameId);
                broadcastTurn(gameId);
                break;
            case LOBBY:
                break;
            case BET1:
            case BET2:
                broadcastStatus(gameId);
                broadcastTurn(gameId);
                break;
            case DRAW:
                // Draw phase - broadcast status to notify players draw phase has started
                broadcastStatus(gameId);
                break;
            case SHOWDOWN:
                broadcastShowdown(gameId);
                break;
            case PAYOUT:
                broadcastPayout(gameId);
                break;
            case END:
                break;
            default:
                break;
        }
    }
    
    /**
     * Broadcasts the current game status (phase and whose turn it is).
     */
    private void broadcastStatus(String gameId) {
        Game game = getGame(gameId);
        if (game == null) {
            return;
        }
        
        Player currentPlayer = game.getCurrentPlayer();
        String currentPlayerName = currentPlayer != null ? currentPlayer.getName() : "None";
        String currentPlayerId = currentPlayer != null ? currentPlayer.getId() : "None";
        
        // Build player chips information
        StringBuilder playerChips = new StringBuilder();
        for (Player p : game.getPlayers()) {
            if (playerChips.length() > 0) {
                playerChips.append(Constants.LIST_DELIMITER);
            }
            playerChips.append(p.getId()).append(":").append(p.getChips());
        }
        
        String message = String.format("%s %s=%s %s=%s %s=%s %s=%s",
                Constants.EVT_STATUS, Constants.PARAM_PHASE, game.getPhase().name(),
                Constants.PARAM_CURRENT_PLAYER, currentPlayerName,
                Constants.PARAM_PLAYER, currentPlayerId,
                Constants.PARAM_CHIPS, playerChips.toString());
        broadcast(gameId, message);
    }
    
    /**
     * Broadcasts lobby state.
     */
    public void broadcastLobby(String gameId) {
        Game game = getGame(gameId);
        if (game == null) {
            return;
        }
        
        List<String> playerNames = game.getPlayers().stream()
                .map(Player::getName)
                .toList();
        
        String playersList = String.join(Constants.LIST_DELIMITER, playerNames);

        broadcast(gameId, String.format("%s %s=%s %s=%s", 
                Constants.EVT_LOBBY, Constants.PARAM_PLAYERS, playersList, Constants.PARAM_GAME, gameId));
    }
    
    /**
     * Broadcasts deal event synchronously.
     * Each player only receives their own cards.
     * This method ensures all DEAL messages are sent before returning.
     */
    private void broadcastDealSync(String gameId) {
        Game game = getGame(gameId);
        if (game == null) {
            return;
        }
        
        // Send each player's own cards only to that specific player
        for (Player player : game.getPlayers()) {
            String cardsStr = player.getHandProtocolString();
            String message = String.format("%s %s=%s %s=%s",
                    Constants.EVT_DEAL, Constants.PARAM_PLAYER, player.getId(),
                    Constants.PARAM_CARDS, cardsStr);
            // Use synchronous broadcast to ensure message delivery
            Map<String, GameObserver> playerObs = playerObservers.get(gameId);
            if (playerObs != null) {
                GameObserver observer = playerObs.get(player.getId());
                if (observer != null) {
                    try {
                        observer.onGameEvent(message);
                    } catch (Exception e) {
                        logger.error("Error broadcasting to player {}", player.getId(), e);
                    }
                }
            }
        }
    }

    
    /**
     * Broadcasts cards to each player after the DRAW phase.
     * Each player receives their own updated cards after the draw.
     */
    public void broadcastCardsAfterDraw(String gameId) {
        Game game = getGame(gameId);
        if (game == null) {
            return;
        }
        
        // Send each player's own updated cards after draw
        for (Player player : game.getPlayers()) {
            if (!player.isFolded()) {
                String cardsStr = player.getHandProtocolString();
                String message = String.format("DRAW %s=%s",
                        Constants.PARAM_CARDS, cardsStr);
                broadcastToPlayer(gameId, player.getId(), message);
            }
        }
    }
    
    /**
     * Broadcasts turn event to the current player only.
     */
    private void broadcastTurn(String gameId) {
        Game game = getGame(gameId);
        if (game == null) {
            return;
        }
        
        Player currentPlayer = game.getCurrentPlayer();
        if (currentPlayer != null) {
            // Build player chips information
            StringBuilder playerChips = new StringBuilder();
            for (Player p : game.getPlayers()) {
                if (playerChips.length() > 0) {
                    playerChips.append(Constants.LIST_DELIMITER);
                }
                playerChips.append(p.getId()).append(":").append(p.getChips());
            }
            
            String message = String.format("%s %s=%s %s=%s %s=%d %s=%s",
                    Constants.EVT_TURN, Constants.PARAM_PLAYER, currentPlayer.getId(),
                    Constants.PARAM_PHASE, game.getPhase().name(),
                    Constants.PARAM_MINRAISE, game.getMinRaise(),
                    Constants.PARAM_CHIPS, playerChips.toString());
            broadcastToPlayer(gameId, currentPlayer.getId(), message);
        }
    }
    
    /**
     * Broadcasts showdown event.
     */
    private void broadcastShowdown(String gameId) {
        Game game = getGame(gameId);
        if (game == null) {
            return;
        }
        
        for (Player player : game.getPlayers()) {
            if (!player.isFolded() && player.getHandEvaluation() != null) {
                String message = String.format("%s %s=%s %s=%s %s=%s",
                        Constants.EVT_SHOWDOWN, Constants.PARAM_PLAYER, player.getId(),
                        Constants.PARAM_HAND, player.getHandProtocolString(),
                        Constants.PARAM_RANK, player.getHandEvaluation().getRank().name());
                broadcast(gameId, message);
            }
        }
    }
    
    /**
     * Broadcasts payout event.
     * Note: Winners are determined and chips distributed in Game.distributePot(),
     * which is called before this method. This broadcasts the final state.
     */
    private void broadcastPayout(String gameId) {
        Game game = getGame(gameId);
        if (game == null) {
            return;
        }
        
        // Broadcast winner information from the game's round winners
        for (Player winner : game.getRoundWinners()) {
            int winnings = winner.getChips() - Constants.DEFAULT_STARTING_CHIPS;
            String message = String.format("%s %s=%s %s=%d %s=%d",
                    Constants.EVT_WINNER, Constants.PARAM_PLAYER, winner.getId(),
                    Constants.PARAM_POT, winnings,
                    Constants.PARAM_CHIPS, winner.getChips());
            broadcast(gameId, message);
        }
        
        // Broadcast final chip counts for all players
        StringBuilder finalChips = new StringBuilder();
        for (Player p : game.getPlayers()) {
            if (finalChips.length() > 0) {
                finalChips.append(Constants.LIST_DELIMITER);
            }
            finalChips.append(p.getId()).append(":").append(p.getChips());
        }
        String finalMessage = String.format("%s %s=%s",
                Constants.EVT_STATUS, Constants.PARAM_CHIPS, finalChips.toString());
        broadcast(gameId, finalMessage);
    }
    
    /**
     * Generates a unique player ID.
     * 
     * @return Player ID
     */
    public synchronized String generatePlayerId() {
        return UUID.randomUUID().toString();
    }
    
    /**
     * Shuts down the game manager.
     */
    public void shutdown() {
        broadcastExecutor.shutdown();
    }
}

