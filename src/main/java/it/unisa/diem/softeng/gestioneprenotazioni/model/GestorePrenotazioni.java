/**
 * @file GestorePrenotazioni.java
 * @brief Classe GestorePrenotazioni del package model.
 *
 * @author Vincenzo D'Amore
 */
package it.unisa.diem.softeng.gestioneprenotazioni.model;

import it.unisa.diem.softeng.gestioneprenotazioni.exception.*;
import java.time.*;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * @brief Gestisce le prenotazioni: filtro, ricerca delle aule libere,
 * inserimento singolo e ricorrente, eliminazione e controllo dei conflitti.
 *
 * Lavora sulle liste dell'Archivio ricevuto nel costruttore. È usato anche
 * da GestoreDocenti e GestoreAule per contare ed eliminare le prenotazioni
 * future prima di eliminare un docente o un'aula.
 *
 * @invariant Nell'archivio non ci sono due prenotazioni sovrapposte per la
 *            stessa aula o per lo stesso docente.
 */
public class GestorePrenotazioni {

    /** @brief L'archivio che contiene le prenotazioni. */
    private final Archivio archivio;

    /**
     * @brief Crea il gestore delle prenotazioni.
     * @param[in] archivio l'archivio che contiene i dati
     */
    public GestorePrenotazioni(Archivio archivio) {
        this.archivio = archivio;
    }

    /**
     * @brief Restituisce tutte le prenotazioni.
     * @return la lista delle prenotazioni, ordinata per data e ora di inizio
     */
    public List<Prenotazione> getPrenotazioni() {
        return this.archivio.getPrenotazioni();
    }

    /**
     * @brief Filtra le prenotazioni per aula e/o docente.
     * @param[in] aula l'aula, oppure null per non filtrare per aula
     * @param[in] docente il docente, oppure null per non filtrare per docente
     * @return le prenotazioni che rispettano i filtri, ordinate per data e ora;
     *         tutte le prenotazioni se entrambi i filtri sono null
     */
    public List<Prenotazione> filtra(Aula aula, Docente docente) {
        if (aula == null && docente == null) {
            return this.getPrenotazioni();
        }

        List<Prenotazione> filtrato = new ArrayList<>();
        Iterator<Prenotazione> i = this.archivio.getPrenotazioni().iterator();

        while (i.hasNext()) {
            Prenotazione p = i.next();
            if (aula == null) {
                if (p.getDocente().equals(docente)) {
                    filtrato.add(p);
                }

            }
            if (docente == null) {
                if (p.getAula().equals(aula)) {
                    filtrato.add(p);
                }

            }
            if (aula != null && docente != null) {
                if (p.getAula().equals(aula) && p.getDocente().equals(docente)) {
                    filtrato.add(p);
                }

            }
        }
        return filtrato;
    }

    /**
     * @brief Cerca le aule libere in una data e in una fascia oraria.
     * @param[in] data la data
     * @param[in] inizio l'ora di inizio
     * @param[in] fine l'ora di fine
     * @return le aule senza prenotazioni sovrapposte alla fascia indicata
     *         (vedi Prenotazione#orarioSiSovrappone)
     * @throws DatiNonValidiException se l'ora di inizio non precede l'ora di
     * fine
     */
    public List<Aula> cercaAuleLibere(LocalDate data, LocalTime inizio, LocalTime fine) throws DatiNonValidiException {
        if (!inizio.isBefore(fine)) {
            throw new DatiNonValidiException("L'ora di inizio deve precedere l'ora di fine.");
        }

        List<Aula> libere = new ArrayList<>();
        Iterator<Aula> i = this.archivio.getAule().iterator();

        while (i.hasNext()) {
            Aula a = i.next();
            if (isAulaLibera(a, data, inizio, fine)) {
                libere.add(a);
            }
        }
        return libere;
    }

    /**
     * @brief Inserisce una prenotazione singola.
     * @param[in] nuova la prenotazione da inserire
     * @throws ConflittoPrenotazioneException se l'aula o il docente sono già
     * occupati in quell'orario
     * @post Se non viene lanciata l'eccezione, nuova è nell'archivio.
     */
    public void inserisci(Prenotazione nuova) throws ConflittoPrenotazioneException {
        controllaConflitti(nuova);
        this.archivio.aggiungiPrenotazione(nuova);
    }

