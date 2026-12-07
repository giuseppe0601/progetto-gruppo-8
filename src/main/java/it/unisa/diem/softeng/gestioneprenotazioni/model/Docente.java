/**
 * @file Docente.java
 * @brief Definizione della classe Docente per il sistema di gestione docenti, aule e prenotazioni.
 *
 * Questo file contiene l'implementazione dell'entità di dominio Docente,
 * comprensiva dei controlli di validazione sui dati anagrafici e sull'e-mail
 * istituzionale e del criterio di ordinamento alfabetico.
 *
 * @author Lorenzo Cerciello
 * @date 7 Dicembre 2026
 * @version 1.0
 */
package it.unisa.diem.softeng.gestioneprenotazioni.model;

import it.unisa.diem.softeng.gestioneprenotazioni.exception.DatiNonValidiException;

/**
 * @brief Rappresenta un docente del dipartimento universitario.
 *
 * Custodisce le informazioni anagrafiche del docente (nome, cognome ed e-mail
 * istituzionale) e garantisce che l'oggetto si trovi sempre in uno stato
 * consistente rispetto ai vincoli del dominio. Implementa l'interfaccia
 * Comparable per consentire l'ordinamento alfabetico per cognome e nome.
 *
 * @invariant email != null && email.matches("^[a-z]\\.[a-z0-9]+@unisa\\.it$")
 * @invariant nome != null && !nome.trim().isEmpty()
 * @invariant cognome != null && !cognome.trim().isEmpty()
 */
public class Docente implements Comparable<Docente>{
    private String nome;    ///< Nome del docente.
    private String cognome; ///< Cognome del docente.
    private String email;   ///< E-mail istituzionale univoca del docente (formato inizialeNome.cognome@unisa.it).
    
    
    /**
     * @param email
     * @param cognome
     * @param nome
     * @brief Costruisce una nuova istanza di Docente verificando la validità dei dati.
     *
     * Inizializza gli attributi del docente delegando la validazione e
     * l'assegnazione al metodo aggiornaDati().
     *
     * @pre email != null && cognome != null && nome != null
     * @post getEmail().equals(email) && getCognome().equals(cognome) && getNome().equals(nome)
     *
     * @param[in] email E-mail istituzionale del docente (deve rispettare il formato inizialeNome.cognome@unisa.it).
     * @param[in] cognome Cognome del docente.
     * @param[in] nome Nome del docente.
     * @throws DatiNonValidiException Se l'e-mail non rispetta il formato istituzionale previsto.
     * @see aggiornaDati(String, String, String)
     */
    public Docente(String email, String cognome, String nome) throws DatiNonValidiException{
            aggiornaDati(email, cognome, nome);
    }
    
    
    /**
     * @brief Restituisce il nome del docente.
     *
     * @return Il nome del docente.
     */
    public String getNome(){
        return this.nome;
    }
    
    
    /**
     * @brief Restituisce il cognome del docente.
     *
     * @return Il cognome del docente.
     */
    public String getCognome(){
        return this.cognome;
    }
    
    
    /**
     * @brief Restituisce l'e-mail istituzionale del docente.
     *
     * @return L'indirizzo e-mail istituzionale del docente.
     */
    public String getEmail(){
        return this.email;
    }
    
    
    /**
     * @brief Verifica che l'indirizzo e-mail rispetti il formato istituzionale dell'ateneo.
     *
     * Controlla che la stringa fornita corrisponda all'espressione regolare
     * dell'indirizzo istituzionale (iniziale del nome minuscola, punto, cognome
     * minuscolo con eventuali cifre di disambiguazione e dominio @unisa.it).
     *
     * @pre email != null
     * @post Nessuna modifica viene apportata allo stato dell'oggetto.
     *
     * @param[in] email Indirizzo e-mail da sottoporre a verifica.
     * @throws DatiNonValidiException Se il formato dell'e-mail non è valido.
     */
    public void controllaEmail(String email) throws DatiNonValidiException{
            if(!email.matches("^[a-z]\\.[a-z0-9]+@unisa\\.it$")){
                throw new DatiNonValidiException("Formato email non valido, deve rispettare il modello: inizialeNome.cognome@unisa.it");
            }
    }
    
    
    /**
     * @brief Aggiorna i dati anagrafici e l'e-mail istituzionale del docente.
     *
     * Verifica preventivamente la validità del nuovo indirizzo e-mail tramite
     * controllaEmail(); solo in caso di esito positivo aggiorna gli attributi
     * dell'oggetto, preservando lo stato precedente in caso di errore.
     *
     * @pre email != null && cognome != null && nome != null
     * @post getEmail().equals(email) && getCognome().equals(cognome) && getNome().equals(nome)
     *
     * @param[in] email Nuovo indirizzo e-mail istituzionale del docente.
     * @param[in] cognome Nuovo cognome del docente.
     * @param[in] nome Nuovo nome del docente.
     * @throws DatiNonValidiException Se il nuovo indirizzo e-mail non rispetta il formato richiesto.
     * @see controllaEmail(String)
     */
    public void aggiornaDati(String email, String cognome, String nome) throws DatiNonValidiException{
        controllaEmail(email);
        this.email = email;
        this.nome = nome;
        this.cognome = cognome;
    }
    
    
    /**
     * @brief Confronta questo docente con un altro per l'ordinamento alfabetico.
     *
     * L'ordinamento avviene prima per cognome (ignorando la distinzione tra
     * maiuscole e minuscole) e, a parità di cognome, per nome.
     *
     * @pre d != null
     *
     * @param[in] d Il docente da confrontare con l'istanza corrente.
     * @return Un intero negativo, zero o positivo se questo docente precede,
     *         è equivalente o segue il docente specificato nell'ordinamento alfabetico.
     */
    @Override
    public int compareTo(Docente d){
        if(!this.cognome.equals(d.cognome)){
            return this.cognome.compareToIgnoreCase(d.cognome);
        }
        return this.nome.compareTo(d.nome);
    }
    
    
    /**
     * @brief Verifica l'uguaglianza tra questo docente e un altro oggetto.
     *
     * Due istanze di Docente sono considerate uguali se appartengono alla
     * stessa classe e possiedono lo stesso indirizzo e-mail istituzionale,
     * ignorando la distinzione tra maiuscole e minuscole.
     *
     * @param o L'oggetto da confrontare con l'istanza corrente.
     * @return true se l'oggetto passato è un Docente con la stessa e-mail
     *         istituzionale; false altrimenti.
     * @see hashCode()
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
     * @brief Calcola il codice hash del docente.
     *
     * Restituisce il codice hash calcolato sull'indirizzo e-mail istituzionale
     * normalizzato in minuscolo, garantendo la coerenza con il metodo equals().
     *
     * @return Il valore intero di hash associato al docente.
     * @see equals(Object)
     */
    @Override
    public int hashCode() {
        return this.email.hashCode();
    } 
}