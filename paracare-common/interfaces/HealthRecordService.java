package paracare.common.interfaces;

import paracare.common.models.HealthRecord;
import paracare.common.models.Treatment;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

/**
 * Interface RMI pour le service de gestion des dossiers médicaux
 * Toutes les méthodes doivent lancer RemoteException
 */
public interface HealthRecordService extends Remote {
    
    String createHealthRecord(HealthRecord record) throws RemoteException;
    
    HealthRecord getHealthRecord(String patientId) throws RemoteException;
    
    boolean updateHealthRecord(HealthRecord record) throws RemoteException;
    
    boolean deleteHealthRecord(String patientId) throws RemoteException;
    
    List<HealthRecord> getAllHealthRecords() throws RemoteException;
    
    List<HealthRecord> searchByPatientName(String name) throws RemoteException;
    
    boolean addTreatment(String patientId, Treatment treatment) throws RemoteException;
    
    int getTotalPatients() throws RemoteException;
}