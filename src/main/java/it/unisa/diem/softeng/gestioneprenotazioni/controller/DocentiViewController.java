/**
 * @file DocentiViewController.java
 * @brief Classe DocentiViewController del package controller.
 *
 * @author Salvatore Esposito, Lorenzo Cerciello, Vincenzo D'Amore, Giuseppe Guerriero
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
 * @brief Controller della scheda Docenti (vista DocentiView.fxml).
 *
 * Mostra i docenti in ordine alfabetico, li cerca per cognome o e-mail e,
 * con il form laterale, permette di inserirli, modificarli ed eliminarli.
 * Il lavoro sui dati lo fa GestoreDocenti; dopo ogni modifica la scheda salva
 * l'archivio.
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

    /** @brief Gestore delle operazioni sui docenti. */
    private GestoreDocenti gestoreDocenti;
    /** @brief Archivio da salvare dopo ogni modifica. */
    private Archivio archivio;
    /** @brief Oggetto che salva l'archivio su file. */
    private PersistenzaArchivio persistenza;

    /** @brief Lista mostrata nella tabella. */
    private ObservableList<Docente> docentiList;

    /** @brief Docente che si sta modificando, null se il form non è in modifica. */
    private Docente docenteInModifica;

    /**
     * @brief Vero mentre il form è aperto per inserire un nuovo docente.
     *
     * Diventa true quando si preme "Nuovo docente" e torna false quando il
     * form si chiude.
     */
    BooleanProperty staInserendoProperty;

    /**
     * @brief Vero mentre il form è aperto per modificare un docente esistente.
     *
     * Diventa true quando si preme "Modifica" e torna false quando il form si
     * chiude.
     */
    BooleanProperty staModificandoProperty;

    /** @brief Vero quando nessun docente è selezionato nella tabella. */
    BooleanProperty isNotSelezionato;

    /**
     * @brief Prepara la scheda dopo il caricamento dell'FXML.
     *
     * Collega le colonne agli attributi di Docente, imposta i binding che
     * attivano e disattivano pulsanti e campi, e registra il listener della
     * ricerca. Il gestore qui non c'è ancora: arriva dopo, con #inizializza.
     *
     * @param[in] url non usato
     * @param[in] rb non usato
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

    /**
     * @brief Apre il form vuoto per inserire un nuovo docente.
     *
     * @param[in] event evento del pulsante Nuovo docente
     */
    @FXML
    private void nuovoDocente(ActionEvent event) {

        docentiTable.getSelectionModel().clearSelection();

        svuotaCampi();

        docenteInModifica = null;

        staInserendoProperty.set(true);

        staModificandoProperty.set(false);

        testoLateraleLbl.setText("Inserimento nuovo docente");

    }

    /**
     * @brief Svuota i campi del form.
     */
    private void svuotaCampi() {

        emailField.clear();
        nomeField.clear();
        cognomeField.clear();

    }

    /**
     * @brief Scrive nei campi del form i dati del docente.
     * @param[in] d il docente da mostrare
     */
    private void riempiCampi(Docente d) {

        emailField.setText(d.getEmail());
        nomeField.setText(d.getNome());
        cognomeField.setText(d.getCognome());

    }

    /**
     * @brief Apre il form con i dati del docente selezionato.
     *
     * @param[in] event evento del pulsante Modifica
     * @pre Un docente è selezionato nella tabella.
     */
    @FXML
    private void modificaDocente(ActionEvent event) {

        docenteInModifica = docentiTable.getSelectionModel().getSelectedItem();

        riempiCampi(docenteInModifica);

        staModificandoProperty.set(true);

        testoLateraleLbl.setText("Modifica docente " + docenteInModifica.getEmail());

    }

    /**
     * @brief Elimina il docente selezionato dopo la conferma dell'utente.
     *
     * Insieme al docente vengono eliminate le sue prenotazioni future: il messaggio
     * di conferma dice quante sono (vedi GestoreDocenti#contaPrenotazioniFuture).
     *
     * @param[in] event evento del pulsante Elimina
     * @pre Un docente è selezionato nella tabella.
     */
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

    /**
     * @brief Riceve gli oggetti del model e riempie la tabella.
     *
     * Viene chiamato da MainViewController dopo il caricamento della scheda.
     *
     * @param[in] gestoreDocenti gestore dei docenti
     * @param[in] archivio archivio da salvare dopo ogni modifica
     * @param[in] persistenza oggetto che salva l'archivio su file
     * @pre Va chiamato una volta, subito dopo il caricamento della vista.
     */
    public void inizializza(GestoreDocenti gestoreDocenti, Archivio archivio, PersistenzaArchivio persistenza) {

        this.gestoreDocenti = gestoreDocenti;
        this.archivio = archivio;
        this.persistenza = persistenza;

        aggiorna();

    }

    /**
     * @brief Ricarica la tabella dal gestore.
     *
     * Se il campo di ricerca non è vuoto mostra solo i docenti il cui cognome o
     * e-mail contiene il testo (vedi GestoreDocenti#cerca), altrimenti tutti.
     */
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

    /**
     * @brief Salva l'archivio su file.
     *
     * Se il salvataggio non riesce mostra un messaggio di errore.
     */
    private void saveArchivio() {

        try {
            persistenza.salva(archivio);
        } catch (PersistenzaException ex) {
            Avvisi.errore("Salvataggio non riuscito: " + ex.getMessage());
        }

    }

    /**
     * @brief Salva il docente inserito o modificato nel form.
     *
     * Se si sta inserendo crea un nuovo docente, altrimenti modifica quello
     * selezionato. Se i dati non sono validi o l'e-mail è già usata mostra un
     * errore e lascia il form aperto.
     *
     * @param[in] event evento del pulsante Salva
     * @post Se l'operazione riesce, l'archivio è salvato e il form è chiuso.
     */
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

    /**
     * @brief Chiude il form senza salvare.
     *
     * @param[in] event evento del pulsante Annulla
     */
    @FXML
    private void annullaDocente(ActionEvent event) {

        docentiTable.getSelectionModel().clearSelection();
        chiudiForm();

    }

    /**
     * @brief Chiude il form e lo riporta allo stato iniziale.
     */
    private void chiudiForm() {

        staInserendoProperty.set(false);

        staModificandoProperty.set(false);

        docenteInModifica = null;

        svuotaCampi();

        testoLateraleLbl.setText("");

    }

}