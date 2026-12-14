/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gestioneprenotazioni;
 
import it.unisa.diem.softeng.gestioneprenotazioni.exception.ConflittoPrenotazioneException;
import it.unisa.diem.softeng.gestioneprenotazioni.exception.ElementoDuplicatoException;
import it.unisa.diem.softeng.gestioneprenotazioni.model.Archivio;
import it.unisa.diem.softeng.gestioneprenotazioni.model.Archivio;
import it.unisa.diem.softeng.gestioneprenotazioni.model.Aula;
import it.unisa.diem.softeng.gestioneprenotazioni.model.Aula;
import it.unisa.diem.softeng.gestioneprenotazioni.model.Docente;
import it.unisa.diem.softeng.gestioneprenotazioni.model.Docente;
import it.unisa.diem.softeng.gestioneprenotazioni.model.GestoreAule;
import it.unisa.diem.softeng.gestioneprenotazioni.model.GestoreAule;
import it.unisa.diem.softeng.gestioneprenotazioni.model.GestoreDocenti;
import it.unisa.diem.softeng.gestioneprenotazioni.model.GestoreDocenti;
import it.unisa.diem.softeng.gestioneprenotazioni.model.GestorePrenotazioni;
import it.unisa.diem.softeng.gestioneprenotazioni.model.GestorePrenotazioni;
import it.unisa.diem.softeng.gestioneprenotazioni.model.PersistenzaArchivio;
import it.unisa.diem.softeng.gestioneprenotazioni.model.PersistenzaArchivio;
import it.unisa.diem.softeng.gestioneprenotazioni.model.Prenotazione;
import it.unisa.diem.softeng.gestioneprenotazioni.model.Prenotazione;
import it.unisa.diem.softeng.gestioneprenotazioni.model.TipoAttivita;
import it.unisa.diem.softeng.gestioneprenotazioni.model.TipoAttivita;
import it.unisa.diem.softeng.gestioneprenotazioni.storage.ArchivioFile;
import java.io.File;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Iterator;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
 
/**
 * Test di integrazione: model e storage usati insieme,
 * come fa l'applicazione dall'avvio al salvataggio.
 *
 * @author giuseppeguerriero
 */
public class IntegrazioneTest {
 
    // cartella temporanea creata da JUnit e cancellata alla fine di ogni test
    @TempDir
    Path cartella;
 
    // archivio, gestori e persistenza, collegati come nel Main
    private Archivio archivio;
    private GestorePrenotazioni gestorePrenotazioni;
    private GestoreDocenti gestoreDocenti;
    private GestoreAule gestoreAule;
    private PersistenzaArchivio persistenza;
    private String nomeFile;
 
    // dati di esempio
    private Docente rossi;
    private Docente bianchi;
    private Aula magna;
    private Aula laboratorio;
 
    // tra una settimana, così le prenotazioni sono sempre future
    private LocalDate giorno;
 
    public IntegrazioneTest() {
    }
 
    @BeforeEach
    public void setUp() throws Exception {
 
        nomeFile = cartella.resolve("archivio_test.bin").toString();
 
        persistenza = new ArchivioFile(nomeFile);
 
        archivio = new Archivio();
 
        gestorePrenotazioni = new GestorePrenotazioni(archivio);
        gestoreDocenti = new GestoreDocenti(archivio, gestorePrenotazioni);
        gestoreAule = new GestoreAule(archivio, gestorePrenotazioni);
 
        rossi = new Docente("m.rossi@unisa.it", "Rossi", "Mario");
        bianchi = new Docente("l.bianchi@unisa.it", "Bianchi", "Luca");
 
        magna = new Aula("P1", "Aula Magna", "Edificio E", 0, 150);
        laboratorio = new Aula("L2", "Laboratorio", "Edificio F", 1, 30);
 
        gestoreDocenti.aggiungi(rossi);
        gestoreDocenti.aggiungi(bianchi);
 
        gestoreAule.aggiungi(magna);
        gestoreAule.aggiungi(laboratorio);
 
        giorno = LocalDate.now().plusWeeks(1);
    }
 
