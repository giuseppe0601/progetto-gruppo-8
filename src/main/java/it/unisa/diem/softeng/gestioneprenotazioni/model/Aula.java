/**
 * @file Aula.java
 * @brief Classe Aula del package model.
 *
 * @author Giuseppe Guerriero
 */
package it.unisa.diem.softeng.gestioneprenotazioni.model;

import it.unisa.diem.softeng.gestioneprenotazioni.exception.DatiNonValidiException;
import java.io.Serializable;

/**
 * @brief Rappresenta un'aula dell'università che può essere prenotata.
 *
 * Un'aula è identificata dal suo codice, che è unico nell'archivio. Oltre al
 * codice contiene il nome, l'edificio, il piano e la capienza. Il pulsante di
 * conferma resta disattivato finché i campi sono vuoti; qui si controlla che
 * codice, nome ed edificio non contengano solo spazi.
 *
 * @invariant La capienza è sempre maggiore di zero.
 * @invariant Codice, nome ed edificio non contengono solo spazi.
 */
public class Aula implements Serializable {

    /**
     * @brief Codice univoco dell'aula.
     */
    private String codice;

    /**
     * @brief Nome dell'aula.
     */
    private String nome;

    /**
     * @brief Edificio in cui si trova l'aula.
     */
    private String edificio;

    /**
     * @brief Piano dell'edificio in cui si trova l'aula.
     */
    private int piano;

    /**
     * @brief Numero massimo di posti dell'aula, sempre maggiore di zero.
     */
    private int capienza;

    /**
     * @brief Crea una nuova aula con i dati indicati.
     *
     * I controlli li fa #aggiornaDati, che il costruttore richiama: così sono
     * scritti in un posto solo.
     *
     * @param[in] codice codice univoco dell'aula
     * @param[in] nome nome dell'aula
     * @param[in] edificio edificio in cui si trova l'aula
     * @param[in] piano piano in cui si trova l'aula
     * @param[in] capienza numero di posti, deve essere maggiore di zero
     * @throws DatiNonValidiException se la capienza è minore o uguale a zero o
     * se codice, nome o edificio contengono solo spazi
     * @post L'aula ha i dati indicati.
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
     * @return il numero di posti dell'aula, maggiore di zero
     */
    public int getCapienza() {
        return capienza;
    }

    /**
     * @brief Aggiorna tutti i dati dell'aula.
     *
     * Prima controlla capienza, codice, nome ed edificio, poi assegna i valori.
     * È final perché lo chiama il costruttore.
     *
     * @param[in] codice nuovo codice dell'aula
     * @param[in] nome nuovo nome dell'aula
     * @param[in] edificio nuovo edificio
     * @param[in] piano nuovo piano
     * @param[in] capienza nuova capienza, deve essere maggiore di zero
     * @throws DatiNonValidiException se la capienza è minore o uguale a zero o
     * se codice, nome o edificio contengono solo spazi
     * @post Se non viene lanciata l'eccezione l'aula ha i nuovi dati,
     * altrimenti resta com'era.
     */
    final void aggiornaDati(String codice, String nome, String edificio, int piano, int capienza)
            throws DatiNonValidiException {
        if (capienza <= 0) {
            throw new DatiNonValidiException("La capienza deve essere un numero maggiore di zero.");
        }
        if (codice.trim().isEmpty()) {
            throw new DatiNonValidiException("Formato codice non valido, il campo codice non può contenere solo spazi");
        }
        if (nome.trim().isEmpty()) {
            throw new DatiNonValidiException("Formato nome non valido, il campo nome non può contenere solo spazi");
        }
        if (edificio.trim().isEmpty()) {
            throw new DatiNonValidiException("Formato edificio non valido, il campo edificio non può contenere solo spazi");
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
     * @param[in] obj l'oggetto da confrontare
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
     * @brief Restituisce un codice hash coerente con #equals.
     * @return l'hash del codice in minuscolo
     */
    @Override
    public int hashCode() {

        return this.codice.toLowerCase().hashCode();

    }

    /**
     * @brief Restituisce l'aula in forma leggibile, per tabelle e menu a
     * tendina.
     * @return il testo "codice - nome"
     */
    @Override
    public String toString() {
        return this.codice + " - " + this.nome;
    }

}
