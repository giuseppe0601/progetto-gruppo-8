/**
 * @file Prenotazione.java
 * @brief Classe Prenotazione del package model.
 *
 * @author Giuseppe Guerriero
 */
package it.unisa.diem.softeng.gestioneprenotazioni.model;

import it.unisa.diem.softeng.gestioneprenotazioni.exception.DatiNonValidiException;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * @brief Rappresenta la prenotazione di un'aula per un'attività.
 *
 * Una prenotazione collega un'aula, un docente responsabile e un tipo di
 * attività a un giorno e a una fascia oraria. Se fa parte di una serie
 * ricorrente, ha un idSerie diverso da #NESSUNA_SERIE e una data di termine.
 * Una volta creata non si modifica.
 *
 * @invariant L'ora di fine è successiva all'ora di inizio.
 * @invariant La denominazione non contiene solo spazi.
 * @invariant Se la prenotazione è ricorrente (vedi #isRicorrente), la data di
 * termine non è precedente alla data; altrimenti la data di termine è null.
 */
public class Prenotazione implements Comparable<Prenotazione>, Serializable {

    /**
     * @brief Valore di idSerie per una prenotazione singola, non ricorrente.
     */
    public static final int NESSUNA_SERIE = 0;

    /**
     * @brief Aula prenotata.
     */
    private final Aula aula;

    /**
     * @brief Docente responsabile della prenotazione.
     */
    private final Docente docente;

    /**
     * @brief Tipo di attività svolta nell'aula.
     */
    private final TipoAttivita tipo;

    /**
     * @brief Nome dell'attività.
     */
    private final String denominazione;

    /**
     * @brief Giorno della prenotazione.
     */
    private final LocalDate data;

    /**
     * @brief Ora di inizio dell'attività.
     */
    private final LocalTime oraInizio;

    /**
     * @brief Ora di fine dell'attività.
     */
    private final LocalTime oraFine;

    /**
     * @brief Identificativo della serie, #NESSUNA_SERIE se la prenotazione è
     * singola.
     */
    private final int idSerie;

    /**
     * @brief Ultimo giorno della serie, null se la prenotazione è singola.
     */
    private final LocalDate dataTermine;

    /**
     * @brief Crea una prenotazione singola, non ricorrente.
     *
     * Richiama il secondo costruttore con idSerie uguale a #NESSUNA_SERIE, così
     * i controlli sono scritti una volta sola.
     *
     * @param[in] aula aula prenotata
     * @param[in] docente docente responsabile
     * @param[in] tipo tipo di attività
     * @param[in] denominazione nome dell'attività, non solo spazi
     * @param[in] data giorno della prenotazione
     * @param[in] oraInizio ora di inizio
     * @param[in] oraFine ora di fine, successiva a oraInizio
     * @throws DatiNonValidiException se l'ora di fine non è dopo l'ora di
     * inizio, oppure se la denominazione contiene solo spazi
     * @post La prenotazione non è ricorrente (vedi #isRicorrente).
     */
    public Prenotazione(Aula aula, Docente docente, TipoAttivita tipo, String denominazione,
            LocalDate data, LocalTime oraInizio, LocalTime oraFine)
            throws DatiNonValidiException {

        this(aula, docente, tipo, denominazione, data, oraInizio, oraFine, NESSUNA_SERIE, null);
    }

    /**
     * @brief Crea una prenotazione che può far parte di una serie ricorrente.
     *
     * @param[in] aula aula prenotata
     * @param[in] docente docente responsabile
     * @param[in] tipo tipo di attività
     * @param[in] denominazione nome dell'attività, non solo spazi
     * @param[in] data giorno della prenotazione
     * @param[in] oraInizio ora di inizio
     * @param[in] oraFine ora di fine, successiva a oraInizio
     * @param[in] idSerie identificativo della serie, #NESSUNA_SERIE se è
     * singola
     * @param[in] dataTermine ultimo giorno della serie, ignorata se è singola
     * @throws DatiNonValidiException se l'ora di fine non è dopo l'ora di
     * inizio, se la data di termine è prima della data di inizio, oppure se la
     * denominazione contiene solo spazi
     * @pre Se idSerie è diverso da #NESSUNA_SERIE, dataTermine non è null.
     * @post Se la prenotazione è singola, la data di termine è null.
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

        if (denominazione.trim().isEmpty()) {
            throw new DatiNonValidiException("Formato denominazione non valido, il campo denominazione non può contenere solo spazi");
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

    /**
     * @brief Restituisce l'aula prenotata.
     * @return l'aula prenotata
     */
    public Aula getAula() {
        return aula;
    }

    /**
     * @brief Restituisce il docente responsabile.
     * @return il docente responsabile
     */
    public Docente getDocente() {
        return docente;
    }

    /**
     * @brief Restituisce il tipo di attività.
     * @return il tipo di attività
     */
    public TipoAttivita getTipo() {
        return tipo;
    }

    /**
     * @brief Restituisce il nome dell'attività.
     * @return il nome dell'attività
     */
    public String getDenominazione() {
        return denominazione;
    }

    /**
     * @brief Restituisce il giorno della prenotazione.
     * @return il giorno della prenotazione
     */
    public LocalDate getData() {
        return data;
    }

    /**
     * @brief Restituisce l'ora di inizio.
     * @return l'ora di inizio
     */
    public LocalTime getOraInizio() {
        return oraInizio;
    }

    /**
     * @brief Restituisce l'ora di fine.
     * @return l'ora di fine
     */
    public LocalTime getOraFine() {
        return oraFine;
    }

    /**
     * @brief Restituisce l'orario della prenotazione in forma leggibile.
     *
     * Unisce ora di inizio e ora di fine in un'unica stringa, usata nella
     * tabella delle prenotazioni.
     *
     * @return l'orario nel formato "09:00 - 11:00"
     */
    public String getOrario() {
        return oraInizio + " - " + oraFine;
    }

    /**
     * @brief Restituisce l'identificativo della serie.
     * @return l'identificativo della serie, #NESSUNA_SERIE se è singola
     */
    public int getIdSerie() {
        return idSerie;
    }

    /**
     * @brief Restituisce l'ultimo giorno della serie.
     * @return l'ultimo giorno della serie, null se è singola
     */
    public LocalDate getDataTermine() {
        return dataTermine;
    }

    /**
     * @brief Dice se la prenotazione fa parte di una serie ricorrente.
     * @return true se idSerie è diverso da #NESSUNA_SERIE
     */
    public boolean isRicorrente() {
        return idSerie != NESSUNA_SERIE;
    }

    /**
     * @brief Dice se la prenotazione non è ancora iniziata.
     * @param[in] adesso data e ora da usare come riferimento
     * @return true se la prenotazione inizia dopo il momento indicato
     */
    public boolean isFutura(LocalDateTime adesso) {
        return LocalDateTime.of(data, oraInizio).isAfter(adesso);
    }

    /**
     * @brief Controlla se la prenotazione occupa una certa fascia oraria.
     *
     * Due fasce si sovrappongono quando sono nello stesso giorno e ciascuna
     * inizia prima che l'altra finisca: 9-11 e 11-13 non si sovrappongono. Si
     * usa anche nella ricerca delle aule libere.
     *
     * @param[in] altraData giorno da controllare
     * @param[in] inizio ora di inizio della fascia
     * @param[in] fine ora di fine della fascia
     * @return true se la prenotazione occupa almeno in parte la fascia indicata
     */
    public boolean orarioSiSovrappone(LocalDate altraData, LocalTime inizio, LocalTime fine) {
        return this.data.equals(altraData) && this.oraInizio.isBefore(fine) && inizio.isBefore(oraFine);
    }

    /**
     * @brief Ordina le prenotazioni per data e, a parità di data, per ora di
     * inizio.
     * @param[in] p la prenotazione da confrontare
     * @return un numero negativo, zero o positivo se questa prenotazione viene
     * prima, insieme o dopo p
     */
    @Override
    public int compareTo(Prenotazione p) {

        int cmpData = this.data.compareTo(p.data);
        if (cmpData != 0) {
            return cmpData;
        }
        return this.oraInizio.compareTo(p.oraInizio);
    }

}