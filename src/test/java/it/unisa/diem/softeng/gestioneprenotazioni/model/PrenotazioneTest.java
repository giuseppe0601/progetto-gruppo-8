/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gestioneprenotazioni.model;

import it.unisa.diem.softeng.gestioneprenotazioni.exception.DatiNonValidiException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 *
 * @author giuseppeguerriero
 */
public class PrenotazioneTest {

    // dati comuni a tutti i test
    private Aula aula;
    private Docente docente;
    private LocalDate data;
    private LocalDate termine;

    // prenotazione singola, dalle 09:00 alle 11:00
    private Prenotazione singola;

    // prenotazione ricorrente della serie 1
    private Prenotazione ricorrente;

    public PrenotazioneTest() {
    }

    @BeforeEach
    public void setUp() throws DatiNonValidiException {

        aula = new Aula("P1", "Aula Magna", "Edificio E", 0, 150);

        docente = new Docente("m.rossi@unisa.it", "Rossi", "Mario");

        // date calcolate da oggi, così il test non scade
        data = LocalDate.now().plusDays(7);

        termine = data.plusWeeks(4);

        singola = new Prenotazione(aula, docente, TipoAttivita.LEZIONE, "Analisi 1",
                data, LocalTime.of(9, 0), LocalTime.of(11, 0));

        ricorrente = new Prenotazione(aula, docente, TipoAttivita.SEMINARIO, "Seminario AI",
                data, LocalTime.of(14, 0), LocalTime.of(16, 0), 1, termine);
    }

    /**
     * Test of getAula method, of class Prenotazione.
     */
    @Test
    public void testGetAula() {

        assertEquals(aula, singola.getAula());
    }

    /**
     * Test of getDocente method, of class Prenotazione.
     */
    @Test
    public void testGetDocente() {

        assertEquals(docente, singola.getDocente());
    }

    /**
     * Test of getTipo method, of class Prenotazione.
     */
    @Test
    public void testGetTipo() {

        assertEquals(TipoAttivita.LEZIONE, singola.getTipo());

        assertEquals(TipoAttivita.SEMINARIO, ricorrente.getTipo());
    }

    /**
     * Test of getDenominazione method, of class Prenotazione.
     */
    @Test
    public void testGetDenominazione() {

        assertEquals("Analisi 1", singola.getDenominazione());
    }

    /**
     * Test of getData method, of class Prenotazione.
     */
    @Test
    public void testGetData() {

        assertEquals(data, singola.getData());
    }

    /**
     * Test of getOraInizio method, of class Prenotazione.
     */
    @Test
    public void testGetOraInizio() {

        assertEquals(LocalTime.of(9, 0), singola.getOraInizio());
    }

    /**
     * Test of getOraFine method, of class Prenotazione.
     */
    @Test
    public void testGetOraFine() {

        assertEquals(LocalTime.of(11, 0), singola.getOraFine());
    }

    /**
     * Test of getOrario method, of class Prenotazione.
     */
    @Test
    public void testGetOrario() {

        assertEquals("09:00 - 11:00", singola.getOrario());
    }

    /**
     * Test of getIdSerie method, of class Prenotazione.
     */
    @Test
    public void testGetIdSerie() {

        // la prenotazione singola non ha una serie
        assertEquals(Prenotazione.NESSUNA_SERIE, singola.getIdSerie());

        assertEquals(1, ricorrente.getIdSerie());
    }

    /**
     * Test of getDataTermine method, of class Prenotazione.
     */
    @Test
    public void testGetDataTermine() throws DatiNonValidiException {

        // la prenotazione singola non ha data di termine
        assertNull(singola.getDataTermine());

        assertEquals(termine, ricorrente.getDataTermine());

        // senza serie la data di termine passata viene ignorata
        Prenotazione senzaSerie = new Prenotazione(aula, docente, TipoAttivita.ESAME, "Esame",
                data, LocalTime.of(9, 0), LocalTime.of(11, 0), Prenotazione.NESSUNA_SERIE, termine);
        assertNull(senzaSerie.getDataTermine());
    }

    /**
     * Test of isRicorrente method, of class Prenotazione.
     */
    @Test
    public void testIsRicorrente() {

        assertFalse(singola.isRicorrente());

        assertTrue(ricorrente.isRicorrente());
    }

