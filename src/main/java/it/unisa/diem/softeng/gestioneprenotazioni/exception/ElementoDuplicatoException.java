package it.unisa.diem.softeng.gestioneprenotazioni.exception;

/**
 * @brief Lanciata quando si inserisce un elemento già presente nell'archivio.
 *
 * Succede con un docente che ha un'e-mail già usata oppure con un'aula
 * che ha un codice già usato.
 *
 * @author giuseppeguerriero
 */
public class ElementoDuplicatoException extends GestioneException {

    /**
     * @brief Crea l'eccezione con un messaggio per l'utente.
     * @param messaggio descrizione dell'errore
     */
    public ElementoDuplicatoException(String messaggio) {
        super(messaggio);
    }
}