    /**
     * Test of inserimento, salva e carica: i dati letti dal file sono uguali a quelli inseriti.
     */
    @Test
    public void testSalvataggioECaricamento() throws Exception {
 
        // una prenotazione singola e una serie di tre settimane
        Prenotazione esame = new Prenotazione(magna, rossi, TipoAttivita.ESAME, "Esame di Analisi",
                giorno, LocalTime.of(9, 0), LocalTime.of(11, 0));
        gestorePrenotazioni.inserisci(esame);
 
        Prenotazione primaLezione = new Prenotazione(laboratorio, bianchi, TipoAttivita.LEZIONE, "Programmazione",
                giorno, LocalTime.of(14, 0), LocalTime.of(16, 0));
        List<Prenotazione> serie = gestorePrenotazioni.inserisciRicorrente(primaLezione, giorno.plusWeeks(2));
 
        assertEquals(3, serie.size());
 
        persistenza.salva(archivio);
 
        assertTrue(new File(nomeFile).exists());
 
        Archivio caricato = persistenza.carica();
 
        // stessi docenti, aule e numero di prenotazioni
        assertEquals(2, caricato.getDocenti().size());
        assertTrue(caricato.getDocenti().contains(rossi));
        assertTrue(caricato.getDocenti().contains(bianchi));
 
        assertEquals(2, caricato.getAule().size());
        assertTrue(caricato.getAule().contains(magna));
        assertTrue(caricato.getAule().contains(laboratorio));
 
        assertEquals(4, caricato.getPrenotazioni().size());
 
        // la prenotazione singola ha gli stessi dati
        Prenotazione esameCaricato = trova(caricato.getPrenotazioni(), "Esame di Analisi", giorno);
 
        assertNotNull(esameCaricato);
        assertEquals(magna, esameCaricato.getAula());
        assertEquals(rossi, esameCaricato.getDocente());
        assertEquals(TipoAttivita.ESAME, esameCaricato.getTipo());
        assertEquals(LocalTime.of(9, 0), esameCaricato.getOraInizio());
        assertEquals(LocalTime.of(11, 0), esameCaricato.getOraFine());
        assertFalse(esameCaricato.isRicorrente());
 
        // le tre occorrenze della serie hanno lo stesso idSerie e la stessa data di termine
        for (int i = 0; i < 3; i++) {
            Prenotazione occorrenza = trova(caricato.getPrenotazioni(), "Programmazione", giorno.plusWeeks(i));
 
            assertNotNull(occorrenza);
            assertEquals(serie.get(0).getIdSerie(), occorrenza.getIdSerie());
            assertEquals(giorno.plusWeeks(2), occorrenza.getDataTermine());
        }
 
        // dopo il caricamento la prenotazione punta allo stesso oggetto Docente dell'elenco
        Docente rossiCaricato = caricato.getDocenti().get(caricato.getDocenti().indexOf(rossi));
        assertSame(rossiCaricato, esameCaricato.getDocente());
    }
 
