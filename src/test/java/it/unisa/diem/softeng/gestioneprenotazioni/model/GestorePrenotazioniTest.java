/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gestioneprenotazioni.model;

import it.unisa.diem.softeng.gestioneprenotazioni.exception.ConflittoPrenotazioneException;
import it.unisa.diem.softeng.gestioneprenotazioni.exception.DatiNonValidiException;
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
public class GestorePrenotazioniTest {

    // archivio e gestore, ricreati prima di ogni test
    private Archivio archivio;
    private GestorePrenotazioni gestore;

    // aule e docenti di esempio
    private Aula magna;
    private Aula laboratorio;
    private Docente rossi;
    private Docente bianchi;

    // giorno delle prenotazioni, tra una settimana
    private LocalDate data;

    // prenotazione già presente: aula magna, Rossi, dalle 09:00 alle 11:00
    private Prenotazione lezione;

    public GestorePrenotazioniTest() {
    }

    @BeforeEach
    public void setUp() throws Exception {

        archivio = new Archivio();

        gestore = new GestorePrenotazioni(archivio);

        magna = new Aula("P1", "Aula Magna", "Edificio E", 0, 150);
        laboratorio = new Aula("L2", "Laboratorio Reti", "Edificio F", 1, 40);

        rossi = new Docente("m.rossi@unisa.it", "Rossi", "Mario");
        bianchi = new Docente("l.bianchi@unisa.it", "Bianchi", "Luca");

        // aule e docenti vanno nell'archivio, serve per cercaAuleLibere
        archivio.aggiungiAula(magna);
        archivio.aggiungiAula(laboratorio);
        archivio.aggiungiDocente(rossi);
        archivio.aggiungiDocente(bianchi);

        // data calcolata da oggi, così il test non scade
        data = LocalDate.now().plusDays(7);

        lezione = new Prenotazione(magna, rossi, TipoAttivita.LEZIONE, "Analisi 1",
                data, LocalTime.of(9, 0), LocalTime.of(11, 0));

        gestore.inserisci(lezione);
    }

    /**
     * Test of getPrenotazioni method, of class GestorePrenotazioni.
     */
    @Test
    public void testGetPrenotazioni() throws Exception {

        assertEquals(1, gestore.getPrenotazioni().size());
        assertTrue(gestore.getPrenotazioni().contains(lezione));

        // prenotazione inserita dopo ma che inizia prima
        Prenotazione presto = new Prenotazione(laboratorio, bianchi, TipoAttivita.LEZIONE, "Fisica",
                data, LocalTime.of(8, 0), LocalTime.of(9, 0));
        gestore.inserisci(presto);

        // la lista è ordinata per data e ora di inizio
        List<Prenotazione> prenotazioni = gestore.getPrenotazioni();
        assertEquals(2, prenotazioni.size());
        assertEquals(presto, prenotazioni.get(0));
        assertEquals(lezione, prenotazioni.get(1));
    }

    /**
     * Test of filtra method, of class GestorePrenotazioni.
     */
    @Test
    public void testFiltra() throws Exception {

        // laboratorio con Rossi, aula magna con Bianchi
        Prenotazione labRossi = new Prenotazione(laboratorio, rossi, TipoAttivita.LEZIONE, "Reti",
                data, LocalTime.of(14, 0), LocalTime.of(16, 0));
        Prenotazione magnaBianchi = new Prenotazione(magna, bianchi, TipoAttivita.ESAME, "Esame Fisica",
                data, LocalTime.of(11, 0), LocalTime.of(13, 0));
        gestore.inserisci(labRossi);
        gestore.inserisci(magnaBianchi);

        // nessun filtro: tutte le prenotazioni
        assertEquals(3, gestore.filtra(null, null).size());

        // solo per aula
        List<Prenotazione> trovate = gestore.filtra(magna, null);
        assertEquals(2, trovate.size());
        assertTrue(trovate.contains(lezione));
        assertTrue(trovate.contains(magnaBianchi));

        // solo per docente
        trovate = gestore.filtra(null, rossi);
        assertEquals(2, trovate.size());
        assertTrue(trovate.contains(lezione));
        assertTrue(trovate.contains(labRossi));

        // per aula e docente insieme
        trovate = gestore.filtra(magna, rossi);
        assertEquals(1, trovate.size());
        assertTrue(trovate.contains(lezione));

        // nessuna prenotazione corrisponde
        assertTrue(gestore.filtra(laboratorio, bianchi).isEmpty());
    }