    /**
     * @brief Inserisce una prenotazione ricorrente, una occorrenza a settimana
     * fino a dataTermine.
     *
     * Prima crea e controlla tutte le occorrenze, poi le aggiunge all'archivio.
     * Tutte le occorrenze hanno lo stesso idSerie, nuovo.
     *
     * @param[in] prima la prima occorrenza
     * @param[in] dataTermine l'ultima data possibile della serie
     * @return le occorrenze create
     * @throws GestioneException se dataTermine è prima della prima occorrenza,
     * oppure se un'occorrenza non è valida o è in conflitto
     * @post Se viene lanciata l'eccezione, nessuna occorrenza è inserita.
     */
    public List<Prenotazione> inserisciRicorrente(Prenotazione prima, LocalDate dataTermine) throws GestioneException {

        // la data di termine non può precedere la prima occorrenza
        if (dataTermine.isBefore(prima.getData())) {
            throw new DatiNonValidiException("La data di termine deve essere uguale o successiva alla data della prenotazione.");
        }

        List<Prenotazione> prenotazioniRicorrenti = new ArrayList<>();
        int idSerie = nuovoIdSerie();
        LocalDate data = prima.getData();

        while (!data.isAfter(dataTermine)) {
            Prenotazione occorrenza = new Prenotazione(prima.getAula(), prima.getDocente(), prima.getTipo(),
                    prima.getDenominazione(), data, prima.getOraInizio(), prima.getOraFine(), idSerie, dataTermine);
            controllaConflitti(occorrenza);
            prenotazioniRicorrenti.add(occorrenza);
            data = data.plusDays(7);
        }

        Iterator<Prenotazione> i = prenotazioniRicorrenti.iterator();
        while (i.hasNext()) {
            this.archivio.aggiungiPrenotazione(i.next());
        }
        return prenotazioniRicorrenti;
    }

    /**
     * @brief Elimina una prenotazione.
     * @param[in] p la prenotazione da eliminare
     * @post p non è più nell'archivio.
     */
    public void elimina(Prenotazione p) {
        this.archivio.rimuoviPrenotazione(p);
    }

    /**
     * @brief Elimina l'occorrenza indicata e le successive della stessa serie.
     * @param[in] p l'occorrenza da cui iniziare
     * @return il numero di prenotazioni eliminate
     * @throws IllegalArgumentException se p non fa parte di una serie
     * @pre p fa parte di una serie (vedi Prenotazione#isRicorrente).
     * @post Le occorrenze della serie precedenti a p restano nell'archivio.
     */
    public int eliminaSerieDa(Prenotazione p) {
        if (!p.isRicorrente()) {
            throw new IllegalArgumentException("La prenotazione non fa parte di una serie.");
        }

        List<Prenotazione> daEliminare = new ArrayList<>();
        Iterator<Prenotazione> i = this.archivio.getPrenotazioni().iterator();

        while (i.hasNext()) {
            Prenotazione curr = i.next();
            if (curr.getIdSerie() == p.getIdSerie() && !curr.getData().isBefore(p.getData())) {
                daEliminare.add(curr);
            }
        }
        return eliminaTutte(daEliminare);
    }

    /**
     * @brief Conta le prenotazioni future di un docente.
     * @param[in] d il docente
     * @return il numero di prenotazioni del docente che iniziano dopo adesso
     *         (vedi Prenotazione#isFutura)
     */
    public int contaFuture(Docente d) {
        Iterator<Prenotazione> i = this.archivio.getPrenotazioni().iterator();
        int cont = 0;

        while (i.hasNext()) {
            Prenotazione curr = i.next();
            if (d.equals(curr.getDocente()) && curr.isFutura(LocalDateTime.now())) {
                cont++;
            }
        }
        return cont;
    }

    /**
     * @brief Conta le prenotazioni future di un'aula.
     * @param[in] a l'aula
     * @return il numero di prenotazioni dell'aula che iniziano dopo adesso
     *         (vedi Prenotazione#isFutura)
     */
    public int contaFuture(Aula a) {
        Iterator<Prenotazione> i = this.archivio.getPrenotazioni().iterator();
        int cont = 0;

        while (i.hasNext()) {
            Prenotazione curr = i.next();
            if (a.equals(curr.getAula()) && curr.isFutura(LocalDateTime.now())) {
                cont++;
            }
        }
        return cont;
    }

    /**
     * @brief Elimina le prenotazioni future di un docente.
     * @param[in] d il docente
     * @return il numero di prenotazioni eliminate
     * @post Il docente non ha più prenotazioni future; quelle passate restano.
     */
    public int eliminaFuture(Docente d) {
        List<Prenotazione> daEliminare = new ArrayList<>();
        Iterator<Prenotazione> i = this.archivio.getPrenotazioni().iterator();

        while (i.hasNext()) {
            Prenotazione p = i.next();
            if (p.getDocente().equals(d) && p.isFutura(LocalDateTime.now())) {
                daEliminare.add(p);
            }
        }
        return eliminaTutte(daEliminare);
    }

