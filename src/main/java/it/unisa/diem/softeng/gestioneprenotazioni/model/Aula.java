package it.unisa.diem.softeng.gestioneprenotazioni.model;

import it.unisa.diem.softeng.gestioneprenotazioni.exception.DatiNonValidiException;
import java.io.Serializable;

/**
 * @brief Rappresenta un'aula dell'università che può essere prenotata.
 *
 * Un'aula è identificata dal suo codice, che è unico nell'archivio. Oltre al
 * codice contiene il nome, l'edificio, il piano e la capienza. I campi vuoti
 * non vengono controllati qui, perché nell'interfaccia il pulsante di conferma
 * resta disattivato finché non sono tutti compilati.
 *
 * @author giuseppeguerriero
 */
public class Aula implements Serializable {

    /**
     * Codice univoco dell'aula (per esempio "P1").
     */
    private String codice;

    /**
     * Nome descrittivo dell'aula.
     */
    private String nome;

    /**
     * Edificio in cui si trova l'aula.
     */
    private String edificio;

    /**
     * Piano dell'edificio in cui si trova l'aula.
     */
    private int piano;

    /**
     * Numero massimo di posti dell'aula, sempre maggiore di zero.
     */
    private int capienza;

    /**
     * @brief Crea una nuova aula con i dati indicati.
     *
     * Il costruttore usa aggiornaDati, così i controlli sui dati sono
     * effettuati in un altro metodo.
     *
     * @param codice codice univoco dell'aula
     * @param nome nome dell'aula
     * @param edificio edificio in cui si trova l'aula
     * @param piano piano in cui si trova l'aula
     * @param capienza numero di posti, deve essere maggiore di zero
     * @throws DatiNonValidiException se la capienza è minore o uguale a zero
     */
    public Aula(String codice, String nome, String edificio, int piano, int capienza) throws DatiNonValidiException {
        aggiornaDati(codice, nome, edificio, piano, capienza);
    }

    /**
     * @brief Restituisce il codice dell'aula.
     * @return il codice univoco dell'aula
     */
    public String getCodice() {
        return codice;
    }

    /**
     * @brief Restituisce il nome dell'aula.
     * @return il nome dell'aula
     */
    public String getNome() {
        return nome;
    }

    /**
     * @brief Restituisce l'edificio in cui si trova l'aula.
     * @return il nome dell'edificio
     */
    public String getEdificio() {
        return edificio;
    }

    /**
     * @brief Restituisce il piano in cui si trova l'aula.
     * @return il piano dell'edificio
     */
    public int getPiano() {
        return piano;
    }

    /**
     * @brief Restituisce la capienza dell'aula.
     * @return il numero di posti dell'aula
     */
    public int getCapienza() {
        return capienza;
    }

    /**
     * @brief Aggiorna tutti i dati dell'aula.
     *
     * Prima controlla che la capienza sia valida e solo dopo assegna i nuovi
     * valori: se il controllo fallisce, l'aula resta com'era. Il metodo è final
     * perché viene chiamato dal costruttore.
     *
     * @param codice nuovo codice dell'aula
     * @param nome nuovo nome dell'aula
     * @param edificio nuovo edificio
     * @param piano nuovo piano
     * @param capienza nuova capienza, deve essere maggiore di zero
     * @throws DatiNonValidiException se la capienza è minore o uguale a zero
     */
    public final void aggiornaDati(String codice, String nome, String edificio, int piano, int capienza)
            throws DatiNonValidiException {
        if (capienza <= 0) {
            throw new DatiNonValidiException("La capienza deve essere un numero maggiore di zero.");
        }
        this.codice = codice;
        this.nome = nome;
        this.edificio = edificio;
        this.piano = piano;
        this.capienza = capienza;

    }

    /**
     * @brief Due aule sono uguali se hanno lo stesso codice.
     *
     * Il confronto non distingue tra maiuscole e minuscole.
     *
     * @param obj l'oggetto da confrontare
     * @return true se obj è un'Aula con lo stesso codice
     */
    @Override
    public boolean equals(Object obj) {

        if (this == obj) {
            return true;
        }

        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }

        Aula a = (Aula) obj;

        return codice.equalsIgnoreCase(a.codice);
    }

    /**
     * @brief Restituisce un codice hash coerente con equals.
     * @return l'hash del codice in minuscolo
     */
    @Override
    public int hashCode() {

        return this.codice.toLowerCase().hashCode();

    }

    @Override
    public String toString() {
        return this.codice + " - " + this.nome;
    }

}
