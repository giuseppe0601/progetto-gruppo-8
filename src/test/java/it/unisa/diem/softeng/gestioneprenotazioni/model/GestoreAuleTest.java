/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gestioneprenotazioni.model;

import it.unisa.diem.softeng.gestioneprenotazioni.exception.DatiNonValidiException;
import it.unisa.diem.softeng.gestioneprenotazioni.exception.ElementoDuplicatoException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 *
 * @author giuseppeguerriero
 */
public class GestoreAuleTest {

    // archivio e gestori, ricreati vuoti prima di ogni test
    private Archivio archivio;
    private GestorePrenotazioni gestorePrenotazioni;
    private GestoreAule gestore;

    // aule di esempio
    private Aula magna;
    private Aula laboratorio;
    private Aula piccola;

    // docente usato per le prenotazioni
    private Docente docente;

    public GestoreAuleTest() {
    }

    @BeforeEach
    public void setUp() throws Exception {

        archivio = new Archivio();

        gestorePrenotazioni = new GestorePrenotazioni(archivio);

        gestore = new GestoreAule(archivio, gestorePrenotazioni);

        magna = new Aula("P1", "Aula Magna", "Edificio E", 0, 150);
        laboratorio = new Aula("L2", "Laboratorio Reti", "Edificio F", 1, 40);
        piccola = new Aula("P3", "Aula Piccola", "Edificio E", 2, 30);

        gestore.aggiungi(magna);
        gestore.aggiungi(laboratorio);
        gestore.aggiungi(piccola);

        docente = new Docente("m.rossi@unisa.it", "Rossi", "Mario");
    }

    /**
     * Test of getAule method, of class GestoreAule.
     */
    @Test
    public void testGetAule() {

        List<Aula> aule = gestore.getAule();

        assertEquals(3, aule.size());
        assertTrue(aule.contains(magna));
        assertTrue(aule.contains(laboratorio));
        assertTrue(aule.contains(piccola));
    }

        /**
     * Test of cerca method, of class GestoreAule.
     */
    @Test
    public void testCerca() {

        // tutti i criteri vuoti: restituisce tutte le aule
        assertEquals(3, gestore.cerca("", "", 0).size());

        // solo nome, senza distinguere maiuscole e minuscole
        List<Aula> trovate = gestore.cerca("aula", "", 0);
        assertEquals(2, trovate.size());
        assertTrue(trovate.contains(magna));
        assertTrue(trovate.contains(piccola));

        // solo codice
        trovate = gestore.cerca("", "l2", 0);
        assertEquals(1, trovate.size());
        assertTrue(trovate.contains(laboratorio));

        // solo capienza: un'aula con capienza uguale al minimo è inclusa
        trovate = gestore.cerca("", "", 40);
        assertEquals(2, trovate.size());
        assertTrue(trovate.contains(magna));
        assertTrue(trovate.contains(laboratorio));

        // nome e capienza insieme: devono valere entrambi
        trovate = gestore.cerca("aula", "", 100);
        assertEquals(1, trovate.size());
        assertTrue(trovate.contains(magna));

        // codice e nome insieme: P3 è "Aula Piccola", non "Magna"
        assertTrue(gestore.cerca("magna", "p3", 0).isEmpty());

        // tutti e tre i criteri insieme
        trovate = gestore.cerca("piccola", "p", 30);
        assertEquals(1, trovate.size());
        assertTrue(trovate.contains(piccola));

        // nessuna aula corrisponde
        assertTrue(gestore.cerca("palestra", "", 0).isEmpty());
        assertTrue(gestore.cerca("", "", 500).isEmpty());
    }

    /**
     * Test of aggiungi method, of class GestoreAule.
     */
    @Test
    public void testAggiungi() throws Exception {

        // caso valido: l'aula viene aggiunta all'archivio
        Aula nuova = new Aula("T4", "Aula Tesi", "Edificio D", 3, 20);
        gestore.aggiungi(nuova);

        assertEquals(4, gestore.getAule().size());
        assertTrue(gestore.getAule().contains(nuova));

        // codice già usato, anche scritto in minuscolo: eccezione
        Aula duplicata = new Aula("p1", "Altra aula", "Edificio F", 1, 50);
        assertThrows(ElementoDuplicatoException.class, () -> gestore.aggiungi(duplicata));

        // l'archivio non è cambiato
        assertEquals(4, gestore.getAule().size());
    }

