/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gestioneprenotazioni.controller;

import it.unisa.diem.softeng.gestioneprenotazioni.model.Prenotazione;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

/**
 * FXML Controller class
 *
 * @author salvatore
 */
public class PrenotazioniViewController implements Initializable {

    @FXML
    private ComboBox<?> cercaAulaCBox; //inserire tipo
    @FXML
    private ComboBox<?> cercaDocenteCBox; //inserire tipo
    @FXML
    private Button mostraTutteButton;
    @FXML
    private TableView<Prenotazione> prenotazioniTable;
    @FXML
    private TableColumn<Prenotazione, String> dataClm;
    @FXML
    private TableColumn<Prenotazione, String> orarioClm;
    @FXML
    private TableColumn<Prenotazione, String> aulaClm;
    @FXML
    private TableColumn<Prenotazione, String> docenteClm;
    @FXML
    private TableColumn<Prenotazione, String> attivitaClm;
    @FXML
    private TableColumn<Prenotazione, String> ricorrenzaClm;
    @FXML
    private Button eliminaButton;
    @FXML
    private TextField cercaDataField;
    @FXML
    private TextField cercaOraInizioField;
    @FXML
    private TextField cercaOraFineField;
    @FXML
    private Button cercaButton;
    @FXML
    private TextField dataField;
    @FXML
    private TextField OraInizioField;
    @FXML
    private TextField OraFineField;
    @FXML
    private TextField AttivitaCBox;
    @FXML
    private ComboBox<?> AulaCBox;
    @FXML
    private ComboBox<?> DocenteCBox;
    @FXML
    private ComboBox<?> LezioneCBox;
    @FXML
    private CheckBox checkBox;
    @FXML
    private TextField ricorrenzaField;
    @FXML
    private Button annullaButton;
    @FXML
    private Label testoAuleLibereLbl;
    @FXML
    private VBox AuleLibereVbox;
    @FXML
    private Button salvaButton;
    

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }    

    @FXML
    private void resetFiltri(ActionEvent event) {
    }

    @FXML
    private void eliminaPrenotazione(ActionEvent event) {
    }

    @FXML
    private void cercaAuleLibere(ActionEvent event) {
    }

    @FXML
    private void salvaPrenotazione(ActionEvent event) {
    }

    @FXML
    private void AnnullaPrenotazione(ActionEvent event) {
    }
    
}
