package it.unisa.diem.softeng.gestioneprenotazioni.model;

import it.unisa.diem.softeng.gestioneprenotazioni.exception.DatiNonValidiException;
import it.unisa.diem.softeng.gestioneprenotazioni.exception.ElementoDuplicatoException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * @brief Gestisce le aule: ricerca, inserimento, modifica, eliminazione
 * e conteggio delle prenotazioni future associate.
 *
 * @author Vincenzo D'Amore
 */
public class GestoreAule {

    private final Archivio archivio;
    private final GestorePrenotazioni gestorePrenotazioni;

    /**
     * @brief Crea il gestore delle aule.
     * @param archivio l'archivio che contiene i dati
     * @param gestorePrenotazioni il gestore utilizzato per le prenotazioni delle aule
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
     * @brief Cerca le aule il cui nome o codice contiene il testo indicato.
     * @param testo il testo da cercare (case-insensitive)
     * @return le aule che corrispondono alla ricerca
     */
    public List<Aula> cerca(String testo) {
        List<Aula> trovate = new ArrayList<>();
        Iterator<Aula> i = this.archivio.getAule().iterator();

        while (i.hasNext()) {
            Aula a = i.next();
            if (a.getNome().toLowerCase().contains(testo.toLowerCase())
                    || a.getCodice().toLowerCase().contains(testo.toLowerCase())) {
                trovate.add(a);
            }
        }
        return trovate;
    }

    /**
     * @brief Cerca le aule con una capienza almeno pari a quella indicata.
     * @param capienzaMinima la capienza minima richiesta
     * @return le aule che rispettano il requisito di capienza
     */
    public List<Aula> cercaPerCapienza(int capienzaMinima) {
        List<Aula> trovate = new ArrayList<>();
        Iterator<Aula> i = this.archivio.getAule().iterator();

        while (i.hasNext()) {
            Aula a = i.next();
            if (a.getCapienza() >= capienzaMinima) {
                trovate.add(a);
            }
        }
        return trovate;
    }

    /**
     * @brief Aggiunge una nuova aula.
     * @param nuova l'aula da aggiungere
     * @throws ElementoDuplicatoException se il codice dell'aula è già presente
     */
    public void aggiungi(Aula nuova) throws ElementoDuplicatoException {
        if (esisteCodice(nuova.getCodice())) {
            throw new ElementoDuplicatoException("Il codice " + nuova.getCodice() + " è già usato da un'altra aula.");
        }
        this.archivio.aggiungiAula(nuova);
    }

    /**
     * @brief Modifica i dati di un'aula esistente.
     * @param aula l'aula da modificare
     * @param codice il nuovo codice
     * @param nome il nuovo nome
     * @param edificio il nuovo edificio
     * @param piano il nuovo piano
     * @param capienza la nuova capienza
     * @throws ElementoDuplicatoException se il nuovo codice è già usato da un'altra aula
     * @throws DatiNonValidiException se i dati inseriti non sono validi
     */
    public void modifica(Aula aula, String codice, String nome, String edificio, int piano, int capienza)
            throws ElementoDuplicatoException, DatiNonValidiException {
        if (!codice.equalsIgnoreCase(aula.getCodice()) && esisteCodice(codice)) {
            throw new ElementoDuplicatoException("Il codice " + codice + " è già usato da un'altra aula.");
        }
        aula.aggiornaDati(codice, nome, edificio, piano, capienza);
    }

    /**
     * @brief Conta le prenotazioni future di un'aula.
     * @param aula l'aula
     * @return il numero di prenotazioni future
     */
    public int contaPrenotazioniFuture(Aula aula) {
        return this.gestorePrenotazioni.contaFuture(aula);
    }

    /**
     * @brief Elimina un'aula e le sue prenotazioni future.
     * @param aula l'aula da eliminare
     * @return il numero di prenotazioni future eliminate
     */
    public int elimina(Aula aula) {
        int eliminate = this.gestorePrenotazioni.eliminaFuture(aula);
        this.archivio.rimuoviAula(aula);
        return eliminate;
    }

    /**
     * Dice se esiste già un'aula con il codice indicato (case-insensitive).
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
}