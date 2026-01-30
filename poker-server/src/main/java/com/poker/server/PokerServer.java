package com.poker.server;

import com.poker.common.Constants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Main server class that accepts client connections using Virtual Threads.
 */
public class PokerServer {
    private static final Logger logger = LoggerFactory.getLogger(PokerServer.class);
    
    private final int port;
    private final GameManager gameManager;
    private final ExecutorService clientExecutor;
    private ServerSocket serverSocket;
    private boolean running;
    
    public PokerServer(int port) {
        this.port = port;
        this.gameManager = new GameManager();
        // Use Virtual Threads for handling client connections
        this.clientExecutor = Executors.newThreadPerTaskExecutor(
                Thread.ofVirtual().factory()
        );
        this.running = false;
    }
    
    /**
     * Starts the server.
     * 
     * @throws IOException if server cannot start
     */
    public void start() throws IOException {
        serverSocket = new ServerSocket(port);
        running = true;
        logger.info("Poker Server started on port {}", port);
        
        while (running) {
            try {
                Socket clientSocket = serverSocket.accept();
                logger.info("New client connected from {}", clientSocket.getRemoteSocketAddress());
                
                ClientHandler handler = new ClientHandler(clientSocket, gameManager);
                clientExecutor.submit(handler);
            } catch (IOException e) {
                logger.error("Error accepting client connection", e);
            }
        }
    }
    
    /**
     * Stops the server.
     */
    public void stop() {
        running = false;
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException e) {
            logger.error("Error closing server socket", e);
        }
        clientExecutor.shutdown();
        gameManager.shutdown();
        logger.info("Poker Server stopped");
    }
    
    /**
     * Main method to start the server.
     * 
     * @param args Command line arguments (optional port number)
     */
    public static void main(String[] args) {
        int port = Constants.DEFAULT_SERVER_PORT;
        if (args.length > 0) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                logger.error("Invalid port number: {}", args[0]);
                System.exit(1);
            }
        }
        
        PokerServer server = new PokerServer(port);
        Runtime.getRuntime().addShutdownHook(new Thread(server::stop));
        
        try {
            server.start();
        } catch (IOException e) {
            logger.error("Failed to start server", e);
            System.exit(1);
        }
    }
}

