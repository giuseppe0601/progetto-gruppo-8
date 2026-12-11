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
 * @author Vincenzo D'Amore
 */
public class GestorePrenotazioni {

    private final Archivio archivio;

    /**
     * @brief Crea il gestore delle prenotazioni.
     * @param archivio l'archivio che contiene i dati
     */
    public GestorePrenotazioni(Archivio archivio) {
        this.archivio = archivio;
    }

    /**
     * @brief Restituisce tutte le prenotazioni.
     * @return la lista delle prenotazioni
     */
    public List<Prenotazione> getPrenotazioni() {
        return this.archivio.getPrenotazioni();
    }

    /**
     * @brief Filtra le prenotazioni per aula e/o docente.
     * @param aula l'aula, oppure null per non filtrare per aula
     * @param docente il docente, oppure null per non filtrare per docente
     * @return le prenotazioni che rispettano i filtri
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
     * @param data la data
     * @param inizio l'ora di inizio
     * @param fine l'ora di fine
     * @return le aule senza prenotazioni sovrapposte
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
     * @param nuova la prenotazione da inserire
     * @throws ConflittoPrenotazioneException se l'aula o il docente sono già
     * occupati in quell'orario
     */
    public void inserisci(Prenotazione nuova) throws ConflittoPrenotazioneException {
        controllaConflitti(nuova);
        this.archivio.aggiungiPrenotazione(nuova);
    }

    /**
     * @brief Inserisce una prenotazione ricorrente, una occorrenza a settimana
     * fino a dataTermine.
     *
     * Se anche una sola occorrenza è in conflitto, non viene inserita nessuna
     * occorrenza.
     *
     * @param prima la prima occorrenza
     * @param dataTermine l'ultima data possibile della serie
     * @return le occorrenze create
     * @throws GestioneException se un'occorrenza non è valida o è in conflitto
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
     * @param p la prenotazione da eliminare
     */
    public void elimina(Prenotazione p) {
        this.archivio.rimuoviPrenotazione(p);
    }

    /**
     * @brief Elimina l'occorrenza indicata e le successive della stessa serie.
     * @pre p fa parte di una serie (idSerie diverso da 0)
     * @param p l'occorrenza da cui iniziare
     * @return il numero di prenotazioni eliminate
     * @throws IllegalArgumentException se p non fa parte di una serie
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
     * @param d il docente
     * @return il numero di prenotazioni future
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
     * @param a l'aula
     * @return il numero di prenotazioni future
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
     * @param d il docente
     * @return il numero di prenotazioni eliminate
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
     * @param a l'aula
     * @return il numero di prenotazioni eliminate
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
     * Elimina le prenotazioni della lista e restituisce quante sono.
     */
    private int eliminaTutte(List<Prenotazione> daEliminare) {
        Iterator<Prenotazione> i = daEliminare.iterator();
        while (i.hasNext()) {
            elimina(i.next());
        }
        return daEliminare.size();
    }

    /**
     * Lancia l'eccezione se l'aula o il docente sono già occupati nell'orario
     * della prenotazione.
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
     * Dice se l'aula non ha prenotazioni sovrapposte nella data e nell'orario
     * indicati.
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
     * Dice se il docente non ha prenotazioni sovrapposte nella data e
     * nell'orario indicati.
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
     * Restituisce un id di serie non ancora usato.
     */
    private int nuovoIdSerie() {
        return trovaIdSerieMassimo() + 1;
    }

    /**
     * Restituisce l'id di serie più alto presente nell'archivio, 0 se non ci
     * sono serie.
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
