package it.unisa.diem.softeng.gestioneprenotazioni.storage;

import it.unisa.diem.softeng.gestioneprenotazioni.model.Archivio;
import it.unisa.diem.softeng.gestioneprenotazioni.model.Aula;
import it.unisa.diem.softeng.gestioneprenotazioni.model.Docente;
import it.unisa.diem.softeng.gestioneprenotazioni.model.GestoreAule;
import it.unisa.diem.softeng.gestioneprenotazioni.model.GestoreDocenti;
import it.unisa.diem.softeng.gestioneprenotazioni.model.GestorePrenotazioni;
import it.unisa.diem.softeng.gestioneprenotazioni.model.Prenotazione;
import it.unisa.diem.softeng.gestioneprenotazioni.model.TipoAttivita;
import java.io.File;
import java.time.LocalDate;
import java.time.LocalTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Test della classe ArchivioFile.
 *
 * @author giuseppeguerriero
 */
public class ArchivioFileTest {

    // cartella temporanea, cancellata da JUnit alla fine di ogni test
    @TempDir
    File cartella;

    // file su cui salvare e oggetto che lo gestisce
    private String nomeFile;
    private ArchivioFile persistenza;

    // archivio con alcuni dati di esempio
    private Archivio archivio;
    private Docente docente;
    private Aula aula;
    private Prenotazione prenotazione;

    public ArchivioFileTest() {
    }

    @BeforeEach
    public void setUp() throws Exception {

        nomeFile = new File(cartella, "archivio.bin").getPath();

        persistenza = new ArchivioFile(nomeFile);

        // archivio riempito passando dai gestori, come fa l'applicazione
        archivio = new Archivio();

        GestorePrenotazioni gestorePrenotazioni = new GestorePrenotazioni(archivio);
        GestoreDocenti gestoreDocenti = new GestoreDocenti(archivio, gestorePrenotazioni);
        GestoreAule gestoreAule = new GestoreAule(archivio, gestorePrenotazioni);

        docente = new Docente("m.rossi@unisa.it", "Rossi", "Mario");
        aula = new Aula("P1", "Aula Magna", "Edificio E", 0, 150);

        gestoreDocenti.aggiungi(docente);
        gestoreAule.aggiungi(aula);

        prenotazione = new Prenotazione(aula, docente, TipoAttivita.LEZIONE, "Analisi 1",
                LocalDate.now().plusDays(7), LocalTime.of(9, 0), LocalTime.of(11, 0));

        gestorePrenotazioni.inserisci(prenotazione);
    }

    /**
     * Test of salva method, of class ArchivioFile.
     */
    @Test
    public void testSalva() throws Exception {

        // prima del salvataggio il file non esiste
        File file = new File(nomeFile);
        assertFalse(file.exists());

        persistenza.salva(archivio);

        // dopo il salvataggio il file esiste e non è vuoto
        assertTrue(file.exists());
        assertTrue(file.length() > 0);
    }

    /**
     * Test of carica method, of class ArchivioFile.
     */
    @Test
    public void testCarica() throws Exception {

        persistenza.salva(archivio);

        Archivio caricato = persistenza.carica();

        // stesso numero di elementi
        assertEquals(1, caricato.getDocenti().size());
        assertEquals(1, caricato.getAule().size());
        assertEquals(1, caricato.getPrenotazioni().size());

        // stessi docente e aula (equals confronta email e codice)
        assertEquals(docente, caricato.getDocenti().get(0));
        assertEquals(aula, caricato.getAule().get(0));

        // i dati della prenotazione sono rimasti uguali
        Prenotazione p = caricato.getPrenotazioni().get(0);
        assertEquals(prenotazione.getData(), p.getData());
        assertEquals(prenotazione.getOraInizio(), p.getOraInizio());
        assertEquals(prenotazione.getOraFine(), p.getOraFine());
        assertEquals("Analisi 1", p.getDenominazione());
        assertEquals(TipoAttivita.LEZIONE, p.getTipo());
        assertEquals(docente, p.getDocente());
        assertEquals(aula, p.getAula());
    }

    /**
     * Test di carica dopo il salvataggio di un archivio vuoto.
     */
    @Test
    public void testCaricaArchivioVuoto() throws Exception {

        persistenza.salva(new Archivio());

        Archivio caricato = persistenza.carica();

        assertTrue(caricato.getDocenti().isEmpty());
        assertTrue(caricato.getAule().isEmpty());
        assertTrue(caricato.getPrenotazioni().isEmpty());
    }

}