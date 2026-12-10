package it.unisa.ingsoft.prenotazioni.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class DocenteTest {

    @Test
    @DisplayName("Creazione valida di un docente")
    void testCreazioneValida() {
        Docente docente = new Docente("m.rossi@unisa.it", "Rossi", "Mario");

        assertEquals("m.rossi@unisa.it", docente.getEmail());
        assertEquals("Rossi", docente.getCognome());
        assertEquals("Mario", docente.getNome());
    }

    @Test
    @DisplayName("Parametri nulli nel costruttore lanciano NullPointerException")
    void testParametriNulliLanciaEccezione() {
        assertThrows(NullPointerException.class, () -> new Docente(null, "Rossi", "Mario"));
        assertThrows(NullPointerException.class, () -> new Docente("m.rossi@unisa.it", null, "Mario"));
        assertThrows(NullPointerException.class, () -> new Docente("m.rossi@unisa.it", "Rossi", null));
    }

    @Test
    @DisplayName("Email con formato non valido lancia IllegalArgumentException")
    void testEmailNonValidaLanciaEccezione() {
        assertThrows(IllegalArgumentException.class, () -> new Docente("email-non-valida", "Rossi", "Mario"));
        assertThrows(IllegalArgumentException.class, () -> new Docente("rossi@", "Rossi", "Mario"));
        assertThrows(IllegalArgumentException.class, () -> new Docente("@unisa.it", "Rossi", "Mario"));
        assertThrows(IllegalArgumentException.class, () -> new Docente("   ", "Rossi", "Mario"));
    }

    @Test
    @DisplayName("Cognome o nome vuoti lanciano IllegalArgumentException")
    void testNomeOCognomeVuotiLanciaEccezione() {
        assertThrows(IllegalArgumentException.class, () -> new Docente("m.rossi@unisa.it", "", "Mario"));
        assertThrows(IllegalArgumentException.class, () -> new Docente("m.rossi@unisa.it", "   ", "Mario"));
        assertThrows(IllegalArgumentException.class, () -> new Docente("m.rossi@unisa.it", "Rossi", ""));
        assertThrows(IllegalArgumentException.class, () -> new Docente("m.rossi@unisa.it", "Rossi", "   "));
    }

    @Test
    @DisplayName("equals e hashCode basati sull'email (chiave univoca)")
    void testEqualsEHashCode() {
        Docente d1 = new Docente("m.rossi@unisa.it", "Rossi", "Mario");
        Docente d2 = new Docente("m.rossi@unisa.it", "Rossi", "Mario");
        Docente d3 = new Docente("l.bianchi@unisa.it", "Bianchi", "Luca");

        assertEquals(d1, d2);
        assertEquals(d1.hashCode(), d2.hashCode());
        assertNotEquals(d1, d3);
    }

    @Test
    @DisplayName("toString non è nullo e contiene i dati principali")
    void testToString() {
        Docente d = new Docente("m.rossi@unisa.it", "Rossi", "Mario");
        String testo = d.toString();

        assertNotNull(testo);
        assertTrue(testo.contains("Rossi"));
    }
}