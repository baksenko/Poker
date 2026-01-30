package com.poker.model;

import com.poker.common.Constants;
import com.poker.model.exceptions.NotEnoughChipsException;
import com.poker.model.exceptions.OutOfTurnException;
import lombok.Getter;
import lombok.Setter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Main game class managing the poker game state and logic.
 * Implements the State pattern for phase management.
 */
@Getter
@Setter
public class Game {
    private static final Logger logger = LoggerFactory.getLogger(Game.class);
    
    private String id;
    private String hostId;
    private GamePhase phase;
    private List<Player> players;
    private Deck deck;
    private HandEvaluator handEvaluator;
    private int pot;
    private int ante;
    private int betLimit;
    private int currentBet;
    private int currentPlayerIndex;
    private int dealerIndex;
    private int minRaise;
    private Map<String, Integer> bettingRoundBets; // Track bets in current round
    private Set<String> playersDrawn; // Track which players have drawn
    private Set<String> playersActed; // Track which players have acted in this betting round
    private List<Player> roundWinners; // Track winners of the current round
    
    public Game(String id, String hostId, int ante, int betLimit) {
        this.id = id;
        this.hostId = hostId;
        this.ante = ante;
        this.betLimit = betLimit;
        this.phase = GamePhase.LOBBY;
        this.players = new ArrayList<>();
        this.deck = new Deck();
        this.handEvaluator = HandEvaluatorFactory.createDefault();
        this.pot = 0;
        this.currentBet = 0;
        this.currentPlayerIndex = 0;
        this.dealerIndex = 0;
        this.minRaise = betLimit;
        this.bettingRoundBets = new HashMap<>();
        this.playersDrawn = new HashSet<>();
        this.playersActed = new HashSet<>();
        this.roundWinners = new ArrayList<>();
    }
    
    /**
     * Adds a player to the game.
     * 
     * @param playerId Player ID
     * @param name Player name
     * @return The created player
     * @throws IllegalStateException if game is full or already started
     */
    public Player addPlayer(String playerId, String name) {
        if (phase != GamePhase.LOBBY) {
            throw new IllegalStateException("Cannot add players after game has started");
        }
        if (players.size() >= Constants.MAX_PLAYERS) {
            throw new IllegalStateException("Game is full");
        }
        if (players.stream().anyMatch(p -> p.getId().equals(playerId))) {
            throw new IllegalStateException("Player already in game");
        }
        
        Player player = new Player(playerId, name, Constants.DEFAULT_STARTING_CHIPS);
        players.add(player);
        logger.info("Player {} ({}) joined game {}", name, playerId, id);
        return player;
    }
    
    /**
     * Starts the game.
     * 
     * @throws IllegalStateException if conditions are not met
     */
    public void start() {
        if (phase != GamePhase.LOBBY) {
            throw new IllegalStateException("Game already started");
        }
        if (players.size() < Constants.MIN_PLAYERS) {
            throw new IllegalStateException("Not enough players to start");
        }
        
        logger.info("Starting game {}", id);
        dealerIndex = 0;
        nextPhase();
    }
    
    /**
     * Advances to the next phase of the game.
     */
    public void nextPhase() {
        switch (phase) {
            case LOBBY:
                phase = GamePhase.ANTE;
                collectAntes();
                break;
            case ANTE:
                phase = GamePhase.DEAL;
                dealCards();
                break;
            case DEAL:
                phase = GamePhase.BET1;
                startBettingRound();
                break;
            case BET1:
                phase = GamePhase.DRAW;
                playersDrawn.clear(); // Reset for new draw phase
                // Draw phase - players will exchange cards
                break;
            case DRAW:
                phase = GamePhase.BET2;
                startBettingRound();
                break;
            case BET2:
                phase = GamePhase.SHOWDOWN;
                evaluateHands();
                break;
            case SHOWDOWN:
                phase = GamePhase.PAYOUT;
                distributePot();
                break;
            case PAYOUT:
                phase = GamePhase.END;
                resetForNewHand();
                break;
            case END:
                // Game finished
                break;
        }
        logger.debug("Game {} phase changed to {}", id, phase);
    }
    
