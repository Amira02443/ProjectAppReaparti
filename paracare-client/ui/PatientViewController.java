package paracare.client.ui;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Modality;
import javafx.stage.Stage;
import paracare.common.models.*;

import java.util.Date;

/**
 * Contrôleur pour la vue détaillée d'un patient
 */
public class PatientViewController {
    
    private HealthRecord currentRecord;
    
    /**
     * Affiche la fenêtre de détails d'un patient
     */
    public void showPatientDetails(HealthRecord record) {
        this.currentRecord = record;
        
        Stage detailStage = new Stage();
        detailStage.initModality(Modality.APPLICATION_MODAL);
        detailStage.setTitle("Détails Patient - " + record.getPatientName());
        
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(20));
        
        // En-tête avec informations principales
        VBox header = createHeader(record);
        root.setTop(header);
        
        // TabPane avec différentes sections
        TabPane tabPane = new TabPane();
        
        Tab infoTab = new Tab("ℹ️ Informations", createInfoPanel(record));
        infoTab.setClosable(false);
        
        Tab treatmentsTab = new Tab("💊 Traitements", createTreatmentsPanel(record));
        treatmentsTab.setClosable(false);
        
        Tab observationsTab = new Tab("📊 Observations", createObservationsPanel(record));
        observationsTab.setClosable(false);
        
        Tab notesTab = new Tab("📝 Notes", createNotesPanel(record));
        notesTab.setClosable(false);
        
        tabPane.getTabs().addAll(infoTab, treatmentsTab, observationsTab, notesTab);
        root.setCenter(tabPane);
        
        // Boutons d'action
        HBox buttons = createActionButtons(detailStage);
        root.setBottom(buttons);
        