    /**
     * Test of isFutura method, of class Prenotazione.
     */
    @Test
    public void testIsFutura() {

        LocalDateTime inizio = LocalDateTime.of(data, LocalTime.of(9, 0));

        // un minuto prima dell'inizio è ancora futura
        assertTrue(singola.isFutura(inizio.minusMinutes(1)));

        // all'ora di inizio esatta non è più futura
        assertFalse(singola.isFutura(inizio));

        // durante la lezione non è futura
        assertFalse(singola.isFutura(inizio.plusHours(1)));

        // rispetto ad adesso è futura, perché è tra 7 giorni
        assertTrue(singola.isFutura(LocalDateTime.now()));
    }

    /**
     * Test of orarioSiSovrappone method, of class Prenotazione.
     */
    @Test
    public void testOrarioSiSovrappone() {

        // stessa fascia: si sovrappone
        assertTrue(singola.orarioSiSovrappone(data, LocalTime.of(9, 0), LocalTime.of(11, 0)));

        // fascia che copre solo una parte: si sovrappone
        assertTrue(singola.orarioSiSovrappone(data, LocalTime.of(10, 0), LocalTime.of(12, 0)));
        assertTrue(singola.orarioSiSovrappone(data, LocalTime.of(8, 0), LocalTime.of(9, 30)));

        // fascia interna o che la contiene: si sovrappone
        assertTrue(singola.orarioSiSovrappone(data, LocalTime.of(9, 30), LocalTime.of(10, 30)));
        assertTrue(singola.orarioSiSovrappone(data, LocalTime.of(8, 0), LocalTime.of(12, 0)));

        // fasce adiacenti: non si sovrappongono
        assertFalse(singola.orarioSiSovrappone(data, LocalTime.of(11, 0), LocalTime.of(13, 0)));
        assertFalse(singola.orarioSiSovrappone(data, LocalTime.of(7, 0), LocalTime.of(9, 0)));

        // stessa fascia ma giorno diverso: non si sovrappone
        assertFalse(singola.orarioSiSovrappone(data.plusDays(1), LocalTime.of(9, 0), LocalTime.of(11, 0)));
    }

    /**
     * Test of compareTo method, of class Prenotazione.
     */
    @Test
    public void testCompareTo() throws DatiNonValidiException {

        // stessa data: conta l'ora di inizio (09:00 viene prima delle 14:00)
        assertTrue(singola.compareTo(ricorrente) < 0);
        assertTrue(ricorrente.compareTo(singola) > 0);

        // data successiva ma ora più presto: conta prima la data
        Prenotazione giornoDopo = new Prenotazione(aula, docente, TipoAttivita.ESAME, "Esame",
                data.plusDays(1), LocalTime.of(8, 0), LocalTime.of(9, 0));
        assertTrue(ricorrente.compareTo(giornoDopo) < 0);

        // stessa data e stessa ora di inizio: restituisce zero
        Prenotazione stessoInizio = new Prenotazione(aula, docente, TipoAttivita.ESAME, "Esame",
                data, LocalTime.of(9, 0), LocalTime.of(10, 0));
        assertEquals(0, singola.compareTo(stessoInizio));
    }

    /**
     * Test dei controlli del costruttore.
     */
    @Test
    public void testCostruttoreDatiNonValidi() {

        // ora di fine uguale all'ora di inizio
        assertThrows(DatiNonValidiException.class, () -> new Prenotazione(aula, docente, TipoAttivita.LEZIONE,
                "Analisi 1", data, LocalTime.of(9, 0), LocalTime.of(9, 0)));

        // ora di fine prima dell'ora di inizio
        assertThrows(DatiNonValidiException.class, () -> new Prenotazione(aula, docente, TipoAttivita.LEZIONE,
                "Analisi 1", data, LocalTime.of(11, 0), LocalTime.of(9, 0)));

        // serie con data di termine prima della data iniziale
        assertThrows(DatiNonValidiException.class, () -> new Prenotazione(aula, docente, TipoAttivita.LEZIONE,
                "Analisi 1", data, LocalTime.of(9, 0), LocalTime.of(11, 0), 1, data.minusDays(1)));

        // denominazione con soli spazi
        assertThrows(DatiNonValidiException.class, () -> new Prenotazione(aula, docente, TipoAttivita.LEZIONE,
                "   ", data, LocalTime.of(9, 0), LocalTime.of(11, 0)));
    }

}