    /**
     * Test of cercaAuleLibere method, of class GestorePrenotazioni.
     */
    @Test
    public void testCercaAuleLibere() throws Exception {

        // stessa fascia della lezione: l'aula magna è occupata
        List<Aula> libere = gestore.cercaAuleLibere(data, LocalTime.of(9, 0), LocalTime.of(11, 0));
        assertEquals(1, libere.size());
        assertTrue(libere.contains(laboratorio));

        // fascia che si sovrappone in parte: l'aula magna è occupata
        libere = gestore.cercaAuleLibere(data, LocalTime.of(10, 0), LocalTime.of(12, 0));
        assertFalse(libere.contains(magna));

        // fascia adiacente: tutte e due le aule sono libere
        libere = gestore.cercaAuleLibere(data, LocalTime.of(11, 0), LocalTime.of(13, 0));
        assertEquals(2, libere.size());

        // stessa fascia ma giorno diverso: tutte e due le aule sono libere
        libere = gestore.cercaAuleLibere(data.plusDays(1), LocalTime.of(9, 0), LocalTime.of(11, 0));
        assertEquals(2, libere.size());

        // ora di inizio uguale o successiva all'ora di fine: eccezione
        assertThrows(DatiNonValidiException.class,
                () -> gestore.cercaAuleLibere(data, LocalTime.of(10, 0), LocalTime.of(10, 0)));
        assertThrows(DatiNonValidiException.class,
                () -> gestore.cercaAuleLibere(data, LocalTime.of(12, 0), LocalTime.of(10, 0)));
    }

    /**
     * Test of inserisci method, of class GestorePrenotazioni.
     */
    @Test
    public void testInserisci() throws Exception {

        // aula magna già occupata, anche se il docente è diverso: conflitto
        Prenotazione aulaOccupata = new Prenotazione(magna, bianchi, TipoAttivita.ESAME, "Esame Fisica",
                data, LocalTime.of(10, 0), LocalTime.of(12, 0));
        assertThrows(ConflittoPrenotazioneException.class, () -> gestore.inserisci(aulaOccupata));

        // Rossi già impegnato, anche se l'aula è diversa: conflitto
        Prenotazione docenteOccupato = new Prenotazione(laboratorio, rossi, TipoAttivita.LEZIONE, "Reti",
                data, LocalTime.of(10, 0), LocalTime.of(12, 0));
        assertThrows(ConflittoPrenotazioneException.class, () -> gestore.inserisci(docenteOccupato));

        // dopo i conflitti l'archivio non è cambiato
        assertEquals(1, gestore.getPrenotazioni().size());

        // stessa aula e stesso docente subito dopo la lezione: nessun conflitto
        Prenotazione subitoDopo = new Prenotazione(magna, rossi, TipoAttivita.LEZIONE, "Analisi 1",
                data, LocalTime.of(11, 0), LocalTime.of(13, 0));
        gestore.inserisci(subitoDopo);

        assertEquals(2, gestore.getPrenotazioni().size());
        assertTrue(gestore.getPrenotazioni().contains(subitoDopo));
    }

