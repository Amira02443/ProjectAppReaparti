package paracare-client.ui;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import paracare.client.network.RMIClientManager;
import paracare.client.network.TCPClient;
import paracare.client.network.UDPNotifier;
import paracare.common.models.*;

import java.rmi.RemoteException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * Contrôleur principal du Dashboard JavaFX
 */
public class DashboardController {
    
    private Stage primaryStage;
    private RMIClientManager rmiClient;
    private TCPClient tcpClient;
    private UDPNotifier udpNotifier;
    
    private TableView<PatientRow> patientTable;
    private ObservableList<PatientRow> patientData;
    private TextArea detailsArea;
    private Label statusLabel;
    private Label statsLabel;
    
    public DashboardController(Stage primaryStage) {
        this.primaryStage = primaryStage;
        this.rmiClient = new RMIClientManager();
        this.tcpClient = new TCPClient();
        this.udpNotifier = new UDPNotifier();
        this.patientData = FXCollections.observableArrayList();
    }
    
    /**
     * Crée et affiche l'interface principale
     */
    public void show() {
        // Connexion au serveur
        if (!rmiClient.connect()) {
            showError("Impossible de se connecter au serveur!\nAssurez-vous que le serveur est démarré.");
            return;
        }
        
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #f5f5f5;");
        
        // En-tête
        root.setTop(createHeader());
        
        // Centre: Liste des patients
        root.setCenter(createPatientTable());
        
        // Droite: Détails et actions
        root.setRight(createDetailsPanel());
        
        // Bas: Barre de statut
        root.setBottom(createStatusBar());
        
        Scene scene = new Scene(root, 1200, 700);
        primaryStage.setScene(scene);
        primaryStage.setTitle("ParaCare - Système de Gestion Paramédical");
        primaryStage.setOnCloseRequest(e -> cleanup());
        primaryStage.show();
        
        // Charger les données
        loadPatients();
        
        // Test TCP
        tcpClient.ping();
        
        // Test UDP (heartbeat)
        udpNotifier.sendHeartbeat();
    }
    