    /**
     * Test of modifica method, of class GestoreAule.
     */
    @Test
    public void testModifica() throws Exception {

        // caso valido: cambiano tutti i dati
        gestore.modifica(piccola, "P4", "Aula Studio", "Edificio D", 1, 35);

        assertEquals("P4", piccola.getCodice());
        assertEquals("Aula Studio", piccola.getNome());
        assertEquals("Edificio D", piccola.getEdificio());
        assertEquals(1, piccola.getPiano());
        assertEquals(35, piccola.getCapienza());

        // stesso codice dell'aula modificata (anche in minuscolo): è permesso
        gestore.modifica(magna, "p1", "Aula Magna Nuova", "Edificio E", 0, 200);
        assertEquals("Aula Magna Nuova", magna.getNome());
        assertEquals(200, magna.getCapienza());

        // codice usato da un'altra aula: eccezione e aula non modificata
        assertThrows(ElementoDuplicatoException.class,
                () -> gestore.modifica(laboratorio, "P4", "Laboratorio", "Edificio F", 1, 40));
        assertEquals("L2", laboratorio.getCodice());

        // capienza non valida: eccezione e aula non modificata
        assertThrows(DatiNonValidiException.class,
                () -> gestore.modifica(laboratorio, "L2", "Laboratorio", "Edificio F", 1, 0));
        assertEquals(40, laboratorio.getCapienza());
    }

    /**
     * Test of contaPrenotazioniFuture method, of class GestoreAule.
     */
    @Test
    public void testContaPrenotazioniFuture() throws Exception {

        LocalDate oggi = LocalDate.now();

        // aula magna: due prenotazioni future e una passata
        gestorePrenotazioni.inserisci(new Prenotazione(magna, docente, TipoAttivita.LEZIONE, "Analisi 1",
                oggi.plusDays(7), LocalTime.of(9, 0), LocalTime.of(11, 0)));
        gestorePrenotazioni.inserisci(new Prenotazione(magna, docente, TipoAttivita.ESAME, "Esame Analisi",
                oggi.plusDays(14), LocalTime.of(9, 0), LocalTime.of(11, 0)));
        gestorePrenotazioni.inserisci(new Prenotazione(magna, docente, TipoAttivita.LEZIONE, "Analisi 1",
                oggi.minusDays(7), LocalTime.of(9, 0), LocalTime.of(11, 0)));

        // la prenotazione passata non viene contata
        assertEquals(2, gestore.contaPrenotazioniFuture(magna));

        // aula senza prenotazioni
        assertEquals(0, gestore.contaPrenotazioniFuture(piccola));
    }

    /**
     * Test of elimina method, of class GestoreAule.
     */
    @Test
    public void testElimina() throws Exception {

        LocalDate oggi = LocalDate.now();

        // aula magna: due prenotazioni future e una passata
        gestorePrenotazioni.inserisci(new Prenotazione(magna, docente, TipoAttivita.LEZIONE, "Analisi 1",
                oggi.plusDays(7), LocalTime.of(9, 0), LocalTime.of(11, 0)));
        gestorePrenotazioni.inserisci(new Prenotazione(magna, docente, TipoAttivita.ESAME, "Esame Analisi",
                oggi.plusDays(14), LocalTime.of(9, 0), LocalTime.of(11, 0)));
        gestorePrenotazioni.inserisci(new Prenotazione(magna, docente, TipoAttivita.LEZIONE, "Analisi 1",
                oggi.minusDays(7), LocalTime.of(9, 0), LocalTime.of(11, 0)));

        // laboratorio: una prenotazione futura, non deve essere toccata
        gestorePrenotazioni.inserisci(new Prenotazione(laboratorio, docente, TipoAttivita.LEZIONE, "Reti",
                oggi.plusDays(7), LocalTime.of(14, 0), LocalTime.of(16, 0)));

        // elimina restituisce il numero di prenotazioni future eliminate
        assertEquals(2, gestore.elimina(magna));

        // l'aula non è più nell'archivio
        assertEquals(2, gestore.getAule().size());
        assertFalse(gestore.getAule().contains(magna));

        // restano la prenotazione passata dell'aula magna e quella del laboratorio
        assertEquals(2, gestorePrenotazioni.getPrenotazioni().size());
        assertEquals(0, gestore.contaPrenotazioniFuture(magna));
        assertEquals(1, gestore.contaPrenotazioniFuture(laboratorio));
    }

}