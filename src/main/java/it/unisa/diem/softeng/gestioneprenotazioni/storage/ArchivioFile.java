package it.unisa.diem.softeng.gestioneprenotazioni.storage;

import it.unisa.diem.softeng.gestioneprenotazioni.exception.PersistenzaException;
import it.unisa.diem.softeng.gestioneprenotazioni.model.Archivio;
import it.unisa.diem.softeng.gestioneprenotazioni.model.PersistenzaArchivio;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;

/**
 * @brief Salva e carica l'intero archivio in un unico file, con la serializzazione Java.
 *
 * L'archivio viene scritto come un solo oggetto: docenti, aule e prenotazioni,
 * insieme ai collegamenti tra loro, vengono salvati e ripristinati da Java.
 *
 * @author giuseppeguerriero
 */
public class ArchivioFile implements PersistenzaArchivio {

    /** Nome del file in cui è salvato l'archivio. */
    private final String nomefile;

    /**
     * @brief Crea l'oggetto che lavora sul file indicato.
     * @param nomefile nome del file dell'archivio (per esempio "archivio.ser")
     */
    public ArchivioFile(String nomefile) {
        this.nomefile = nomefile;
    }

    /**
     * @brief Scrive l'intero archivio nel file, sostituendo il contenuto precedente.
     * @param archivio l'archivio da salvare
     * @throws PersistenzaException se il file non si può scrivere
     */
    @Override
    public void salva(Archivio archivio) throws PersistenzaException {

        try (ObjectOutputStream oos = new ObjectOutputStream(new BufferedOutputStream(new FileOutputStream(nomefile)))) {

            oos.writeObject(archivio);

        } catch (IOException ex) {
            throw new PersistenzaException("Impossibile salvare i dati nel file " + nomefile + ".");
        }
    }

    /**
     * @brief Legge l'archivio dal file.
     *
     * Se il file non esiste ancora (primo avvio) restituisce un archivio vuoto.
     *
     * @return l'archivio letto dal file
     * @throws PersistenzaException se il file non si può leggere o non contiene un archivio valido
     */
    @Override
    public Archivio carica() throws PersistenzaException {

        if (!new File(nomefile).exists()) {
            return new Archivio(new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
        }

        Archivio a = null;

        try (ObjectInputStream ois = new ObjectInputStream(new BufferedInputStream(new FileInputStream(nomefile)))) {

            a = (Archivio) ois.readObject();

        } catch (IOException ex) {
            throw new PersistenzaException("Impossibile leggere i dati dal file " + nomefile + ".");
        } catch (ClassNotFoundException ex) {
            throw new PersistenzaException("Il file " + nomefile + " non contiene un archivio valido.");
        }

        return a;
    }
}