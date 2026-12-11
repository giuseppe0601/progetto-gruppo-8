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
public class GestoreDocentiTest {

    // archivio e gestori, ricreati vuoti prima di ogni test
    private Archivio archivio;
    private GestorePrenotazioni gestorePrenotazioni;
    private GestoreDocenti gestore;

    // docenti di esempio
    private Docente rossi;
    private Docente bianchi;
    private Docente verdi;

    // aula usata per le prenotazioni
    private Aula aula;

    public GestoreDocentiTest() {
    }

    @BeforeEach
    public void setUp() throws Exception {

        archivio = new Archivio();

        gestorePrenotazioni = new GestorePrenotazioni(archivio);

        gestore = new GestoreDocenti(archivio, gestorePrenotazioni);

        rossi = new Docente("m.rossi@unisa.it", "Rossi", "Mario");
        bianchi = new Docente("l.bianchi@unisa.it", "Bianchi", "Luca");
        verdi = new Docente("a.verdi@unisa.it", "Verdi", "Anna");

        // inseriti apposta non in ordine alfabetico
        gestore.aggiungi(rossi);
        gestore.aggiungi(verdi);
        gestore.aggiungi(bianchi);

        aula = new Aula("P1", "Aula Magna", "Edificio E", 0, 150);
    }

    /**
     * Test of getDocenti method, of class GestoreDocenti.
     */
    @Test
    public void testGetDocenti() {

        List<Docente> docenti = gestore.getDocenti();

        assertEquals(3, docenti.size());

        // la lista è ordinata per cognome
        assertEquals(bianchi, docenti.get(0));
        assertEquals(rossi, docenti.get(1));
        assertEquals(verdi, docenti.get(2));
    }

    /**
     * Test of cerca method, of class GestoreDocenti.
     */
    @Test
    public void testCerca() {

        // ricerca per cognome, senza distinguere maiuscole e minuscole
        List<Docente> trovati = gestore.cerca("ROSS");
        assertEquals(1, trovati.size());
        assertTrue(trovati.contains(rossi));

        // ricerca per e-mail
        trovati = gestore.cerca("l.bianchi@");
        assertEquals(1, trovati.size());
        assertTrue(trovati.contains(bianchi));

        // testo presente in tutte le e-mail
        assertEquals(3, gestore.cerca("unisa").size());

        // il nome non viene usato nella ricerca
        assertTrue(gestore.cerca("Anna").isEmpty());

        // nessun docente corrisponde
        assertTrue(gestore.cerca("esposito").isEmpty());
    }

    /**
     * Test of aggiungi method, of class GestoreDocenti.
     */
    @Test
    public void testAggiungi() throws Exception {

        // caso valido: il docente viene aggiunto al posto giusto in ordine
        Docente neri = new Docente("g.neri@unisa.it", "Neri", "Giulia");
        gestore.aggiungi(neri);

        List<Docente> docenti = gestore.getDocenti();
        assertEquals(4, docenti.size());
        assertEquals(neri, docenti.get(1));

        // e-mail già usata, anche con nome e cognome diversi: eccezione
        Docente duplicato = new Docente("m.rossi@unisa.it", "Russo", "Marco");
        assertThrows(ElementoDuplicatoException.class, () -> gestore.aggiungi(duplicato));

        // l'archivio non è cambiato
        assertEquals(4, gestore.getDocenti().size());
    }