    /**
     * Test of inserisci, inserisciRicorrente e cercaAuleLibere quando le prenotazioni si sovrappongono.
     */
    @Test
    public void testConflittiTraPrenotazioni() throws Exception {
 
        Prenotazione esame = new Prenotazione(magna, rossi, TipoAttivita.ESAME, "Esame di Analisi",
                giorno, LocalTime.of(9, 0), LocalTime.of(11, 0));
        gestorePrenotazioni.inserisci(esame);
 
        // stessa aula, orario sovrapposto
        Prenotazione stessaAula = new Prenotazione(magna, bianchi, TipoAttivita.LEZIONE, "Fisica",
                giorno, LocalTime.of(10, 0), LocalTime.of(12, 0));
        assertThrows(ConflittoPrenotazioneException.class, () -> gestorePrenotazioni.inserisci(stessaAula));
 
        // stesso docente in un'altra aula, orario sovrapposto
        Prenotazione stessoDocente = new Prenotazione(laboratorio, rossi, TipoAttivita.SEMINARIO, "Seminario",
                giorno, LocalTime.of(10, 0), LocalTime.of(12, 0));
        assertThrows(ConflittoPrenotazioneException.class, () -> gestorePrenotazioni.inserisci(stessoDocente));
 
        // orario adiacente: nessun conflitto
        Prenotazione subitoDopo = new Prenotazione(magna, bianchi, TipoAttivita.LEZIONE, "Fisica",
                giorno, LocalTime.of(11, 0), LocalTime.of(13, 0));
        gestorePrenotazioni.inserisci(subitoDopo);
 
        assertEquals(2, gestorePrenotazioni.getPrenotazioni().size());
 
        // la seconda occorrenza della serie si sovrappone all'esame: non viene inserita nessuna occorrenza
        Prenotazione serieInConflitto = new Prenotazione(magna, bianchi, TipoAttivita.LEZIONE, "Chimica",
                giorno.minusWeeks(1), LocalTime.of(9, 30), LocalTime.of(10, 30));
        assertThrows(ConflittoPrenotazioneException.class,
                () -> gestorePrenotazioni.inserisciRicorrente(serieInConflitto, giorno));
 
        assertEquals(2, gestorePrenotazioni.getPrenotazioni().size());
 
        // dalle 9 alle 11 l'Aula Magna è occupata, il laboratorio no
        List<Aula> libere = gestorePrenotazioni.cercaAuleLibere(giorno, LocalTime.of(9, 0), LocalTime.of(11, 0));
 
        assertFalse(libere.contains(magna));
        assertTrue(libere.contains(laboratorio));
 
        // un docente con la stessa e-mail non si può aggiungere
        assertThrows(ElementoDuplicatoException.class,
                () -> gestoreDocenti.aggiungi(new Docente("m.rossi@unisa.it", "Rossini", "Marco")));
    }
 
    /**
     * Test of eliminaSerieDa, elimina del docente ed elimina dell'aula, poi salva e carica.
     */
    @Test
    public void testEliminazioniESalvataggio() throws Exception {
 
        Prenotazione esame = new Prenotazione(magna, rossi, TipoAttivita.ESAME, "Esame di Analisi",
                giorno, LocalTime.of(9, 0), LocalTime.of(11, 0));
        gestorePrenotazioni.inserisci(esame);
 
        Prenotazione ricevimento = new Prenotazione(laboratorio, rossi, TipoAttivita.LEZIONE, "Ricevimento",
                giorno.plusDays(1), LocalTime.of(9, 0), LocalTime.of(11, 0));
        gestorePrenotazioni.inserisci(ricevimento);
 
        Prenotazione primaLezione = new Prenotazione(laboratorio, bianchi, TipoAttivita.LEZIONE, "Programmazione",
                giorno, LocalTime.of(14, 0), LocalTime.of(16, 0));
        List<Prenotazione> serie = gestorePrenotazioni.inserisciRicorrente(primaLezione, giorno.plusWeeks(2));
 
        assertEquals(5, gestorePrenotazioni.getPrenotazioni().size());
 
        // dalla seconda occorrenza in poi: restano la prima occorrenza e le due di Rossi
        assertEquals(2, gestorePrenotazioni.eliminaSerieDa(serie.get(1)));
        assertEquals(3, gestorePrenotazioni.getPrenotazioni().size());
 
        // eliminando Rossi spariscono anche le sue due prenotazioni future
        assertEquals(2, gestoreDocenti.contaPrenotazioniFuture(rossi));
        assertEquals(2, gestoreDocenti.elimina(rossi));
        assertEquals(1, gestorePrenotazioni.getPrenotazioni().size());
 
        // eliminando il laboratorio sparisce l'ultima occorrenza della serie
        assertEquals(1, gestoreAule.elimina(laboratorio));
        assertTrue(gestorePrenotazioni.getPrenotazioni().isEmpty());
 
        persistenza.salva(archivio);
 
        Archivio caricato = persistenza.carica();
 
        // nel file ci sono solo i dati rimasti
        assertEquals(1, caricato.getDocenti().size());
        assertTrue(caricato.getDocenti().contains(bianchi));
        assertFalse(caricato.getDocenti().contains(rossi));
 
        assertEquals(1, caricato.getAule().size());
        assertTrue(caricato.getAule().contains(magna));
 
        assertTrue(caricato.getPrenotazioni().isEmpty());
    }
 
