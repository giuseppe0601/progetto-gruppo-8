package it.unisa.diem.softeng.gestioneprenotazioni.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @brief Classe di test unitario per l'enumerazione TipoAttivita.
 *
 * Verifica la presenza di tutte le costanti previste dal dominio,
 * il recupero tramite nome e la correttezza delle etichette testuali
 * restituite dai metodi getTipoAttivita e toString.
 *
 * @author Lorenzo Cerciello
 */
public class TipoAttivitaTest {

    public TipoAttivitaTest() {
    }

    /**
     * @brief Verifica l'insieme completo delle costanti dell'enumerazione.
     *
     * Controlla che l'enumerazione contenga esattamente le tre tipologie
     * previste (LEZIONE, ESAME, SEMINARIO) nell'ordine definito.
     */
    @Test
    public void testValues() {
        TipoAttivita[] attesi = {
            TipoAttivita.LEZIONE,
            TipoAttivita.ESAME,
            TipoAttivita.SEMINARIO
        };
        assertArrayEquals(attesi, TipoAttivita.values());
    }

    /**
     * @brief Verifica il recupero delle costanti tramite nome (valueOf).
     *
     * Copre sia i nomi validi sia i casi non validi (nome inesistente o null).
     */
    @Test
    public void testValueOf() {
        assertEquals(TipoAttivita.LEZIONE, TipoAttivita.valueOf("LEZIONE"));
        assertEquals(TipoAttivita.ESAME, TipoAttivita.valueOf("ESAME"));
        assertEquals(TipoAttivita.SEMINARIO, TipoAttivita.valueOf("SEMINARIO"));

        assertThrows(IllegalArgumentException.class, () -> {
            TipoAttivita.valueOf("LABORATORIO");
        });
        assertThrows(NullPointerException.class, () -> {
            TipoAttivita.valueOf(null);
        });
    }

    /**
     * @brief Test del metodo getTipoAttivita della classe TipoAttivita.
     *
     * Verifica che ogni costante restituisca la propria etichetta descrittiva.
     */
    @Test
    public void testGetTipoAttivita() {
        assertEquals("Lezione", TipoAttivita.LEZIONE.getTipoAttivita());
        assertEquals("Esame", TipoAttivita.ESAME.getTipoAttivita());
        assertEquals("Seminario", TipoAttivita.SEMINARIO.getTipoAttivita());
    }

    /**
     * @brief Test del metodo toString della classe TipoAttivita.
     *
     * Verifica che la rappresentazione testuale coincida con l'etichetta
     * leggibile da mostrare nell'interfaccia utente.
     */
    @Test
    public void testToString() {
        assertEquals("Lezione", TipoAttivita.LEZIONE.toString());
        assertEquals("Esame", TipoAttivita.ESAME.toString());
        assertEquals("Seminario", TipoAttivita.SEMINARIO.toString());
    }
}