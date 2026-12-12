/**
 * @file GestioneException.java
 * @brief Eccezione GestioneException del package exception.
 *
 * @author Giuseppe Guerriero
 * @date 12/12/2026
 * @version 1.0
 */
package it.unisa.diem.softeng.gestioneprenotazioni.exception;

/**
 * @brief Eccezione base per tutti gli errori previsti dell'applicazione.
 *
 * Le altre eccezioni del progetto la estendono, così i controller possono
 * catturare solo questa e mostrare il messaggio all'utente.
 *
 * @see DatiNonValidiException
 * @see ElementoDuplicatoException
 * @see ConflittoPrenotazioneException
 * @see PersistenzaException
 */
public class GestioneException extends Exception {

    /**
     * @brief Crea l'eccezione con un messaggio per l'utente.
     * @param[in] messaggio descrizione dell'errore, mostrata nell'avviso
     */
    public GestioneException(String messaggio) {
        super(messaggio);
    }

}