    /**
     * Test of carica seguito da nuovi inserimenti: i gestori lavorano sui dati letti dal file.
     */
    @Test
    public void testInserimentiDopoCaricamento() throws Exception {
 
        Prenotazione primaLezione = new Prenotazione(laboratorio, bianchi, TipoAttivita.LEZIONE, "Programmazione",
                giorno, LocalTime.of(14, 0), LocalTime.of(16, 0));
        List<Prenotazione> serie = gestorePrenotazioni.inserisciRicorrente(primaLezione, giorno.plusWeeks(1));
 
        persistenza.salva(archivio);
 
        // nuovi gestori sull'archivio caricato, come al riavvio dell'applicazione
        Archivio caricato = persistenza.carica();
        GestorePrenotazioni nuovoGestore = new GestorePrenotazioni(caricato);
 
        // la serie letta dal file occupa ancora il laboratorio
        Prenotazione inConflitto = new Prenotazione(laboratorio, rossi, TipoAttivita.SEMINARIO, "Seminario",
                giorno.plusWeeks(1), LocalTime.of(15, 0), LocalTime.of(17, 0));
        assertThrows(ConflittoPrenotazioneException.class, () -> nuovoGestore.inserisci(inConflitto));
 
        // una nuova serie riceve l'idSerie successivo a quello salvato
        Aula magnaCaricata = caricato.getAule().get(caricato.getAule().indexOf(magna));
        Docente rossiCaricato = caricato.getDocenti().get(caricato.getDocenti().indexOf(rossi));
 
        Prenotazione nuovaSerie = new Prenotazione(magnaCaricata, rossiCaricato, TipoAttivita.LEZIONE, "Analisi",
                giorno, LocalTime.of(9, 0), LocalTime.of(11, 0));
        List<Prenotazione> inserite = nuovoGestore.inserisciRicorrente(nuovaSerie, giorno.plusWeeks(1));
 
        assertEquals(serie.get(0).getIdSerie() + 1, inserite.get(0).getIdSerie());
        assertEquals(4, caricato.getPrenotazioni().size());
    }
 
    /**
     * Test of carica quando il file non esiste ancora (primo avvio).
     */
    @Test
    public void testCaricaSenzaFile() throws Exception {
 
        PersistenzaArchivio senzaFile = new ArchivioFile(cartella.resolve("inesistente.bin").toString());
 
        Archivio vuoto = senzaFile.carica();
 
        assertNotNull(vuoto);
        assertTrue(vuoto.getDocenti().isEmpty());
        assertTrue(vuoto.getAule().isEmpty());
        assertTrue(vuoto.getPrenotazioni().isEmpty());
    }
 
    // cerca una prenotazione per denominazione e data, null se non c'è
    private Prenotazione trova(List<Prenotazione> prenotazioni, String denominazione, LocalDate data) {
 
        Iterator<Prenotazione> i = prenotazioni.iterator();
 
        while (i.hasNext()) {
            Prenotazione p = i.next();
            if (p.getDenominazione().equals(denominazione) && p.getData().equals(data)) {
                return p;
            }
        }
        return null;
    }
}
 