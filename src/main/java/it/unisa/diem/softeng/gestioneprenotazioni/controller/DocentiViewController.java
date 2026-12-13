/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gestioneprenotazioni.controller;

import it.unisa.diem.softeng.gestioneprenotazioni.exception.DatiNonValidiException;
import it.unisa.diem.softeng.gestioneprenotazioni.exception.ElementoDuplicatoException;
import it.unisa.diem.softeng.gestioneprenotazioni.exception.GestioneException;
import it.unisa.diem.softeng.gestioneprenotazioni.exception.PersistenzaException;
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
 * @details Gestisce le interazioni dell'interfaccia grafica della sezione
 * Docenti: visualizzazione dell'elenco ordinato, ricerca per cognome o e-mail
 * istituzionale, e operazioni di inserimento, modifica ed eliminazione tramite
 * il pannello laterale.
 *
 * @author Esposito Salvatore, Cerciello Lorenzo, D'Amore Vincenzo, Guerriero
 * Giuseppe
 */
public class DocentiViewController implements Initializable {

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

    private GestoreDocenti gestoreDocenti;
    private Archivio archivio;
    private PersistenzaArchivio persistenza;

    private ObservableList<Docente> docentiList;

    private Docente docenteInModifica;

    // Proprietà che tiene conto se si è nella fase di inserimento di un nuovo docente
    // (generalmente va a true se si preme "Nuovo docente" e a false quando si esce dalla fase di inserimento
    BooleanProperty staInserendoProperty;

    // Proprietà che tiene conto se si è nella fase di modifica di un docente esistente
    // (generalmente va a true se si preme "Modifica" e a false quando si esce dalla fase di modifica
    BooleanProperty staModificandoProperty;

    // Proprietà che tiene conto se nessun elemento è selezionato
    BooleanProperty isNotSelezionato;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {

        docentiList = FXCollections.observableArrayList();
        docentiTable.setItems(docentiList);

        // imposta la proprietà da mostrare nelle colonne
        cognomeClm.setCellValueFactory(new PropertyValueFactory("cognome"));

        nomeClm.setCellValueFactory(new PropertyValueFactory("nome"));

        emailClm.setCellValueFactory(new PropertyValueFactory("email"));
        //************************

        // Blocco che imposta le Proprietà
        staInserendoProperty = new SimpleBooleanProperty(false);
        staModificandoProperty = new SimpleBooleanProperty(false);

        BooleanBinding formApertoBinding = staInserendoProperty.or(staModificandoProperty);

        isNotSelezionato = new SimpleBooleanProperty(false);
        isNotSelezionato.bind(docentiTable.getSelectionModel().selectedItemProperty().isNull());

        BooleanBinding isCampoVuotoBinding = nomeField.textProperty().isEmpty()
                .or(cognomeField.textProperty().isEmpty())
                .or(emailField.textProperty().isEmpty());
        //************************

        // disabilita il pulsante annulla se non ci si trova in fase di compilazione del form
        annullaButton.disableProperty().bind(formApertoBinding.not());

        // disabilita il pulsante modifica se ci si trova già in fase di compilazione del form oppure se nessun elemento della tableview è selezionato
        modificaButton.disableProperty().bind(formApertoBinding.or(isNotSelezionato));

        // disattiva i campi di input se non ci si trova in fase di inserimento o modifica di un docente
        emailField.disableProperty().bind(formApertoBinding.not());

        nomeField.disableProperty().bind(formApertoBinding.not());

        cognomeField.disableProperty().bind(formApertoBinding.not());
        //************************

        // disabilita il pulsante elimina se ci si trova in fase di inserimento o modifica di un docente oppure se nessun elemento è selezionato
        eliminaButton.disableProperty().bind(formApertoBinding.or(isNotSelezionato));

        // disabilita il pulsante nuovodocente se si è già in fase di inserimento o modifica
        nuovoDocenteButton.disableProperty().bind(formApertoBinding);

        docentiTable.disableProperty().bind(formApertoBinding);

        salvaButton.disableProperty().bind(formApertoBinding.not().or(isCampoVuotoBinding));

        //ricerca: la tabella si aggiorna a ogni carattere scritto
        cercaField.textProperty().addListener((obs, vecchio, nuovo) -> aggiorna());

    }

