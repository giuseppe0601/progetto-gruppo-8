/**
 * @file MainViewController.java
 * @brief Classe MainViewController del package controller.
 *
 * @author Salvatore Esposito
 */
package it.unisa.diem.softeng.gestioneprenotazioni.controller;

import it.unisa.diem.softeng.gestioneprenotazioni.model.Archivio;
import it.unisa.diem.softeng.gestioneprenotazioni.model.GestoreAule;
import it.unisa.diem.softeng.gestioneprenotazioni.model.GestoreDocenti;
import it.unisa.diem.softeng.gestioneprenotazioni.model.GestorePrenotazioni;
import it.unisa.diem.softeng.gestioneprenotazioni.model.PersistenzaArchivio;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Tab;

/**
 * @brief Controller della finestra principale (vista MainView.fxml).
 *
 * La finestra contiene tre schede: Docenti, Aule e Prenotazioni. Ogni scheda ha
 * il suo controller (DocentiViewController, AuleViewController,
 * PrenotazioniViewController); questo controller riceve dal Main gli oggetti
 * del model e li passa a ciascuna scheda.
 */
public class MainViewController implements Initializable {

    @FXML
    private Tab docentiTab;
    @FXML
    private Tab auleTab;
    @FXML
    private Tab prenotazioniTab;
    @FXML
    private DocentiViewController docentiViewController;
    @FXML
    private AuleViewController auleViewController;
    @FXML
    private PrenotazioniViewController prenotazioniViewController;

    /**
     * @brief Chiamato da JavaFX dopo il caricamento della vista; qui non serve
     * preparare nulla.
     * @param[in] url non usato
     * @param[in] rb non usato
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
    }

    /**
     * @brief Passa gli oggetti del model ai controller delle tre schede.
     *
     * Fa anche in modo che la scheda Prenotazioni si ricarichi ogni volta che
     * la si apre: così trova le aule e i docenti appena inseriti nelle altre
     * schede.
     *
     * @param[in] gestoreDocenti il gestore dei docenti
     * @param[in] gestoreAule il gestore delle aule
     * @param[in] gestorePrenotazioni il gestore delle prenotazioni
     * @param[in] archivio l'archivio da salvare dopo ogni modifica
     * @param[in] persistenza l'oggetto che salva l'archivio su file
     * @pre Va chiamato una volta dal Main, subito dopo il caricamento di
     * MainView.fxml.
     */
    public void inizializza(GestoreDocenti gestoreDocenti,
            GestoreAule gestoreAule,
            GestorePrenotazioni gestorePrenotazioni,
            Archivio archivio,
            PersistenzaArchivio persistenza) {
        if (docentiViewController != null) {
            docentiViewController.inizializza(gestoreDocenti, archivio, persistenza);
        }
        if (auleViewController != null) {
            auleViewController.inizializza(gestoreAule, archivio, persistenza);
        }
        if (prenotazioniViewController != null) {
            prenotazioniViewController.inizializza(gestorePrenotazioni, gestoreAule, gestoreDocenti, archivio, persistenza);
            // Quando si apre la scheda Prenotazioni, ricarica aule, docenti e prenotazioni
            prenotazioniTab.setOnSelectionChanged(e -> {
                if (prenotazioniTab.isSelected()) {
                    prenotazioniViewController.aggiorna();
                }
            });
        }

    }

}
