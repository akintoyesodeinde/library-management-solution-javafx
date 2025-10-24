package chrisimoni.com.librarymanagementfrontend;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

public class LibraryApplication extends Application {
    @Override
    public void start(Stage primaryStage) throws IOException {
        // Load the FXML file for the main view
        FXMLLoader loader = new FXMLLoader(getClass().getResource("library-view.fxml"));
        Parent root = loader.load();

        Scene scene = new Scene(root, 850, 600);

        // Link the custom CSS file for beautiful styling
        // Assumes styles.css is in the same resources path as the view package root.
        scene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("styles.css")).toExternalForm());

        primaryStage.setTitle("📖 Modern Library Management System");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}