    /**
     * Collects antes from all players.
     */
    private void collectAntes() {
        for (Player player : players) {
            if (player.getChips() >= ante) {
                player.bet(ante);
                pot += ante;
            } else {
                player.bet(player.getChips());
                pot += player.getChips();
                player.setAllIn(true);
            }
        }
    }
    
    /**
     * Deals cards to all players.
     */
    private void dealCards() {
        deck.reset();
        for (Player player : players) {
            player.resetHand();
            List<Card> cards = deck.dealCards(Constants.CARDS_PER_PLAYER);
            player.getHand().addAll(cards);
        }
    }
    
    /**
     * Starts a new betting round.
     */
    private void startBettingRound() {
        currentBet = 0;
        minRaise = betLimit; // Reset min raise to bet limit for new round
        bettingRoundBets.clear();
        playersActed.clear(); // Reset players who have acted
        for (Player player : players) {
            player.resetBet();
            bettingRoundBets.put(player.getId(), 0);
        }
        
        // Find first active player to start with
        currentPlayerIndex = 0;
        while (currentPlayerIndex < players.size() && !players.get(currentPlayerIndex).canAct()) {
            currentPlayerIndex++;
        }
        
        if (currentPlayerIndex >= players.size()) {
            // All players folded or all-in, go to showdown
            nextPhase();
        }
    }
    
    /**
     * Processes a player action.
     * 
     * @param playerId Player ID
     * @param actionType Action type
     * @param amount Bet amount (null for CHECK, CALL, FOLD)
     * @throws OutOfTurnException if not player's turn
     * @throws NotEnoughChipsException if insufficient chips
     * @throws IllegalStateException if action is invalid
     */
    public void processAction(String playerId, ActionType actionType, Integer amount) 
            throws OutOfTurnException, NotEnoughChipsException {
        Player player = getPlayer(playerId);
        if (player == null) {
            throw new IllegalStateException("Player not found: " + playerId);
        }
        
        if (!isCurrentPlayer(playerId)) {
            throw new OutOfTurnException("Not player's turn: " + playerId);
        }
        
        if (player.isFolded() || player.isAllIn()) {
            throw new IllegalStateException("Player cannot act");
        }
        
        int amountToCall = currentBet - bettingRoundBets.getOrDefault(playerId, 0);
        
        switch (actionType) {
            case FOLD:
                player.setFolded(true);
                playersActed.add(playerId);
                logger.info("Player {} folded", playerId);
                break;
                
            case CHECK:
                if (amountToCall > 0) {
                    throw new IllegalStateException("Cannot check, must call or fold");
                }
                playersActed.add(playerId);
                logger.info("Player {} checked", playerId);
                break;
                
            case CALL:
                if (amountToCall == 0) {
                    throw new IllegalStateException("Cannot call, can check instead");
                }
                if (player.getChips() < amountToCall) {
                    throw new NotEnoughChipsException("Not enough chips to call");
                }
                player.bet(amountToCall);
                bettingRoundBets.put(playerId, currentBet);
                pot += amountToCall;
                playersActed.add(playerId);
                logger.info("Player {} called {}", playerId, amountToCall);
                break;
                
            case BET:
            case RAISE:
                if (amount == null) {
                    throw new IllegalArgumentException("Bet/Raise amount required");
                }
                int totalBet = bettingRoundBets.getOrDefault(playerId, 0) + amount;
                if (totalBet < currentBet + minRaise && currentBet > 0) {
                    throw new IllegalStateException("Bet must be at least min raise");
                }
                if (totalBet > player.getChips() + bettingRoundBets.getOrDefault(playerId, 0)) {
                    throw new NotEnoughChipsException("Not enough chips to bet/raise");
                }
                int actualBet = totalBet - bettingRoundBets.getOrDefault(playerId, 0);
                player.bet(actualBet);
                bettingRoundBets.put(playerId, totalBet);
                pot += actualBet;
                currentBet = totalBet;
                minRaise = Math.max(minRaise, actualBet);
                playersActed.add(playerId);
                logger.info("Player {} bet/raised {}", playerId, actualBet);
                break;
        }
        
        // Move to next player
        advanceToNextPlayer();
        
        // Check if betting round is complete
        if (isBettingRoundComplete()) {
            nextPhase();
        }
    }
    
