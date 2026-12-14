/**
 * @file AuleViewController.java
 * @brief Classe AuleViewController del package controller.
 *
 * @author Giuseppe Guerriero
 *
 *
 */
package it.unisa.diem.softeng.gestioneprenotazioni.controller;

import it.unisa.diem.softeng.gestioneprenotazioni.exception.GestioneException;
import it.unisa.diem.softeng.gestioneprenotazioni.exception.PersistenzaException;
import it.unisa.diem.softeng.gestioneprenotazioni.model.Archivio;
import it.unisa.diem.softeng.gestioneprenotazioni.model.Aula;
import it.unisa.diem.softeng.gestioneprenotazioni.model.GestoreAule;
import it.unisa.diem.softeng.gestioneprenotazioni.model.PersistenzaArchivio;
import java.net.URL;
import java.util.ResourceBundle;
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

/**
 * @brief Controller della scheda Aule (vista AuleView.fxml).
 *
 * Mostra le aule in una tabella, permette di cercarle per nome, codice o
 * capienza minima, e gestisce il form laterale per inserire, modificare ed
 * eliminare un'aula. Il lavoro sui dati lo fa GestoreAule; dopo ogni modifica
 * la scheda salva l'archivio.
 */
public class AuleViewController implements Initializable {

    @FXML
    private TextField cercaNomeField;
    @FXML
    private TextField cercaCodiceField;
    @FXML
    private TextField cercaCapienzaField;
    @FXML
    private Label testoLateraleLbl;
    @FXML
    private TableView<Aula> auleTable;
    @FXML
    private TableColumn<Aula, String> codiceClm;
    @FXML
    private TableColumn<Aula, String> nomeClm;
    @FXML
    private TableColumn<Aula, String> edificioClm;
    @FXML
    private TableColumn<Aula, Integer> pianoClm;
    @FXML
    private TableColumn<Aula, Integer> capienzaClm;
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
    private Button annullaButton;

    /**
     * @brief Lista mostrata nella tabella.
     */
    private ObservableList<Aula> auleList;

    /**
     * @brief Gestore delle operazioni sulle aule.
     */
    private GestoreAule gestoreAule;

    /**
     * @brief Archivio da salvare dopo ogni modifica.
     */
    private Archivio archivio;

    /**
     * @brief Oggetto che salva l'archivio su file.
     */
    private PersistenzaArchivio persistenza;

    /**
     * @brief Aula che si sta modificando, null se il form non è in modifica.
     */
    private Aula aulaInModifica;

    /**
     * @brief Vero mentre il form è aperto per inserire una nuova aula.
     */
    private BooleanProperty staInserendoProperty;

    /**
     * @brief Vero mentre il form è aperto per modificare un'aula.
     */
    private BooleanProperty staModificandoProperty;

    /**
     * @brief Prepara la scheda dopo il caricamento dell'FXML.
     *
     * Collega la tabella alla lista, imposta i binding di pulsanti e campi e
     * registra i listener della ricerca. Il gestore qui non c'è ancora: arriva
     * dopo, con #inizializza.
     *
     * @param[in] url non usato
     * @param[in] rb non usato
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {

        configuraTabella();

        configuraBinding();

        configuraRicerca();

    }

    /**
     * @brief Collega la tabella alla lista e le colonne agli attributi di Aula.
     */
    private void configuraTabella() {

        auleList = FXCollections.observableArrayList();

        auleTable.setItems(auleList);

        codiceClm.setCellValueFactory(new PropertyValueFactory("codice"));

        nomeClm.setCellValueFactory(new PropertyValueFactory("nome"));

        edificioClm.setCellValueFactory(new PropertyValueFactory("edificio"));

        pianoClm.setCellValueFactory(new PropertyValueFactory("piano"));

        capienzaClm.setCellValueFactory(new PropertyValueFactory("capienza"));

    }

