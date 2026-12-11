package it.unisa.ingsoft.prenotazioni.model;

import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class AulaTest {

    private StatoAula getStatoNonDisponibile() {
        for (StatoAula s : StatoAula.values()) {
            if (s != StatoAula.DISPONIBILE) {
                return s;
            }
        }
        fail("Nessuno stato diverso da DISPONIBILE definito in StatoAula");
        return null;
    }

    @Test
    @DisplayName("Creazione valida di un'aula con trim e copia difensiva delle dotazioni")
    void testCreazioneValida() {
        Set<Dotazioni> dotazioniIniziali = new HashSet<>();
        Dotazioni[] tutte = Dotazioni.values();
        if (tutte.length > 0) {
            dotazioniIniziali.add(tutte[0]);
        }

        Aula aula = new Aula(" F2-01 ", " Aula P1 ", " Edificio F ", 1, 60, StatoAula.DISPONIBILE, dotazioniIniziali);

        assertEquals("F2-01", aula.getCodiceIdentificativo());
        assertEquals("Aula P1", aula.getNome());
        assertEquals("Edificio F", aula.getEdificio());
        assertEquals(1, aula.getPiano());
        assertEquals(60, aula.getCapienza());
        assertEquals(StatoAula.DISPONIBILE, aula.getStato());
        assertTrue(aula.isAgibile());
        assertEquals(dotazioniIniziali, aula.getDotazioni());

        // Verifica copia difensiva: modificare il set esterno non altera l'aula
        dotazioniIniziali.clear();
        if (tutte.length > 0) {
            assertTrue(aula.getDotazioni().contains(tutte[0]));
        }
    }

    @Test
    @DisplayName("Creazione con dotazioni nulle inizializza un insieme vuoto")
    void testCreazioneConDotazioniNulle() {
        Aula aula = new Aula("F2-02", "Aula P2", "Edificio F", 0, 40, StatoAula.DISPONIBILE, null);

        assertNotNull(aula.getDotazioni());
        assertTrue(aula.getDotazioni().isEmpty());
    }

    @Test
    @DisplayName("Parametri obbligatori nulli nel costruttore lanciano NullPointerException")
    void testCostruttoreParametriNulli() {
        assertThrows(NullPointerException.class, () ->
                new Aula(null, "P1", "F", 1, 50, StatoAula.DISPONIBILE, null));
        assertThrows(NullPointerException.class, () ->
                new Aula("F2-01", null, "F", 1, 50, StatoAula.DISPONIBILE, null));
        assertThrows(NullPointerException.class, () ->
                new Aula("F2-01", "P1", null, 1, 50, StatoAula.DISPONIBILE, null));
        assertThrows(NullPointerException.class, () ->
                new Aula("F2-01", "P1", "F", 1, 50, null, null));
    }

    @Test
    @DisplayName("Stringhe vuote o capienza non positiva nel costruttore lanciano IllegalArgumentException")
    void testCostruttoreParametriNonValidi() {
        assertThrows(IllegalArgumentException.class, () ->
                new Aula("   ", "P1", "F", 1, 50, StatoAula.DISPONIBILE, null));
        assertThrows(IllegalArgumentException.class, () ->
                new Aula("F2-01", "", "F", 1, 50, StatoAula.DISPONIBILE, null));
        assertThrows(IllegalArgumentException.class, () ->
                new Aula("F2-01", "P1", "  ", 1, 50, StatoAula.DISPONIBILE, null));
        assertThrows(IllegalArgumentException.class, () ->
                new Aula("F2-01", "P1", "F", 1, 0, StatoAula.DISPONIBILE, null));
        assertThrows(IllegalArgumentException.class, () ->
                new Aula("F2-01", "P1", "F", 1, -10, StatoAula.DISPONIBILE, null));
    }

    @Test
    @DisplayName("Setter validi aggiornano correttamente i campi")
    void testSetterValidi() {
        Aula aula = new Aula("F2-01", "P1", "Edificio F", 1, 50, StatoAula.DISPONIBILE, null);
        StatoAula altroStato = getStatoNonDisponibile();

        aula.setNome("  Laboratorio Turing  ");
        aula.setEdificio("  Edificio E  ");
        aula.setPiano(-1);
        aula.setCapienza(120);
        aula.setStato(altroStato);

        assertEquals("Laboratorio Turing", aula.getNome());
        assertEquals("Edificio E", aula.getEdificio());
        assertEquals(-1, aula.getPiano());
        assertEquals(120, aula.getCapienza());
        assertEquals(altroStato, aula.getStato());
        assertFalse(aula.isAgibile());
    }

    @Test
    @DisplayName("Setter con valori nulli o non validi lanciano eccezione")
    void testSetterNonValidi() {
        Aula aula = new Aula("F2-01", "P1", "Edificio F", 1, 50, StatoAula.DISPONIBILE, null);

        assertThrows(NullPointerException.class, () -> aula.setNome(null));
        assertThrows(IllegalArgumentException.class, () -> aula.setNome("   "));

        assertThrows(NullPointerException.class, () -> aula.setEdificio(null));
        assertThrows(IllegalArgumentException.class, () -> aula.setEdificio(""));

        assertThrows(IllegalArgumentException.class, () -> aula.setCapienza(0));
        assertThrows(IllegalArgumentException.class, () -> aula.setCapienza(-5));

        assertThrows(NullPointerException.class, () -> aula.setStato(null));
    }

    @Test
    @DisplayName("Gestione dotazioni: aggiunta, rimozione, setDotazioni e immutabilità del getter")
    void testGestioneDotazioni() {
        Aula aula = new Aula("F2-01", "P1", "Edificio F", 1, 50, StatoAula.DISPONIBILE, null);
        Dotazioni[] tutte = Dotazioni.values();
        assertTrue(tutte.length > 0, "L'enum Dotazioni deve avere almeno un valore");
        Dotazioni d1 = tutte[0];

        assertThrows(NullPointerException.class, () -> aula.aggiungiDotazione(null));

        assertTrue(aula.aggiungiDotazione(d1));
        assertFalse(aula.aggiungiDotazione(d1));
        assertTrue(aula.getDotazioni().contains(d1));

        // Il Set restituito da getDotazioni() non deve essere modificabile
        assertThrows(UnsupportedOperationException.class, () -> aula.getDotazioni().clear());

        assertTrue(aula.rimuoviDotazione(d1));
        assertFalse(aula.rimuoviDotazione(d1));
        assertTrue(aula.getDotazioni().isEmpty());

        // setDotazioni con null svuota l'insieme
        aula.setDotazioni(Set.of(d1));
        assertEquals(1, aula.getDotazioni().size());
        aula.setDotazioni(null);
        assertTrue(aula.getDotazioni().isEmpty());
    }

    @Test
    @DisplayName("equals e hashCode si basano sul codice identificativo case-insensitive")
    void testEqualsEHashCode() {
        Aula aula1 = new Aula("F2-01", "Aula P1", "Edificio F", 1, 60, StatoAula.DISPONIBILE, null);
        Aula aula2 = new Aula("f2-01", "Altro Nome", "Edificio E", 2, 100, getStatoNonDisponibile(), null);
        Aula aulaDiversa = new Aula("F2-02", "Aula P1", "Edificio F", 1, 60, StatoAula.DISPONIBILE, null);

        assertEquals(aula1, aula1);
        assertEquals(aula1, aula2);
        assertEquals(aula1.hashCode(), aula2.hashCode());
        assertNotEquals(aula1, aulaDiversa);
        assertNotEquals(aula1, null);
        assertNotEquals(aula1, "F2-01");
    }

    @Test
    @DisplayName("toString restituisce il formato atteso")
    void testToString() {
        Aula aula = new Aula("F2-01", "Aula P1", "Edificio F", 1, 60, StatoAula.DISPONIBILE, null);

        assertEquals("Aula P1 (F2-01) - Edificio F [60 posti]", aula.toString());
    }
}