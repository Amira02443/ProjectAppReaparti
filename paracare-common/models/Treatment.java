package paracare.common.models;

import java.io.Serializable;
import java.util.Date;

/**
 * Type complexe représentant un traitement médical
 */
public class Treatment implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String drugName;
    private String dosage;
    private String frequency;
    private Date startDate;
    private Date endDate;
    private String prescribedBy;
    
    public Treatment() {
        this.startDate = new Date();
    }
    
    public Treatment(String drugName, String dosage, String frequency) {
        this();
        this.drugName = drugName;
        this.dosage = dosage;
        this.frequency = frequency;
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