    @FXML
    private void nuovoDocente(ActionEvent event) {

        docentiTable.getSelectionModel().clearSelection();

        svuotaCampi();

        docenteInModifica = null;

        staInserendoProperty.set(true);

        staModificandoProperty.set(false);

        testoLateraleLbl.setText("Inserimento nuovo docente");

    }

    private void svuotaCampi() {

        emailField.clear();
        nomeField.clear();
        cognomeField.clear();

    }

    private void riempiCampi(Docente d) {

        emailField.setText(d.getEmail());
        nomeField.setText(d.getNome());
        cognomeField.setText(d.getCognome());

    }

    @FXML
    private void modificaDocente(ActionEvent event) {

        docenteInModifica = docentiTable.getSelectionModel().getSelectedItem();

        riempiCampi(docenteInModifica);

        staModificandoProperty.set(true);

        testoLateraleLbl.setText("Modifica docente " + docenteInModifica.getEmail());

    }

    @FXML
    private void eliminaDocente(ActionEvent event) {

        Docente d = docentiTable.getSelectionModel().getSelectedItem();

        int numPrenotazioniFuture = gestoreDocenti.contaPrenotazioniFuture(d);

        String messaggio = "Eliminare il docente " + d.getCognome() + " " + d.getNome() + " " + d.getEmail() + "?";

        //avvisa solo se ci sono prenotazioni future da cancellare
        if (numPrenotazioniFuture == 1) {
            messaggio += "\nVerrà eliminata anche 1 prenotazione futura.";
        } else if (numPrenotazioniFuture > 1) {
            messaggio += "\nVerranno eliminate anche " + numPrenotazioniFuture + " prenotazioni future.";
        }

        //il segretario ha annullato
        if (!Avvisi.conferma(messaggio)) {
            return;
        }

        gestoreDocenti.elimina(d);

        saveArchivio();

        aggiorna();
    }

    public void inizializza(GestoreDocenti gestoreDocenti, Archivio archivio, PersistenzaArchivio persistenza) {

        this.gestoreDocenti = gestoreDocenti;
        this.archivio = archivio;
        this.persistenza = persistenza;

        aggiorna();

    }

    public void aggiorna() {

        String ricerca = cercaField.getText();

        // Ricerca per nome
        if (!ricerca.isEmpty()) {
            docentiList.setAll(gestoreDocenti.cerca(ricerca));
            return;
        }

        // Nessuna ricerca: mostra tutte le aule
        docentiList.setAll(gestoreDocenti.getDocenti());

    }

    private void saveArchivio() {

        try {
            persistenza.salva(archivio);
        } catch (PersistenzaException ex) {
            Avvisi.errore("Salvataggio non riuscito: " + ex.getMessage());
        }

    }

    @FXML
    private void salvaDocente(ActionEvent event) {

        String email = emailField.getText().trim();
        String nome = nomeField.getText().trim();
        String cognome = cognomeField.getText().trim();

        try {

            if (staInserendoProperty.get()) {
                gestoreDocenti.aggiungi(new Docente(email, cognome, nome));
            } else {
                gestoreDocenti.modifica(docenteInModifica, email, nome, cognome);
                docentiTable.getSelectionModel().clearSelection();
            }

            //si arriva qui solo se l'operazione è riuscita
            saveArchivio();

            chiudiForm();

            aggiorna();

        } catch (GestioneException ex) {
            //dati non validi o codice duplicato: il form resta aperto
            Avvisi.errore(ex.getMessage());
        }

    }

    @FXML
    private void annullaDocente(ActionEvent event) {

        docentiTable.getSelectionModel().clearSelection();
        chiudiForm();

    }

    private void chiudiForm() {

        staInserendoProperty.set(false);

        staModificandoProperty.set(false);

        docenteInModifica = null;

        svuotaCampi();

        testoLateraleLbl.setText("");

    }

}
