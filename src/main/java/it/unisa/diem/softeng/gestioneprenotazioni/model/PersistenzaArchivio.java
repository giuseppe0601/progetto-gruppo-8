/**
 * @file PersistenzaArchivio.java
 * @brief Interfaccia PersistenzaArchivio del package model.
 *
 * @author Lorenzo Cerciello
 */
package it.unisa.diem.softeng.gestioneprenotazioni.model;

import it.unisa.diem.softeng.gestioneprenotazioni.exception.PersistenzaException;

/**
 * @brief Salvataggio e caricamento dell'intero archivio.
 *
 * Il model conosce solo questa interfaccia e non sa come sono salvati i dati:
 * se ne occupa storage.ArchivioFile, con la serializzazione Java. Per cambiare
 * formato basta scrivere un'altra classe che la implementi.
 */
public interface PersistenzaArchivio {

    /**
     * @brief Carica l'archivio salvato.
     *
     * Se non c'è ancora niente di salvato (per esempio al primo avvio)
     * restituisce un archivio vuoto.
     *
     * @return l'archivio caricato con docenti, aule e prenotazioni
     * @throws PersistenzaException se la lettura non riesce o i dati letti non
     *         sono validi
     */
    public Archivio carica() throws PersistenzaException;

    /**
     * @brief Salva l'intero archivio.
     *
     * @param[in] a l'archivio da salvare
     * @throws PersistenzaException se la scrittura non riesce
     * @post Il salvataggio precedente è sostituito da a (vedi #carica per rileggerlo).
     */
    public void salva(Archivio a) throws PersistenzaException;
}
