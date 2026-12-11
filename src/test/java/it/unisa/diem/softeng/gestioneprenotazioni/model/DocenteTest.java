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
 * @brief Classe di test unitario per la classe Docente.
 *
 * Verifica il corretto funzionamento del costruttore, dei metodi di accesso,
 * della validazione dell'e-mail istituzionale, dell'aggiornamento dati e dei
 * metodi di confronto e rappresentazione testuale.
 *
 * @author Lorenzo Cerciello
 */
public class DocenteTest {
    
    Docente docente;
    
    public DocenteTest() {
    }
    
    
    @BeforeEach
    public void setUp() throws Exception{
        docente = new Docente("m.rossi@unisa.it", "Rossi", "Mario");
    }
    
    /**
     * @brief Verifica il costruttore con dati non validi (classi di equivalenza non valide).
     */
    @Test
    public void testCostruttoreDatiNonValidi() {
        assertThrows(DatiNonValidiException.class, () -> new Docente("a.456@unisa.it", "Rossi", "Alberto"));
        assertThrows(DatiNonValidiException.class, () -> new Docente("m.Pepe@unisa.it", "Pepe", "Mario"));
        assertThrows(DatiNonValidiException.class, () -> new Docente("m.Siemens234@gmail.com", "Rossi", "Mario"));
    }

    /**
     * Test del metodo getNome della classe Docente.
     */
    @org.junit.jupiter.api.Test
    public void testGetNome() {
        assertEquals("Mario", docente.getNome());
    }

    /**
     * Test del metodo getCognome della classe Docente.
     */
    @org.junit.jupiter.api.Test
    public void testGetCognome() {
        assertEquals("Rossi", docente.getCognome());
    }

    /**
     * Test del metodo getEmail della classe Docente.
     */
    @org.junit.jupiter.api.Test
    public void testGetEmail() {
        assertEquals("m.rossi@unisa.it", docente.getEmail());
    }

    /**
     * Test del metodo controllaEmail della classa Docente.
     */
    @org.junit.jupiter.api.Test
    public void testControllaEmail() throws Exception {
        assertDoesNotThrow(() -> docente.controllaEmail("m.rossi@unisa.it"));
        assertDoesNotThrow(() -> docente.controllaEmail("g.bianchi2@unisa.it"));
        
        assertThrows(DatiNonValidiException.class, () -> docente.controllaEmail("m.9@unisa.it"));
        assertThrows(DatiNonValidiException.class, () -> docente.controllaEmail("mario.rossi@unisa.it"));
        assertThrows(DatiNonValidiException.class, () -> docente.controllaEmail("M.Rossi@unisa.it"));
        assertThrows(DatiNonValidiException.class, () -> docente.controllaEmail("m.rossi@studenti.unisa.it"));
        assertThrows(DatiNonValidiException.class, () -> docente.controllaEmail("m.@unisa.it"));
}

    /**
     * @brief Test del metodo aggiornaDati della classe Docente.
     *
     * Verifica sia l'aggiornamento valido sia il mancato cambiamento di stato
     * in caso di parametri non validi.
     */
    @org.junit.jupiter.api.Test
    public void testAggiornaDati() throws Exception {
        docente.aggiornaDati("l.verdi@unisa.it", "Verdi", "Luigi");
        assertEquals("Luigi", docente.getNome());
        assertEquals("Verdi", docente.getCognome());
        assertEquals("l.verdi@unisa.it", docente.getEmail());

        assertThrows(DatiNonValidiException.class, () -> docente.aggiornaDati("af.lavl34@unisa.it", "Verdi", "Luigi"));
        assertThrows(DatiNonValidiException.class, () -> docente.aggiornaDati("a.34@unisa", "Franco", "Caratozzolo"));
        assertThrows(DatiNonValidiException.class, () -> docente.aggiornaDati("af.lavl34@yahoo.it", "Verdi", "Lollo"));
    }

    /**
     * @brief Test del metodo compareTo della classe Docente.
     *
     * Copre tutti i rami decisionali:
     * 1. Cognomi diversi (ritorno immediato al primo if)
     * 2. Stesso cognome, nomi diversi (ritorno al secondo if)
     * 3. Stesso cognome e stesso nome, e-mail diverse (spareggio sull'e-mail)
     * 4. Uguaglianza completa ignorando maiuscole/minuscole (ritorno 0)
     */
    @org.junit.jupiter.api.Test
    public void testCompareTo() throws Exception{
        Docente cognomeDiverso = new Docente("a.bianchi@unisa.it", "Bianchi", "Anna");
        Docente nomeDiverso = new Docente("a.rossi@unisa.it", "Rossi", "Antonia");
        Docente emailDiversa = new Docente("m.rossi2@unisa.it", "Rossi", "Mario");
        Docente omonimoStessaEmail = new Docente("m.rossi@unisa.it", "rossi", "mario");

        assertTrue(cognomeDiverso.compareTo(docente) < 0);
        assertTrue(docente.compareTo(cognomeDiverso) > 0);
        
        assertTrue(nomeDiverso.compareTo(docente) < 0);
        assertTrue(docente.compareTo(nomeDiverso) > 0);

        assertTrue(docente.compareTo(emailDiversa) > 0);
        assertTrue(emailDiversa.compareTo(docente) < 0);

        assertEquals(0, docente.compareTo(omonimoStessaEmail));
    }

    /**
     * @brief Test del metodo equals della classe Docente.
     *
     * Copre tutte le diramazioni di equals:
     * 1. Stesso riferimento in memoria (this == o)
     * 2. Confronto con null (o == null)
     * 3. Confronto con oggetto di classe diversa (getClass() != o.getClass())
     * 4. Altro Docente con la stessa e-mail (anche con case diverso)
     * 5. Altro Docente con e-mail diversa
     */
    @org.junit.jupiter.api.Test
    public void testEquals() throws Exception{
        Docente stessaEmail = new Docente("m.rossi@unisa.it", "Verdi", "Marco");
        Docente emailDiversa = new Docente("m.rossi2@unisa.it", "Rossi", "Mario");

        assertTrue(docente.equals(docente));

        assertFalse(docente.equals(null));

        assertFalse(docente.equals("m.rossi@unisa.it"));

        assertTrue(docente.equals(stessaEmail));

        assertFalse(docente.equals(emailDiversa));
    }

    /**
     * @brief Test del metodo hashCode della classe Docente.
     *
     * Verifica il contratto di hashCode: due istanze di Docente considerate
     * uguali da equals() devono restituire lo stesso codice hash.
     */
    @org.junit.jupiter.api.Test
    public void testHashCode() throws Exception{
        Docente stessaEmail = new Docente("m.rossi@unisa.it", "Verdi", "Marco");

        assertEquals(docente.hashCode(), stessaEmail.hashCode());
    }

    /**
     * Test del metodo toString della classe Docente.
     */
    @org.junit.jupiter.api.Test
    public void testToString() {
        String risultato = docente.toString();
        assertNotNull(risultato);
        assertTrue(risultato.contains("Mario"));
        assertTrue(risultato.contains("Rossi"));
    }
    
}
