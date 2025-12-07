package paracare-client.network;

import paracare-common.interfaces.HealthRecordService;
import paracare-common.interfaces.ScheduleService;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/**
 * Gestionnaire de connexion RMI côté client
 */
public class RMIClientManager {
    
    private static final String SERVER_HOST = "localhost";
    private static final int RMI_PORT = 1099;
    
    private Registry registry;
    private HealthRecordService healthRecordService;
    private ScheduleService scheduleService;
    private boolean connected = false;
    
    /**
     * Connexion au serveur RMI
     */
    public boolean connect() {
        try {
            System.out.println("📡 Connexion au serveur RMI " + SERVER_HOST + ":" + RMI_PORT + "...");
            
            // Localiser le registry RMI
            registry = LocateRegistry.getRegistry(SERVER_HOST, RMI_PORT);
            
            // Récupérer les services distants
            healthRecordService = (HealthRecordService) registry.lookup("HealthRecordService");
            scheduleService = (ScheduleService) registry.lookup("ScheduleService");
            
            // Tester la connexion
            healthRecordService.getTotalPatients();
            
            connected = true;
            System.out.println("✅ Connexion RMI établie avec succès!");
            return true;
            
        } catch (RemoteException e) {
            System.err.println("❌ Erreur connexion RMI: " + e.getMessage());
            System.err.println("   Assurez-vous que le serveur est démarré!");
            connected = false;
            return false;
        } catch (NotBoundException e) {
            System.err.println("❌ Service non trouvé: " + e.getMessage());
            connected = false;
            return false;
        }
    }
    
    /**
     * Déconnexion
     */
    public void disconnect() {
        healthRecordService = null;
        scheduleService = null;
        registry = null;
        connected = false;
        System.out.println("🔌 Déconnecté du serveur RMI");
    }
    
    /**
     * Vérifie si connecté
     */
    public boolean isConnected() {
        return connected;
    }
    
    /**
     * Récupère le service HealthRecord
     */
    public HealthRecordService getHealthRecordService() {
        if (!connected) {
            throw new IllegalStateException("Non connecté au serveur RMI");
        }
        return healthRecordService;
    }
    
    /**
     * Récupère le service Schedule
     */
    public ScheduleService getScheduleService() {
        if (!connected) {
            throw new IllegalStateException("Non connecté au serveur RMI");
        }
        return scheduleService;
    }
    
    /**
     * Test de connexion (ping)
     */
    public boolean testConnection() {
        try {
            if (healthRecordService != null) {
                healthRecordService.getTotalPatients();
                return true;
            }
            return false;
        } catch (RemoteException e) {
            connected = false;
            return false;
        }
    }
}