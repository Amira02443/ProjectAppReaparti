package paracare-common.models;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Type complexe représentant un dossier médical complet
 * Sérializable pour RMI
 */
public class HealthRecord implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String patientId;
    private String patientName;
    private Date dateOfBirth;
    private String bloodType;
    
    // Liste de traitements (type complexe imbriqué)
    private List<Treatment> treatments;
    
    // Liste d'observations médicales
    private List<Observation> observations;
    
    // Contact d'urgence
    private EmergencyContact emergencyContact;
    
    // Notes indexées par date (Map complexe)
    private Map<Date, String> medicalNotes;
    
    // Liste d'allergies
    private List<String> allergies;
    
    // Constructeur par défaut
    public HealthRecord() {
        this.treatments = new ArrayList<>();
        this.observations = new ArrayList<>();
        this.medicalNotes = new HashMap<>();
        this.allergies = new ArrayList<>();
    }
    
    // Constructeur complet
    public HealthRecord(String patientId, String patientName, Date dateOfBirth, String bloodType) {
        this();
        this.patientId = patientId;
        this.patientName = patientName;
        this.dateOfBirth = dateOfBirth;
        this.bloodType = bloodType;
    }
    
    // Getters et Setters
    public String getPatientId() { return patientId; }
    public void setPatientId(String patientId) { this.patientId = patientId; }
    
    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }
    
    public Date getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(Date dateOfBirth) { this.dateOfBirth = dateOfBirth; }
    
    public String getBloodType() { return bloodType; }
    public void setBloodType(String bloodType) { this.bloodType = bloodType; }
    
    public List<Treatment> getTreatments() { return treatments; }
    public void setTreatments(List<Treatment> treatments) { this.treatments = treatments; }
    
    public List<Observation> getObservations() { return observations; }
    public void setObservations(List<Observation> observations) { this.observations = observations; }
    
    public EmergencyContact getEmergencyContact() { return emergencyContact; }
    public void setEmergencyContact(EmergencyContact emergencyContact) { 
        this.emergencyContact = emergencyContact; 
    }
    
    public Map<Date, String> getMedicalNotes() { return medicalNotes; }
    public void setMedicalNotes(Map<Date, String> medicalNotes) { 
        this.medicalNotes = medicalNotes; 
    }
    
    public List<String> getAllergies() { return allergies; }
    public void setAllergies(List<String> allergies) { this.allergies = allergies; }
    
    // Méthodes utilitaires
    public void addTreatment(Treatment treatment) {
        this.treatments.add(treatment);
    }
    
    public void addObservation(Observation observation) {
        this.observations.add(observation);
    }
    
    public void addMedicalNote(Date date, String note) {
        this.medicalNotes.put(date, note);
    }
    
    public void addAllergy(String allergy) {
        this.allergies.add(allergy);
    }
    
    @Override
    public String toString() {
        return "HealthRecord{" +
                "patientId='" + patientId + '\'' +
                ", patientName='" + patientName + '\'' +
                ", bloodType='" + bloodType + '\'' +
                ", treatments=" + treatments.size() +
                ", observations=" + observations.size() +
                ", allergies=" + allergies.size() +
                '}';
    }
}

/**
 * Type complexe représentant un traitement médical
 */
class Treatment implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String drugName;
    private String dosage;
    private String frequency;
    private Date startDate;
    private Date endDate;
    private String prescribedBy;
    
    public Treatment() {}
    
    public Treatment(String drugName, String dosage, String frequency) {
        this.drugName = drugName;
        this.dosage = dosage;
        this.frequency = frequency;
        this.startDate = new Date();
    }
    
    // Getters et Setters
    public String getDrugName() { return drugName; }
    public void setDrugName(String drugName) { this.drugName = drugName; }
    
    public String getDosage() { return dosage; }
    public void setDosage(String dosage) { this.dosage = dosage; }
    
    public String getFrequency() { return frequency; }
    public void setFrequency(String frequency) { this.frequency = frequency; }
    
    public Date getStartDate() { return startDate; }
    public void setStartDate(Date startDate) { this.startDate = startDate; }
    
    public Date getEndDate() { return endDate; }
    public void setEndDate(Date endDate) { this.endDate = endDate; }
    
    public String getPrescribedBy() { return prescribedBy; }
    public void setPrescribedBy(String prescribedBy) { this.prescribedBy = prescribedBy; }
    
    @Override
    public String toString() {
        return drugName + " - " + dosage + " (" + frequency + ")";
    }
}

/**
 * Type complexe représentant une observation médicale
 */
class Observation implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private Date timestamp;
    private String type; // ex: "Température", "Tension", "Poids"
    private String value;
    private Map<String, String> metadata;
    
    public Observation() {
        this.timestamp = new Date();
        this.metadata = new HashMap<>();
    }
    
    public Observation(String type, String value) {
        this();
        this.type = type;
        this.value = value;
    }
    
    // Getters et Setters
    public Date getTimestamp() { return timestamp; }
    public void setTimestamp(Date timestamp) { this.timestamp = timestamp; }
    
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    
    public String getValue() { return value; }
    public void setValue(String value) { this.value = value; }
    
    public Map<String, String> getMetadata() { return metadata; }
    public void setMetadata(Map<String, String> metadata) { this.metadata = metadata; }
    
    @Override
    public String toString() {
        return type + ": " + value + " (" + timestamp + ")";
    }
}

/**
 * Type complexe pour contact d'urgence
 */
class EmergencyContact implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String name;
    private String relationship;
    private String phoneNumber;
    private String email;
    
    public EmergencyContact() {}
    
    public EmergencyContact(String name, String phoneNumber) {
        this.name = name;
        this.phoneNumber = phoneNumber;
    }
    
    // Getters et Setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getRelationship() { return relationship; }
    public void setRelationship(String relationship) { this.relationship = relationship; }
    
    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    @Override
    public String toString() {
        return name + " (" + relationship + ") - " + phoneNumber;
    }
}