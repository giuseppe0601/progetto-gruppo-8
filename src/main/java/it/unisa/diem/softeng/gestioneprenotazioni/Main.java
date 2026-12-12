/**
 * @file Main.java
 * @brief Classe di avvio dell'applicazione.
 *
 * @author Giuseppe Guerriero, Salvatore Esposito
 * 
 */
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
 * @brief Avvia l'applicazione JavaFX.
 *
 * È l'unico punto in cui si creano l'archivio, i gestori e l'oggetto di
 * persistenza (ArchivioFile sul file "archivio.bin"); poi li passa a
 * MainViewController.
 */
public class Main extends Application {

    /**
     * @brief Carica l'archivio, crea i gestori e mostra la finestra principale.
     *
     * Se l'archivio non si può caricare mostra un avviso e parte con un
     * archivio vuoto.
     *
     * @param[in] primaryStage la finestra principale
     * @throws IOException se il file MainView.fxml non si può caricare
     */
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
     * @brief Punto di ingresso dell'applicazione: avvia JavaFX.
     *
     * @param[in] args argomenti da riga di comando (non usati)
     */
    public static void main(String[] args) {

        launch(args);
    }
}
