package paracare.common.models;

import java.io.Serializable;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * Type complexe représentant un rendez-vous médical
 * Sérializable pour transmission RMI
 */
public class Appointment implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String appointmentId;
    private String patientId;
    private String patientName;
    private Date appointmentDate;
    private String appointmentType; // "Consultation", "Soins", "Urgence"
    private String caregiverName;
    private int durationMinutes;
    private String status; // "Scheduled", "Completed", "Cancelled"
    private String notes;
    
    // Map pour stocker des données additionnelles (type complexe)
    private Map<String, String> additionalInfo;
    
    // Pour les rendez-vous récurrents
    private boolean isRecurrent;
    private String recurrencePattern; // "Daily", "Weekly", "Monthly"
    
    // Constructeur par défaut
    public Appointment() {
        this.additionalInfo = new HashMap<>();
        this.status = "Scheduled";
    }
    
    // Constructeur complet
    public Appointment(String patientId, String patientName, Date appointmentDate, 
                      String appointmentType, String caregiverName) {
        this();
        this.appointmentId = generateId();
        this.patientId = patientId;
        this.patientName = patientName;
        this.appointmentDate = appointmentDate;
        this.appointmentType = appointmentType;
        this.caregiverName = caregiverName;
        this.durationMinutes = 30; // Durée par défaut
    }
    
    // Génération d'ID unique simple
    private String generateId() {
        return "APT-" + System.currentTimeMillis() + "-" + (int)(Math.random() * 1000);
    }
    
    // Getters et Setters
    public String getAppointmentId() { return appointmentId; }
    public void setAppointmentId(String appointmentId) { this.appointmentId = appointmentId; }
    
    public String getPatientId() { return patientId; }
    public void setPatientId(String patientId) { this.patientId = patientId; }
    
    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }
    
    public Date getAppointmentDate() { return appointmentDate; }
    public void setAppointmentDate(Date appointmentDate) { 
        this.appointmentDate = appointmentDate; 
    }
    
    public String getAppointmentType() { return appointmentType; }
    public void setAppointmentType(String appointmentType) { 
        this.appointmentType = appointmentType; 
    }
    
    public String getCaregiverName() { return caregiverName; }
    public void setCaregiverName(String caregiverName) { 
        this.caregiverName = caregiverName; 
    }
    
    public int getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(int durationMinutes) { 
        this.durationMinutes = durationMinutes; 
    }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    
    public Map<String, String> getAdditionalInfo() { return additionalInfo; }
    public void setAdditionalInfo(Map<String, String> additionalInfo) { 
        this.additionalInfo = additionalInfo; 
    }
    
    public boolean isRecurrent() { return isRecurrent; }
    public void setRecurrent(boolean recurrent) { isRecurrent = recurrent; }
    
    public String getRecurrencePattern() { return recurrencePattern; }
    public void setRecurrencePattern(String recurrencePattern) { 
        this.recurrencePattern = recurrencePattern; 
    }
    
    // Méthodes utilitaires
    public void addAdditionalInfo(String key, String value) {
        this.additionalInfo.put(key, value);
    }
    
    public void markAsCompleted() {
        this.status = "Completed";
    }
    
    public void cancel() {
        this.status = "Cancelled";
    }
    
    public boolean isUpcoming() {
        return "Scheduled".equals(status) && 
               appointmentDate != null && 
               appointmentDate.after(new Date());
    }
    
    @Override
    public String toString() {
        return String.format("%s - %s (%s) - %s", 
                patientName, 
                appointmentType, 
                appointmentDate, 
                status);
    }
}