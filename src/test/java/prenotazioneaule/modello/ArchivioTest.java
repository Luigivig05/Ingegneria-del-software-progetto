/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit5TestClass.java to edit this template
 */
package prenotazioneaule.modello;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 *
 * @author Luigi
 */
public class ArchivioTest {
    
    public ArchivioTest() {
    }
    
//    @BeforeAll
//    public static void setUpClass() {
//    }
//    
//    @AfterAll
//    public static void tearDownClass() {
//    }
//    
//    @BeforeEach
//    public void setUp() {
//    }
//    
//    @AfterEach
//    public void tearDown() {
//    }
//
//    /**
//     * Test of getAule method, of class Archivio.
//     */
//    @Test
//    public void testGetAule() {
//        System.out.println("getAule");
//        Archivio instance = new Archivio();
//        List<Aula> expResult = null;
//        List<Aula> result = instance.getAule();
//        assertEquals(expResult, result);
//        // TODO review the generated test code and remove the default call to fail.
//        fail("The test case is a prototype.");
//    }
//
//    /**
//     * Test of getDocenti method, of class Archivio.
//     */
//    @Test
//    public void testGetDocenti() {
//        System.out.println("getDocenti");
//        Archivio instance = new Archivio();
//        List<Docente> expResult = null;
//        List<Docente> result = instance.getDocenti();
//        assertEquals(expResult, result);
//        // TODO review the generated test code and remove the default call to fail.
//        fail("The test case is a prototype.");
//    }
//
//    /**
//     * Test of getPrenotazioni method, of class Archivio.
//     */
//    @Test
//    public void testGetPrenotazioni() {
//        System.out.println("getPrenotazioni");
//        Archivio instance = new Archivio();
//        List<Prenotazione> expResult = null;
//        List<Prenotazione> result = instance.getPrenotazioni();
//        assertEquals(expResult, result);
//        // TODO review the generated test code and remove the default call to fail.
//        fail("The test case is a prototype.");
//    }
//
//    /**
//     * Test of trovaAula method, of class Archivio.
//     */
//    @Test
//    public void testTrovaAula() {
//        System.out.println("trovaAula");
//        String codice = "";
//        Archivio instance = new Archivio();
//        Optional<Aula> expResult = null;
//        Optional<Aula> result = instance.trovaAula(codice);
//        assertEquals(expResult, result);
//        // TODO review the generated test code and remove the default call to fail.
//        fail("The test case is a prototype.");
//    }
//
//    /**
//     * Test of trovaDocente method, of class Archivio.
//     */
//    @Test
//    public void testTrovaDocente() {
//        System.out.println("trovaDocente");
//        String email = "";
//        Archivio instance = new Archivio();
//        Optional<Docente> expResult = null;
//        Optional<Docente> result = instance.trovaDocente(email);
//        assertEquals(expResult, result);
//        // TODO review the generated test code and remove the default call to fail.
//        fail("The test case is a prototype.");
//    }
//
//    /**
//     * Test of trovaPrenotazione method, of class Archivio.
//     */
//    @Test
//    public void testTrovaPrenotazione() {
//        System.out.println("trovaPrenotazione");
//        String codice = "";
//        Archivio instance = new Archivio();
//        Optional<Prenotazione> expResult = null;
//        Optional<Prenotazione> result = instance.trovaPrenotazione(codice);
//        assertEquals(expResult, result);
//        // TODO review the generated test code and remove the default call to fail.
//        fail("The test case is a prototype.");
//    }
//
//    /**
//     * Test of selezionaPrenotazioni method, of class Archivio.
//     */
//    @Test
//    public void testSelezionaPrenotazioni() {
//        System.out.println("selezionaPrenotazioni");
//        Criterio<Prenotazione> criterio = null;
//        Archivio instance = new Archivio();
//        List<Prenotazione> expResult = null;
//        List<Prenotazione> result = instance.selezionaPrenotazioni(criterio);
//        assertEquals(expResult, result);
//        // TODO review the generated test code and remove the default call to fail.
//        fail("The test case is a prototype.");
//    }
//
//    /**
//     * Test of aggiungiAula method, of class Archivio.
//     */
//    @Test
//    public void testAggiungiAula() {
//        System.out.println("aggiungiAula");
//        Aula aula = null;
//        Archivio instance = new Archivio();
//        instance.aggiungiAula(aula);
//        // TODO review the generated test code and remove the default call to fail.
//        fail("The test case is a prototype.");
//    }
//
//    /**
//     * Test of rimuoviAula method, of class Archivio.
//     */
//    @Test
//    public void testRimuoviAula() {
//        System.out.println("rimuoviAula");
//        Aula aula = null;
//        Archivio instance = new Archivio();
//        instance.rimuoviAula(aula);
//        // TODO review the generated test code and remove the default call to fail.
//        fail("The test case is a prototype.");
//    }
//
//    /**
//     * Test of aggiungiDocente method, of class Archivio.
//     */
//    @Test
//    public void testAggiungiDocente() {
//        System.out.println("aggiungiDocente");
//        Docente docente = null;
//        Archivio instance = new Archivio();
//        instance.aggiungiDocente(docente);
//        // TODO review the generated test code and remove the default call to fail.
//        fail("The test case is a prototype.");
//    }
//
//    /**
//     * Test of rimuoviDocente method, of class Archivio.
//     */
//    @Test
//    public void testRimuoviDocente() {
//        System.out.println("rimuoviDocente");
//        Docente docente = null;
//        Archivio instance = new Archivio();
//        instance.rimuoviDocente(docente);
//        // TODO review the generated test code and remove the default call to fail.
//        fail("The test case is a prototype.");
//    }
//
//    /**
//     * Test of aggiungiPrenotazione method, of class Archivio.
//     */
//    @Test
//    public void testAggiungiPrenotazione() {
//        System.out.println("aggiungiPrenotazione");
//        Prenotazione prenotazione = null;
//        Archivio instance = new Archivio();
//        instance.aggiungiPrenotazione(prenotazione);
//        // TODO review the generated test code and remove the default call to fail.
//        fail("The test case is a prototype.");
//    }
//
//    /**
//     * Test of rimuoviPrenotazione method, of class Archivio.
//     */
//    @Test
//    public void testRimuoviPrenotazione() {
//        System.out.println("rimuoviPrenotazione");
//        Prenotazione prenotazione = null;
//        Archivio instance = new Archivio();
//        instance.rimuoviPrenotazione(prenotazione);
//        // TODO review the generated test code and remove the default call to fail.
//        fail("The test case is a prototype.");
//    }
//
//    /**
//     * Test of rimuoviPrenotazioniFuture method, of class Archivio.
//     */
//    @Test
//    public void testRimuoviPrenotazioniFuture() {
//        System.out.println("rimuoviPrenotazioniFuture");
//        Criterio<Prenotazione> criterio = null;
//        LocalDateTime adesso = null;
//        Archivio instance = new Archivio();
//        List<Prenotazione> expResult = null;
//        List<Prenotazione> result = instance.rimuoviPrenotazioniFuture(criterio, adesso);
//        assertEquals(expResult, result);
//        // TODO review the generated test code and remove the default call to fail.
//        fail("The test case is a prototype.");
//    }
//
//    /**
//     * Test of generaCodicePrenotazione method, of class Archivio.
//     */
//    @Test
//    public void testGeneraCodicePrenotazione() {
//        System.out.println("generaCodicePrenotazione");
//        Archivio instance = new Archivio();
//        String expResult = "";
//        String result = instance.generaCodicePrenotazione();
//        assertEquals(expResult, result);
//        // TODO review the generated test code and remove the default call to fail.
//        fail("The test case is a prototype.");
//    }
//
//    /**
//     * Test of generaCodiceSerie method, of class Archivio.
//     */
//    @Test
//    public void testGeneraCodiceSerie() {
//        System.out.println("generaCodiceSerie");
//        Archivio instance = new Archivio();
//        String expResult = "";
//        String result = instance.generaCodiceSerie();
//        assertEquals(expResult, result);
//        // TODO review the generated test code and remove the default call to fail.
//        fail("The test case is a prototype.");
//    }
//
//    /**
//     * Test of isCoerente method, of class Archivio.
//     */
//    @Test
//    public void testIsCoerente() {
//        System.out.println("isCoerente");
//        LocalDateTime adesso = null;
//        Archivio instance = new Archivio();
//        boolean expResult = false;
//        boolean result = instance.isCoerente(adesso);
//        assertEquals(expResult, result);
//        // TODO review the generated test code and remove the default call to fail.
//        fail("The test case is a prototype.");
//    }
//
//    /**
//     * Test of copia method, of class Archivio.
//     */
//    @Test
//    public void testCopia() {
//        System.out.println("copia");
//        Archivio instance = new Archivio();
//        Archivio expResult = null;
//        Archivio result = instance.copia();
//        assertEquals(expResult, result);
//        // TODO review the generated test code and remove the default call to fail.
//        fail("The test case is a prototype.");
//    }
//    
}