    /**
     * @brief Imposta i binding che attivano e disattivano pulsanti, tabella e
     * campi in base allo stato della scheda.
     */
    private void configuraBinding() {

        //stato dei campi laterali
        staInserendoProperty = new SimpleBooleanProperty(false);

        staModificandoProperty = new SimpleBooleanProperty(false);

        BooleanBinding formApertoBinding = staInserendoProperty.or(staModificandoProperty);

        BooleanBinding isNotSelezionatoBinding = auleTable.getSelectionModel().selectedItemProperty().isNull();

        BooleanBinding isCampoVuotoBinding = codiceField.textProperty().isEmpty()
                .or(nomeField.textProperty().isEmpty())
                .or(edificioField.textProperty().isEmpty())
                .or(pianoField.textProperty().isEmpty())
                .or(capienzaField.textProperty().isEmpty());

        //pulsanti
        nuovaAulaButton.disableProperty().bind(formApertoBinding);

        modificaButton.disableProperty().bind(formApertoBinding.or(isNotSelezionatoBinding));

        eliminaButton.disableProperty().bind(formApertoBinding.or(isNotSelezionatoBinding));

        salvaButton.disableProperty().bind(formApertoBinding.not().or(isCampoVuotoBinding));

        annullaButton.disableProperty().bind(formApertoBinding.not());

        //tabella bloccata mentre si compilano i campi
        auleTable.disableProperty().bind(formApertoBinding);

        //campi attivi solo durante inserimento o modifica
        codiceField.disableProperty().bind(formApertoBinding.not());

        nomeField.disableProperty().bind(formApertoBinding.not());

        edificioField.disableProperty().bind(formApertoBinding.not());

        pianoField.disableProperty().bind(formApertoBinding.not());

        capienzaField.disableProperty().bind(formApertoBinding.not());

    }

    /**
     * @brief Aggiorna la tabella a ogni carattere scritto nei campi di ricerca.
     */
    private void configuraRicerca() {

        cercaNomeField.textProperty().addListener((obs, vecchio, nuovo) -> aggiorna());

        cercaCodiceField.textProperty().addListener((obs, vecchio, nuovo) -> aggiorna());

        cercaCapienzaField.textProperty().addListener((obs, vecchio, nuovo) -> aggiorna());

    }

    /**
     * @brief Riceve gli oggetti del model e riempie la tabella.
     *
     * Viene chiamato da MainViewController dopo il caricamento della scheda.
     *
     * @param[in] gestoreAule gestore delle aule
     * @param[in] archivio archivio da salvare dopo ogni modifica
     * @param[in] persistenza oggetto che salva l'archivio su file
     * @pre Va chiamato una volta, subito dopo il caricamento della vista.
     */
    public void inizializza(GestoreAule gestoreAule, Archivio archivio, PersistenzaArchivio persistenza) {

        this.gestoreAule = gestoreAule;
        this.archivio = archivio;
        this.persistenza = persistenza;

        aggiorna();

    }

    /**
     * @brief Aggiorna la tabella delle aule in base ai campi di ricerca.
     *
     * Legge nome, codice e capienza minima dai campi di ricerca e mostra le
     * aule che rispettano tutti i criteri compilati, usando GestoreAule#cerca.
     * Con tutti i campi vuoti la tabella mostra tutte le aule. Se la capienza
     * inserita non è un numero, la tabella resta vuota.
     *
     * @post auleList contiene le aule che rispettano i criteri di ricerca.
     */
    public void aggiorna() {

        String nome = cercaNomeField.getText().trim();

        String codice = cercaCodiceField.getText().trim();

        String capienza = cercaCapienzaField.getText().trim();

        int capienzaMinima;

        try {
            // Se il campo capienza è vuoto non si filtra per capienza

            if (capienza.isEmpty()) {

                capienzaMinima = 0;

            } else {
                capienzaMinima = Integer.parseInt(capienza);
            }

            // Applica insieme tutti i criteri
            auleList.setAll(gestoreAule.cerca(nome, codice, capienzaMinima));

        } catch (NumberFormatException e) {
            // Se la capienza non è un numero la tabella non mostra nulla
            auleList.clear();
        }
    }

    /**
     * @brief Apre il form vuoto per inserire una nuova aula.
     *
     * @param[in] event evento del pulsante Nuova aula
     */
    @FXML
    private void nuovaAula(ActionEvent event) {

        auleTable.getSelectionModel().clearSelection();

        svuotaCampi();

        aulaInModifica = null;

        staInserendoProperty.set(true);

        testoLateraleLbl.setText("Inserimento nuova aula");

    }

