package paracare.server.services;

import paracare.common.interfaces.HealthRecordService;
import paracare.common.models.*;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Implémentation du service RMI de gestion des dossiers médicaux
 */
public class HealthRecordServiceImpl extends UnicastRemoteObject implements HealthRecordService {
    
    private final Map<String, HealthRecord> healthRecords;
    
    public HealthRecordServiceImpl() throws RemoteException {
        super();
        this.healthRecords = new ConcurrentHashMap<>();
        initializeSampleData();
    }
    
    private void initializeSampleData() {
        try {
            // Patient 1
            HealthRecord record1 = new HealthRecord(
                "P001", 
                "Ahmed Ben Salem", 
                new Date(70, 5, 15), 
                "O+"
            );
            record1.addAllergy("Pénicilline");
            record1.addAllergy("Arachides");
            
            Treatment treatment1 = new Treatment("Aspirine", "100mg", "1x par jour");
            treatment1.setPrescribedBy("Dr. Bouaziz");
            record1.addTreatment(treatment1);
            
            record1.addMedicalNote(new Date(), "Patient stable, tension normale");
            
            EmergencyContact contact1 = new EmergencyContact("Fatma Ben Salem", "98765432");
            contact1.setRelationship("Fille");
            record1.setEmergencyContact(contact1);
            
            Observation obs1 = new Observation("Température", "37.2°C");
            record1.addObservation(obs1);
            
            healthRecords.put("P001", record1);
            
            // Patient 2
            HealthRecord record2 = new HealthRecord(
                "P002", 
                "Leila Trabelsi", 
                new Date(65, 3, 20), 
                "A+"
            );
            record2.addAllergy("Lactose");
            
            Treatment treatment2 = new Treatment("Metformine", "500mg", "2x par jour");
            treatment2.setPrescribedBy("Dr. Khaled");
            record2.addTreatment(treatment2);
            
            EmergencyContact contact2 = new EmergencyContact("Karim Trabelsi", "55123456");
            contact2.setRelationship("Mari");
            record2.setEmergencyContact(contact2);
            
            healthRecords.put("P002", record2);
            
            // Patient 3
            HealthRecord record3 = new HealthRecord(
                "P003", 
                "Mohamed Jebali", 
                new Date(45, 8, 10), 
                "B+"
            );
            
            Treatment treatment3 = new Treatment("Atorvastatine", "20mg", "1x le soir");
            treatment3.setPrescribedBy("Dr. Amari");
            record3.addTreatment(treatment3);
            
            EmergencyContact contact3 = new EmergencyContact("Sonia Jebali", "22987654");
            contact3.setRelationship("Épouse");
            record3.setEmergencyContact(contact3);
            
            healthRecords.put("P003", record3);
            
            System.out.println("✅ " + healthRecords.size() + " dossiers de test initialisés");
            
        } catch (Exception e) {
            System.err.println("⚠️ Erreur initialisation: " + e.getMessage());
        }
    }
    
    @Override
    public String createHealthRecord(HealthRecord record) throws RemoteException {
        try {
            if (record.getPatientId() == null || record.getPatientId().isEmpty()) {
                record.setPatientId("P" + String.format("%03d", healthRecords.size() + 1));
            }
            
            healthRecords.put(record.getPatientId(), record);
            System.out.println("✅ Dossier créé: " + record.getPatientId() + " - " + record.getPatientName());
            return record.getPatientId();
            
        } catch (Exception e) {
            throw new RemoteException("Erreur création dossier", e);
        }
    }
    
    @Override
    public HealthRecord getHealthRecord(String patientId) throws RemoteException {
        try {
            HealthRecord record = healthRecords.get(patientId);
            if (record == null) {
                System.out.println("⚠️ Dossier non trouvé: " + patientId);
                return null;
            }
            System.out.println("📋 Dossier récupéré: " + patientId);
            return record;
        } catch (Exception e) {
            throw new RemoteException("Erreur récupération", e);
        }
    }
    
    @Override
    public boolean updateHealthRecord(HealthRecord record) throws RemoteException {
        try {
            if (record == null || record.getPatientId() == null) {
                return false;
            }
            
            if (!healthRecords.containsKey(record.getPatientId())) {
                return false;
            }
            
            healthRecords.put(record.getPatientId(), record);
            System.out.println("✏️ Dossier mis à jour: " + record.getPatientId());
            return true;
        } catch (Exception e) {
            throw new RemoteException("Erreur mise à jour", e);
        }
    }
    
    @Override
    public boolean deleteHealthRecord(String patientId) throws RemoteException {
        try {
            HealthRecord removed = healthRecords.remove(patientId);
            if (removed != null) {
                System.out.println("🗑️ Dossier supprimé: " + patientId);
                return true;
            }
            return false;
        } catch (Exception e) {
            throw new RemoteException("Erreur suppression", e);
        }
    }
    
    @Override
    public List<HealthRecord> getAllHealthRecords() throws RemoteException {
        try {
            List<HealthRecord> allRecords = new ArrayList<>(healthRecords.values());
            System.out.println("📚 Liste récupérée: " + allRecords.size() + " dossiers");
            return allRecords;
        } catch (Exception e) {
            throw new RemoteException("Erreur liste", e);
        }
    }
    
    @Override
    public List<HealthRecord> searchByPatientName(String name) throws RemoteException {
        try {
            String searchTerm = name.toLowerCase();
            List<HealthRecord> results = healthRecords.values().stream()
                .filter(r -> r.getPatientName() != null && 
                            r.getPatientName().toLowerCase().contains(searchTerm))
                .collect(Collectors.toList());
            
            System.out.println("🔍 Recherche '" + name + "': " + results.size() + " résultat(s)");
            return results;
        } catch (Exception e) {
            throw new RemoteException("Erreur recherche", e);
        }
    }
    
    @Override
    public boolean addTreatment(String patientId, Treatment treatment) throws RemoteException {
        try {
            HealthRecord record = healthRecords.get(patientId);
            if (record == null) {
                return false;
            }
            
            record.addTreatment(treatment);
            System.out.println("💊 Traitement ajouté: " + patientId);
            return true;
        } catch (Exception e) {
            throw new RemoteException("Erreur ajout traitement", e);
        }
    }
    
    @Override
    public int getTotalPatients() throws RemoteException {
        return healthRecords.size();
    }
}