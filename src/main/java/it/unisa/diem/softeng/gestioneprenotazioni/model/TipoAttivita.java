/**
 * @file TipoAttivita.java
 * @brief Enumerazione TipoAttivita del package model.
 *
 * @author Lorenzo Cerciello
 */
package it.unisa.diem.softeng.gestioneprenotazioni.model;

/**
 * @brief Tipi di attività didattica per cui si può prenotare un'aula.
 *
 * I tipi sono tre: lezione, esame e seminario. Ognuno ha l'etichetta da
 * mostrare nell'interfaccia.
 */
public enum TipoAttivita {
    /** @brief Lezione frontale o di laboratorio. */
    LEZIONE("Lezione"),

    /** @brief Prova d'esame o appello universitario. */
    ESAME("Esame"),

    /** @brief Seminario didattico o scientifico. */
    SEMINARIO("Seminario");

    /** @brief Etichetta da mostrare nell'interfaccia. */
    private final String tipoAttivita;

    /**
     * @brief Associa alla costante la sua etichetta.
     *
     * @param[in] tipoAttivita l'etichetta, per esempio "Lezione"
     */
    private TipoAttivita(String tipoAttivita){
        this.tipoAttivita = tipoAttivita;
    }

    /**
     * @brief Restituisce l'etichetta del tipo di attività.
     * @return il nome leggibile dell'attività, per esempio "Lezione"
     */
    public String getTipoAttivita() {
        return tipoAttivita;
    }

    /**
     * @brief Restituisce l'etichetta, così le ComboBox mostrano "Lezione" e non
     *        "LEZIONE".
     * @return la stessa etichetta di #getTipoAttivita
     */
    @Override
    public String toString() {
        return  tipoAttivita;
    }
}
