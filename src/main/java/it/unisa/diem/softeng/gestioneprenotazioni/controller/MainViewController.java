/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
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
 * FXML Controller class
 *
 * @author salvatore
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
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
    }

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
            prenotazioniViewController.inizializza(gestorePrenotazioni, archivio, persistenza);
            // Quando si apre la scheda Prenotazioni, ricarica aule, docenti e prenotazioni
            prenotazioniTab.setOnSelectionChanged(e -> {
                if (prenotazioniTab.isSelected()) {
                    prenotazioniViewController.aggiorna();
                }
            });
        }

    }

}
