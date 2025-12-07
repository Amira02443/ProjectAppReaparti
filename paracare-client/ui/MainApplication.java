package paracare-client;

import javafx.application.Application;
import javafx.stage.Stage;
import paracare.client.ui.DashboardController;

/**
 * Application principale JavaFX
 */
public class MainApplication extends Application {
    
    @Override
    public void start(Stage primaryStage) {
        DashboardController controller = new DashboardController(primaryStage);
        controller.show();
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}