/**
 * @file GestoreAule.java
 * @brief Classe GestoreAule del package model.
 *
 * @author Vincenzo D'Amore
 */
package it.unisa.diem.softeng.gestioneprenotazioni.model;

import it.unisa.diem.softeng.gestioneprenotazioni.exception.DatiNonValidiException;
import it.unisa.diem.softeng.gestioneprenotazioni.exception.ElementoDuplicatoException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * @brief Gestisce le aule: ricerca, inserimento, modifica, eliminazione e
 * conteggio delle prenotazioni future associate.
 *
 * Quando elimina un'aula, elimina anche le sue prenotazioni future (lo fa con
 * GestorePrenotazioni).
 *
 * @invariant Nell'archivio non ci sono due aule con lo stesso codice (senza
 * distinguere maiuscole e minuscole).
 */
public class GestoreAule {

    /**
     * @brief L'archivio che contiene le aule.
     */
    private final Archivio archivio;
    /**
     * @brief Serve per contare ed eliminare le prenotazioni future di un'aula.
     */
    private final GestorePrenotazioni gestorePrenotazioni;

    /**
     * @brief Crea il gestore delle aule.
     * @param[in] archivio l'archivio che contiene i dati
     * @param[in] gestorePrenotazioni il gestore delle prenotazioni
     */
    public GestoreAule(Archivio archivio, GestorePrenotazioni gestorePrenotazioni) {
        this.archivio = archivio;
        this.gestorePrenotazioni = gestorePrenotazioni;
    }

    /**
     * @brief Restituisce tutte le aule.
     * @return la lista delle aule
     */
    public List<Aula> getAule() {
        return this.archivio.getAule();
    }

    /**
     * @brief Cerca le aule che rispettano tutti i criteri indicati.
     *
     * Un'aula viene restituita solo se il nome contiene nome, il codice
     * contiene codice e la capienza è almeno capienzaMinima. Il confronto non
     * distingue maiuscole e minuscole. Un testo vuoto o una capienza pari a 0
     * non filtrano niente, quindi con tutti i criteri vuoti vengono restituite
     * tutte le aule.
     *
     * @param[in] nome il testo da cercare nel nome dell'aula
     * @param[in] codice il testo da cercare nel codice dell'aula
     * @param[in] capienzaMinima la capienza minima richiesta
     * @return le aule che rispettano tutti i criteri; una lista vuota se
     * nessuna li rispetta
     * @see #contiene
     */
    public List<Aula> cerca(String nome, String codice, int capienzaMinima) {
        List<Aula> trovate = new ArrayList<>();
        Iterator<Aula> i = this.archivio.getAule().iterator();

        while (i.hasNext()) {
            Aula a = i.next();
            if (contiene(a.getNome(), nome) && contiene(a.getCodice(), codice)
                    && a.getCapienza() >= capienzaMinima) {
                trovate.add(a);
            }
        }
        return trovate;
    }

    /**
     * @brief Aggiunge una nuova aula.
     * @param[in] nuova l'aula da aggiungere
     * @throws ElementoDuplicatoException se il codice dell'aula è già presente
     * @post Se non viene lanciata l'eccezione, l'aula è presente nell'archivio.
     */
    public void aggiungi(Aula nuova) throws ElementoDuplicatoException {
        if (esisteCodice(nuova.getCodice())) {
            throw new ElementoDuplicatoException("Il codice " + nuova.getCodice() + " è già usato da un'altra aula.");
        }
        this.archivio.aggiungiAula(nuova);
    }

    /**
     * @brief Modifica i dati di un'aula esistente.
     *
     * Il controllo sul codice duplicato si fa solo se il codice viene
     * modificato.
     *
     * @param[inout] aula l'aula da modificare; alla fine ha i nuovi dati
     * @param[in] codice il nuovo codice
     * @param[in] nome il nuovo nome
     * @param[in] edificio il nuovo edificio
     * @param[in] piano il nuovo piano
     * @param[in] capienza la nuova capienza, maggiore di zero
     * @throws ElementoDuplicatoException se il nuovo codice è già usato da
     * un'altra aula
     * @throws DatiNonValidiException se i dati inseriti non sono validi
     * @pre aula è presente nell'archivio.
     * @post Se viene lanciata un'eccezione, l'aula resta com'era.
     */
    public void modifica(Aula aula, String codice, String nome, String edificio, int piano, int capienza)
            throws ElementoDuplicatoException, DatiNonValidiException {
        if (!codice.equalsIgnoreCase(aula.getCodice()) && esisteCodice(codice)) {
            throw new ElementoDuplicatoException("Il codice " + codice + " è già usato da un'altra aula.");
        }
        aula.aggiornaDati(codice, nome, edificio, piano, capienza);
    }

    /**
     * @brief Conta le prenotazioni future di un'aula, per l'avviso prima
     * dell'eliminazione.
     * @param[in] aula l'aula
     * @return il numero di prenotazioni future
     * @see GestorePrenotazioni#contaFuture
     */
    public int contaPrenotazioniFuture(Aula aula) {
        return this.gestorePrenotazioni.contaFuture(aula);
    }

    /**
     * @brief Elimina un'aula e le sue prenotazioni future.
     * @param[in] aula l'aula da eliminare
     * @return il numero di prenotazioni future eliminate
     * @pre aula è presente nell'archivio.
     * @post L'aula e le sue prenotazioni future non sono più nell'archivio; le
     * prenotazioni passate restano.
     */
    public int elimina(Aula aula) {
        int eliminate = this.gestorePrenotazioni.eliminaFuture(aula);
        this.archivio.rimuoviAula(aula);
        return eliminate;
    }

    /**
     * @brief Dice se esiste già un'aula con il codice indicato, senza
     * distinguere le maiuscole.
     * @param[in] codice il codice da cercare
     * @return true se il codice è già usato, false altrimenti
     */
    private boolean esisteCodice(String codice) {
        Iterator<Aula> i = this.archivio.getAule().iterator();

        while (i.hasNext()) {
            Aula a = i.next();
            if (a.getCodice().equalsIgnoreCase(codice)) {
                return true;
            }
        }
        return false;
    }

    /**
     * @brief Controlla se un valore contiene il testo indicato.
     *
     * Il confronto non distingue maiuscole e minuscole. Se il testo è vuoto il
     * metodo restituisce sempre true.
     *
     * @param[in] valore il valore in cui cercare, ad esempio il nome dell'aula
     * @param[in] testo il testo da cercare
     * @return true se valore contiene testo, false altrimenti
     */
    private boolean contiene(String valore, String testo) {
        return valore.toLowerCase().contains(testo.toLowerCase());
    }

}
