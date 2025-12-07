package paracare.server.network;

import java.io.IOException;
import java.net.*;

/**
 * Listener UDP pour notifications rapides
 */
public class UDPListener {
    private final int port;
    private DatagramSocket socket;
    private volatile boolean running = true;
    private static final int BUFFER_SIZE = 1024;
    
    public UDPListener(int port) {
        this.port = port;
    }
    
    public void start() {
        try {
            socket = new DatagramSocket(port);
            System.out.println("✅ UDP Listener écoute sur le port " + port);
            
            byte[] buffer = new byte[BUFFER_SIZE];
            
            while (running) {
                try {
                    DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                    socket.receive(packet);
                    
                    String message = new String(
                        packet.getData(), 0, packet.getLength()
                    ).trim();
                    
                    InetAddress clientAddress = packet.getAddress();
                    int clientPort = packet.getPort();
                    
                    System.out.println("📻 [UDP] Message de " + 
                                     clientAddress.getHostAddress() + ":" + clientPort);
                    System.out.println("   └─ " + message);
                    
                    String response = processUDPMessage(message);
                    
                    if (response != null) {
                        byte[] responseData = response.getBytes();
                        DatagramPacket responsePacket = new DatagramPacket(
                            responseData, responseData.length, 
                            clientAddress, clientPort
                        );
                        socket.send(responsePacket);
                        System.out.println("📤 [UDP] Réponse: " + response);
                    }
                    
                    buffer = new byte[BUFFER_SIZE];
                    
                } catch (SocketException e) {
                    if (!running) break;
                } catch (IOException e) {
                    System.err.println("❌ [UDP] Erreur: " + e.getMessage());
                }
            }
        } catch (SocketException e) {
            System.err.println("❌ [UDP] Erreur création socket: " + e.getMessage());
        }
    }
    
    private String processUDPMessage(String message) {
        if (message == null || message.isEmpty()) {
            return null;
        }
        
        String[] parts = message.split(":");
        String command = parts[0].toUpperCase();
        
        switch (command) {
            case "ALERT":
                System.out.println("🚨 [UDP] ALERTE: " + 
                                 (parts.length > 1 ? parts[1] : "Aucun détail"));
                return "ALERT_RECEIVED";
            case "HEARTBEAT":
                System.out.println("💓 [UDP] Heartbeat reçu");
                return "HEARTBEAT_ACK";
            case "NOTIFY":
                System.out.println("🔔 [UDP] Notification: " + 
                                 (parts.length > 1 ? parts[1] : ""));
                return "NOTIFY_ACK";
            case "BROADCAST":
                System.out.println("📢 [UDP] Broadcast reçu");
                return null;
            default:
                return "ERROR:Unknown command";
        }
    }
    
    public void sendBroadcast(String message) {
        try {
            byte[] data = message.getBytes();
            InetAddress broadcastAddress = InetAddress.getByName("255.255.255.255");
            DatagramPacket packet = new DatagramPacket(
                data, data.length, broadcastAddress, port
            );
            socket.setBroadcast(true);
            socket.send(packet);
            System.out.println("📢 [UDP] Broadcast envoyé: " + message);
        } catch (IOException e) {
            System.err.println("❌ [UDP] Erreur broadcast: " + e.getMessage());
        }
    }
    
    public void stop() {
        running = false;
        if (socket != null && !socket.isClosed()) {
            socket.close();
        }
    }
}