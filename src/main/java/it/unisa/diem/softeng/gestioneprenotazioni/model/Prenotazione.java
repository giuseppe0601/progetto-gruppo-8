package it.unisa.diem.softeng.gestioneprenotazioni.model;

import it.unisa.diem.softeng.gestioneprenotazioni.exception.DatiNonValidiException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * @brief Rappresenta la prenotazione di un'aula per un'attività.
 *
 * Una prenotazione collega un'aula, un docente responsabile e un tipo di
 * attività a un giorno e a una fascia oraria. Se fa parte di una serie
 * ricorrente, ha un idSerie diverso da NESSUNA_SERIE e una data di termine.
 * Una volta creata non si modifica.
 *
 * @author giuseppeguerriero
 */
public class Prenotazione implements Comparable<Prenotazione> {

    /** Se una prenotazione non è ricorrente, uso NESSUNA_SERIE per rendere chiara l'assenza di ricorrenza. */
    public static final int NESSUNA_SERIE = 0;

    /** Aula prenotata */
    private final Aula aula;

    /** Docente responsabile della prenotazione */
    private final Docente docente;

    /** Tipo di attività svolta nell'aula. */
    private final TipoAttivita tipo;

    /** Nome dell'attività. */
    private final String denominazione;

    /** Giorno della prenotazione. */
    private final LocalDate data;

    /** Ora di inizio dell'attività. */
    private final LocalTime oraInizio;

    /** Ora di fine dell'attività */
    private final LocalTime oraFine;

    /** Identificativo della serie, NESSUNA_SERIE se la prenotazione è singola. */
    private final int idSerie;

    /** Ultimo giorno della serie, null se la prenotazione è singola. */
    private final LocalDate dataTermine;

    /**
     * @brief Crea una prenotazione singola, non ricorrente.
     *
     * Richiama il secondo costruttore, così i controlli sono scritti una volta sola.
     *
     * @param aula          aula prenotata
     * @param docente       docente responsabile
     * @param tipo          tipo di attività
     * @param denominazione nome dell'attività
     * @param data          giorno della prenotazione
     * @param oraInizio     ora di inizio
     * @param oraFine       ora di fine
     * @throws DatiNonValidiException se l'ora di fine non è dopo l'ora di inizio
     */
    public Prenotazione(Aula aula, Docente docente, TipoAttivita tipo, String denominazione,
            LocalDate data, LocalTime oraInizio, LocalTime oraFine)
            throws DatiNonValidiException {

        this(aula, docente, tipo, denominazione, data, oraInizio, oraFine, NESSUNA_SERIE, null);
    }

    /**
     * @brief Crea una prenotazione che può far parte di una serie ricorrente.
     *
     * @param aula          aula prenotata
     * @param docente       docente responsabile
     * @param tipo          tipo di attività
     * @param denominazione nome dell'attività
     * @param data          giorno della prenotazione
     * @param oraInizio     ora di inizio
     * @param oraFine       ora di fine
     * @param idSerie       identificativo della serie, NESSUNA_SERIE se è singola
     * @param dataTermine   ultimo giorno della serie, ignorata se è singola
     * @throws DatiNonValidiException se l'ora di fine non è dopo l'ora di inizio,
     *         oppure se la data di termine è prima della data di inizio
     */
    public Prenotazione(Aula aula, Docente docente, TipoAttivita tipo, String denominazione,
            LocalDate data, LocalTime oraInizio, LocalTime oraFine, int idSerie, LocalDate dataTermine)
            throws DatiNonValidiException {

        if (!oraFine.isAfter(oraInizio)) {
            throw new DatiNonValidiException("L'ora di fine deve essere successiva all'ora di inizio.");
        }

        if (idSerie != NESSUNA_SERIE && dataTermine.isBefore(data)) {
            throw new DatiNonValidiException("La data di termine deve essere uguale o successiva alla data iniziale.");
        }

        this.aula = aula;
        this.docente = docente;
        this.tipo = tipo;
        this.denominazione = denominazione;
        this.data = data;
        this.oraInizio = oraInizio;
        this.oraFine = oraFine;
        this.idSerie = idSerie;

        if (idSerie == NESSUNA_SERIE) {
            this.dataTermine = null;
        } else {
            this.dataTermine = dataTermine;
        }
    }

