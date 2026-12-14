/**
 * @file PrenotazioniViewController.java
 * @brief Classe PrenotazioniViewController del package controller.
 *
 * @author Giuseppe Guerriero, Salvatore Esposito
 */
package it.unisa.diem.softeng.gestioneprenotazioni.controller;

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
import it.unisa.diem.softeng.gestioneprenotazioni.model.TipoAttivita;
import java.net.URL;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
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
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

/**
 * @brief Controller della scheda Prenotazioni (vista PrenotazioniView.fxml).
 *
 * Mostra le prenotazioni in una tabella che si può filtrare per aula e per
 * docente. Da qui si cercano le aule libere in un giorno e in una fascia
 * oraria, e con il form si inserisce una prenotazione singola o settimanale. Il
 * lavoro sui dati lo fa GestorePrenotazioni; le liste di aule e docenti per i
 * menu a tendina arrivano da GestoreAule e GestoreDocenti. Dopo ogni modifica
 * la scheda salva l'archivio.
 */
public class PrenotazioniViewController implements Initializable {

    // filtri sopra la tabella
    @FXML
    private ComboBox<Aula> cercaAulaCBox;
    @FXML
    private ComboBox<Docente> cercaDocenteCBox;
    @FXML
    private Button rimuoviFiltriButton;

    // tabella delle prenotazioni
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
    private TableColumn<Prenotazione, String> denominazioneClm;
    @FXML
    private TableColumn<Prenotazione, String> ricorrenzaClm;

    // pulsanti sotto la tabella
    @FXML
    private Button nuovaPrenotazioneButton;
    @FXML
    private Button eliminaButton;

    // ricerca aule libere
    @FXML
    private DatePicker cercaDataPicker;
    @FXML
    private TextField cercaOraInizioField;
    @FXML
    private TextField cercaOraFineField;
    @FXML
    private Button cercaButton;
    @FXML
    private Label testoAuleLibereLbl;
    @FXML
    private ListView<Aula> auleLibereList;

    // campi della nuova prenotazione
    @FXML
    private DatePicker dataPicker;
    @FXML
    private TextField oraInizioField;
    @FXML
    private TextField oraFineField;
    @FXML
    private ComboBox<Aula> aulaCBox;
    @FXML
    private ComboBox<Docente> docenteCBox;
    @FXML
    private ComboBox<TipoAttivita> tipoCBox;
    @FXML
    private TextField attivitaField;
    @FXML
    private CheckBox ricorrenteCheck;
    @FXML
    private DatePicker dataTerminePicker;
    @FXML
    private Button salvaButton;
    @FXML
    private Button annullaButton;

    /**
     * @brief Lista mostrata nella tabella.
     */
    private ObservableList<Prenotazione> prenotazioniList;

    /**
     * @brief Gestore delle operazioni sulle prenotazioni.
     */
    private GestorePrenotazioni gestorePrenotazioni;
    /**
     * @brief Gestore delle aule, usato per leggere le aule dei menu a tendina.
     */
    private GestoreAule gestoreAule;
    /**
     * @brief Gestore dei docenti, usato per leggere i docenti dei menu a
     * tendina.
     */
    private GestoreDocenti gestoreDocenti;
    /**
     * @brief Archivio da salvare dopo ogni modifica.
     */
    private Archivio archivio;
    /**
     * @brief Oggetto che salva l'archivio su file.
     */
    private PersistenzaArchivio persistenza;

    /**
     * @brief Vero mentre il form è aperto per inserire una nuova prenotazione.
     */
    private BooleanProperty staInserendoProperty;

