/**
 * @file ArchivioFile.java
 * @brief Classe ArchivioFile del package storage.
 *
 * @author Giuseppe Guerriero
 */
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

/**
 * @brief Salva e carica l'intero archivio in un unico file, con la serializzazione Java.
 *
 * L'archivio si scrive come un solo oggetto, e Java salva e ripristina da solo
 * docenti, aule, prenotazioni e i collegamenti tra loro.
 * Il Main la crea con il file "archivio.bin".
 *
 * @see PersistenzaArchivio
 */
public class ArchivioFile implements PersistenzaArchivio {

    /** @brief Nome del file in cui è salvato l'archivio. */
    private final String nomefile;

    /**
     * @brief Crea l'oggetto che lavora sul file indicato.
     *
     *
     * @param[in] nomefile nome del file dell'archivio
     */
    public ArchivioFile(String nomefile) {
        this.nomefile = nomefile;
    }

    /**
     * @brief Scrive l'intero archivio nel file, sostituendo il contenuto precedente.
     * @param[in] archivio l'archivio da salvare
     * @throws PersistenzaException se il file non si può scrivere
     * @post Il file contiene l'archivio, che si può rileggere con #carica.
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
     * @return l'archivio letto dal file, oppure un archivio vuoto
     * @throws PersistenzaException se il file non si può leggere o non contiene un archivio valido
     */
    @Override
    public Archivio carica() throws PersistenzaException {

        if (!new File(nomefile).exists()) {
            return new Archivio();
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
