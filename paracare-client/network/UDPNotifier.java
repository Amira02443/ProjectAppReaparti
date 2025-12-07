package paracare.client.network;

import java.io.IOException;
import java.net.*;

/**
 * Client UDP pour notifications rapides
 */
public class UDPNotifier {
    
    private static final String SERVER_HOST = "localhost";
    private static final int UDP_PORT = 6000;
    private DatagramSocket socket;
    
    public UDPNotifier() {
        try {
            socket = new DatagramSocket();
        } catch (SocketException e) {
            System.err.println("❌ [UDP] Erreur création socket: " + e.getMessage());
        }
    }
    
    /**
     * Envoie un message UDP
     */
    public void sendMessage(String message) {
        try {
            byte[] data = message.getBytes();
            InetAddress serverAddress = InetAddress.getByName(SERVER_HOST);
            
            DatagramPacket packet = new DatagramPacket(
                data, data.length, serverAddress, UDP_PORT
            );
            
            socket.send(packet);
            System.out.println("📤 [UDP] Envoyé: " + message);
            
        } catch (IOException e) {
            System.err.println("❌ [UDP] Erreur envoi: " + e.getMessage());
        }
    }
    
    /**
     * Envoie un message et attend une réponse
     */
    public String sendAndReceive(String message) {
        try {
            // Envoi
            sendMessage(message);
            
            // Réception
            byte[] buffer = new byte[1024];
            DatagramPacket receivePacket = new DatagramPacket(buffer, buffer.length);
            
            socket.setSoTimeout(2000); // Timeout 2 secondes
            socket.receive(receivePacket);
            
            String response = new String(
                receivePacket.getData(), 0, receivePacket.getLength()
            ).trim();
            
            System.out.println("📥 [UDP] Réponse: " + response);
            return response;
            
        } catch (SocketTimeoutException e) {
            System.out.println("⏱️ [UDP] Timeout - pas de réponse");
            return null;
        } catch (IOException e) {
            System.err.println("❌ [UDP] Erreur: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Envoie une alerte d'urgence
     */
    public void sendAlert(String alertMessage) {
        sendMessage("ALERT:" + alertMessage);
    }
    
    /**
     * Envoie un heartbeat
     */
    public void sendHeartbeat() {
        sendMessage("HEARTBEAT");
    }
    
    /**
     * Envoie une notification
     */
    public void sendNotification(String notification) {
        sendMessage("NOTIFY:" + notification);
    }
    
    /**
     * Ferme le socket
     */
    public void close() {
        if (socket != null && !socket.isClosed()) {
            socket.close();
        }
    }
}