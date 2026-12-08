package it.unisa.diem.softeng.gestioneprenotazioni.model;

/**
 * @brief Enumerazione dei tipi di attività didattica prenotabili.
 *
 * Definisce l'insieme chiuso delle tipologie di attività previste dal sistema
 * (lezione, esame, seminario), associando a ciascuna l'etichetta testuale
 * da visualizzare nell'interfaccia utente.
 *
 * @author Lorenzo Cerciello
 */
public enum TipoAttivita {
    /** Attività didattica ordinaria (lezione frontale o di laboratorio). */
    LEZIONE("Lezione"),
    
    /** Prova d'esame o appello universitario. */
    ESAME("Esame"),
    
    /** Seminario didattico o scientifico. */
    SEMINARIO("Seminario");
    
    /** Etichetta descrittiva del tipo di attività. */
    private final String tipoAttivita;
    
    /**
     * @brief Costruisce una costante dell'enumerazione con la relativa etichetta.
     *
     * @param tipoAttivita descrizione testuale del tipo di attività
     */
    private TipoAttivita(String tipoAttivita){
        this.tipoAttivita = tipoAttivita;
    }

    /**
     * @brief Restituisce l'etichetta descrittiva del tipo di attività.
     * @return il nome leggibile dell'attività
     */
    public String getTipoAttivita() {
        return tipoAttivita;
    }

    /**
     * @brief Restituisce la rappresentazione testuale del tipo di attività.
     * @return l'etichetta leggibile dell'attività da mostrare nell'interfaccia
     */
    @Override
    public String toString() {
        return  tipoAttivita;
    }   
}
