/**
 * @file ElementoDuplicatoException.java
 * @brief Eccezione ElementoDuplicatoException del package exception.
 *
 * @author Giuseppe Guerriero
 * 
 */
package it.unisa.diem.softeng.gestioneprenotazioni.exception;

/**
 * @brief Lanciata quando si inserisce un elemento già presente nell'archivio.
 *
 * Succede con un docente che ha un'e-mail già usata oppure con un'aula
 * che ha un codice già usato.
 *
 * @see GestioneException
 */
public class ElementoDuplicatoException extends GestioneException {

    /**
     * @brief Crea l'eccezione con un messaggio per l'utente.
     * @param[in] messaggio descrizione dell'errore, mostrata nell'avviso
     */
    public ElementoDuplicatoException(String messaggio) {
        super(messaggio);
    }
}