    /**
     * Processes a draw action (card exchange).
     * 
     * @param playerId Player ID
     * @param cardIndices Indices of cards to exchange (0-4)
     * @throws IllegalStateException if not in DRAW phase or invalid indices
     */
    public void processDraw(String playerId, List<Integer> cardIndices) {
        if (phase != GamePhase.DRAW) {
            throw new IllegalStateException("Not in DRAW phase");
        }
        
        Player player = getPlayer(playerId);
        if (player == null) {
            throw new IllegalStateException("Player not found: " + playerId);
        }
        
        if (cardIndices == null) {
            cardIndices = new ArrayList<>(); // Empty list means no cards exchanged
        }
        
        if (cardIndices.size() > Constants.MAX_DRAW_CARDS) {
            throw new IllegalArgumentException("Cannot exchange more than " + Constants.MAX_DRAW_CARDS + " cards");
        }
        
        // Remove cards at specified indices and deal new ones
        List<Card> newCards = new ArrayList<>();
        List<Card> hand = player.getHand();
        
        // Sort indices descending to avoid index shifting issues
        List<Integer> sortedIndices = new ArrayList<>(cardIndices);
        sortedIndices.sort(Collections.reverseOrder());
        
        for (int index : sortedIndices) {
            if (index < 0 || index >= hand.size()) {
                throw new IllegalArgumentException("Invalid card index: " + index);
            }
            hand.remove(index);
            newCards.add(deck.dealCard());
        }
        
        // Add new cards
        hand.addAll(newCards);
        
        // Mark player as having drawn
        playersDrawn.add(playerId);
        
        logger.info("Player {} exchanged {} cards", playerId, cardIndices.size());
        
        // Check if all active players have drawn
        if (allActivePlayersDrawn()) {
            nextPhase();
        }
    }
    
    /**
     * Checks if all active players have drawn.
     * 
     * @return true if all active players have completed their draw
     */
    private boolean allActivePlayersDrawn() {
        return players.stream()
                .filter(p -> !p.isFolded() && !p.isAllIn())
                .allMatch(p -> playersDrawn.contains(p.getId()));
    }
    
    /**
     * Evaluates all player hands.
     */
    private void evaluateHands() {
        for (Player player : players) {
            if (!player.isFolded()) {
                HandEvaluation evaluation = handEvaluator.evaluate(player.getHand());
                player.setHandEvaluation(evaluation);
            }
        }
    }
    
    /**
     * Distributes the pot to winners.
     */
    private void distributePot() {
        List<Player> activePlayers = players.stream()
                .filter(p -> !p.isFolded())
                .collect(Collectors.toList());
        
        roundWinners.clear();
        
        if (activePlayers.isEmpty()) {
            logger.warn("No active players, pot remains");
            return;
        }
        
        if (activePlayers.size() == 1) {
            // Only one player left, they win
            Player winner = activePlayers.get(0);
            winner.addChips(pot);
            roundWinners.add(winner);
            logger.info("Player {} wins pot of {}", winner.getId(), pot);
            pot = 0;
            return;
        }
        
        // Find winner(s) - highest hand evaluation
        activePlayers.sort((a, b) -> 
            b.getHandEvaluation().compareTo(a.getHandEvaluation()));
        
        HandEvaluation winningHand = activePlayers.get(0).getHandEvaluation();
        List<Player> winners = activePlayers.stream()
                .filter(p -> p.getHandEvaluation().compareTo(winningHand) == 0)
                .collect(Collectors.toList());
        
        roundWinners.addAll(winners);
        
        int winnings = pot / winners.size();
        int remainder = pot % winners.size();
        
        for (Player winner : winners) {
            winner.addChips(winnings);
            logger.info("Player {} wins {}", winner.getId(), winnings);
        }
        
        // Give remainder to first winner
        if (remainder > 0 && !winners.isEmpty()) {
            winners.get(0).addChips(remainder);
        }
        
        pot = 0;
    }
    
