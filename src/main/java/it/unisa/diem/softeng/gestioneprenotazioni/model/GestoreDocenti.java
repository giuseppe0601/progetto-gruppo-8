package it.unisa.diem.softeng.gestioneprenotazioni.model;

import it.unisa.diem.softeng.gestioneprenotazioni.exception.DatiNonValidiException;
import it.unisa.diem.softeng.gestioneprenotazioni.exception.ElementoDuplicatoException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * @brief Gestisce i docenti: ricerca, inserimento, modifica ed eliminazione.
 *
 * Quando un docente viene eliminato, elimina anche le sue prenotazioni future
 * tramite il GestorePrenotazioni.
 *
 * @author giuseppeguerriero
 */
public class GestoreDocenti {

    private final Archivio archivio;                       ///< L'archivio che contiene i docenti.
    private final GestorePrenotazioni gestorePrenotazioni; ///< Usato per le prenotazioni associate ai docenti.

    /**
     * @brief Crea il gestore dei docenti.
     * @param archivio l'archivio che contiene i dati
     * @param gestorePrenotazioni il gestore delle prenotazioni
     */
    public GestoreDocenti(Archivio archivio, GestorePrenotazioni gestorePrenotazioni) {
        this.archivio = archivio;
        this.gestorePrenotazioni = gestorePrenotazioni;
    }

    /**
     * @brief Restituisce tutti i docenti.
     * @return la lista dei docenti
     */
    public List<Docente> getDocenti() {
        return archivio.getDocenti();
    }

    /**
     * @brief Cerca i docenti il cui nome, cognome o e-mail contiene il testo
     * indicato.
     *
     * La ricerca non distingue maiuscole e minuscole.
     *
     * @param s il testo da cercare
     * @return i docenti trovati; una lista vuota se nessuno corrisponde
     */
    public List<Docente> cerca(String s) {
        Iterator<Docente> i = this.archivio.getDocenti().iterator();
        List<Docente> trovati = new ArrayList<>();
        while (i.hasNext()) {
            Docente d = i.next();
            if (d.getNome().toLowerCase().contains(s.toLowerCase())
                    || d.getCognome().toLowerCase().contains(s.toLowerCase())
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
     * secondo equals, cioè con la stessa e-mail.
     *
     * @param nuovo il docente da aggiungere
     * @post il docente è presente nell'archivio e la lista dei docenti resta ordinata
     * @throws ElementoDuplicatoException se l'e-mail è già assegnata a un altro
     * docente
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
     * Il controllo sull'e-mail duplicata si fa solo se l'e-mail viene modificata
     *
     * @pre docente è presente nell'archivio
     * @post il docente ha i nuovi dati e la lista dei docenti resta ordinata
     * @param docente il docente da modificare
     * @param email la nuova e-mail
     * @param nome il nuovo nome
     * @param cognome il nuovo cognome
     * @throws ElementoDuplicatoException se la nuova e-mail è già assegnata a
     * un altro docente
     * @throws DatiNonValidiException se i nuovi dati non sono validi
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
     * @param docente il docente
     * @return il numero di prenotazioni future
     */
    public int contaPrenotazioniFuture(Docente docente) {
        return this.gestorePrenotazioni.contaFuture(docente);
    }

    /**
     * @brief Elimina un docente e le sue prenotazioni future.
     * @pre docente è presente nell'archivio
     * @post il docente e le sue prenotazioni future non sono più nell'archivio
     * @param docente il docente da eliminare
     * @return il numero di prenotazioni eliminate
     */
    public int elimina(Docente docente) {
        int numeroPrenotazioniEliminate = this.gestorePrenotazioni.eliminaFuture(docente);
        archivio.rimuoviDocente(docente);
        return numeroPrenotazioniEliminate;
    }

    /**
     * @brief Dice se esiste già un docente con l'e-mail indicata, senza
     * distinguere le maiuscole.
     * @param email l'e-mail da cercare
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
