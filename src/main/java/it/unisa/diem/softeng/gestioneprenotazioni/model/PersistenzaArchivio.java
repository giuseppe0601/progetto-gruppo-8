package it.unisa.diem.softeng.gestioneprenotazioni.model;

import it.unisa.diem.softeng.gestioneprenotazioni.exception.PersistenzaException;

/**
 * @brief Interfaccia per la persistenza dell'intero archivio.
 *
 * Definisce le operazioni necessarie per caricare e salvare l'archivio
 * (docenti, aule e prenotazioni), disaccoppiando il package model dal
 * formato concreto di memorizzazione (per esempio file CSV).
 *
 * @author Lorenzo Cerciello
 */
public interface PersistenzaArchivio {
    
    /**
     * @brief Carica l'archivio dalla sorgente dati persistente.
     *
     * Se la sorgente dati non esiste ancora (per esempio al primo avvio),
     * restituisce un archivio vuoto.
     *
     * @return l'archivio caricato con docenti, aule e prenotazioni
     * @throws PersistenzaException se si verifica un errore durante la lettura
     *         o se i dati letti non sono validi
     */
    public Archivio carica() throws PersistenzaException;
    
    /**
     * @brief Salva l'intero stato dell'archivio nella sorgente dati persistente.
     *
     * @param a l'archivio da salvare
     * @throws PersistenzaException se si verifica un errore durante la scrittura dei dati
     */
    public void salva(Archivio a) throws PersistenzaException;
}
