package it.unisa.diem.softeng.gestioneprenotazioni.controller;

import it.unisa.diem.softeng.gestioneprenotazioni.exception.DatiNonValidiException;
import it.unisa.diem.softeng.gestioneprenotazioni.exception.GestioneException;
import it.unisa.diem.softeng.gestioneprenotazioni.exception.PersistenzaException;
import it.unisa.diem.softeng.gestioneprenotazioni.model.Archivio;
import it.unisa.diem.softeng.gestioneprenotazioni.model.Aula;
import it.unisa.diem.softeng.gestioneprenotazioni.model.Docente;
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
import javafx.event.Event;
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
 * FXML Controller class
 *
 * @author salvatore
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

    // lista mostrata nella tabella
    private ObservableList<Prenotazione> prenotazioniList;

    // oggetti del model
    private GestorePrenotazioni gestorePrenotazioni;
    private Archivio archivio;
    private PersistenzaArchivio persistenza;

    // vero mentre si sta inserendo una nuova prenotazione
    private BooleanProperty staInserendoProperty;

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        prenotazioniList = FXCollections.observableArrayList();

        prenotazioniTable.setItems(prenotazioniList);

        //gestione delle colonne
        dataClm.setCellValueFactory(new PropertyValueFactory("data"));

        orarioClm.setCellValueFactory(new PropertyValueFactory("orario"));

        aulaClm.setCellValueFactory(new PropertyValueFactory("aula"));

        docenteClm.setCellValueFactory(new PropertyValueFactory("docente"));

        attivitaClm.setCellValueFactory(new PropertyValueFactory("tipo"));

        ricorrenzaClm.setCellValueFactory(new PropertyValueFactory("dataTermine"));

        //valori fissi del tipo di attività
        tipoCBox.getItems().setAll(TipoAttivita.values());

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
        dataTerminePicker.disableProperty().bind(staInserendoProperty.not().or(ricorrenteCheck.selectedProperty().not()));

        //filtri: la tabella si aggiorna appena si sceglie un'aula o un docente
        cercaAulaCBox.valueProperty().addListener((obs, vecchio, nuovo) -> aggiorna());

        cercaDocenteCBox.valueProperty().addListener((obs, vecchio, nuovo) -> aggiorna());

        //scegliendo un'aula libera, la si imposta nei campi della prenotazione
        auleLibereList.getSelectionModel().selectedItemProperty().addListener((obs, vecchia, nuova) -> {
            if (nuova != null && staInserendoProperty.get()) {
                aulaCBox.setValue(nuova);
                dataPicker.setValue(cercaDataPicker.valueProperty().getValue());
                oraInizioField.setText(cercaOraInizioField.textProperty().getValue());
                oraFineField.setText(cercaOraFineField.textProperty().getValue());
            }
        });
      
    }

    // Riceve gli oggetti del model da MainViewController
    public void inizializza(GestorePrenotazioni gestorePrenotazioni, Archivio archivio, PersistenzaArchivio persistenza) {

        this.gestorePrenotazioni = gestorePrenotazioni;
        this.archivio = archivio;
        this.persistenza = persistenza;

        aggiorna();

    }

    // Ricarica la tabella applicando i filtri scelti
    public void aggiorna() {

        cercaAulaCBox.getItems().setAll(archivio.getAule());
        cercaDocenteCBox.getItems().setAll(archivio.getDocenti());
        aulaCBox.getItems().setAll(archivio.getAule());
        docenteCBox.getItems().setAll(archivio.getDocenti());
        prenotazioniList.setAll(gestorePrenotazioni.filtra(cercaAulaCBox.getValue(), cercaDocenteCBox.getValue()));

    }

    @FXML
    private void rimuoviFiltri(ActionEvent event) {

        cercaAulaCBox.setValue(null);

        cercaDocenteCBox.setValue(null);

        aggiorna();

    }

    @FXML
    private void nuovaPrenotazione(ActionEvent event) {

        prenotazioniTable.getSelectionModel().clearSelection();
        auleLibereList.getSelectionModel().clearSelection();

        svuotaCampi();

        staInserendoProperty.set(true);

    }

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

        //prenotazione di una serie: si eliminano questa e le successive
        if (!Avvisi.conferma("La prenotazione fa parte di una serie ricorrente.\nEliminare questa e le successive?")) {
            return;
        }

        gestorePrenotazioni.eliminaSerieDa(p);

        salvaArchivio();

        aggiorna();

    }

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
                try {
                gestorePrenotazioni.inserisciRicorrente(p, dataTerminePicker.getValue());}
                catch (DatiNonValidiException ex) {
                
                    Avvisi.errore("La data di termine della serie ricorrente dev'essere uguale o successiva alla data di inizio");
                
                }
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

    @FXML
    private void annullaPrenotazione(ActionEvent event) {

        chiudiInserimento();

    }

    private void salvaArchivio() {

        try {
            persistenza.salva(archivio);
        } catch (PersistenzaException ex) {
            Avvisi.errore("Salvataggio non riuscito: " + ex.getMessage());
        }

    }

    private void chiudiInserimento() {

        staInserendoProperty.set(false);

        svuotaCampi();

    }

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