    /**
     * @brief Apre il form con i dati dell'aula selezionata.
     *
     * @param[in] event evento del pulsante Modifica
     * @pre Un'aula è selezionata nella tabella.
     */
    @FXML
    private void modificaAula(ActionEvent event) {

        aulaInModifica = auleTable.getSelectionModel().getSelectedItem();

        riempiCampi(aulaInModifica);

        staModificandoProperty.set(true);

        testoLateraleLbl.setText("Modifica aula " + aulaInModifica.getCodice());

    }

    /**
     * @brief Elimina l'aula selezionata dopo la conferma dell'utente.
     *
     * Insieme all'aula vengono eliminate le sue prenotazioni future: il
     * messaggio di conferma dice quante sono (vedi
     * GestoreAule#contaPrenotazioniFuture).
     *
     * @param[in] event evento del pulsante Elimina
     * @pre Un'aula è selezionata nella tabella.
     */
    @FXML
    private void eliminaAula(ActionEvent event) {

        Aula a = auleTable.getSelectionModel().getSelectedItem();
        int numPrenotazioniFuture = gestoreAule.contaPrenotazioniFuture(a);

        String messaggio = "Eliminare l'aula " + a.getCodice() + " - " + a.getNome() + "?";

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

        gestoreAule.elimina(a);

        salvaArchivio();

        aggiorna();

    }

    /**
     * @brief Salva l'aula inserita o modificata nel form.
     *
     * Converte piano e capienza in numeri e passa i dati al gestore. Se i dati
     * non sono validi mostra un errore e lascia il form aperto.
     *
     * @param[in] event evento del pulsante Salva
     * @post Se l'operazione riesce, l'archivio è salvato e il form è chiuso.
     */
    @FXML
    private void salvaAula(ActionEvent event) {

        int piano;
        int capienza;

        //piano e capienza arrivano come testo
        try {
            piano = Integer.parseInt(pianoField.getText().trim());
            capienza = Integer.parseInt(capienzaField.getText().trim());
        } catch (NumberFormatException ex) {
            Avvisi.errore("Piano e capienza devono essere numeri interi.");
            return;
        }

        String codice = codiceField.getText().trim();
        String nome = nomeField.getText().trim();
        String edificio = edificioField.getText().trim();

        try {

            if (staInserendoProperty.get()) {
                gestoreAule.aggiungi(new Aula(codice, nome, edificio, piano, capienza));
            } else {
                gestoreAule.modifica(aulaInModifica, codice, nome, edificio, piano, capienza);
                auleTable.getSelectionModel().clearSelection();
            }

            //si arriva qui solo se l'operazione è riuscita
            salvaArchivio();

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
    private void annullaAula(ActionEvent event) {

        auleTable.getSelectionModel().clearSelection();

        chiudiForm();

    }

    /**
     * @brief Salva l'archivio su file.
     *
     * Se il salvataggio non riesce mostra un messaggio di errore.
     */
    private void salvaArchivio() {

        try {
            persistenza.salva(archivio);
        } catch (PersistenzaException ex) {
            Avvisi.errore("Salvataggio non riuscito: " + ex.getMessage());
        }

    }

    /**
     * @brief Chiude il form e lo riporta allo stato iniziale.
     */
    private void chiudiForm() {

        staInserendoProperty.set(false);

        staModificandoProperty.set(false);

        aulaInModifica = null;

        svuotaCampi();

        testoLateraleLbl.setText("");

    }

    /**
     * @brief Copia nei campi del form i dati di un'aula.
     *
     * @param[in] a aula da mostrare nel form
     */
    private void riempiCampi(Aula a) {

        codiceField.setText(a.getCodice());
        nomeField.setText(a.getNome());
        edificioField.setText(a.getEdificio());
        pianoField.setText(String.valueOf(a.getPiano()));
        capienzaField.setText(String.valueOf(a.getCapienza()));

    }

    /**
     * @brief Svuota tutti i campi del form.
     */
    private void svuotaCampi() {

        codiceField.clear();
        nomeField.clear();
        edificioField.clear();
        pianoField.clear();
        capienzaField.clear();

    }

}
