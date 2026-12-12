/**
 * @file ConflittoPrenotazioneException.java
 * @brief Eccezione ConflittoPrenotazioneException del package exception.
 *
 * @author Giuseppe Guerriero
 * 
 */
package it.unisa.diem.softeng.gestioneprenotazioni.exception;

/**
 * @brief Lanciata quando una nuova prenotazione è in conflitto con una esistente.
 *
 * C'è conflitto quando l'aula è già occupata oppure il docente è già
 * impegnato in un orario che si sovrappone.
 *
 * @see GestioneException
 */
public class ConflittoPrenotazioneException extends GestioneException {

    /**
     * @brief Crea l'eccezione con un messaggio per l'utente.
     * @param[in] messaggio descrizione del conflitto, mostrata nell'avviso
     */
    public ConflittoPrenotazioneException(String messaggio) {
        super(messaggio);
    }
}
