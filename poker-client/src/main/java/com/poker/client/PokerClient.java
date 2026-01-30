package com.poker.client;

import com.poker.common.Constants;
import com.poker.common.ProtocolHelper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.net.Socket;
import java.util.Scanner;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Console-based client for the poker game.
 */
public class PokerClient {
    private static final Logger logger = LoggerFactory.getLogger(PokerClient.class);

    private final String host;
    private final int port;
    private Socket socket;
    private BufferedReader reader;
    private PrintWriter writer;
    private Scanner scanner;
    private AtomicBoolean running;
    private Thread serverThread;

    public PokerClient(String host, int port) {
        this.host = host;
        this.port = port;
        this.scanner = new Scanner(System.in);
        this.running = new AtomicBoolean(false);
    }

    /**
     * Connects to the server.
     *
     * @throws IOException if connection fails
     */
    public void connect() throws IOException {
        socket = new Socket(host, port);
        reader = new BufferedReader(new InputStreamReader(socket.getInputStream(), Constants.CHARSET));
        writer = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(), Constants.CHARSET), true);
        running.set(true);

        // Start server message reader thread
        serverThread = new Thread(this::readServerMessages);
        serverThread.setDaemon(true);
        serverThread.start();

        // Send HELLO
        sendCommand(Constants.CMD_HELLO);

        System.out.println("Connected to poker server at " + host + ":" + port);
        System.out.println("Type 'help' for available commands");
    }

    /**
     * Reads messages from the server.
     */
    private void readServerMessages() {
        try {
            String line;
            while (running.get() && (line = reader.readLine()) != null) {
                handleServerMessage(line);
            }
        } catch (IOException e) {
            if (running.get()) {
                logger.error("Error reading from server", e);
                System.out.println("Connection lost.");
            }
        } finally {
            running.set(false);
        }
    }

    /**
     * Handles a message from the server.
     *
     * @param message The message
     */
    private void handleServerMessage(String message) {
        if (message.trim().isEmpty()) {
            return;
        }

        String[] tokens = message.split(Constants.PROTOCOL_DELIMITER);
        if (tokens.length == 0) {
            return;
        }

        String event = tokens[0];

        switch (event) {
            case Constants.EVT_WELCOME:
                handleWelcome(message);
                break;
            case Constants.EVT_LOBBY:
                handleLobby(message);
                break;
            case Constants.EVT_STARTED:
                handleStarted(message);
                break;
            case Constants.EVT_DEAL:
                handleDeal(message);
                break;
            case Constants.EVT_TURN:
                handleTurn(message);
                break;
            case Constants.EVT_ACTION:
                handleAction(message);
                break;
            case Constants.EVT_SHOWDOWN:
                handleShowdown(message);
                break;
            case Constants.EVT_WINNER:
                handleWinner(message);
                break;
            case Constants.EVT_STATUS:
                handleStatus(message);
                break;
            case Constants.EVT_ERR:
                handleError(message);
                break;
            default:
                System.out.println("Server: " + message);
        }
    }

    private void handleWelcome(String message) {
        ProtocolHelper.Command cmd = ProtocolHelper.parseCommand(message);
        System.out.println("Welcome! Game ID: " + cmd.getParam(Constants.PARAM_GAME) +
                ", Player ID: " + cmd.getParam(Constants.PARAM_PLAYER));
    }

    private void handleLobby(String message) {
        ProtocolHelper.Command cmd = ProtocolHelper.parseCommand(message);
        String players = cmd.getParam(Constants.PARAM_PLAYERS);
        System.out.println("Lobby - Players: " + (players != null ? players : "none"));
    }

    private void handleStarted(String message) {
        ProtocolHelper.Command cmd = ProtocolHelper.parseCommand(message);
        System.out.println("Game started! Dealer: " + cmd.getParam(Constants.PARAM_DEALER));
    }

    private void handleDeal(String message) {
        ProtocolHelper.Command cmd = ProtocolHelper.parseCommand(message);
        String playerId = cmd.getParam(Constants.PARAM_PLAYER);
        String cards = cmd.getParam(Constants.PARAM_CARDS);

        if (cards != null && cards.contains("*")) {
            System.out.println("Player " + playerId + " received cards (hidden)");
        } else {
            System.out.println("Your cards: " + cards);
        }
    }

    private void handleTurn(String message) {
        ProtocolHelper.Command cmd = ProtocolHelper.parseCommand(message);
        String playerId = cmd.getParam(Constants.PARAM_PLAYER);
        String phase = cmd.getParam(Constants.PARAM_PHASE);
        String minRaise = cmd.getParam(Constants.PARAM_MINRAISE);
        String chips = cmd.getParam(Constants.PARAM_CHIPS);

        System.out.println("Turn: Player " + playerId + " in " + phase +
                (minRaise != null ? " (Min raise: " + minRaise + ")" : ""));
        if (chips != null) {
            System.out.println("Chips: " + chips);
        }
        System.out.print("Your action: ");
    }

    private void handleAction(String message) {
        ProtocolHelper.Command cmd = ProtocolHelper.parseCommand(message);
        String playerId = cmd.getParam(Constants.PARAM_PLAYER);
        String type = cmd.getParam(Constants.PARAM_TYPE);
        System.out.println("Player " + playerId + " " + type);
    }

    private void handleShowdown(String message) {
        ProtocolHelper.Command cmd = ProtocolHelper.parseCommand(message);
        String playerId = cmd.getParam(Constants.PARAM_PLAYER);
        String hand = cmd.getParam(Constants.PARAM_HAND);
        String rank = cmd.getParam(Constants.PARAM_RANK);
        System.out.println("Showdown - Player " + playerId + ": " + hand + " (" + rank + ")");
    }

    private void handleWinner(String message) {
        ProtocolHelper.Command cmd = ProtocolHelper.parseCommand(message);
        String playerId = cmd.getParam(Constants.PARAM_PLAYER);
        String pot = cmd.getParam(Constants.PARAM_POT);
        System.out.println("Winner: Player " + playerId + " wins " + pot + " chips!");
    }

    private void handleStatus(String message) {
        ProtocolHelper.Command cmd = ProtocolHelper.parseCommand(message);
        String phase = cmd.getParam(Constants.PARAM_PHASE);
        String currentPlayer = cmd.getParam(Constants.PARAM_CURRENT_PLAYER);
        String chips = cmd.getParam(Constants.PARAM_CHIPS);
        
        if (phase != null) {
            System.out.println("Status: Phase = " + phase);
        }
        if (currentPlayer != null && !currentPlayer.equals("None")) {
            System.out.println("Current Player: " + currentPlayer);
        }
        if (chips != null) {
            System.out.println("Chips: " + chips);
        }
    }

    private void handleError(String message) {
        ProtocolHelper.Command cmd = ProtocolHelper.parseCommand(message);
        String code = cmd.getParam(Constants.PARAM_CODE);
        String reason = cmd.getParam(Constants.PARAM_REASON);
        System.out.println("Error [" + code + "]: " + reason);
    }

    /**
     * Starts the client interaction loop.
     */
    public void run() {
        while (running.get()) {
            System.out.print("> ");
            String input = scanner.nextLine().trim();

            if (input.isEmpty()) {
                continue;
            }

            if (input.equalsIgnoreCase("quit") || input.equalsIgnoreCase("exit")) {
                sendCommand(Constants.CMD_QUIT);
                break;
            }

            if (input.equalsIgnoreCase("help")) {
                printHelp();
                continue;
            }

            // Parse and send command
            sendCommand(input);
        }

        disconnect();
    }

    /**
     * Sends a command to the server.
     *
     * @param command The command string
     */
    private void sendCommand(String command) {
        if (writer != null && running.get()) {
            writer.println(command);
            writer.flush();
        }
    }

    /**
     * Prints help information.
     */
    private void printHelp() {
        System.out.println("Available commands:");
        System.out.println("  CREATE ANTE=<n> BET=<n> - Create a new game");
        System.out.println("  JOIN GAME=<id> NAME=<name> - Join a game");
        System.out.println("  START - Start the game (host only)");
        System.out.println("  BET AMOUNT=<n> - Place a bet");
        System.out.println("  CALL - Call the current bet");
        System.out.println("  CHECK - Check (if no bet to call)");
        System.out.println("  FOLD - Fold your hand");
        System.out.println("  DRAW CARDS=<i,j,k> - Exchange cards (indices 0-4)");
        System.out.println("  STATUS - Request game status");
        System.out.println("  QUIT - Disconnect");
    }

    /**
     * Disconnects from the server.
     */
    public void disconnect() {
        running.set(false);
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException e) {
            logger.error("Error closing socket", e);
        }
        if (scanner != null) {
            scanner.close();
        }
    }

    /**
     * Main method to start the client.
     *REA
     * @param args Command line arguments (host, port)
     */
    public static void main(String[] args) {
        String host = Constants.DEFAULT_HOST;
        int port = Constants.DEFAULT_SERVER_PORT;

        if (args.length > 0) {
            host = args[0];
        }
        if (args.length > 1) {
            try {
                port = Integer.parseInt(args[1]);
            } catch (NumberFormatException e) {
                System.err.println("Invalid port number: " + args[1]);
                System.exit(1);
            }
        }

        PokerClient client = new PokerClient(host, port);
        try {
            client.connect();
            client.run();
        } catch (IOException e) {
            logger.error("Failed to connect to server", e);
            System.err.println("Failed to connect to server: " + e.getMessage());
            System.exit(1);
        }
    }
}

