package paracare.server;

import paracare.common.interfaces.HealthRecordService;
import paracare.common.interfaces.ScheduleService;
import paracare.server.services.HealthRecordServiceImpl;
import paracare.server.services.ScheduleServiceImpl;
import paracare.server.network.TCPServer;
import paracare.server.network.UDPListener;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/**
 * Classe principale - Démarre RMI + TCP + UDP
 */
public class ServerLauncher {
    
    private static final int RMI_PORT = 1099;
    private static final int TCP_PORT = 5000;
    private static final int UDP_PORT = 6000;
    
    public static void main(String[] args) {
        System.out.println("═══════════════════════════════════════════");
        System.out.println("🏥 ParaCare Server - Démarrage");
        System.out.println("═══════════════════════════════════════════\n");
        
        try {
            // 1. RMI Registry
            System.out.println("📡 [1/5] Démarrage RMI Registry (port " + RMI_PORT + ")...");
            Registry registry = LocateRegistry.createRegistry(RMI_PORT);
            System.out.println("✅ RMI Registry démarré\n");
            
            // 2. HealthRecordService
            System.out.println("💾 [2/5] Création HealthRecordService...");
            HealthRecordService healthService = new HealthRecordServiceImpl();
            registry.rebind("HealthRecordService", healthService);
            System.out.println("✅ HealthRecordService enregistré\n");
            
            // 3. ScheduleService
            System.out.println("📅 [3/5] Création ScheduleService...");
            ScheduleService scheduleService = new ScheduleServiceImpl();
            registry.rebind("ScheduleService", scheduleService);
            System.out.println("✅ ScheduleService enregistré\n");
            
            // 4. TCP Server
            System.out.println("🔌 [4/5] Démarrage TCP (port " + TCP_PORT + ")...");
            TCPServer tcpServer = new TCPServer(TCP_PORT);
            Thread tcpThread = new Thread(tcpServer::start);
            tcpThread.setDaemon(true);
            tcpThread.start();
            System.out.println("✅ TCP démarré\n");
            
            // 5. UDP Listener
            System.out.println("📻 [5/5] Démarrage UDP (port " + UDP_PORT + ")...");
            UDPListener udpListener = new UDPListener(UDP_PORT);
            Thread udpThread = new Thread(udpListener::start);
            udpThread.setDaemon(true);
            udpThread.start();
            System.out.println("✅ UDP démarré\n");
            
            printServerInfo();
            
            System.out.println("\n⌛ Serveur en attente de connexions...");
            System.out.println("   (Ctrl+C pour arrêter)\n");
            
            Thread.currentThread().join();
            
        } catch (Exception e) {
            System.err.println("❌ ERREUR FATALE:");
            e.printStackTrace();
            System.exit(1);
        }
    }
    
    private static void printServerInfo() {
        System.out.println("═══════════════════════════════════════════");
        System.out.println("✅ SERVEUR PARACARE OPÉRATIONNEL");
        System.out.println("═══════════════════════════════════════════");
        System.out.println("📡 RMI Registry      : localhost:" + RMI_PORT);
        System.out.println("   └─ HealthRecordService");
        System.out.println("   └─ ScheduleService");
        System.out.println("🔌 TCP Server        : localhost:" + TCP_PORT);
        System.out.println("📻 UDP Listener      : localhost:" + UDP_PORT);
        System.out.println("═══════════════════════════════════════════");
    }
}