    /**
     * Test of inserisciRicorrente method, of class GestorePrenotazioni.
     */
    @Test
    public void testInserisciRicorrente() throws Exception {

        // serie di 4 settimane nel laboratorio
        Prenotazione prima = new Prenotazione(laboratorio, bianchi, TipoAttivita.SEMINARIO, "Seminario AI",
                data, LocalTime.of(14, 0), LocalTime.of(16, 0));
        LocalDate termine = data.plusWeeks(3);

        List<Prenotazione> serie = gestore.inserisciRicorrente(prima, termine);

        // una occorrenza a settimana, tutte con lo stesso idSerie
        assertEquals(4, serie.size());
        int idSerie = serie.get(0).getIdSerie();
        assertNotEquals(Prenotazione.NESSUNA_SERIE, idSerie);

        for (int i = 0; i < serie.size(); i++) {
            Prenotazione occorrenza = serie.get(i);
            assertEquals(data.plusWeeks(i), occorrenza.getData());
            assertEquals(idSerie, occorrenza.getIdSerie());
            assertEquals(termine, occorrenza.getDataTermine());
            assertTrue(occorrenza.isRicorrente());
        }

        // le occorrenze sono nell'archivio insieme alla lezione
        assertEquals(5, gestore.getPrenotazioni().size());

        // termine non a distanza di settimane intere: 3 occorrenze (0, 7 e 14 giorni)
        Prenotazione altra = new Prenotazione(laboratorio, bianchi, TipoAttivita.SEMINARIO, "Seminario Reti",
                data, LocalTime.of(16, 0), LocalTime.of(18, 0));
        List<Prenotazione> serie2 = gestore.inserisciRicorrente(altra, data.plusDays(20));
        assertEquals(3, serie2.size());

        // la nuova serie ha un idSerie diverso
        assertEquals(idSerie + 1, serie2.get(0).getIdSerie());

        // termine uguale alla data iniziale: una sola occorrenza
        Prenotazione unica = new Prenotazione(laboratorio, bianchi, TipoAttivita.LEZIONE, "Fisica",
                data, LocalTime.of(8, 0), LocalTime.of(9, 0));
        assertEquals(1, gestore.inserisciRicorrente(unica, data).size());

        assertEquals(9, gestore.getPrenotazioni().size());

        // termine prima della data iniziale: eccezione
        Prenotazione errata = new Prenotazione(magna, bianchi, TipoAttivita.LEZIONE, "Fisica",
                data, LocalTime.of(14, 0), LocalTime.of(16, 0));
        assertThrows(DatiNonValidiException.class, () -> gestore.inserisciRicorrente(errata, data.minusDays(1)));

        // la seconda occorrenza si sovrappone alla lezione: conflitto
        Prenotazione inConflitto = new Prenotazione(magna, bianchi, TipoAttivita.LEZIONE, "Fisica",
                data.minusWeeks(1), LocalTime.of(10, 0), LocalTime.of(12, 0));
        assertThrows(ConflittoPrenotazioneException.class,
                () -> gestore.inserisciRicorrente(inConflitto, data.plusWeeks(1)));

        // se c'è un conflitto non viene inserita nessuna occorrenza
        assertEquals(9, gestore.getPrenotazioni().size());
    }

    /**
     * Test of elimina method, of class GestorePrenotazioni.
     */
    @Test
    public void testElimina() throws Exception {

        Prenotazione altra = new Prenotazione(laboratorio, bianchi, TipoAttivita.LEZIONE, "Fisica",
                data, LocalTime.of(14, 0), LocalTime.of(16, 0));
        gestore.inserisci(altra);

        // viene eliminata solo la prenotazione indicata
        gestore.elimina(lezione);

        assertEquals(1, gestore.getPrenotazioni().size());
        assertFalse(gestore.getPrenotazioni().contains(lezione));
        assertTrue(gestore.getPrenotazioni().contains(altra));

        // dopo l'eliminazione l'aula magna torna libera
        List<Aula> libere = gestore.cercaAuleLibere(data, LocalTime.of(9, 0), LocalTime.of(11, 0));
        assertTrue(libere.contains(magna));
    }

    /**
     * Test of eliminaSerieDa method, of class GestorePrenotazioni.
     */
    @Test
    public void testEliminaSerieDa() throws Exception {

        // serie di 4 settimane
        Prenotazione prima = new Prenotazione(laboratorio, bianchi, TipoAttivita.SEMINARIO, "Seminario AI",
                data, LocalTime.of(14, 0), LocalTime.of(16, 0));
        List<Prenotazione> serie = gestore.inserisciRicorrente(prima, data.plusWeeks(3));

        // altra serie di 2 settimane, non deve essere toccata
        Prenotazione altra = new Prenotazione(laboratorio, bianchi, TipoAttivita.SEMINARIO, "Seminario Reti",
                data, LocalTime.of(16, 0), LocalTime.of(18, 0));
        gestore.inserisciRicorrente(altra, data.plusWeeks(1));

        assertEquals(7, gestore.getPrenotazioni().size());

        // dalla seconda occorrenza: eliminate la seconda, la terza e la quarta
        assertEquals(3, gestore.eliminaSerieDa(serie.get(1)));

        // restano la lezione, la prima occorrenza e l'altra serie
        List<Prenotazione> rimaste = gestore.getPrenotazioni();
        assertEquals(4, rimaste.size());
        assertTrue(rimaste.contains(lezione));
        assertTrue(rimaste.contains(serie.get(0)));
        assertFalse(rimaste.contains(serie.get(1)));
        assertFalse(rimaste.contains(serie.get(3)));

        // una prenotazione singola non fa parte di una serie: eccezione
        assertThrows(IllegalArgumentException.class, () -> gestore.eliminaSerieDa(lezione));
    }

