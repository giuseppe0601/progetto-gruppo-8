package it.unisa.diem.softeng.gestioneprenotazioni;



import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Classe di avvio dell'applicazione JavaFX per la gestione delle prenotazioni.
 *
 * @author giuseppeguerriero
 */
public class Main extends Application {

    @Override
    public void start(Stage primaryStage) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/it/unisa/diem/softeng/gestioneprenotazioni/view/MainView.fxml")
        );
        Parent root = loader.load();

        Scene scene = new Scene(root);
        primaryStage.setTitle("Gestione Prenotazioni Aule");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    /**
     * Punto di ingresso dell'applicazione.
     *
     * @param args argomenti da riga di comando
     */
    public static void main(String[] args) {
        launch(args);
    }
}