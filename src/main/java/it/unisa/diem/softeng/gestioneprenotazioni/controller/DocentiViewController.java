/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gestioneprenotazioni.controller;

import it.unisa.diem.softeng.gestioneprenotazioni.model.Archivio;
import it.unisa.diem.softeng.gestioneprenotazioni.model.Docente;
import it.unisa.diem.softeng.gestioneprenotazioni.model.GestoreAule;
import it.unisa.diem.softeng.gestioneprenotazioni.model.GestoreDocenti;
import it.unisa.diem.softeng.gestioneprenotazioni.model.GestorePrenotazioni;
import it.unisa.diem.softeng.gestioneprenotazioni.model.PersistenzaArchivio;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

/**
 * @brief Controller della vista per la gestione dei docenti del dipartimento.
 * @details Gestisce le interazioni dell'interfaccia grafica della sezione Docenti:
 *          visualizzazione dell'elenco ordinato, ricerca per cognome o e-mail
 *          istituzionale, e operazioni di inserimento, modifica ed eliminazione
 *          tramite il pannello laterale.
 *
 * @author Esposito Salvatore, Cerciello Lorenzo, D'Amore Vincenzo, Guerriero Giuseppe
 */
public class DocentiViewController implements Initializable {

    private GestoreDocenti gestoreDocenti;
    private Archivio archivio;
    private PersistenzaArchivio persistenza;
    
    
    @FXML
    private TextField cercaField;
    @FXML
    private TableView<Docente> docentiTable;
    @FXML
    private TableColumn<Docente, String> cognomeClm;
    @FXML
    private TableColumn<Docente, String> nomeClm;
    @FXML
    private TableColumn<Docente, String> emailClm;
    @FXML
    private Button nuovoDocenteButton;
    @FXML
    private Button modificaButton;
    @FXML
    private Button eliminaButton;
    @FXML
    private Label testoLateraleLbl;
    @FXML
    private TextField emailField;
    @FXML
    private TextField nomeField;
    @FXML
    private TextField cognomeField;
    @FXML
    private Button salvaButton;
    @FXML
    private Button annullaButton;


    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }    

    @FXML
    private void cercaDocenti(ActionEvent event) {
    }

    @FXML
    private void nuovoDocente(ActionEvent event) {
    }

    @FXML
    private void modificaDocente(ActionEvent event) {
    }

    @FXML
    private void eliminaDocente(ActionEvent event) {
    }

    @FXML
    private void salvaDocente(ActionEvent event) {
    }

    @FXML
    private void annullaDocente(ActionEvent event) {
    }

    
}
