package it.unisa.diem.softeng.gestioneprenotazioni.model;

import it.unisa.diem.softeng.gestioneprenotazioni.exception.DatiNonValidiException;
import java.io.Serializable;

/**
 * @brief Rappresenta un docente del dipartimento universitario.
 *
 * Un docente è identificato dalla sua e-mail istituzionale, che è unica nell'archivio.
 * Oltre all'e-mail contiene il nome e il cognome.
 * I campi vuoti non vengono controllati qui, perché nell'interfaccia il
 * pulsante di conferma resta disattivato finché non sono tutti compilati.
 *
 * @author Lorenzo Cerciello
 */
public class Docente implements Comparable<Docente>, Serializable {
    /** Nome del docente. */
    private String nome;
    /** Cognome del docente. */
    private String cognome;
    /** Email istituzionale univoca del docente(esempio m.rossi@unisa.it). */
    private String email;
    
    
    /**
     * @brief Crea un nuovo docente con i dati indicati.
     *
     * Il costruttore usa aggiornaDati, così i controlli sui dati sono
     * effettuati in un altro metodo.
     *
     * @param email   e-mail istituzionale del docente
     * @param cognome cognome del docente
     * @param nome    nome del docente
     * @throws DatiNonValidiException se il formato dell'e-mail non è valido
     */
    public Docente(String email, String cognome, String nome) throws DatiNonValidiException{
            aggiornaDati(email, cognome, nome);
    }
    
    
    /**
     * @brief Restituisce il nome del docente.
     * @return Il nome del docente.
     */
    public String getNome(){
        return this.nome;
    }
    
    
    /**
     * @brief Restituisce il cognome del docente.
     * @return Il cognome del docente.
     */
    public String getCognome(){
        return this.cognome;
    }
    
    
    /**
     * @brief Restituisce l'e-mail istituzionale del docente.
     * @return L'indirizzo e-mail istituzionale del docente.
     */
    public String getEmail(){
        return this.email;
    }
    
    
    /**
     * @brief Controlla che l'e-mail rispetti il formato istituzionale.
     *
     * Verifica che l'indirizzo corrisponda al modello inizialeNome.cognome@unisa.it.
     *
     * @param email indirizzo e-mail da controllare
     * @throws DatiNonValidiException se il formato dell'e-mail non è valido
     */
    public void controllaEmail(String email) throws DatiNonValidiException{
            if(!email.matches("^[a-z]\\.[a-z0-9]+@unisa\\.it$")){
                throw new DatiNonValidiException("Formato email non valido, deve rispettare il modello: inizialeNome.cognome@unisa.it");
            }
    }
    
    
    /**
     * @brief Aggiorna tutti i dati del docente.
     *
     * Prima controlla che l'e-mail sia valida e solo dopo assegna i
     * nuovi valori: se il controllo fallisce, il docente resta com'era.
     *
     * @param email   nuova e-mail istituzionale del docente
     * @param cognome nuovo cognome del docente
     * @param nome    nuovo nome del docente
     * @throws DatiNonValidiException se il formato dell'e-mail non è valido
     */
    public void aggiornaDati(String email, String cognome, String nome) throws DatiNonValidiException{
        controllaEmail(email);
        this.email = email;
        this.nome = nome;
        this.cognome = cognome;
    }
    
    
    /**
     * @brief Confronta due docenti per ordinamento alfabetico.
     *
     * L'ordinamento avviene prima per cognome, poi per nome e infine per
     * e-mail istituzionale in caso di omonimia, ignorando in tutti i casi
     * la distinzione tra maiuscole e minuscole.
     *
     * @param d il docente da confrontare
     * @return un valore negativo, zero o positivo se questo docente precede,
     *         è uguale o segue d nell'ordine alfabetico
     */
    @Override
    public int compareTo(Docente d) {
        int comparazione = this.cognome.compareToIgnoreCase(d.cognome);
        if (comparazione != 0) {
            return comparazione;
        }
        comparazione = this.nome.compareToIgnoreCase(d.nome);
        if (comparazione != 0) {
            return comparazione;
        }
        return this.email.compareToIgnoreCase(d.email);
    }   
    
    
    /**
     * @brief Due docenti sono uguali se hanno la stessa e-mail.
     *
     * Il confronto non distingue tra maiuscole e minuscole.
     *
     * @param obj l'oggetto da confrontare
     * @return true se obj è un Docente con la stessa e-mail
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Docente d= (Docente) o;
        return this.email.equalsIgnoreCase(d.email);
    }
    
    
    /**
     * @brief Restituisce il codice hash del docente calcolato sull'e-mail.
     * @return il codice hash dell'e-mail in minuscolo
     */
    @Override
    public int hashCode() {
        return this.email.toLowerCase().hashCode();
    }
    
    
    /**
     * @brief Restituisce la rappresentazione testuale del docente.
     *
     * Formatta nome e cognome del docente in una stringa leggibile,
     * utilizzata per esempio nei menu a tendina dell'interfaccia utente.
     *
     * @return una stringa contenente il nome e il cognome del docente
     */
    @Override
    public String toString(){
        return "Nome: " + this.nome + "Cognome: " + this.cognome;
    }
}