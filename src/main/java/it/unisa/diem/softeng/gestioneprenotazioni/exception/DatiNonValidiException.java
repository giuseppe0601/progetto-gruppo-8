package it.unisa.diem.softeng.gestioneprenotazioni.exception;

/**
 * @brief Lanciata quando un dato inserito ha un valore non valido.
 *
 * Per esempio un'e-mail scritta male, una capienza non positiva oppure
 * un'ora di fine che non viene dopo l'ora di inizio.
 *
 * @author giuseppeguerriero
 */
public class DatiNonValidiException extends GestioneException {

    /**
     * @brief Crea l'eccezione con un messaggio per l'utente.
     * @param messaggio descrizione dell'errore
     */
    public DatiNonValidiException(String messaggio) {
        super(messaggio);
    }
}