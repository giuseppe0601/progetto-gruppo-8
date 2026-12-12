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
 * @brief Controller della scheda Aule.
 *
 * Mostra le aule in una tabella, permette di cercarle per nome, codice o
 * capienza minima, e gestisce il form laterale per inserire, modificare ed
 * eliminare un'aula. Dopo ogni modifica salva l'archivio.
 *
 * @author giuseppeguerriero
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
     * Lista mostrata nella tabella.
     */
    private ObservableList<Aula> auleList;

    /**
     * Gestore delle operazioni sulle aule.
     */
    private GestoreAule gestoreAule;

    /**
     * Archivio da salvare dopo ogni modifica.
     */
    private Archivio archivio;

    /**
     * Oggetto che salva l'archivio su file.
     */
    private PersistenzaArchivio persistenza;

    /**
     * Aula che si sta modificando.
     */
    private Aula aulaInModifica;

    /**
     * Vero mentre il form è aperto per inserire una nuova aula.
     */
    private BooleanProperty staInserendoProperty;

    /**
     * Vero mentre il form è aperto per modificare un'aula.
     */
    private BooleanProperty staModificandoProperty;

    /**
     * @brief Prepara la scheda dopo il caricamento dell'FXML.
     *
     * Collega le colonne agli attributi di Aula, imposta i binding che attivano
     * e disattivano pulsanti e campi, e registra i listener della ricerca. Il
     * gestore non è ancora disponibile: arriva con inizializza().
     *
     * @param url non usato
     * @param rb non usato
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {

        auleList = FXCollections.observableArrayList();

        auleTable.setItems(auleList);

        //gestione delle colonne
        codiceClm.setCellValueFactory(new PropertyValueFactory("codice"));

        nomeClm.setCellValueFactory(new PropertyValueFactory("nome"));

        edificioClm.setCellValueFactory(new PropertyValueFactory("edificio"));

        pianoClm.setCellValueFactory(new PropertyValueFactory("piano"));

        capienzaClm.setCellValueFactory(new PropertyValueFactory("capienza"));

        //stato del form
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

        //tabella bloccata mentre si compila il form
        auleTable.disableProperty().bind(formApertoBinding);

        //campi del form attivi solo con il form aperto
        codiceField.disableProperty().bind(formApertoBinding.not());

        nomeField.disableProperty().bind(formApertoBinding.not());

        edificioField.disableProperty().bind(formApertoBinding.not());

        pianoField.disableProperty().bind(formApertoBinding.not());

        capienzaField.disableProperty().bind(formApertoBinding.not());

        //ricerca: la tabella si aggiorna a ogni carattere scritto
        cercaNomeField.textProperty().addListener((obs, vecchio, nuovo) -> aggiorna());

        cercaCodiceField.textProperty().addListener((obs, vecchio, nuovo) -> aggiorna());

        cercaCapienzaField.textProperty().addListener((obs, vecchio, nuovo) -> aggiorna());

    }

    /**
     * @brief Riceve gli oggetti del model e riempie la tabella.
     *
     * Viene chiamato da MainViewController dopo il caricamento della scheda.
     *
     * @param gestoreAule gestore delle aule
     * @param archivio archivio da salvare dopo ogni modifica
     * @param persistenza oggetto che salva l'archivio su file
     */
    public void inizializza(GestoreAule gestoreAule, Archivio archivio, PersistenzaArchivio persistenza) {

        this.gestoreAule = gestoreAule;
        this.archivio = archivio;
        this.persistenza = persistenza;

        aggiorna();

    }

    /**
     * @brief Ricarica la tabella dal gestore.
     *
     * Usa un criterio di ricerca alla volta, nell'ordine nome, codice, capienza
     * minima. Se tutti i campi di ricerca sono vuoti mostra tutte le aule. Se
     * la capienza non è un numero la tabella resta vuota.
     */
    public void aggiorna() {

        String nome = cercaNomeField.getText();
        String codice = cercaCodiceField.getText();
        String capienza = cercaCapienzaField.getText();

        // Ricerca per nome
        if (!nome.isEmpty()) {
            auleList.setAll(gestoreAule.cerca(nome));
            return;
        }

        // Ricerca per codice
        if (!codice.isEmpty()) {
            auleList.setAll(gestoreAule.cerca(codice));
            return;
        }

        // Ricerca per capienza minima
        if (!capienza.isEmpty()) {
            try {
                auleList.setAll(gestoreAule.cercaPerCapienza(Integer.parseInt(capienza)));
            } catch (NumberFormatException e) {
                // Se capienza non è un numero la tabella non deve mostrare nulla
                auleList.clear();
            }
            return;
        }

        // Nessuna ricerca: mostra tutte le aule
        auleList.setAll(gestoreAule.getAule());
    }

    /**
     * @brief Apre il form vuoto per inserire una nuova aula.
     *
     * @param event evento del pulsante Nuova aula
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
     * @param event evento del pulsante Modifica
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
     * Insieme all'aula vengono eliminate le sue prenotazioni future.
     *
     * @param event evento del pulsante Elimina
     */
    @FXML
    private void eliminaAula(ActionEvent event) {

        Aula a = auleTable.getSelectionModel().getSelectedItem();
        int numPrenotazioniFuture = gestoreAule.contaPrenotazioniFuture(a);

        String messaggio = "Eliminare l'aula " + a.getCodice() + "?";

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

        saveArchivio();

        aggiorna();

    }

    /**
     * @brief Salva l'aula inserita o modificata nel form.
     *
     * Converte piano e capienza in numeri e passa i dati al gestore. Se i dati
     * non sono validi mostra un errore e lascia il form aperto.
     *
     * @param event evento del pulsante Salva
     */
    @FXML
    private void salvaAula(ActionEvent event) {

        int piano;
        int capienza;

        //piano e capienza arrivano come testo
        try {
            piano = Integer.parseInt(pianoField.getText());
            capienza = Integer.parseInt(capienzaField.getText());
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
     * @param event evento del pulsante Annulla
     */
    @FXML
    private void annullaAula(ActionEvent event) {

        chiudiForm();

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
     * @param a aula da mostrare nel form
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
