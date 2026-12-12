/**
 * @file GestoreDocenti.java
 * @brief Classe GestoreDocenti del package model.
 *
 * @author Giuseppe Guerriero
 */
package it.unisa.diem.softeng.gestioneprenotazioni.model;

import it.unisa.diem.softeng.gestioneprenotazioni.exception.DatiNonValidiException;
import it.unisa.diem.softeng.gestioneprenotazioni.exception.ElementoDuplicatoException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * @brief Gestisce i docenti: ricerca, inserimento, modifica ed eliminazione.
 *
 * Quando elimina un docente, elimina anche le sue prenotazioni future (lo fa
 * con GestorePrenotazioni).
 *
 * @invariant Nell'archivio non ci sono due docenti con la stessa e-mail
 *            (senza distinguere maiuscole e minuscole).
 */
public class GestoreDocenti {

    private final Archivio archivio;                       ///< L'archivio che contiene i docenti.
    private final GestorePrenotazioni gestorePrenotazioni; ///< Serve per contare ed eliminare le prenotazioni future di un docente.

    /**
     * @brief Crea il gestore dei docenti.
     * @param[in] archivio l'archivio che contiene i dati
     * @param[in] gestorePrenotazioni il gestore delle prenotazioni
     */
    public GestoreDocenti(Archivio archivio, GestorePrenotazioni gestorePrenotazioni) {
        this.archivio = archivio;
        this.gestorePrenotazioni = gestorePrenotazioni;
    }

    /**
     * @brief Restituisce tutti i docenti.
     * @return la lista dei docenti, ordinata per cognome, nome ed e-mail
     */
    public List<Docente> getDocenti() {
        return archivio.getDocenti();
    }

    /**
     * @brief Cerca i docenti il cui cognome o e-mail contiene il testo
     * indicato.
     *
     * La ricerca non distingue maiuscole e minuscole.
     *
     * @param[in] s il testo da cercare
     * @return i docenti trovati; una lista vuota se nessuno corrisponde
     */
    public List<Docente> cerca(String s) {
        Iterator<Docente> i = this.archivio.getDocenti().iterator();
        List<Docente> trovati = new ArrayList<>();
        while (i.hasNext()) {
            Docente d = i.next();
            if (d.getCognome().toLowerCase().contains(s.toLowerCase())
                    || d.getEmail().toLowerCase().contains(s.toLowerCase())) {
                trovati.add(d);
            }
        }
        return trovati;
    }

    /**
     * @brief Aggiunge un nuovo docente.
     *
     * Il docente è un duplicato se nell'archivio ce n'è già uno uguale
     * secondo Docente#equals, cioè con la stessa e-mail.
     *
     * @param[in] nuovo il docente da aggiungere
     * @throws ElementoDuplicatoException se l'e-mail è già assegnata a un altro
     * docente
     * @post Se non viene lanciata l'eccezione, il docente è presente
     *       nell'archivio e la lista dei docenti resta ordinata.
     */
    public void aggiungi(Docente nuovo) throws ElementoDuplicatoException {
        if (archivio.getDocenti().contains(nuovo)) {
            throw new ElementoDuplicatoException("Non è possibile aggiungere il docente " + nuovo
                    + " perché l'email " + nuovo.getEmail() + " è già assegnata a un altro docente.");
        }
        archivio.aggiungiDocente(nuovo);
    }

    /**
     * @brief Modifica i dati di un docente esistente e riordina la lista dei docenti.
     *
     * Il controllo sull'e-mail duplicata si fa solo se l'e-mail viene modificata.
     *
     * @param[inout] docente il docente da modificare; alla fine ha i nuovi dati
     * @param[in] email la nuova e-mail
     * @param[in] nome il nuovo nome
     * @param[in] cognome il nuovo cognome
     * @throws ElementoDuplicatoException se la nuova e-mail è già assegnata a
     * un altro docente
     * @throws DatiNonValidiException se i nuovi dati non sono validi
     * @pre docente è presente nell'archivio.
     * @post Se non viene lanciata un'eccezione, il docente ha i nuovi dati e la
     *       lista dei docenti resta ordinata; altrimenti il docente resta com'era.
     */
    public void modifica(Docente docente, String email, String nome, String cognome)
            throws ElementoDuplicatoException, DatiNonValidiException {
        if (!email.equalsIgnoreCase(docente.getEmail()) && esisteEmail(email)) {
            throw new ElementoDuplicatoException("Non è possibile modificare il docente " + docente
                    + " perché l'email " + email + " è già assegnata a un altro docente.");
        }
        docente.aggiornaDati(email, cognome, nome);
        archivio.riordinaDocenti();
    }

    /**
     * @brief Conta le prenotazioni future di un docente, per l'avviso prima
     * dell'eliminazione.
     * @param[in] docente il docente
     * @return il numero di prenotazioni future
     * @see GestorePrenotazioni#contaFuture
     */
    public int contaPrenotazioniFuture(Docente docente) {
        return this.gestorePrenotazioni.contaFuture(docente);
    }

    /**
     * @brief Elimina un docente e le sue prenotazioni future.
     * @param[in] docente il docente da eliminare
     * @return il numero di prenotazioni eliminate
     * @pre docente è presente nell'archivio.
     * @post Il docente e le sue prenotazioni future non sono più nell'archivio;
     *       le prenotazioni passate restano.
     */
    public int elimina(Docente docente) {
        int numeroPrenotazioniEliminate = this.gestorePrenotazioni.eliminaFuture(docente);
        archivio.rimuoviDocente(docente);
        return numeroPrenotazioniEliminate;
    }

    /**
     * @brief Dice se esiste già un docente con l'e-mail indicata, senza
     * distinguere le maiuscole.
     * @param[in] email l'e-mail da cercare
     * @return true se l'e-mail è già usata, false altrimenti
     */
    private boolean esisteEmail(String email) {
        Iterator<Docente> i = this.archivio.getDocenti().iterator();
        while (i.hasNext()) {
            Docente d = i.next();
            if (email.equalsIgnoreCase(d.getEmail())) {
                return true;
            }
        }
        return false;
    }
}
