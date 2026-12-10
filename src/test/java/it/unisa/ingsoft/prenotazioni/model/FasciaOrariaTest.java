package it.unisa.ingsoft.prenotazioni.model;

import java.time.LocalDate;
import java.time.LocalTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class FasciaOrariaTest {

    private static final LocalDate DATA_BASE = LocalDate.of(2026, 12, 15);

    @Test
    @DisplayName("Creazione valida di una fascia oraria")
    void testCreazioneValida() {
        LocalTime inizio = LocalTime.of(9, 0);
        LocalTime fine = LocalTime.of(11, 0);

        FasciaOraria fascia = new FasciaOraria(DATA_BASE, inizio, fine);

        assertEquals(DATA_BASE, fascia.getData());
        assertEquals(inizio, fascia.getOraInizio());
        assertEquals(fine, fascia.getOraFine());
    }

    @Test
    @DisplayName("Parametri nulli nel costruttore lanciano NullPointerException")
    void testParametriNulliLanciaEccezione() {
        LocalTime inizio = LocalTime.of(9, 0);
        LocalTime fine = LocalTime.of(11, 0);

        assertThrows(NullPointerException.class, () -> new FasciaOraria(null, inizio, fine));
        assertThrows(NullPointerException.class, () -> new FasciaOraria(DATA_BASE, null, fine));
        assertThrows(NullPointerException.class, () -> new FasciaOraria(DATA_BASE, inizio, null));
    }

    @Test
    @DisplayName("Orario di fine precedente o uguale a quello di inizio lancia IllegalArgumentException")
    void testOrariNonValidiLanciaEccezione() {
        LocalTime nove = LocalTime.of(9, 0);
        LocalTime undici = LocalTime.of(11, 0);

        assertThrows(IllegalArgumentException.class, () -> new FasciaOraria(DATA_BASE, undici, nove));
        assertThrows(IllegalArgumentException.class, () -> new FasciaOraria(DATA_BASE, nove, nove));
    }

    @Test
    @DisplayName("Sovrapposizione parziale nello stesso giorno restituisce true")
    void testSiSovrapponeParziale() {
        FasciaOraria f1 = new FasciaOraria(DATA_BASE, LocalTime.of(9, 0), LocalTime.of(11, 0));
        FasciaOraria f2 = new FasciaOraria(DATA_BASE, LocalTime.of(10, 0), LocalTime.of(12, 0));

        assertTrue(f1.siSovrappone(f2));
        assertTrue(f2.siSovrappone(f1));
    }

    @Test
    @DisplayName("Una fascia contenuta interamente in un'altra restituisce true")
    void testSiSovrapponeContenuta() {
        FasciaOraria esterna = new FasciaOraria(DATA_BASE, LocalTime.of(9, 0), LocalTime.of(13, 0));
        FasciaOraria interna = new FasciaOraria(DATA_BASE, LocalTime.of(10, 0), LocalTime.of(11, 0));

        assertTrue(esterna.siSovrappone(interna));
        assertTrue(interna.siSovrappone(esterna));
    }

    @Test
    @DisplayName("Due fasce identiche si sovrappongono")
    void testSiSovrapponeIdentiche() {
        FasciaOraria f1 = new FasciaOraria(DATA_BASE, LocalTime.of(9, 0), LocalTime.of(11, 0));
        FasciaOraria f2 = new FasciaOraria(DATA_BASE, LocalTime.of(9, 0), LocalTime.of(11, 0));

        assertTrue(f1.siSovrappone(f2));
    }

    @Test
    @DisplayName("Fasce adiacenti (fine di una coincide con inizio dell'altra) NON si sovrappongono")
    void testNonSiSovrapponeAdiacenti() {
        FasciaOraria f1 = new FasciaOraria(DATA_BASE, LocalTime.of(9, 0), LocalTime.of(11, 0));
        FasciaOraria f2 = new FasciaOraria(DATA_BASE, LocalTime.of(11, 0), LocalTime.of(13, 0));

        assertFalse(f1.siSovrappone(f2));
        assertFalse(f2.siSovrappone(f1));
    }

    @Test
    @DisplayName("Stesso orario in giorni diversi NON si sovrappone")
    void testNonSiSovrapponeGiorniDiversi() {
        FasciaOraria f1 = new FasciaOraria(DATA_BASE, LocalTime.of(9, 0), LocalTime.of(11, 0));
        FasciaOraria f2 = new FasciaOraria(DATA_BASE.plusDays(1), LocalTime.of(9, 0), LocalTime.of(11, 0));

        assertFalse(f1.siSovrappone(f2));
    }

    @Test
    @DisplayName("siSovrappone con argomento null lancia NullPointerException")
    void testSiSovrapponeConNull() {
        FasciaOraria f1 = new FasciaOraria(DATA_BASE, LocalTime.of(9, 0), LocalTime.of(11, 0));

        assertThrows(NullPointerException.class, () -> f1.siSovrappone(null));
    }

    @Test
    @DisplayName("equals e hashCode coerenti tra fasce uguali e diverse")
    void testEqualsEHashCode() {
        FasciaOraria f1 = new FasciaOraria(DATA_BASE, LocalTime.of(9, 0), LocalTime.of(11, 0));
        FasciaOraria f2 = new FasciaOraria(DATA_BASE, LocalTime.of(9, 0), LocalTime.of(11, 0));
        FasciaOraria f3 = new FasciaOraria(DATA_BASE, LocalTime.of(11, 0), LocalTime.of(13, 0));

        assertEquals(f1, f2);
        assertEquals(f1.hashCode(), f2.hashCode());
        assertNotEquals(f1, f3);
    }
}