    /** @return l'aula prenotata */
    public Aula getAula() {
        return aula;
    }

    /** @return il docente responsabile */
    public Docente getDocente() {
        return docente;
    }

    /** @return il tipo di attività */
    public TipoAttivita getTipo() {
        return tipo;
    }

    /** @return il nome dell'attività */
    public String getDenominazione() {
        return denominazione;
    }

    /** @return il giorno della prenotazione */
    public LocalDate getData() {
        return data;
    }

    /** @return l'ora di inizio */
    public LocalTime getOraInizio() {
        return oraInizio;
    }

    /** @return l'ora di fine */
    public LocalTime getOraFine() {
        return oraFine;
    }

    /** @return l'identificativo della serie, NESSUNA_SERIE se è singola */
    public int getIdSerie() {
        return idSerie;
    }

    /** @return l'ultimo giorno della serie, null se è singola */
    public LocalDate getDataTermine() {
        return dataTermine;
    }

    /**
     * @brief Dice se la prenotazione fa parte di una serie ricorrente.
     * @return true se idSerie è diverso da NESSUNA_SERIE
     */
    public boolean isRicorrente() {
        return idSerie != NESSUNA_SERIE;
    }

    /**
     * @brief Dice se la prenotazione non è ancora iniziata.
     * @param adesso data e ora da usare come riferimento
     * @return true se la prenotazione inizia dopo il momento indicato
     */
    public boolean isFutura(LocalDateTime adesso) {
        return LocalDateTime.of(data, oraInizio).isAfter(adesso);
    }

    /**
     * @brief Controlla se la prenotazione occupa una certa fascia oraria.
     *
     * Due fasce si sovrappongono quando sono nello stesso giorno e ciascuna
     * inizia prima che l'altra finisca. Due fasce consecutive, per esempio
     * 9-11 e 11-13, non si sovrappongono. Si usa anche nella ricerca delle
     * aule libere.
     *
     * @param altraData giorno da controllare
     * @param inizio    ora di inizio della fascia
     * @param fine      ora di fine della fascia
     * @return true se la prenotazione occupa almeno in parte la fascia indicata
     */
    public boolean orarioSiSovrappone(LocalDate altraData, LocalTime inizio, LocalTime fine) {
        return this.data.equals(altraData) && this.oraInizio.isBefore(fine) && inizio.isBefore(oraFine);
    }

    /**
     * @brief Controlla se questa prenotazione è in conflitto con un'altra.
     *
     * C'è conflitto quando le due prenotazioni hanno la stessa aula o lo
     * stesso docente e i loro orari si sovrappongono.
     *
     * @param altra la prenotazione da confrontare
     * @return true se le due prenotazioni sono in conflitto
     */
    public boolean siSovrapponeA(Prenotazione altra) {
        if (this.docente.equals(altra.getDocente()) || this.aula.equals(altra.getAula())) {
            if (orarioSiSovrappone(altra.getData(), altra.getOraInizio(), altra.getOraFine())) {
                return true;
            }
        }
        return false;
    }

    /**
     * @brief Ordina le prenotazioni per data e, a parità di data, per ora di inizio.
     * @param p la prenotazione da confrontare
     * @return un numero negativo, zero o positivo se questa prenotazione viene
     *         prima, insieme o dopo p
     */
    @Override
    public int compareTo(Prenotazione p) {
        if (!this.data.equals(p.data)) {
            return this.data.compareTo(p.data);
        }
        return this.oraInizio.compareTo(p.oraInizio);
    }
}