    /**
     * Test of contaFuture method, of class GestorePrenotazioni.
     */
    @Test
    public void testContaFuture_Docente() throws Exception {

        // prenotazione passata di Rossi, non va contata
        gestore.inserisci(new Prenotazione(magna, rossi, TipoAttivita.LEZIONE, "Analisi 1",
                LocalDate.now().minusDays(7), LocalTime.of(9, 0), LocalTime.of(11, 0)));

        // Rossi ha solo la lezione nel futuro
        assertEquals(1, gestore.contaFuture(rossi));

        // Bianchi non ha prenotazioni
        assertEquals(0, gestore.contaFuture(bianchi));

        gestore.inserisci(new Prenotazione(laboratorio, bianchi, TipoAttivita.LEZIONE, "Fisica",
                data, LocalTime.of(14, 0), LocalTime.of(16, 0)));
        assertEquals(1, gestore.contaFuture(bianchi));
    }

    /**
     * Test of contaFuture method, of class GestorePrenotazioni.
     */
    @Test
    public void testContaFuture_Aula() throws Exception {

        // prenotazione passata nell'aula magna, non va contata
        gestore.inserisci(new Prenotazione(magna, rossi, TipoAttivita.LEZIONE, "Analisi 1",
                LocalDate.now().minusDays(7), LocalTime.of(9, 0), LocalTime.of(11, 0)));

        // l'aula magna ha solo la lezione nel futuro
        assertEquals(1, gestore.contaFuture(magna));

        // il laboratorio non ha prenotazioni
        assertEquals(0, gestore.contaFuture(laboratorio));

        gestore.inserisci(new Prenotazione(laboratorio, bianchi, TipoAttivita.LEZIONE, "Fisica",
                data, LocalTime.of(14, 0), LocalTime.of(16, 0)));
        assertEquals(1, gestore.contaFuture(laboratorio));
    }

    /**
     * Test of eliminaFuture method, of class GestorePrenotazioni.
     */
    @Test
    public void testEliminaFuture_Docente() throws Exception {

        // Rossi: la lezione, un'altra futura e una passata
        gestore.inserisci(new Prenotazione(laboratorio, rossi, TipoAttivita.LEZIONE, "Reti",
                data.plusDays(1), LocalTime.of(9, 0), LocalTime.of(11, 0)));
        Prenotazione passata = new Prenotazione(magna, rossi, TipoAttivita.LEZIONE, "Analisi 1",
                LocalDate.now().minusDays(7), LocalTime.of(9, 0), LocalTime.of(11, 0));
        gestore.inserisci(passata);

        // Bianchi: una futura, non deve essere toccata
        Prenotazione diBianchi = new Prenotazione(laboratorio, bianchi, TipoAttivita.LEZIONE, "Fisica",
                data, LocalTime.of(14, 0), LocalTime.of(16, 0));
        gestore.inserisci(diBianchi);

        // eliminate solo le 2 prenotazioni future di Rossi
        assertEquals(2, gestore.eliminaFuture(rossi));

        List<Prenotazione> rimaste = gestore.getPrenotazioni();
        assertEquals(2, rimaste.size());
        assertTrue(rimaste.contains(passata));
        assertTrue(rimaste.contains(diBianchi));
    }

    /**
     * Test of eliminaFuture method, of class GestorePrenotazioni.
     */
    @Test
    public void testEliminaFuture_Aula() throws Exception {

        // aula magna: la lezione, un'altra futura e una passata
        gestore.inserisci(new Prenotazione(magna, bianchi, TipoAttivita.ESAME, "Esame Fisica",
                data.plusDays(1), LocalTime.of(9, 0), LocalTime.of(11, 0)));
        Prenotazione passata = new Prenotazione(magna, rossi, TipoAttivita.LEZIONE, "Analisi 1",
                LocalDate.now().minusDays(7), LocalTime.of(9, 0), LocalTime.of(11, 0));
        gestore.inserisci(passata);

        // laboratorio: una futura, non deve essere toccata
        Prenotazione nelLaboratorio = new Prenotazione(laboratorio, bianchi, TipoAttivita.LEZIONE, "Fisica",
                data, LocalTime.of(14, 0), LocalTime.of(16, 0));
        gestore.inserisci(nelLaboratorio);

        // eliminate solo le 2 prenotazioni future dell'aula magna
        assertEquals(2, gestore.eliminaFuture(magna));

        List<Prenotazione> rimaste = gestore.getPrenotazioni();
        assertEquals(2, rimaste.size());
        assertTrue(rimaste.contains(passata));
        assertTrue(rimaste.contains(nelLaboratorio));
    }

}