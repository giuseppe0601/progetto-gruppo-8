/**
 * @file Archivio.java
 * @brief Classe Archivio del package model.
 *
 * @author Lorenzo Cerciello
 */
package it.unisa.diem.softeng.gestioneprenotazioni.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


/**
 * @brief Contiene tutti i dati dell'applicazione: docenti, aule e prenotazioni.
 *
 * I getter restituiscono una copia delle liste, così da fuori non si può
 * cambiare l'archivio per sbaglio. I metodi che aggiungono e rimuovono non sono
 * public: li possono chiamare solo le classi del package model, cioè i gestori.
 * È Serializable perché ArchivioFile lo salva su file tutto intero.
 *
 * @invariant La lista dei docenti è ordinata per cognome, nome ed e-mail
 *            (vedi Docente#compareTo).
 * @invariant La lista delle prenotazioni è ordinata per data e ora di inizio
 *            (vedi Prenotazione#compareTo).
 */
public class Archivio  implements Serializable{

    /** @brief Elenco dei docenti registrati nell'archivio. */
    private final List<Docente> docenti;

    /** @brief Elenco delle aule registrate nell'archivio. */
    private final List<Aula> aule;

    /** @brief Elenco delle prenotazioni registrate nell'archivio. */
    private final List<Prenotazione> prenotazioni;

    /**
     * @brief Crea un nuovo archivio vuoto.
     * @post L'archivio non contiene docenti, aule né prenotazioni.
     */
    public Archivio(){
        this.docenti = new ArrayList<>();
        this.aule = new ArrayList<>();
        this.prenotazioni = new ArrayList<>();
    }

    /**
     * @brief Restituisce i docenti dell'archivio.
     * @return una copia della lista dei docenti, ordinata; modificarla non
     *         cambia l'archivio
     */
    public List<Docente> getDocenti() {
        return new ArrayList<>(this.docenti);
    }

    /**
     * @brief Restituisce le aule dell'archivio.
     * @return una copia della lista delle aule; modificarla non cambia l'archivio
     */
    public List<Aula> getAule() {
        return new ArrayList<>(this.aule);
    }

    /**
     * @brief Restituisce le prenotazioni dell'archivio.
     * @return una copia della lista delle prenotazioni, ordinata; modificarla
     *         non cambia l'archivio
     */
    public List<Prenotazione> getPrenotazioni() {
        return new ArrayList<>(this.prenotazioni);
    }

    /**
     * @brief Aggiunge un docente e mantiene la lista ordinata.
     * @param[in] d il docente da aggiungere
     * @pre Nell'archivio non c'è un docente con la stessa e-mail
     *      (lo controlla GestoreDocenti).
     * @post d è presente nella lista dei docenti, che resta ordinata.
    */
    void aggiungiDocente(Docente d) {
        this.docenti.add(d);
        riordinaDocenti();
    }


    /**
     * @brief Riordina la lista dei docenti per cognome, nome ed e-mail.
     *
     * Serve anche dopo aver modificato un docente: se cambiano cognome o nome,
     * l'ordine può saltare.
     *
     * @post La lista dei docenti è ordinata.
    */
    void riordinaDocenti() {
        Collections.sort(this.docenti);
    }

    /**
     * @brief Aggiunge un'aula all'archivio.
     *
     * @param[in] a l'aula da inserire
     * @pre Nell'archivio non c'è un'aula con lo stesso codice
     *      (lo controlla GestoreAule).
     * @post a è presente nella lista delle aule.
     */
    void aggiungiAula(Aula a){
        this.aule.add(a);
    }

    /**
     * @brief Aggiunge una prenotazione e mantiene la lista ordinata.
     * @param[in] p la prenotazione da aggiungere
     * @pre p non è in conflitto con le prenotazioni presenti
     *      (lo controlla GestorePrenotazioni).
     * @post p è presente nella lista delle prenotazioni, che resta ordinata.
    */
    void aggiungiPrenotazione(Prenotazione p) {
        this.prenotazioni.add(p);
        Collections.sort(this.prenotazioni);
    }

    /**
     * @brief Rimuove un docente dall'archivio.
     *
     * @param[in] d il docente da rimuovere
     * @post d non è più nella lista dei docenti.
     */
    void rimuoviDocente(Docente d){
        this.docenti.remove(d);
    }

    /**
     * @brief Rimuove un'aula dall'archivio.
     *
     * @param[in] a l'aula da rimuovere
     * @post a non è più nella lista delle aule.
     */
    void rimuoviAula(Aula a){
        this.aule.remove(a);
    }

    /**
     * @brief Rimuove una prenotazione dall'archivio.
     *
     * @param[in] p la prenotazione da rimuovere
     * @post p non è più nella lista delle prenotazioni.
     */
    void rimuoviPrenotazione(Prenotazione p){
        prenotazioni.remove(p);
    }
}