    /**
     * Resets game state for a new hand.
     */
    private void resetForNewHand() {
        pot = 0;
        currentBet = 0;
        dealerIndex = (dealerIndex + 1) % players.size();
        
        // Remove players with no chips
        players.removeIf(p -> p.getChips() == 0);
        
        if (players.size() < Constants.MIN_PLAYERS) {
            phase = GamePhase.END;
        } else {
            phase = GamePhase.LOBBY;
        }
    }
    
    /**
     * Advances to the next player in the betting round.
     */
    private void advanceToNextPlayer() {
        int startIndex = currentPlayerIndex;
        do {
            currentPlayerIndex = (currentPlayerIndex + 1) % players.size();
            // If we've cycled back to start, stop
            if (currentPlayerIndex == startIndex) {
                break;
            }
        } while (!players.get(currentPlayerIndex).canAct());
    }
    
    /**
     * Checks if the betting round is complete.
     * 
     * @return true if round is complete
     */
    private boolean isBettingRoundComplete() {
        // Get all non-folded players (active in the hand)
        List<Player> nonFoldedPlayers = players.stream()
                .filter(p -> !p.isFolded())
                .collect(Collectors.toList());
        
        // If only one player remains (others folded), round is complete
        if (nonFoldedPlayers.size() <= 1) {
            return true;
        }
        
        // Check if all non-folded or all-in players have acted
        for (Player p : nonFoldedPlayers) {
            // If player hasn't acted yet, round is not complete
            if (!playersActed.contains(p.getId())) {
                return false;
            }
        }
        
        // All non-folded players must have either matched the current bet or be all-in
        return nonFoldedPlayers.stream()
                .allMatch(p -> p.isAllIn() || 
                         bettingRoundBets.getOrDefault(p.getId(), 0) == currentBet);
    }
    
    /**
     * Gets a player by ID.
     * 
     * @param playerId Player ID
     * @return Player or null if not found
     */
    public Player getPlayer(String playerId) {
        return players.stream()
                .filter(p -> p.getId().equals(playerId))
                .findFirst()
                .orElse(null);
    }
    
    /**
     * Checks if it's the current player's turn.
     * 
     * @param playerId Player ID
     * @return true if it's player's turn
     */
    public boolean isCurrentPlayer(String playerId) {
        if (currentPlayerIndex >= players.size()) {
            return false;
        }
        return players.get(currentPlayerIndex).getId().equals(playerId);
    }
    
    /**
     * Gets the current player.
     * 
     * @return Current player or null
     */
    public Player getCurrentPlayer() {
        if (currentPlayerIndex >= players.size()) {
            return null;
        }
        return players.get(currentPlayerIndex);
    }
    
    /**
     * Checks if the game can start.
     * 
     * @return true if game can start
     */
    public boolean canStart() {
        return phase == GamePhase.LOBBY && 
               players.size() >= Constants.MIN_PLAYERS && 
               players.size() <= Constants.MAX_PLAYERS;
    }

    /**
     * Gets the winners of the current round.
     * 
     * @return List of winning players
     */
    public List<Player> getRoundWinners() {
        return new ArrayList<>(roundWinners);
    }
}