    /**
     * @brief Prepara la scheda dopo il caricamento dell'FXML.
     *
     * Collega la tabella alla lista, imposta i binding di pulsanti e campi e
     * registra i listener dei filtri e della lista delle aule libere. Il
     * gestore qui non c'è ancora: arriva dopo, con #inizializza.
     *
     * @param[in] url non usato
     * @param[in] rb non usato
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {

        configuraTabella();

        configuraBinding();

        configuraFiltri();

        configuraAuleLibere();

    }

    /**
     * @brief Collega la tabella alla lista e le colonne agli attributi di
     * Prenotazione.
     */
    private void configuraTabella() {

        prenotazioniList = FXCollections.observableArrayList();

        prenotazioniTable.setItems(prenotazioniList);

        dataClm.setCellValueFactory(new PropertyValueFactory("data"));

        orarioClm.setCellValueFactory(new PropertyValueFactory("orario"));

        aulaClm.setCellValueFactory(new PropertyValueFactory("aula"));

        docenteClm.setCellValueFactory(new PropertyValueFactory("docente"));

        attivitaClm.setCellValueFactory(new PropertyValueFactory("tipo"));

        denominazioneClm.setCellValueFactory(new PropertyValueFactory("denominazione"));

        ricorrenzaClm.setCellValueFactory(new PropertyValueFactory("dataTermine"));

        //valori fissi del tipo di attività
        tipoCBox.getItems().setAll(TipoAttivita.values());

    }

    /**
     * @brief Imposta i binding che attivano e disattivano pulsanti, tabella e
     * campi in base allo stato della scheda.
     */
    private void configuraBinding() {

        //stato dei campi
        staInserendoProperty = new SimpleBooleanProperty(false);

        BooleanBinding isNotSelezionatoBinding = prenotazioniTable.getSelectionModel().selectedItemProperty().isNull();

        BooleanBinding isCampoVuotoBinding = dataPicker.valueProperty().isNull()
                .or(oraInizioField.textProperty().isEmpty())
                .or(oraFineField.textProperty().isEmpty())
                .or(aulaCBox.valueProperty().isNull())
                .or(docenteCBox.valueProperty().isNull())
                .or(tipoCBox.valueProperty().isNull())
                .or(attivitaField.textProperty().isEmpty())
                .or(ricorrenteCheck.selectedProperty().and(dataTerminePicker.valueProperty().isNull()));

        BooleanBinding isRicercaVuotaBinding = cercaDataPicker.valueProperty().isNull()
                .or(cercaOraInizioField.textProperty().isEmpty())
                .or(cercaOraFineField.textProperty().isEmpty());

        //pulsanti
        nuovaPrenotazioneButton.disableProperty().bind(staInserendoProperty);

        eliminaButton.disableProperty().bind(staInserendoProperty.or(isNotSelezionatoBinding));

        salvaButton.disableProperty().bind(staInserendoProperty.not().or(isCampoVuotoBinding));

        annullaButton.disableProperty().bind(staInserendoProperty.not());

        cercaButton.disableProperty().bind(isRicercaVuotaBinding);

        //tabella bloccata durante l'inserimento
        prenotazioniTable.disableProperty().bind(staInserendoProperty);

        //campi attivi solo durante l'inserimento
        dataPicker.disableProperty().bind(staInserendoProperty.not());

        oraInizioField.disableProperty().bind(staInserendoProperty.not());

        oraFineField.disableProperty().bind(staInserendoProperty.not());

        aulaCBox.disableProperty().bind(staInserendoProperty.not());

        docenteCBox.disableProperty().bind(staInserendoProperty.not());

        tipoCBox.disableProperty().bind(staInserendoProperty.not());

        attivitaField.disableProperty().bind(staInserendoProperty.not());

        ricorrenteCheck.disableProperty().bind(staInserendoProperty.not());

        //data di termine attiva solo se la prenotazione è settimanale
        dataTerminePicker.disableProperty().bind(staInserendoProperty.not()
                .or(ricorrenteCheck.selectedProperty().not()));

    }

    /**
     * @brief Aggiorna la tabella appena si sceglie un'aula o un docente nei
     * filtri.
     */
    private void configuraFiltri() {

        cercaAulaCBox.valueProperty().addListener((obs, vecchio, nuovo) -> aggiorna());

        cercaDocenteCBox.valueProperty().addListener((obs, vecchio, nuovo) -> aggiorna());

    }

    /**
     * @brief Quando si sceglie un'aula libera, copia aula, data e orario della
     * ricerca nei campi della nuova prenotazione.
     *
     * La copia avviene solo durante l'inserimento.
     */
    private void configuraAuleLibere() {

        auleLibereList.getSelectionModel().selectedItemProperty().addListener((obs, vecchia, nuova) -> {
            if (nuova != null && staInserendoProperty.get()) {
                aulaCBox.setValue(nuova);
                dataPicker.setValue(cercaDataPicker.getValue());
                oraInizioField.setText(cercaOraInizioField.getText());
                oraFineField.setText(cercaOraFineField.getText());
            }
        });

    }