    /**
     * Test of modifica method, of class GestoreDocenti.
     */
    @Test
    public void testModifica() throws Exception {

        // caso valido: cambiano tutti i dati
        gestore.modifica(verdi, "a.alfieri@unisa.it", "Alessia", "Alfieri");

        assertEquals("a.alfieri@unisa.it", verdi.getEmail());
        assertEquals("Alessia", verdi.getNome());
        assertEquals("Alfieri", verdi.getCognome());

        // con il nuovo cognome la lista viene riordinata
        assertEquals(verdi, gestore.getDocenti().get(0));

        // stessa e-mail del docente modificato: è permesso
        gestore.modifica(rossi, "m.rossi@unisa.it", "Mario Luigi", "Rossi");
        assertEquals("Mario Luigi", rossi.getNome());

        // e-mail usata da un altro docente: eccezione e docente non modificato
        assertThrows(ElementoDuplicatoException.class,
                () -> gestore.modifica(bianchi, "m.rossi@unisa.it", "Luca", "Bianchi"));
        assertEquals("l.bianchi@unisa.it", bianchi.getEmail());

        // e-mail non istituzionale: eccezione e docente non modificato
        assertThrows(DatiNonValidiException.class,
                () -> gestore.modifica(bianchi, "luca.bianchi@gmail.com", "Luca", "Bianchi"));
        assertEquals("l.bianchi@unisa.it", bianchi.getEmail());
    }

    /**
     * Test of contaPrenotazioniFuture method, of class GestoreDocenti.
     */
    @Test
    public void testContaPrenotazioniFuture() throws Exception {

        LocalDate oggi = LocalDate.now();

        // Rossi: due prenotazioni future e una passata
        gestorePrenotazioni.inserisci(new Prenotazione(aula, rossi, TipoAttivita.LEZIONE, "Analisi 1",
                oggi.plusDays(7), LocalTime.of(9, 0), LocalTime.of(11, 0)));
        gestorePrenotazioni.inserisci(new Prenotazione(aula, rossi, TipoAttivita.ESAME, "Esame Analisi",
                oggi.plusDays(14), LocalTime.of(9, 0), LocalTime.of(11, 0)));
        gestorePrenotazioni.inserisci(new Prenotazione(aula, rossi, TipoAttivita.LEZIONE, "Analisi 1",
                oggi.minusDays(7), LocalTime.of(9, 0), LocalTime.of(11, 0)));

        // la prenotazione passata non viene contata
        assertEquals(2, gestore.contaPrenotazioniFuture(rossi));

        // docente senza prenotazioni
        assertEquals(0, gestore.contaPrenotazioniFuture(verdi));
    }

    /**
     * Test of elimina method, of class GestoreDocenti.
     */
    @Test
    public void testElimina() throws Exception {

        LocalDate oggi = LocalDate.now();

        // Rossi: due prenotazioni future e una passata
        gestorePrenotazioni.inserisci(new Prenotazione(aula, rossi, TipoAttivita.LEZIONE, "Analisi 1",
                oggi.plusDays(7), LocalTime.of(9, 0), LocalTime.of(11, 0)));
        gestorePrenotazioni.inserisci(new Prenotazione(aula, rossi, TipoAttivita.ESAME, "Esame Analisi",
                oggi.plusDays(14), LocalTime.of(9, 0), LocalTime.of(11, 0)));
        gestorePrenotazioni.inserisci(new Prenotazione(aula, rossi, TipoAttivita.LEZIONE, "Analisi 1",
                oggi.minusDays(7), LocalTime.of(9, 0), LocalTime.of(11, 0)));

        // Bianchi: una prenotazione futura, non deve essere toccata
        gestorePrenotazioni.inserisci(new Prenotazione(aula, bianchi, TipoAttivita.LEZIONE, "Fisica",
                oggi.plusDays(7), LocalTime.of(14, 0), LocalTime.of(16, 0)));

        // elimina restituisce il numero di prenotazioni future eliminate
        assertEquals(2, gestore.elimina(rossi));

        // il docente non è più nell'archivio
        assertEquals(2, gestore.getDocenti().size());
        assertFalse(gestore.getDocenti().contains(rossi));

        // restano la prenotazione passata di Rossi e quella di Bianchi
        assertEquals(2, gestorePrenotazioni.getPrenotazioni().size());
        assertEquals(0, gestore.contaPrenotazioniFuture(rossi));
        assertEquals(1, gestore.contaPrenotazioniFuture(bianchi));
    }

}