    /**
     * Crée l'en-tête
     */
    private VBox createHeader() {
        VBox header = new VBox(10);
        header.setPadding(new Insets(20));
        header.setStyle("-fx-background-color: linear-gradient(to right, #667eea, #764ba2);");
        
        Label title = new Label("🏥 ParaCare");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 32));
        title.setTextFill(Color.WHITE);
        
        Label subtitle = new Label("Système de Gestion Paramédical Distribué (RMI + TCP + UDP)");
        subtitle.setFont(Font.font("Arial", 14));
        subtitle.setTextFill(Color.web("#e0e0e0"));
        
        statsLabel = new Label("Chargement...");
        statsLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        statsLabel.setTextFill(Color.WHITE);
        
        header.getChildren().addAll(title, subtitle, statsLabel);
        return header;
    }
    
    /**
     * Crée la table des patients
     */
    private VBox createPatientTable() {
        VBox container = new VBox(10);
        container.setPadding(new Insets(20));
        
        Label tableTitle = new Label("📋 Liste des Patients");
        tableTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        
        patientTable = new TableView<>();
        patientTable.setItems(patientData);
        
        TableColumn<PatientRow, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        idCol.setPrefWidth(80);
        
        TableColumn<PatientRow, String> nameCol = new TableColumn<>("Nom");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        nameCol.setPrefWidth(200);
        
        TableColumn<PatientRow, String> bloodCol = new TableColumn<>("Groupe");
        bloodCol.setCellValueFactory(new PropertyValueFactory<>("bloodType"));
        bloodCol.setPrefWidth(80);
        
        TableColumn<PatientRow, Integer> treatmentsCol = new TableColumn<>("Traitements");
        treatmentsCol.setCellValueFactory(new PropertyValueFactory<>("treatmentsCount"));
        treatmentsCol.setPrefWidth(100);
        
        TableColumn<PatientRow, Integer> allergiesCol = new TableColumn<>("Allergies");
        allergiesCol.setCellValueFactory(new PropertyValueFactory<>("allergiesCount"));
        allergiesCol.setPrefWidth(100);
        
        patientTable.getColumns().addAll(idCol, nameCol, bloodCol, treatmentsCol, allergiesCol);
        
        patientTable.setOnMouseClicked(event -> {
            if (event.getClickCount() == 1) {
                PatientRow selected = patientTable.getSelectionModel().getSelectedItem();
                if (selected != null) {
                    showPatientDetails(selected.getId());
                }
            }
        });
        
        HBox buttons = new HBox(10);
        buttons.setAlignment(Pos.CENTER);
        
        Button refreshBtn = new Button("🔄 Actualiser");
        refreshBtn.setOnAction(e -> loadPatients());
        
        Button addBtn = new Button("➕ Nouveau Patient");
        addBtn.setOnAction(e -> showAddPatientDialog());
        
        Button searchBtn = new Button("🔍 Rechercher");
        searchBtn.setOnAction(e -> showSearchDialog());
        
        buttons.getChildren().addAll(refreshBtn, addBtn, searchBtn);
        
        container.getChildren().addAll(tableTitle, patientTable, buttons);
        VBox.setVgrow(patientTable, Priority.ALWAYS);
        
        return container;
    }
    
    /**
     * Crée le panneau de détails
     */
    private VBox createDetailsPanel() {
        VBox panel = new VBox(15);
        panel.setPadding(new Insets(20));
        panel.setPrefWidth(350);
        panel.setStyle("-fx-background-color: white; -fx-border-color: #ddd; -fx-border-width: 0 0 0 1;");
        
        Label detailsTitle = new Label("📄 Détails du Patient");
        detailsTitle.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        
        detailsArea = new TextArea();
        detailsArea.setEditable(false);
        detailsArea.setWrapText(true);
        detailsArea.setPrefHeight(400);
        detailsArea.setText("Sélectionnez un patient pour voir ses détails...");
        
        Button tcpTestBtn = new Button("🔌 Test TCP");
        tcpTestBtn.setOnAction(e -> testTCP());
        
        Button udpAlertBtn = new Button("🚨 Envoyer Alerte UDP");
        udpAlertBtn.setOnAction(e -> sendUDPAlert());
        
        Button appointmentsBtn = new Button("📅 Voir Rendez-vous");
        appointmentsBtn.setOnAction(e -> showAppointments());
        
        VBox.setVgrow(detailsArea, Priority.ALWAYS);
        panel.getChildren().addAll(detailsTitle, detailsArea, tcpTestBtn, udpAlertBtn, appointmentsBtn);
        
        return panel;
    }
    
    /**
     * Crée la barre de statut
     */
    private HBox createStatusBar() {
        HBox statusBar = new HBox(20);
        statusBar.setPadding(new Insets(10, 20, 10, 20));
        statusBar.setStyle("-fx-background-color: #2c3e50;");
        statusBar.setAlignment(Pos.CENTER_LEFT);
        
        statusLabel = new Label("✅ Connecté au serveur RMI");
        statusLabel.setTextFill(Color.web("#2ecc71"));
        statusLabel.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        
        Label timeLabel = new Label("⏰ " + new SimpleDateFormat("HH:mm:ss").format(new Date()));
        timeLabel.setTextFill(Color.WHITE);
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        statusBar.getChildren().addAll(statusLabel, spacer, timeLabel);
        return statusBar;
    }
    
    /**
     * Charge les patients via RMI
     */
    private void loadPatients() {
        try {
            List<HealthRecord> records = rmiClient.getHealthRecordService().getAllHealthRecords();
            patientData.clear();
            
            for (HealthRecord record : records) {
                patientData.add(new PatientRow(
                    record.getPatientId(),
                    record.getPatientName(),
                    record.getBloodType(),
                    record.getTreatments().size(),
                    record.getAllergies().size()
                ));
            }
            
            int total = rmiClient.getHealthRecordService().getTotalPatients();
            statsLabel.setText("📊 Total Patients: " + total);
            statusLabel.setText("✅ Données chargées - " + records.size() + " patient(s)");
            
        } catch (RemoteException e) {
            showError("Erreur RMI: " + e.getMessage());
        }
    }
    
    /**
     * Affiche les détails d'un patient
     */
    private void showPatientDetails(String patientId) {
        try {
            HealthRecord record = rmiClient.getHealthRecordService().getHealthRecord(patientId);
            if (record == null) {
                detailsArea.setText("Patient non trouvé!");
                return;
            }
            
            StringBuilder details = new StringBuilder();
            details.append("═══════════════════════════════\n");
            details.append("   DOSSIER MÉDICAL\n");
            details.append("═══════════════════════════════\n\n");
            
            details.append("👤 ID: ").append(record.getPatientId()).append("\n");
            details.append("📝 Nom: ").append(record.getPatientName()).append("\n");
            details.append("🩸 Groupe sanguin: ").append(record.getBloodType()).append("\n\n");
            
            details.append("💊 TRAITEMENTS (" + record.getTreatments().size() + "):\n");
            for (Treatment t : record.getTreatments()) {
                details.append("  • ").append(t.getDrugName())
                       .append(" - ").append(t.getDosage())
                       .append(" (").append(t.getFrequency()).append(")\n");
            }
            
            details.append("\n⚠️ ALLERGIES (" + record.getAllergies().size() + "):\n");
            for (String allergy : record.getAllergies()) {
                details.append("  • ").append(allergy).append("\n");
            }
            
            if (record.getEmergencyContact() != null) {
                details.append("\n🆘 CONTACT URGENCE:\n");
                details.append("  ").append(record.getEmergencyContact().toString()).append("\n");
            }
            
            detailsArea.setText(details.toString());
            
        } catch (RemoteException e) {
            showError("Erreur: " + e.getMessage());
        }
    }
    
    private void showAddPatientDialog() {
        showInfo("Fonctionnalité 'Ajouter Patient' - À implémenter selon besoin");
    }
    
    private void showSearchDialog() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Rechercher");
        dialog.setHeaderText("Rechercher un patient");
        dialog.setContentText("Nom:");
        
        dialog.showAndWait().ifPresent(name -> {
            try {
                List<HealthRecord> results = rmiClient.getHealthRecordService().searchByPatientName(name);
                showInfo("Trouvé " + results.size() + " résultat(s)");
            } catch (RemoteException e) {
                showError("Erreur: " + e.getMessage());
            }
        });
    }
    
    private void testTCP() {
        boolean result = tcpClient.ping();
        if (result) {
            showInfo("✅ TCP: Serveur accessible!");
        } else {
            showError("❌ TCP: Serveur inaccessible!");
        }
    }
    
    private void sendUDPAlert() {
        udpNotifier.sendAlert("Test alerte depuis client");
        showInfo("🚨 Alerte UDP envoyée!");
    }
    
    private void showAppointments() {
        try {
            List<Appointment> appointments = rmiClient.getScheduleService().getAllAppointments();
            StringBuilder sb = new StringBuilder("📅 RENDEZ-VOUS (" + appointments.size() + "):\n\n");
            for (Appointment apt : appointments) {
                sb.append(apt.toString()).append("\n");
            }
            detailsArea.setText(sb.toString());
        } catch (RemoteException e) {
            showError("Erreur: " + e.getMessage());
        }
    }
    
    private void showError(String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Erreur");
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }
    
    private void showInfo(String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Information");
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }
    
    private void cleanup() {
        rmiClient.disconnect();
        udpNotifier.close();
    }
    
    /**
     * Classe interne pour les lignes du tableau
     */
    public static class PatientRow {
        private String id;
        private String name;
        private String bloodType;
        private int treatmentsCount;
        private int allergiesCount;
        
        public PatientRow(String id, String name, String bloodType, int treatments, int allergies) {
            this.id = id;
            this.name = name;
            this.bloodType = bloodType;
            this.treatmentsCount = treatments;
            this.allergiesCount = allergies;
        }
        
        public String getId() { return id; }
        public String getName() { return name; }
        public String getBloodType() { return bloodType; }
        public int getTreatmentsCount() { return treatmentsCount; }
        public int getAllergiesCount() { return allergiesCount; }
    }
}