    /**
     * @brief Riceve gli oggetti del model e riempie tabella e menu a tendina.
     *
     * Viene chiamato da MainViewController dopo il caricamento della scheda.
     *
     * @param[in] gestorePrenotazioni gestore delle prenotazioni
     * @param[in] gestoreAule gestore delle aule, da cui si leggono le aule dei
     * menu
     * @param[in] gestoreDocenti gestore dei docenti, da cui si leggono i
     * docenti dei menu
     * @param[in] archivio archivio da salvare dopo ogni modifica
     * @param[in] persistenza oggetto che salva l'archivio su file
     * @pre Va chiamato una volta, subito dopo il caricamento della vista.
     */
    public void inizializza(GestorePrenotazioni gestorePrenotazioni, GestoreAule gestoreAule,
            GestoreDocenti gestoreDocenti, Archivio archivio, PersistenzaArchivio persistenza) {

        this.gestorePrenotazioni = gestorePrenotazioni;
        this.gestoreAule = gestoreAule;
        this.gestoreDocenti = gestoreDocenti;
        this.archivio = archivio;
        this.persistenza = persistenza;

        aggiorna();

    }

    /**
     * @brief Ricarica i menu a tendina di aule e docenti e la tabella,
     * applicando i filtri scelti.
     *
     * MainViewController lo chiama anche ogni volta che si apre la scheda, così
     * compaiono le aule e i docenti appena inseriti nelle altre schede.
     *
     * @see GestorePrenotazioni#filtra
     */
    public void aggiorna() {

        cercaAulaCBox.getItems().setAll(gestoreAule.getAule());
        cercaDocenteCBox.getItems().setAll(gestoreDocenti.getDocenti());
        aulaCBox.getItems().setAll(gestoreAule.getAule());
        docenteCBox.getItems().setAll(gestoreDocenti.getDocenti());
        prenotazioniList.setAll(gestorePrenotazioni.filtra(cercaAulaCBox.getValue(), cercaDocenteCBox.getValue()));

    }

    /**
     * @brief Toglie i filtri per aula e docente e mostra tutte le prenotazioni.
     *
     * @param[in] event evento del pulsante Rimuovi filtri
     */
    @FXML
    private void rimuoviFiltri(ActionEvent event) {

        cercaAulaCBox.setValue(null);

        cercaDocenteCBox.setValue(null);

        aggiorna();

    }

    /**
     * @brief Apre il form vuoto per inserire una nuova prenotazione.
     *
     * @param[in] event evento del pulsante Nuova prenotazione
     */
    @FXML
    private void nuovaPrenotazione(ActionEvent event) {

        prenotazioniTable.getSelectionModel().clearSelection();
        auleLibereList.getSelectionModel().clearSelection();

        svuotaCampi();

        staInserendoProperty.set(true);

    }

    /**
     * @brief Elimina la prenotazione selezionata dopo la conferma dell'utente.
     *
     * Se la prenotazione è singola chiede una conferma. Se fa parte di una
     * serie chiede se eliminare solo questa occorrenza o anche le successive
     * (vedi Avvisi#sceltaSerie e GestorePrenotazioni#eliminaSerieDa).
     *
     * @param[in] event evento del pulsante Elimina
     * @pre Una prenotazione è selezionata nella tabella.
     */
    @FXML
    private void eliminaPrenotazione(ActionEvent event) {

        Prenotazione p = prenotazioniTable.getSelectionModel().getSelectedItem();

        //prenotazione singola
        if (!p.isRicorrente()) {
            if (!Avvisi.conferma("Eliminare la prenotazione selezionata?")) {
                return;
            }
            gestorePrenotazioni.elimina(p);
            salvaArchivio();
            aggiorna();
            return;
        }

        int scelta = Avvisi.sceltaSerie("La prenotazione fa parte di una serie ricorrente.\nCosa vuoi eliminare?");

        //annullato
        if (scelta == 0) {
            return;
        }

        //solo questa occorrenza
        if (scelta == 1) {
            gestorePrenotazioni.elimina(p);
            salvaArchivio();
            aggiorna();
            return;
        }

        //questa e le successive
        int eliminate = gestorePrenotazioni.eliminaSerieDa(p);
        salvaArchivio();
        aggiorna();

        Avvisi.informazione("Eliminate " + eliminate + " prenotazioni della serie.");

    }

