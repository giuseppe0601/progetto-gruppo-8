package it.unisa.diem.softeng.gestioneprenotazioni.controller;

import it.unisa.diem.softeng.gestioneprenotazioni.model.Archivio;
import it.unisa.diem.softeng.gestioneprenotazioni.model.Aula;
import it.unisa.diem.softeng.gestioneprenotazioni.model.Docente;
import it.unisa.diem.softeng.gestioneprenotazioni.model.GestorePrenotazioni;
import it.unisa.diem.softeng.gestioneprenotazioni.model.PersistenzaArchivio;
import it.unisa.diem.softeng.gestioneprenotazioni.model.Prenotazione;
import it.unisa.diem.softeng.gestioneprenotazioni.model.TipoAttivita;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.beans.property.BooleanProperty;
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

    /** Lista mostrata nella tabella. */
    private ObservableList<Prenotazione> prenotazioniList;

    /** Gestore delle operazioni sulle prenotazioni. */
    private GestorePrenotazioni gestorePrenotazioni;

    /** Archivio da salvare dopo ogni modifica. */
    private Archivio archivio;

    /** Oggetto che salva l'archivio su file. */
    private PersistenzaArchivio persistenza;

    /** Vero mentre si sta inserendo una nuova prenotazione. */
    private BooleanProperty staInserendoProperty;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {

        prenotazioniList = FXCollections.observableArrayList();

        prenotazioniTable.setItems(prenotazioniList);

        //gestione delle colonne
        dataClm.setCellValueFactory(new PropertyValueFactory("data"));

        orarioClm.setCellValueFactory(new PropertyValueFactory("ora"));

        aulaClm.setCellValueFactory(new PropertyValueFactory("aula"));

        docenteClm.setCellValueFactory(new PropertyValueFactory("docente"));

        attivitaClm.setCellValueFactory(new PropertyValueFactory("attivita"));

        ricorrenzaClm.setCellValueFactory(new PropertyValueFactory("ricorrenza"));

    }

    @FXML
    private void rimuoviFiltri(ActionEvent event) {
    }

    @FXML
    private void nuovaPrenotazione(ActionEvent event) {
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
    private void annullaPrenotazione(ActionEvent event) {
    }

}