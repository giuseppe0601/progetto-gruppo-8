/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gestioneprenotazioni.controller;

import it.unisa.diem.softeng.gestioneprenotazioni.model.Aula;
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
 * FXML Controller class
 *
 * @author salvatore
 */
public class AuleViewController implements Initializable {

    @FXML
    private TextField cercaNomeField;
    @FXML
    private Label testoLateraleLbl;
    @FXML
    private TextField cercaCodiceField;
    @FXML
    private TextField CercaCapienzaFiled;
    @FXML
    private TableView<Aula> auleTable;
    @FXML
    private TableColumn<Aula, String> codiceClm;
    @FXML
    private TableColumn<Aula, String> nomeClm;
    @FXML
    private TableColumn<Aula, String> edificioClm;
    @FXML
    private TableColumn<Aula, String> pianoClm;
    @FXML
    private TableColumn<Aula, String> CapienzaClm;
    @FXML
    private Button nuovaAulaButton;
    @FXML
    private Button modificaButton;
    @FXML
    private Button eliminaButton;
    @FXML
    private TextField codiceField;
    @FXML
    private TextField nomeField;
    @FXML
    private TextField edificioField;
    @FXML
    private TextField pianoField;
    @FXML
    private TextField capienzaField;
    @FXML
    private Button salvaButton;
    @FXML
    private Button AnnullaButton;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }    

    @FXML
    private void nuovaAula(ActionEvent event) {
    }

    @FXML
    private void modificaAula(ActionEvent event) {
    }

    @FXML
    private void eliminaAula(ActionEvent event) {
    }

    @FXML
    private void salvaAula(ActionEvent event) {
    }

    @FXML
    private void annullaAula(ActionEvent event) {
    }
    
}
