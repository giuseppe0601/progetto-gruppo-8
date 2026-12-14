/**
 * @file Docente.java
 * @brief Classe Docente del package model.
 *
 * @author Lorenzo Cerciello
 */
package it.unisa.diem.softeng.gestioneprenotazioni.model;

import it.unisa.diem.softeng.gestioneprenotazioni.exception.DatiNonValidiException;
import java.io.Serializable;

/**
 * @brief Rappresenta un docente del dipartimento universitario.
 *
 * Un docente è identificato dalla sua e-mail istituzionale, che è unica
 * nell'archivio (lo controlla GestoreDocenti). Oltre all'e-mail contiene il
 * nome e il cognome. I campi vuoti non vengono controllati qui, perché
 * nell'interfaccia il pulsante di conferma resta disattivato finché non sono
 * tutti compilati.
 *
 * @invariant L'e-mail rispetta il formato inizialeNome.cognome@unisa.it (vedi
 * #controllaEmail).
 */
public class Docente implements Comparable<Docente>, Serializable {

    /**
     * @brief Nome del docente.
     */
    private String nome;
    /**
     * @brief Cognome del docente.
     */
    private String cognome;
    /**
     * @brief E-mail istituzionale univoca del docente (esempio
     * m.rossi@unisa.it).
     */
    private String email;

    /**
     * @brief Crea un nuovo docente con i dati indicati.
     *
     * I controlli li fa #aggiornaDati, che il costruttore richiama: così sono
     * scritti in un posto solo.
     *
     * @param[in] email e-mail istituzionale del docente
     * @param[in] cognome cognome del docente
     * @param[in] nome nome del docente
     * @throws DatiNonValidiException se il formato dell'e-mail non è valido
     * @post Il docente ha i dati indicati.
     */
    public Docente(String email, String cognome, String nome) throws DatiNonValidiException {
        aggiornaDati(email, cognome, nome);
    }

    /**
     * @brief Restituisce il nome del docente.
     * @return il nome del docente
     */
    public String getNome() {
        return this.nome;
    }

    /**
     * @brief Restituisce il cognome del docente.
     * @return il cognome del docente
     */
    public String getCognome() {
        return this.cognome;
    }

    /**
     * @brief Restituisce l'e-mail istituzionale del docente.
     * @return l'indirizzo e-mail istituzionale del docente
     */
    public String getEmail() {
        return this.email;
    }

    /**
     * @brief Controlla che l'e-mail rispetti il formato istituzionale.
     *
     * Verifica che l'indirizzo corrisponda al modello
     * inizialeNome.cognome@unisa.it, scritto in minuscolo; dopo il cognome sono
     * ammesse delle cifre.
     *
     * @param[in] email indirizzo e-mail da controllare
     * @throws DatiNonValidiException se il formato dell'e-mail non è valido
     */
    public void controllaEmail(String email) throws DatiNonValidiException {
        if (!email.trim().matches("^[a-z]\\.[a-z]+[0-9]*@unisa\\.it$")) {
            throw new DatiNonValidiException("Formato email non valido, deve rispettare il modello: inizialeNome.cognome@unisa.it");
        }
    }

    /**
     * @brief Aggiorna tutti i dati del docente.
     *
     * Verifica innanzitutto che nome e cognome non siano vuoti o composti solo
     * da spazi e non contengano cifre numeriche, assegnandoli poi al docente;
     * infine controlla che l'e-mail sia valida (vedi #controllaEmail) e la
     * aggiorna.
     *
     * @param[in] email nuova e-mail istituzionale del docente
     * @param[in] cognome nuovo cognome del docente
     * @param[in] nome nuovo nome del docente
     * @throws DatiNonValidiException se nome o cognome sono vuoti/composti solo
     * da spazi, se contengono cifre numeriche oppure se l'e-mail non è valida
     * @post Se non viene lanciata alcuna eccezione il docente ha i nuovi dati;
     * in caso di eccezione su cognome, nome è già stato aggiornato; in caso di
     * eccezione su email, nome e cognome sono già stati aggiornati mentre
     * l'e-mail resta invariata.
     */
    void aggiornaDati(String email, String cognome, String nome) throws DatiNonValidiException {
        if (nome.trim().isEmpty()) {
            throw new DatiNonValidiException("Formato nome non valido, il campo nome non può essere vuoto");
        }
        if (cognome.trim().isEmpty()) {
            throw new DatiNonValidiException("Formato cognome non valido, il campo cognome non può essere vuoto");
        }
        if (nome.matches(".*\\d.*")) {
            throw new DatiNonValidiException("Formato nome non valido, il nome non può contenere numeri");
        }
        if (cognome.matches(".*\\d.*")) {
            throw new DatiNonValidiException("Formato cognome non valido, il cognome non può contenere numeri");
        }
        controllaEmail(email);
        this.nome = nome;
        this.cognome = cognome;
        this.email = email;
    }

    /**
     * @brief Confronta due docenti in ordine alfabetico.
     *
     * Guarda prima il cognome, poi il nome e, tra omonimi, l'e-mail. Maiuscole
     * e minuscole non contano.
     *
     * @param[in] d il docente da confrontare
     * @return un valore negativo, zero o positivo se questo docente precede, è
     * uguale o segue d nell'ordine alfabetico
     */
    @Override
    public int compareTo(Docente d) {
        int comparazione = this.cognome.compareToIgnoreCase(d.cognome);
        if (comparazione != 0) {
            return comparazione;
        }
        comparazione = this.nome.compareToIgnoreCase(d.nome);
        if (comparazione != 0) {
            return comparazione;
        }
        return this.email.compareToIgnoreCase(d.email);
    }

    /**
     * @brief Due docenti sono uguali se hanno la stessa e-mail.
     *
     * Il confronto non distingue tra maiuscole e minuscole.
     *
     * @param[in] o l'oggetto da confrontare
     * @return true se o è un Docente con la stessa e-mail
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Docente d = (Docente) o;
        return this.email.equalsIgnoreCase(d.email);
    }

    /**
     * @brief Restituisce un codice hash coerente con #equals.
     * @return il codice hash dell'e-mail in minuscolo
     */
    @Override
    public int hashCode() {
        return this.email.toLowerCase().hashCode();
    }

    /**
     * @brief Restituisce nome e cognome, per i menu a tendina e i messaggi.
     *
     * @return il testo "nome cognome", per esempio "Mario Rossi"
     */
    @Override
    public String toString() {
        return this.nome + " " + this.cognome;
    }
}