    /**
     * @brief Elimina le prenotazioni future di un'aula.
     * @param[in] a l'aula
     * @return il numero di prenotazioni eliminate
     * @post L'aula non ha più prenotazioni future; quelle passate restano.
     */
    public int eliminaFuture(Aula a) {
        List<Prenotazione> daEliminare = new ArrayList<>();
        Iterator<Prenotazione> i = this.archivio.getPrenotazioni().iterator();

        while (i.hasNext()) {
            Prenotazione p = i.next();
            if (p.getAula().equals(a) && p.isFutura(LocalDateTime.now())) {
                daEliminare.add(p);
            }
        }
        return eliminaTutte(daEliminare);
    }

    /**
     * @brief Elimina dall'archivio tutte le prenotazioni della lista.
     * @param[in] daEliminare le prenotazioni da eliminare
     * @return il numero di prenotazioni eliminate
     */
    private int eliminaTutte(List<Prenotazione> daEliminare) {
        Iterator<Prenotazione> i = daEliminare.iterator();
        while (i.hasNext()) {
            elimina(i.next());
        }
        return daEliminare.size();
    }

    /**
     * @brief Controlla che l'aula e il docente della prenotazione siano liberi.
     * @param[in] nuova la prenotazione da controllare
     * @throws ConflittoPrenotazioneException se l'aula o il docente sono già
     * occupati nell'orario della prenotazione
     * @see #isAulaLibera
     * @see #isDocenteLibero
     */
    private void controllaConflitti(Prenotazione nuova) throws ConflittoPrenotazioneException {
        if (!isAulaLibera(nuova.getAula(), nuova.getData(), nuova.getOraInizio(), nuova.getOraFine())) {
            throw new ConflittoPrenotazioneException("L'aula è già occupata in quell'orario.");
        }
        if (!isDocenteLibero(nuova.getDocente(), nuova.getData(), nuova.getOraInizio(), nuova.getOraFine())) {
            throw new ConflittoPrenotazioneException("Il docente ha già una prenotazione in quell'orario.");
        }
    }

    /**
     * @brief Dice se l'aula non ha prenotazioni sovrapposte nella data e
     * nell'orario indicati.
     * @param[in] aula l'aula da controllare
     * @param[in] data il giorno
     * @param[in] inizio l'ora di inizio della fascia
     * @param[in] fine l'ora di fine della fascia
     * @return true se l'aula è libera
     * @see Prenotazione#orarioSiSovrappone
     */
    private boolean isAulaLibera(Aula aula, LocalDate data, LocalTime inizio, LocalTime fine) {
        Iterator<Prenotazione> i = this.archivio.getPrenotazioni().iterator();

        while (i.hasNext()) {
            Prenotazione p = i.next();
            if (p.getAula().equals(aula)) {
                if (p.orarioSiSovrappone(data, inizio, fine)) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * @brief Dice se il docente non ha prenotazioni sovrapposte nella data e
     * nell'orario indicati.
     * @param[in] docente il docente da controllare
     * @param[in] data il giorno
     * @param[in] inizio l'ora di inizio della fascia
     * @param[in] fine l'ora di fine della fascia
     * @return true se il docente è libero
     * @see Prenotazione#orarioSiSovrappone
     */
    private boolean isDocenteLibero(Docente docente, LocalDate data, LocalTime inizio, LocalTime fine) {
        Iterator<Prenotazione> i = this.archivio.getPrenotazioni().iterator();

        while (i.hasNext()) {
            Prenotazione p = i.next();
            if (p.getDocente().equals(docente)) {
                if (p.orarioSiSovrappone(data, inizio, fine)) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * @brief Restituisce un id di serie non ancora usato.
     * @return l'id di serie più alto presente nell'archivio, più uno
     */
    private int nuovoIdSerie() {
        return trovaIdSerieMassimo() + 1;
    }

    /**
     * @brief Trova l'id di serie più alto presente nell'archivio.
     * @return l'id di serie più alto, 0 (cioè Prenotazione#NESSUNA_SERIE) se
     *         non ci sono serie
     */
    private int trovaIdSerieMassimo() {
        Iterator<Prenotazione> i = this.archivio.getPrenotazioni().iterator();
        int maxIdSerie = 0;

        while (i.hasNext()) {
            Prenotazione p = i.next();
            if (p.getIdSerie() > maxIdSerie) {
                maxIdSerie = p.getIdSerie();
            }
        }
        return maxIdSerie;
    }
}
