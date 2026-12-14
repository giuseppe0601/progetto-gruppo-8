package it.unisa.diem.softeng.gestioneprenotazioni.model;

import it.unisa.diem.softeng.gestioneprenotazioni.exception.DatiNonValidiException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Test della classe Docente.
 *
 * @author Lorenzo Cerciello
 */
public class DocenteTest {

    // docente valido, ricreato prima di ogni test
    private Docente docente;

    public DocenteTest() {
    }

    @BeforeEach
    public void setUp() throws Exception {

        docente = new Docente("m.rossi@unisa.it", "Rossi", "Mario");
    }

    /**
     * Test of getNome method, of class Docente.
     */
    @Test
    public void testGetNome() {

        assertEquals("Mario", docente.getNome());
    }

    /**
     * Test of getCognome method, of class Docente.
     */
    @Test
    public void testGetCognome() {

        assertEquals("Rossi", docente.getCognome());
    }

    /**
     * Test of getEmail method, of class Docente.
     */
    @Test
    public void testGetEmail() {

        assertEquals("m.rossi@unisa.it", docente.getEmail());
    }

    /**
     * Test del controllo sull'e-mail, fatto dal costruttore.
     */
    @Test
    public void testEmail() {

        // e-mail valide
        assertDoesNotThrow(() -> new Docente("m.rossi@unisa.it", "Rossi", "Mario"));
        assertDoesNotThrow(() -> new Docente("g.bianchi2@unisa.it", "Bianchi", "Giulia"));

        // e-mail non valide
        assertThrows(DatiNonValidiException.class, () -> new Docente("m.9@unisa.it", "Rossi", "Mario"));
        assertThrows(DatiNonValidiException.class, () -> new Docente("a.456@unisa.it", "Rossi", "Alberto"));
        assertThrows(DatiNonValidiException.class, () -> new Docente("mario.rossi@unisa.it", "Rossi", "Mario"));
        assertThrows(DatiNonValidiException.class, () -> new Docente("M.Rossi@unisa.it", "Rossi", "Mario"));
        assertThrows(DatiNonValidiException.class, () -> new Docente("m.Pepe@unisa.it", "Pepe", "Mario"));
        assertThrows(DatiNonValidiException.class, () -> new Docente("m.rossi@studenti.unisa.it", "Rossi", "Mario"));
        assertThrows(DatiNonValidiException.class, () -> new Docente("m.rossi@gmail.com", "Rossi", "Mario"));
        assertThrows(DatiNonValidiException.class, () -> new Docente("m.@unisa.it", "Rossi", "Mario"));
    }

    /**
     * Test del controllo su nome e cognome, che non devono contenere cifre.
     */
    @Test
    public void testNomeCognome() {

        // nomi validi, anche con apostrofo, spazio o accento
        assertDoesNotThrow(() -> new Docente("a.damico@unisa.it", "D'Amico", "Niccolò"));
        assertDoesNotThrow(() -> new Docente("l.deluca@unisa.it", "De Luca", "Anna Maria"));

        // nome o cognome con cifre
        assertThrows(DatiNonValidiException.class, () -> new Docente("m.rossi@unisa.it", "Rossi", "Mario2"));
        assertThrows(DatiNonValidiException.class, () -> new Docente("m.rossi@unisa.it", "R0ssi", "Mario"));
    }

    /**
     * Test of aggiornaDati method, of class Docente.
     */
    @Test
    public void testAggiornaDati() throws Exception {

        // caso valido: tutti i dati vengono sostituiti
        docente.aggiornaDati("l.verdi@unisa.it", "Verdi", "Luigi");

        assertEquals("l.verdi@unisa.it", docente.getEmail());
        assertEquals("Verdi", docente.getCognome());
        assertEquals("Luigi", docente.getNome());

        // e-mail non valida
        assertThrows(DatiNonValidiException.class, () -> docente.aggiornaDati("luigi.verdi@unisa.it", "Bianchi", "Marco"));

        // nome con cifre
        assertThrows(DatiNonValidiException.class, () -> docente.aggiornaDati("m.bianchi@unisa.it", "Bianchi", "Marco3"));

        // dopo gli errori il docente deve essere rimasto com'era
        assertEquals("l.verdi@unisa.it", docente.getEmail());
        assertEquals("Verdi", docente.getCognome());
        assertEquals("Luigi", docente.getNome());
    }

    /**
     * Test of compareTo method, of class Docente.
     */
    @Test
    public void testCompareTo() throws Exception {

        Docente cognomeDiverso = new Docente("a.bianchi@unisa.it", "Bianchi", "Anna");
        Docente nomeDiverso = new Docente("a.rossi@unisa.it", "Rossi", "Antonia");
        Docente emailDiversa = new Docente("m.rossi2@unisa.it", "Rossi", "Mario");
        Docente stessiDati = new Docente("m.rossi@unisa.it", "rossi", "mario");

        // cognomi diversi: conta il cognome
        assertTrue(cognomeDiverso.compareTo(docente) < 0);
        assertTrue(docente.compareTo(cognomeDiverso) > 0);

        // stesso cognome: conta il nome
        assertTrue(nomeDiverso.compareTo(docente) < 0);
        assertTrue(docente.compareTo(nomeDiverso) > 0);

        // stesso cognome e nome: conta l'e-mail
        assertTrue(docente.compareTo(emailDiversa) < 0 || docente.compareTo(emailDiversa) > 0);
        assertEquals(-Integer.signum(emailDiversa.compareTo(docente)), Integer.signum(docente.compareTo(emailDiversa)));

        // stessi dati, maiuscole diverse: restituisce zero
        assertEquals(0, docente.compareTo(stessiDati));
    }

    /**
     * Test of equals method, of class Docente.
     */
    @Test
    public void testEquals() throws Exception {

        Docente stessaEmail = new Docente("m.rossi@unisa.it", "Verdi", "Marco");
        Docente emailDiversa = new Docente("m.rossi2@unisa.it", "Rossi", "Mario");

        // stesso oggetto
        assertTrue(docente.equals(docente));

        // null o classe diversa
        assertFalse(docente.equals(null));
        assertFalse(docente.equals("m.rossi@unisa.it"));

        // conta solo l'e-mail
        assertTrue(docente.equals(stessaEmail));
        assertFalse(docente.equals(emailDiversa));
    }

    /**
     * Test of hashCode method, of class Docente.
     */
    @Test
    public void testHashCode() throws Exception {

        // due docenti uguali per equals hanno lo stesso hash
        Docente stessaEmail = new Docente("m.rossi@unisa.it", "Verdi", "Marco");

        assertEquals(docente.hashCode(), stessaEmail.hashCode());
    }

    /**
     * Test of toString method, of class Docente.
     */
    @Test
    public void testToString() {

        String testo = docente.toString();

        assertTrue(testo.contains("Rossi"));
        assertTrue(testo.contains("Mario"));
    }

}