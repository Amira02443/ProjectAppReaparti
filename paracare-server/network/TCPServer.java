package paracare.server.network;

import java.io.*;
import java.net.*;
import java.util.Date;

/**
 * Serveur TCP pour transferts fiables de données
 */
public class TCPServer {
    private final int port;
    private ServerSocket serverSocket;
    private volatile boolean running = true;
    
    public TCPServer(int port) {
        this.port = port;
    }
    
    public void start() {
        try {
            serverSocket = new ServerSocket(port);
            System.out.println("✅ TCP Server écoute sur le port " + port);
            
            while (running) {
                try {
                    Socket clientSocket = serverSocket.accept();
                    System.out.println("🔗 [TCP] Nouvelle connexion: " + 
                                     clientSocket.getInetAddress().getHostAddress());
                    
                    Thread clientThread = new Thread(() -> handleClient(clientSocket));
                    clientThread.start();
                    
                } catch (SocketException e) {
                    if (!running) break;
                } catch (IOException e) {
                    System.err.println("❌ [TCP] Erreur: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println("❌ [TCP] Erreur démarrage: " + e.getMessage());
        }
    }
    
    private void handleClient(Socket clientSocket) {
        try (
            BufferedReader in = new BufferedReader(
                new InputStreamReader(clientSocket.getInputStream())
            );
            PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true)
        ) {
            String request = in.readLine();
            System.out.println("📩 [TCP] Message reçu: " + request);
            
            String response = processRequest(request);
            out.println(response);
            System.out.println("📤 [TCP] Réponse envoyée: " + response);
            
        } catch (IOException e) {
            System.err.println("❌ [TCP] Erreur client: " + e.getMessage());
        } finally {
            try {
                clientSocket.close();
            } catch (IOException e) {
                // Ignore
            }
        }
    }
    
    private String processRequest(String request) {
        if (request == null || request.isEmpty()) {
            return "ERROR:Empty request";
        }
        
        String[] parts = request.split(":");
        String command = parts[0].toUpperCase();
        
        switch (command) {
            case "SYNC":
                return "SYNC_OK:Data synchronized at " + new Date();
            case "TRANSFER":
                return "TRANSFER_OK:Data received";
            case "PING":
                return "PONG:" + System.currentTimeMillis();
            case "STATUS":
                return "STATUS:Server operational";
            default:
                return "ERROR:Unknown command: " + command;
        }
    }
    
    public void stop() {
        running = false;
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException e) {
            // Ignore
        }
    }
}