package paracare-client.network;

import java.io.*;
import java.net.Socket;

/**
 * Client TCP pour communication fiable
 */
public class TCPClient {
    
    private static final String SERVER_HOST = "localhost";
    private static final int TCP_PORT = 5000;
    
    /**
     * Envoie un message via TCP et retourne la réponse
     */
    public String sendMessage(String message) {
        try (
            Socket socket = new Socket(SERVER_HOST, TCP_PORT);
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader in = new BufferedReader(
                new InputStreamReader(socket.getInputStream())
            )
        ) {
            System.out.println("📤 [TCP] Envoi: " + message);
            out.println(message);
            
            String response = in.readLine();
            System.out.println("📥 [TCP] Réponse: " + response);
            return response;
            
        } catch (IOException e) {
            System.err.println("❌ [TCP] Erreur: " + e.getMessage());
            return "ERROR:" + e.getMessage();
        }
    }
    
    /**
     * Synchronise les données avec le serveur
     */
    public boolean syncData() {
        String response = sendMessage("SYNC");
        return response != null && response.startsWith("SYNC_OK");
    }
    
    /**
     * Transfère des données volumineuses
     */
    public boolean transferData(String data) {
        String response = sendMessage("TRANSFER:" + data);
        return response != null && response.startsWith("TRANSFER_OK");
    }
    
    /**
     * Ping le serveur
     */
    public boolean ping() {
        String response = sendMessage("PING");
        return response != null && response.startsWith("PONG");
    }
    
    /**
     * Vérifie le statut du serveur
     */
    public String getServerStatus() {
        return sendMessage("STATUS");
    }
}