        Scene scene = new Scene(root, 800, 600);
        detailStage.setScene(scene);
        detailStage.show();
    }
    
    private VBox createHeader(HealthRecord record) {
        VBox header = new VBox(10);
        header.setPadding(new Insets(15));
        header.setStyle("-fx-background-color: linear-gradient(to right, #667eea, #764ba2); -fx-background-radius: 10;");
        
        Label nameLabel = new Label("👤 " + record.getPatientName());
        nameLabel.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        nameLabel.setTextFill(Color.WHITE);
        
        Label idLabel = new Label("ID: " + record.getPatientId() + " | Groupe: " + record.getBloodType());
        idLabel.setFont(Font.font("Arial", 14));
        idLabel.setTextFill(Color.web("#e0e0e0"));
        
        header.getChildren().addAll(nameLabel, idLabel);
        return header;
    }
    
    private VBox createInfoPanel(HealthRecord record) {
        VBox panel = new VBox(15);
        panel.setPadding(new Insets(20));
        
        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(10);
        
        int row = 0;
        
        addInfoRow(grid, row++, "ID Patient:", record.getPatientId());
        addInfoRow(grid, row++, "Nom complet:", record.getPatientName());
        addInfoRow(grid, row++, "Date de naissance:", record.getDateOfBirth() != null ? record.getDateOfBirth().toString() : "N/A");
        addInfoRow(grid, row++, "Groupe sanguin:", record.getBloodType());
        addInfoRow(grid, row++, "Nombre de traitements:", String.valueOf(record.getTreatments().size()));
        addInfoRow(grid, row++, "Nombre d'allergies:", String.valueOf(record.getAllergies().size()));
        
        if (record.getEmergencyContact() != null) {
            Label emergencyTitle = new Label("🆘 Contact d'urgence:");
            emergencyTitle.setFont(Font.font("Arial", FontWeight.BOLD, 16));
            emergencyTitle.setTextFill(Color.web("#e74c3c"));
            
            VBox emergencyBox = new VBox(5);
            emergencyBox.setPadding(new Insets(10));
            emergencyBox.setStyle("-fx-background-color: #ffe6e6; -fx-border-color: #e74c3c; -fx-border-width: 2; -fx-border-radius: 5;");
            
            Label contactName = new Label("Nom: " + record.getEmergencyContact().getName());
            Label contactPhone = new Label("Téléphone: " + record.getEmergencyContact().getPhoneNumber());
            Label contactRelation = new Label("Relation: " + record.getEmergencyContact().getRelationship());
            
            emergencyBox.getChildren().addAll(contactName, contactPhone, contactRelation);
            
            panel.getChildren().addAll(grid, new Separator(), emergencyTitle, emergencyBox);
        } else {
            panel.getChildren().add(grid);
        }
        
        return panel;
    }
    
    private void addInfoRow(GridPane grid, int row, String label, String value) {
        Label labelNode = new Label(label);
        labelNode.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        
        Label valueNode = new Label(value);
        valueNode.setFont(Font.font("Arial", 14));
        
        grid.add(labelNode, 0, row);
        grid.add(valueNode, 1, row);
    }
    
    private VBox createTreatmentsPanel(HealthRecord record) {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(20));
        
        if (record.getTreatments().isEmpty()) {
            Label noData = new Label("Aucun traitement enregistré");
            noData.setFont(Font.font("Arial", 14));
            noData.setTextFill(Color.GRAY);
            panel.getChildren().add(noData);
            return panel;
        }
        
        for (Treatment treatment : record.getTreatments()) {
            VBox treatmentBox = createTreatmentBox(treatment);
            panel.getChildren().add(treatmentBox);
        }
        
        return panel;
    }
    
    private VBox createTreatmentBox(Treatment treatment) {
        VBox box = new VBox(5);
        box.setPadding(new Insets(15));
        box.setStyle("-fx-background-color: white; -fx-border-color: #3498db; -fx-border-width: 2; -fx-border-radius: 5;");
        
        Label drugLabel = new Label("💊 " + treatment.getDrugName());
        drugLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        drugLabel.setTextFill(Color.web("#3498db"));
        
        Label dosageLabel = new Label("Dosage: " + treatment.getDosage());
        Label frequencyLabel = new Label("Fréquence: " + treatment.getFrequency());
        Label prescribedLabel = new Label("Prescrit par: " + 
            (treatment.getPrescribedBy() != null ? treatment.getPrescribedBy() : "N/A"));
        
        box.getChildren().addAll(drugLabel, dosageLabel, frequencyLabel, prescribedLabel);
        return box;
    }
    
    private VBox createObservationsPanel(HealthRecord record) {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(20));
        
        if (record.getObservations().isEmpty()) {
            Label noData = new Label("Aucune observation enregistrée");
            noData.setFont(Font.font("Arial", 14));
            noData.setTextFill(Color.GRAY);
            panel.getChildren().add(noData);
            return panel;
        }
        
        for (Observation obs : record.getObservations()) {
            HBox obsBox = createObservationBox(obs);
            panel.getChildren().add(obsBox);
        }
        
        return panel;
    }
    
    private HBox createObservationBox(Observation obs) {
        HBox box = new HBox(15);
        box.setPadding(new Insets(10));
        box.setStyle("-fx-background-color: #f0f0f0; -fx-border-radius: 5;");
        
        Label typeLabel = new Label(obs.getType());
        typeLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        typeLabel.setPrefWidth(120);
        
        Label valueLabel = new Label(obs.getValue());
        valueLabel.setFont(Font.font("Arial", 14));
        
        Label timeLabel = new Label(obs.getTimestamp().toString());
        timeLabel.setFont(Font.font("Arial", 12));
        timeLabel.setTextFill(Color.GRAY);
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        box.getChildren().addAll(typeLabel, valueLabel, spacer, timeLabel);
        return box;
    }
    
    private VBox createNotesPanel(HealthRecord record) {
        VBox panel = new VBox(10);
        panel.setPadding(new Insets(20));
        
        // Allergies
        Label allergiesTitle = new Label("⚠️ Allergies:");
        allergiesTitle.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        allergiesTitle.setTextFill(Color.web("#e74c3c"));
        
        if (record.getAllergies().isEmpty()) {
            Label noAllergies = new Label("Aucune allergie connue");
            noAllergies.setTextFill(Color.GRAY);
            panel.getChildren().addAll(allergiesTitle, noAllergies);
        } else {
            VBox allergiesBox = new VBox(5);
            allergiesBox.setPadding(new Insets(10));
            allergiesBox.setStyle("-fx-background-color: #ffe6e6; -fx-border-color: #e74c3c; -fx-border-width: 2; -fx-border-radius: 5;");
            
            for (String allergy : record.getAllergies()) {
                Label allergyLabel = new Label("• " + allergy);
                allergyLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
                allergiesBox.getChildren().add(allergyLabel);
            }
            
            panel.getChildren().addAll(allergiesTitle, allergiesBox);
        }
        
        // Notes médicales
        panel.getChildren().add(new Separator());
        
        Label notesTitle = new Label("📝 Notes médicales:");
        notesTitle.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        panel.getChildren().add(notesTitle);
        
        TextArea notesArea = new TextArea();
        notesArea.setWrapText(true);
        notesArea.setEditable(false);
        
        StringBuilder notesText = new StringBuilder();
        record.getMedicalNotes().forEach((date, note) -> {
            notesText.append(date.toString()).append(":\n");
            notesText.append(note).append("\n\n");
        });
        
        if (notesText.length() == 0) {
            notesArea.setText("Aucune note médicale");
        } else {
            notesArea.setText(notesText.toString());
        }
        
        VBox.setVgrow(notesArea, Priority.ALWAYS);
        panel.getChildren().add(notesArea);
        
        return panel;
    }
    
    private HBox createActionButtons(Stage stage) {
        HBox buttons = new HBox(10);
        buttons.setPadding(new Insets(15, 0, 0, 0));
        buttons.setAlignment(javafx.geometry.Pos.CENTER_RIGHT);
        
        Button editBtn = new Button("✏️ Modifier");
        editBtn.setOnAction(e -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Modification");
            alert.setContentText("Fonctionnalité de modification à implémenter");
            alert.showAndWait();
        });
        
        Button closeBtn = new Button("❌ Fermer");
        closeBtn.setOnAction(e -> stage.close());
        
        buttons.getChildren().addAll(editBtn, closeBtn);
        return buttons;
    }
}