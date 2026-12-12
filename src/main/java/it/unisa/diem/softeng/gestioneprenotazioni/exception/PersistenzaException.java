/**
 * @file PersistenzaException.java
 * @brief Eccezione PersistenzaException del package exception.
 *
 * @author Giuseppe Guerriero
 * @date 12/12/2026
 * @version 1.0
 */
package it.unisa.diem.softeng.gestioneprenotazioni.exception;

/**
 * @brief Lanciata quando il file dell'archivio non si può leggere o scrivere.
 *
 * ArchivioFile la usa al posto della IOException, così il controller mostra
 * all'utente un messaggio comprensibile.
 *
 * @see GestioneException
 */
public class PersistenzaException extends GestioneException {

    /**
     * @brief Crea l'eccezione con un messaggio per l'utente.
     * @param[in] messaggio descrizione dell'errore, mostrata nell'avviso
     */
    public PersistenzaException(String messaggio) {
        super(messaggio);
    }

}
