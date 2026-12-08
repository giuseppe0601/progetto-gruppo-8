package it.unisa.diem.softeng.gestioneprenotazioni.exception;

/**
 * @brief Lanciata quando il file dell'archivio non si può leggere o scrivere.
 *
 * ArchivioCSV la usa per avvolgere la IOException.
 *
 * @author giuseppeguerriero
 */
public class PersistenzaException extends GestioneException {

    /**
     * @brief Crea l'eccezione con un messaggio per l'utente.
     * @param messaggio descrizione dell'errore
     */
    public PersistenzaException(String messaggio) {
        super(messaggio);
    }

}