    /**
     * @brief Cerca le aule libere nella data e nella fascia oraria indicate.
     *
     * Legge gli orari (formato hh:mm) e mette il risultato nella lista delle
     * aule libere. Se un orario è scritto male mostra un errore.
     *
     * @param[in] event evento del pulsante Cerca
     * @see GestorePrenotazioni#cercaAuleLibere
     */
    @FXML
    private void cercaAuleLibere(ActionEvent event) {

        LocalTime inizio;
        LocalTime fine;

        //gli orari arrivano come testo
        try {
            inizio = LocalTime.parse(cercaOraInizioField.getText().trim());
            fine = LocalTime.parse(cercaOraFineField.getText().trim());
        } catch (DateTimeParseException ex) {
            Avvisi.errore("Gli orari devono essere nel formato hh:mm.");
            return;
        }

        try {

            List<Aula> libere = gestorePrenotazioni.cercaAuleLibere(cercaDataPicker.getValue(), inizio, fine);

            auleLibereList.getItems().setAll(libere);

            testoAuleLibereLbl.setText(libere.size() + " aule libere");

        } catch (GestioneException ex) {
            //ad esempio ora di fine precedente all'ora di inizio
            Avvisi.errore(ex.getMessage());
        }

    }

    /**
     * @brief Salva la prenotazione scritta nel form.
     *
     * Legge gli orari (formato hh:mm, per esempio 09:00). Se la casella
     * Ricorrente è spuntata inserisce una serie settimanale fino alla data di
     * termine, altrimenti una prenotazione singola. Se qualcosa non va mostra
     * un avviso e i campi restano compilati.
     *
     * @param[in] event evento del pulsante Salva
     * @post Se l'inserimento riesce, l'archivio è salvato e il form è chiuso.
     */
    @FXML
    private void salvaPrenotazione(ActionEvent event) {

        LocalTime inizio;
        LocalTime fine;

        //gli orari arrivano come testo
        try {
            inizio = LocalTime.parse(oraInizioField.getText().trim());
            fine = LocalTime.parse(oraFineField.getText().trim());
        } catch (DateTimeParseException ex) {
            Avvisi.errore("Gli orari devono essere nel formato hh:mm, ad esempio 09:00.");
            return;
        }

        try {

            Prenotazione p = new Prenotazione(aulaCBox.getValue(), docenteCBox.getValue(), tipoCBox.getValue(),
                    attivitaField.getText().trim(), dataPicker.getValue(), inizio, fine);

            if (ricorrenteCheck.isSelected()) {
                gestorePrenotazioni.inserisciRicorrente(p, dataTerminePicker.getValue());
            } else {
                gestorePrenotazioni.inserisci(p);
            }

            //si arriva qui solo se l'inserimento è riuscito
            salvaArchivio();

            chiudiInserimento();

            aggiorna();

        } catch (GestioneException ex) {
            //dati non validi o aula/docente già impegnati: i campi restano compilati
            Avvisi.errore(ex.getMessage());
        }

    }

    /**
     * @brief Chiude il form senza salvare.
     *
     * @param[in] event evento del pulsante Annulla
     */
    @FXML
    private void annullaPrenotazione(ActionEvent event) {

        chiudiInserimento();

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
     * @brief Chiude il form e svuota i campi.
     */
    private void chiudiInserimento() {

        staInserendoProperty.set(false);

        svuotaCampi();

    }

    /**
     * @brief Svuota i campi del form.
     */
    private void svuotaCampi() {

        dataPicker.setValue(null);
        oraInizioField.clear();
        oraFineField.clear();
        aulaCBox.setValue(null);
        docenteCBox.setValue(null);
        tipoCBox.setValue(null);
        attivitaField.clear();
        ricorrenteCheck.setSelected(false);
        dataTerminePicker.setValue(null);

    }

}
