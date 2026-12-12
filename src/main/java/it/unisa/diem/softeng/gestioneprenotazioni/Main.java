package it.unisa.diem.softeng.gestioneprenotazioni;

import it.unisa.diem.softeng.gestioneprenotazioni.controller.Avvisi;
import it.unisa.diem.softeng.gestioneprenotazioni.controller.MainViewController;
import it.unisa.diem.softeng.gestioneprenotazioni.exception.PersistenzaException;
import it.unisa.diem.softeng.gestioneprenotazioni.model.Archivio;
import it.unisa.diem.softeng.gestioneprenotazioni.model.GestoreAule;
import it.unisa.diem.softeng.gestioneprenotazioni.model.GestoreDocenti;
import it.unisa.diem.softeng.gestioneprenotazioni.model.GestorePrenotazioni;
import it.unisa.diem.softeng.gestioneprenotazioni.model.PersistenzaArchivio;
import it.unisa.diem.softeng.gestioneprenotazioni.storage.ArchivioFile;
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

        PersistenzaArchivio persistenza = new ArchivioFile("archivio.bin");

        Archivio archivio;

        try {

            archivio = persistenza.carica();

        } catch (PersistenzaException ex) {

            Avvisi.errore("Impossibile caricare l'archivio: " + ex.getMessage() + ""
                    + "\nL'applicazione parte con un archivio vuoto");

            archivio = new Archivio();
        }

        GestorePrenotazioni gestorePrenotazioni = new GestorePrenotazioni(archivio);
        GestoreDocenti gestoreDocenti = new GestoreDocenti(archivio, gestorePrenotazioni);
        GestoreAule gestoreAule = new GestoreAule(archivio, gestorePrenotazioni);

        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/it/unisa/diem/softeng/gestioneprenotazioni/view/MainView.fxml"));

        Parent root = loader.load();
        MainViewController controller = loader.getController();

        controller.inizializza(gestoreDocenti, gestoreAule, gestorePrenotazioni, archivio, persistenza);
        
        Scene scene = new Scene(root);
        
        //istruzione per allegare il file .css
        scene.getStylesheets().add(getClass()
                .getResource("/it/unisa/diem/softeng/gestioneprenotazioni/view/stile.css")
                .toExternalForm());
        
        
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
