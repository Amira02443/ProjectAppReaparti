package paracare-client;

/**
 * Lanceur alternatif du client (si problème avec JavaFX)
 */
public class ClientLauncher {
    
    public static void main(String[] args) {
        System.out.println("═══════════════════════════════════════════");
        System.out.println("🏥 ParaCare Client - Démarrage");
        System.out.println("═══════════════════════════════════════════\n");
        
        // Lance l'application JavaFX
        MainApplication.main(args);
    }
}