/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gestioneprenotazioni.controller;

import it.unisa.diem.softeng.gestioneprenotazioni.exception.DatiNonValidiException;
import it.unisa.diem.softeng.gestioneprenotazioni.exception.ElementoDuplicatoException;
import it.unisa.diem.softeng.gestioneprenotazioni.model.Archivio;
import it.unisa.diem.softeng.gestioneprenotazioni.model.Aula;
import it.unisa.diem.softeng.gestioneprenotazioni.model.Docente;
import it.unisa.diem.softeng.gestioneprenotazioni.model.GestoreAule;
import it.unisa.diem.softeng.gestioneprenotazioni.model.GestoreDocenti;
import it.unisa.diem.softeng.gestioneprenotazioni.model.GestorePrenotazioni;
import it.unisa.diem.softeng.gestioneprenotazioni.model.PersistenzaArchivio;
import it.unisa.diem.softeng.gestioneprenotazioni.model.Prenotazione;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.cell.TextFieldTableCell;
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
    
    private ObservableList <Docente> docentiList;
    
    // Proprietà che tiene conto se si è nella fase di inserimento di un nuovo docente
    // (generalmente va a true se si preme "Nuovo docente" e a false quando si esce dalla fase di inserimento
    BooleanProperty staInserendoProperty;
    
    // Proprietà che tiene conto se si è nella fase di modifica di un docente esistente
    // (generalmente va a true se si preme "Modifica" e a false quando si esce dalla fase di modifica
    BooleanProperty staModificandoProperty;
    
    // Proprietà che tiene conto se si è in fase di inserimento o modifica
    BooleanProperty staCompilandoForm;
    
    // Proprietà che tiene conto se nessun elemento è selezionato
    BooleanProperty isNotSelezionato;


    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        
        // ****PROVA****
        archivio = new Archivio();
        gestoreDocenti = new GestoreDocenti(archivio, null);
        //***************
        
        docentiList = FXCollections.observableArrayList(gestoreDocenti.getDocenti());
        docentiTable.setItems(docentiList);
        
        
        // imposta la proprietà da mostrare nelle colonne
        cognomeClm.setCellValueFactory(new PropertyValueFactory("cognome"));
        
        nomeClm.setCellValueFactory(new PropertyValueFactory("nome"));
        
        emailClm.setCellValueFactory(new PropertyValueFactory("email"));
        //************************
        
        
        // rende le colonne editabili (insieme a tableView.setEditable(true) e a setOnEditCommit della colonna
        cognomeClm.setCellFactory (TextFieldTableCell.forTableColumn());
        
        nomeClm.setCellFactory (TextFieldTableCell.forTableColumn());
        
        emailClm.setCellFactory (TextFieldTableCell.forTableColumn());
        //************************
        
        
        // Blocco che imposta le Proprietà
        staInserendoProperty = new SimpleBooleanProperty(false);
        staModificandoProperty = new SimpleBooleanProperty(false);
        

        staCompilandoForm = new SimpleBooleanProperty(false);
        staCompilandoForm.bind(staInserendoProperty.or(staModificandoProperty));
        
        
        isNotSelezionato = new SimpleBooleanProperty(false);
        isNotSelezionato.bind(docentiTable.getSelectionModel().selectedItemProperty().isNull());
        //************************
        
        // disabilita il pulsante annulla se non ci si trova in fase di compilazione del form
        annullaButton.disableProperty().bind(staCompilandoForm.not());
        
        
        // disabilita il pulsante modifica se ci si trova già in fase di compilazione del form oppure se nessun elemento della tableview è selezionato
        modificaButton.disableProperty().bind(staCompilandoForm.or(isNotSelezionato));
        
        
        // disattiva i campi di input se non ci si trova in fase di inserimento o modifica di un docente
        emailField.disableProperty().bind(staCompilandoForm.not());
        
        nomeField.disableProperty().bind(staCompilandoForm.not());
        
        cognomeField.disableProperty().bind(staCompilandoForm.not());
        //************************
        
        // disabilita il pulsante elimina se ci si trova in fase di inserimento o modifica di un docente oppure se nessun elemento è selezionato
        eliminaButton.disableProperty().bind(staCompilandoForm.or(isNotSelezionato));
        
        // disabilita il pulsante nuovodocente se si è già in fase di inserimento o modifica
        nuovoDocenteButton.disableProperty().bind(staCompilandoForm);
        
        
    }    


    @FXML
    private void nuovoDocente(ActionEvent event) {
        
        testoLateraleLbl.textProperty().setValue("Nuovo docente");
        
        staInserendoProperty.set(true);
        
        staModificandoProperty.set(false);
        
        
        
        
        
    }

    @FXML
    private void modificaDocente(ActionEvent event) {
        
        testoLateraleLbl.textProperty().setValue("Modifica docente");
        
        staInserendoProperty.set(false);
        
        staModificandoProperty.set(true);
        
    }

    @FXML
    private void eliminaDocente(ActionEvent event) {
    }

    @FXML
    private void salvaDocente(ActionEvent event) {
        
        if(staInserendoProperty.get() == true){
            
            try {
            Docente d = new Docente(
                emailField.getText().trim(), 
                cognomeField.getText().trim(), 
                nomeField.getText().trim()
            );
            
            gestoreDocenti.aggiungi(d); // essendo in un blocco try-catch se lancia un eccezione automaticamente salta l'add alla lista osservabile non aggiornandola
            docentiList.add(d);
            
            } catch (DatiNonValidiException ex) {
                System.out.println("DatiNonValidiException"); //ancora da implementare
            } catch (ElementoDuplicatoException ex) {
                System.out.println("ElementoDuplicatoException"); //ancora da implementare
            }
            
            
        } else{ //da implementare
            
            
            
        }
        
        
        
        staInserendoProperty.set(false);
        
        staModificandoProperty.set(false);
        
        testoLateraleLbl.textProperty().setValue("Inserisci o modifica docenti");
    }

    @FXML
    private void annullaDocente(ActionEvent event) {
        
        
        staInserendoProperty.set(false);
        
        staModificandoProperty.set(false);
        
        testoLateraleLbl.textProperty().setValue("Inserisci o modifica docenti");
    }
    
    
    
}
