/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gestioneprenotazioni.model;

import it.unisa.diem.softeng.gestioneprenotazioni.exception.DatiNonValidiException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 *
 * @author giuseppeguerriero
 */
public class AulaTest {

    // aula di esempio, ricreata prima di ogni test
    private Aula aula;

    public AulaTest() {
    }

    @BeforeEach
    public void setUp() throws DatiNonValidiException {

        aula = new Aula("P1", "Aula Magna", "Edificio E", 0, 150);
    }

    /**
     * Test of getCodice method, of class Aula.
     */
    @Test
    public void testGetCodice() {

        assertEquals("P1", aula.getCodice());
    }

    /**
     * Test of getNome method, of class Aula.
     */
    @Test
    public void testGetNome() {

        assertEquals("Aula Magna", aula.getNome());
    }

    /**
     * Test of getEdificio method, of class Aula.
     */
    @Test
    public void testGetEdificio() {

        assertEquals("Edificio E", aula.getEdificio());
    }

    /**
     * Test of getPiano method, of class Aula.
     */
    @Test
    public void testGetPiano() {

        assertEquals(0, aula.getPiano());
    }

    /**
     * Test of getCapienza method, of class Aula.
     */
    @Test
    public void testGetCapienza() {

        assertEquals(150, aula.getCapienza());
    }

    /**
     * Test of aggiornaDati method, of class Aula.
     */
    @Test
    public void testAggiornaDati() throws Exception {

        // caso valido: tutti i dati vengono sostituiti
        aula.aggiornaDati("P2", "Aula Piccola", "Edificio F", 2, 40);

        assertEquals("P2", aula.getCodice());
        assertEquals("Aula Piccola", aula.getNome());
        assertEquals("Edificio F", aula.getEdificio());
        assertEquals(2, aula.getPiano());
        assertEquals(40, aula.getCapienza());

        // capienza zero o negativa: deve lanciare l'eccezione
        assertThrows(DatiNonValidiException.class, () -> aula.aggiornaDati("P3", "Aula Zero", "Edificio G", 1, 0));
        assertThrows(DatiNonValidiException.class, () -> aula.aggiornaDati("P3", "Aula Zero", "Edificio G", 1, -5));

        // codice, nome o edificio con soli spazi: deve lanciare l'eccezione
        assertThrows(DatiNonValidiException.class, () -> aula.aggiornaDati("   ", "Aula", "Edificio G", 1, 30));
        assertThrows(DatiNonValidiException.class, () -> aula.aggiornaDati("P3", "  ", "Edificio G", 1, 30));
        assertThrows(DatiNonValidiException.class, () -> aula.aggiornaDati("P3", "Aula", " ", 1, 30));

        // dopo gli errori l'aula deve essere rimasta com'era
        assertEquals("P2", aula.getCodice());
        assertEquals("Aula Piccola", aula.getNome());
        assertEquals("Edificio F", aula.getEdificio());
        assertEquals(2, aula.getPiano());
        assertEquals(40, aula.getCapienza());

        // anche il costruttore rifiuta dati non validi, perché usa aggiornaDati
        assertThrows(DatiNonValidiException.class, () -> new Aula("P4", "Aula Errata", "Edificio E", 0, 0));
        assertThrows(DatiNonValidiException.class, () -> new Aula("   ", "Aula", "Edificio E", 0, 30));
    }

    /**
     * Test of equals method, of class Aula.
     */
    @Test
    public void testEquals() throws DatiNonValidiException {

        // stesso codice, altri dati diversi: sono uguali
        Aula stessoCodice = new Aula("P1", "Altro nome", "Edificio F", 3, 20);
        assertTrue(aula.equals(stessoCodice));

        // il codice non distingue maiuscole e minuscole
        Aula codiceMinuscolo = new Aula("p1", "Aula Magna", "Edificio E", 0, 150);
        assertTrue(aula.equals(codiceMinuscolo));

        // codice diverso: non sono uguali
        Aula altroCodice = new Aula("P2", "Aula Magna", "Edificio E", 0, 150);
        assertFalse(aula.equals(altroCodice));

        // un oggetto è sempre uguale a se stesso
        assertTrue(aula.equals(aula));

        // null e oggetti di un'altra classe non sono uguali
        assertFalse(aula.equals(null));
        assertFalse(aula.equals("P1"));
    }

    /**
     * Test of hashCode method, of class Aula.
     */
    @Test
    public void testHashCode() throws DatiNonValidiException {

        // aule uguali devono avere lo stesso hash
        Aula stessoCodice = new Aula("P1", "Altro nome", "Edificio F", 3, 20);
        assertEquals(aula.hashCode(), stessoCodice.hashCode());

        // vale anche con il codice scritto in minuscolo
        Aula codiceMinuscolo = new Aula("p1", "Aula Magna", "Edificio E", 0, 150);
        assertEquals(aula.hashCode(), codiceMinuscolo.hashCode());
    }

    /**
     * Test of toString method, of class Aula.
     */
    @Test
    public void testToString() {

        assertEquals("P1 - Aula Magna", aula.toString());
    }

}
