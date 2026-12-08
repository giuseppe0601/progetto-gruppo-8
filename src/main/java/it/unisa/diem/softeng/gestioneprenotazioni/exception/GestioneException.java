package it.unisa.diem.softeng.gestioneprenotazioni.exception;

/**
 * @brief Eccezione base per tutti gli errori previsti dell'applicazione.
 *
 * Le altre eccezioni del progetto la estendono, così i controller possono
 * catturare solo questa e mostrare il messaggio all'utente.
 *
 * @author giuseppeguerriero
 */
public class GestioneException extends Exception {

    /**
     * @brief Crea l'eccezione con un messaggio per l'utente.
     * @param messaggio descrizione dell'errore
     */
    public GestioneException(String messaggio) {
        super(messaggio);
    }
    
}