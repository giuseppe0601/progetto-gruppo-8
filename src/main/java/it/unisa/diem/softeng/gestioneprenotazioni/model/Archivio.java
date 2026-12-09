package it.unisa.diem.softeng.gestioneprenotazioni.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


/**
 * @brief Contenitore centrale dei dati persistenti dell'applicazione.
 *
 * Racchiude le collezioni di docenti, aule e prenotazioni del sistema.
 * I metodi getter espongono viste non modificabili delle liste per proteggere
 * l'integrità dello stato interno, mentre le operazioni di aggiunta e rimozione
 * hanno visibilità di package così da essere invocate esclusivamente dai gestori
 * del model. Implementa Serializable per consentire il salvataggio binario su file.
 * 
 * @author Lorenzo Cerciello
 */
public class Archivio  implements Serializable{
   
    /** Elenco dei docenti registrati nell'archivio. */
    private final List<Docente> docenti;
    
    /** Elenco delle aule registrate nell'archivio. */
    private final List<Aula> aule;
    
    /** Elenco delle prenotazioni effettuate. */
    private final List<Prenotazione> prenotazioni;
    
    /**
     * @brief Crea un nuovo archivio inizializzato con le liste indicate.
     *
     * Esegue una copia difensiva delle collezioni passate come parametri
     * per evitare modifiche esterne dirette allo stato dell'archivio.
     *
     * @param docenti      lista iniziale dei docenti
     * @param aule         lista iniziale delle aule
     * @param prenotazioni lista iniziale delle prenotazioni
     */
    public Archivio(List<Docente> docenti, List<Aula> aule, List<Prenotazione> prenotazioni){
        this.docenti = new ArrayList<>(docenti);
        this.aule = new ArrayList<>(aule);
        this.prenotazioni = new ArrayList<>(prenotazioni);
    }
    
    /**
     * @brief Restituisce la lista dei docenti presente in archivio.
     * @return lista dei docenti in archivio
     */  
    public List<Docente> getDocenti() {
        return this.docenti;
    }
    
    /**
     * @brief Restituisce la lista delle aule presente in archivio.
     * @return lista delle aule in archivio
     */
    public List<Aula> getAule() {
        return this.aule;
    }
    
    /**
     * @brief Restituisce la lista delle prenotazioni presente in archivio.
     * @return lista delle prenotazioni in archivio
     */
    public List<Prenotazione> getPrenotazioni() {
        return this.prenotazioni;
    }
    
    /**
     * @brief Aggiunge un docente all'archivio.
     *
     * @param d il docente da inserire
     */
    void aggiungiDocente(Docente d){
        this.docenti.add(d);
    }
    
    /**
     * @brief Aggiunge un'aula all'archivio.
     *
     * @param a l'aula da inserire
     */
    void aggiungiAula(Aula a){
        this.aule.add(a);
    }
    
    /**
     * @brief Aggiunge una prenotazione all'archivio.
     *
     * @param p la prenotazione da inserire
     */
    void aggiungiPrenotazione(Prenotazione p){
        this.prenotazioni.add(p);
    }
    
    /**
     * @brief Rimuove un docente dall'archivio.
     *
     * @param d il docente da rimuovere
     */
    void rimuoviDocente(Docente d){
        this.docenti.remove(d);
    }
    
    /**
     * @brief Rimuove un'aula dall'archivio.
     *
     * @param a l'aula da rimuovere
     */
    void rimuoviAula(Aula a){
        this.aule.remove(a);
    }
    
    /**
     * @brief Rimuove una prenotazione dall'archivio.
     * 
     * @param p la prenotazione da rimuovere
     */
    void rimuoviPrenotazione(Prenotazione p){
        prenotazioni.remove(p);
    }
}
