package it.unisa.diem.softeng.gestioneprenotazioni.model;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Classe di test unitario per la classe Archivio.
 *
 * Verifica la corretta inizializzazione delle collezioni interne e il
 * funzionamento delle operazioni di accesso, inserimento, ordinamento e
 * rimozione di docenti, aule e prenotazioni. Essendo nello stesso package
 * di Archivio, testa direttamente anche i metodi package-private.
 *
 * @author Lorenzo Cerciello
 */
public class ArchivioTest {

    Archivio archivio;
    Docente docente1;
    Docente docente2;
    Aula aula1;
    Aula aula2;
    Prenotazione prenotazione1;
    Prenotazione prenotazione2;

    public ArchivioTest() {
    }

    /**
     * @brief Inizializza la fixture prima di ogni caso di test.
     */
    @BeforeEach
    public void setUp() throws Exception {
        archivio = new Archivio();

        docente1 = new Docente("a.bianchi@unisa.it", "Bianchi", "Anna");
        docente2 = new Docente("m.rossi@unisa.it", "Rossi", "Mario");

        aula1 = new Aula("A1", "Aula Magna", "Edificio F", 0, 150);
        aula2 = new Aula("B2", "Laboratorio 2", "Edificio E", 1, 60);

        prenotazione1 = new Prenotazione(
                aula1,
                docente1,
                TipoAttivita.LEZIONE,
                "Ingegneria del Software",
                LocalDate.of(2026, 5, 10),
                LocalTime.of(9, 0),
                LocalTime.of(11, 0)
        );

        prenotazione2 = new Prenotazione(
                aula2,
                docente2,
                TipoAttivita.ESAME,
                "Appello Programmazione",
                LocalDate.of(2026, 5, 12),
                LocalTime.of(14, 0),
                LocalTime.of(16, 0)
        );
    }

    /**
     * @brief Verifica che il costruttore inizializzi un archivio vuoto ma valido.
     */
    @Test
    public void testCostruttoreEGetterIniziali() {
        assertNotNull(archivio.getDocenti());
        assertNotNull(archivio.getAule());
        assertNotNull(archivio.getPrenotazioni());

        assertTrue(archivio.getDocenti().isEmpty());
        assertTrue(archivio.getAule().isEmpty());
        assertTrue(archivio.getPrenotazioni().isEmpty());
    }

    /**
     * @brief Test del metodo aggiungiDocente della classe Archivio.
     *
     * Inserisce i docenti in ordine inverso e verifica che la lista
     * venga mantenuta ordinata alfabeticamente.
     */
    @Test
    public void testAggiungiDocente() {
        archivio.aggiungiDocente(docente2); // Rossi
        archivio.aggiungiDocente(docente1); // Bianchi

        List<Docente> docenti = archivio.getDocenti();
        assertEquals(2, docenti.size());
        assertEquals(docente1, docenti.get(0));
        assertEquals(docente2, docenti.get(1));
    }

    /**
     * @brief Test del metodo riordinaDocenti della classe Archivio.
     *
     * Modifica il cognome di un docente già inserito rompendo l'ordine
     * e verifica che riordinaDocenti ripristini l'ordinamento alfabetico.
     */
    @Test
    public void testRiordinaDocenti() throws Exception {
        archivio.aggiungiDocente(docente1); // Bianchi
        archivio.aggiungiDocente(docente2); // Rossi

        docente1.aggiornaDati("a.zanchi@unisa.it", "Zanchi", "Anna");
        archivio.riordinaDocenti();

        List<Docente> docenti = archivio.getDocenti();
        assertEquals(docente2, docenti.get(0)); // Rossi ora precede Zanchi
        assertEquals(docente1, docenti.get(1));
    }

    /**
     * @brief Test del metodo rimuoviDocente della classe Archivio.
     *
     * Verifica sia la rimozione di un docente presente sia il comportamento
     * innocuo quando si tenta di rimuovere un docente non presente.
     */
    @Test
    public void testRimuoviDocente() {
        archivio.aggiungiDocente(docente1);

        archivio.rimuoviDocente(docente2);
        assertEquals(1, archivio.getDocenti().size());

        archivio.rimuoviDocente(docente1);
        assertTrue(archivio.getDocenti().isEmpty());
    }

    /**
     * @brief Test del metodo aggiungiAula della classe Archivio.
     */
    @Test
    public void testAggiungiAula() {
        archivio.aggiungiAula(aula1);
        archivio.aggiungiAula(aula2);

        List<Aula> aule = archivio.getAule();
        assertEquals(2, aule.size());
        assertTrue(aule.contains(aula1));
        assertTrue(aule.contains(aula2));
    }

    /**
     * @brief Test del metodo rimuoviAula della classe Archivio.
     *
     * Verifica sia la rimozione di un'aula presente sia il tentativo
     * di rimozione di un'aula non presente.
     */
    @Test
    public void testRimuoviAula() {
        archivio.aggiungiAula(aula1);

        archivio.rimuoviAula(aula2);
        assertEquals(1, archivio.getAule().size());

        archivio.rimuoviAula(aula1);
        assertTrue(archivio.getAule().isEmpty());
    }

    /**
     * @brief Test del metodo aggiungiPrenotazione della classe Archivio.
     *
     * Inserisce le prenotazioni in ordine cronologico inverso e verifica
     * che la lista venga mantenuta ordinata.
     */
    @Test
    public void testAggiungiPrenotazione() {
        archivio.aggiungiPrenotazione(prenotazione2); // 12 maggio
        archivio.aggiungiPrenotazione(prenotazione1); // 10 maggio

        List<Prenotazione> prenotazioni = archivio.getPrenotazioni();
        assertEquals(2, prenotazioni.size());
        assertEquals(prenotazione1, prenotazioni.get(0));
        assertEquals(prenotazione2, prenotazioni.get(1));
    }

    /**
     * @brief Test del metodo rimuoviPrenotazione della classe Archivio.
     *
     * Verifica sia la rimozione di una prenotazione presente sia il tentativo
     * di rimozione di una prenotazione non presente.
     */
    @Test
    public void testRimuoviPrenotazione() {
        archivio.aggiungiPrenotazione(prenotazione1);

        archivio.rimuoviPrenotazione(prenotazione2);
        assertEquals(1, archivio.getPrenotazioni().size());

        archivio.rimuoviPrenotazione(prenotazione1);
        assertTrue(archivio.getPrenotazioni().isEmpty());
    }
}