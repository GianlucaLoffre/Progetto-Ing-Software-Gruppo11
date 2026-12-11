package it.unisa.ingsoft.prenotazioni.model;

import java.time.LocalDate;
import java.time.LocalTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class PrenotazioneTest {

    private FasciaOraria fasciaBase;
    private Aula aulaBase;
    private Docente docenteBase;
    private TipologiaAttivita tipologiaBase;

    @BeforeEach
    void setUp() {
        fasciaBase = new FasciaOraria(
                LocalDate.of(2026, 12, 15),
                LocalTime.of(9, 0),
                LocalTime.of(11, 0)
        );
        aulaBase = new Aula("F2-01", "Aula P1", "Edificio F", 1, 60, StatoAula.DISPONIBILE, null);
        docenteBase = new Docente("m.rossi@unisa.it", "Rossi", "Mario");
        tipologiaBase = TipologiaAttivita.values()[0];
    }

    @Test
    @DisplayName("Creazione valida di una prenotazione singola con trim e helper temporali")
    void testCreazioneValida() {
        Prenotazione p = new Prenotazione(
                " PREN-001 ", fasciaBase, tipologiaBase,
                "  Ingegneria del Software  ", 45, aulaBase, docenteBase
        );

        assertEquals("PREN-001", p.getId());
        assertEquals(fasciaBase, p.getFasciaOraria());
        assertEquals(LocalDate.of(2026, 12, 15), p.getData());
        assertEquals(LocalTime.of(9, 0), p.getOraInizio());
        assertEquals(LocalTime.of(11, 0), p.getOraFine());
        assertEquals(tipologiaBase, p.getTipologia());
        assertEquals("Ingegneria del Software", p.getTitolo());
        assertEquals(45, p.getPartecipantiAttesi());
        assertEquals(aulaBase, p.getAula());
        assertEquals(docenteBase, p.getDocente());
        assertNull(p.getIdSerie());
        assertFalse(p.isRicorrente());
    }

    @Test
    @DisplayName("Creazione valida con partecipantiAttesi null (campo opzionale)")
    void testCreazionePartecipantiNull() {
        Prenotazione p = new Prenotazione(
                "PREN-002", fasciaBase, tipologiaBase,
                "Ricevimento", null, aulaBase, docenteBase
        );

        assertNull(p.getPartecipantiAttesi());
    }

    @Test
    @DisplayName("Parametri obbligatori nulli nel costruttore lanciano NullPointerException")
    void testCostruttoreParametriNulli() {
        assertThrows(NullPointerException.class, () ->
                new Prenotazione(null, fasciaBase, tipologiaBase, "Titolo", 30, aulaBase, docenteBase));
        assertThrows(NullPointerException.class, () ->
                new Prenotazione("ID-1", null, tipologiaBase, "Titolo", 30, aulaBase, docenteBase));
        assertThrows(NullPointerException.class, () ->
                new Prenotazione("ID-1", fasciaBase, null, "Titolo", 30, aulaBase, docenteBase));
        assertThrows(NullPointerException.class, () ->
                new Prenotazione("ID-1", fasciaBase, tipologiaBase, null, 30, aulaBase, docenteBase));
        assertThrows(NullPointerException.class, () ->
                new Prenotazione("ID-1", fasciaBase, tipologiaBase, "Titolo", 30, null, docenteBase));
        assertThrows(NullPointerException.class, () ->
                new Prenotazione("ID-1", fasciaBase, tipologiaBase, "Titolo", 30, aulaBase, null));
    }

    @Test
    @DisplayName("ID vuoto, titolo vuoto o partecipanti <= 0 nel costruttore lanciano IllegalArgumentException")
    void testCostruttoreParametriNonValidi() {
        assertThrows(IllegalArgumentException.class, () ->
                new Prenotazione("   ", fasciaBase, tipologiaBase, "Titolo", 30, aulaBase, docenteBase));
        assertThrows(IllegalArgumentException.class, () ->
                new Prenotazione("ID-1", fasciaBase, tipologiaBase, "  ", 30, aulaBase, docenteBase));
        assertThrows(IllegalArgumentException.class, () ->
                new Prenotazione("ID-1", fasciaBase, tipologiaBase, "Titolo", 0, aulaBase, docenteBase));
        assertThrows(IllegalArgumentException.class, () ->
                new Prenotazione("ID-1", fasciaBase, tipologiaBase, "Titolo", -10, aulaBase, docenteBase));
    }

    @Test
    @DisplayName("Setter validi aggiornano correttamente tutti i campi")
    void testSetterValidi() {
        Prenotazione p = new Prenotazione(
                "PREN-003", fasciaBase, tipologiaBase,
                "Lezione", 30, aulaBase, docenteBase
        );

        FasciaOraria nuovaFascia = new FasciaOraria(
                LocalDate.of(2026, 12, 16),
                LocalTime.of(14, 0),
                LocalTime.of(16, 0)
        );
        Aula nuovaAula = new Aula("F2-02", "Aula P2", "Edificio F", 1, 80, StatoAula.DISPONIBILE, null);
        Docente nuovoDocente = new Docente("l.bianchi@unisa.it", "Bianchi", "Luca");
        TipologiaAttivita[] tipologie = TipologiaAttivita.values();
        TipologiaAttivita nuovaTipologia = tipologie.length > 1 ? tipologie[1] : tipologie[0];

        p.setFasciaOraria(nuovaFascia);
        p.setTipologia(nuovaTipologia);
        p.setTitolo("  Seminario AI  ");
        p.setPartecipantiAttesi(null);
        p.setAula(nuovaAula);
        p.setDocente(nuovoDocente);

        assertEquals(nuovaFascia, p.getFasciaOraria());
        assertEquals(LocalDate.of(2026, 12, 16), p.getData());
        assertEquals(nuovaTipologia, p.getTipologia());
        assertEquals("Seminario AI", p.getTitolo());
        assertNull(p.getPartecipantiAttesi());
        assertEquals(nuovaAula, p.getAula());
        assertEquals(nuovoDocente, p.getDocente());

        p.setPartecipantiAttesi(50);
        assertEquals(50, p.getPartecipantiAttesi());
    }

    @Test
    @DisplayName("Setter con valori nulli o non validi lanciano eccezione")
    void testSetterNonValidi() {
        Prenotazione p = new Prenotazione(
                "PREN-004", fasciaBase, tipologiaBase,
                "Lezione", 30, aulaBase, docenteBase
        );

        assertThrows(NullPointerException.class, () -> p.setFasciaOraria(null));
        assertThrows(NullPointerException.class, () -> p.setTipologia(null));
        assertThrows(NullPointerException.class, () -> p.setTitolo(null));
        assertThrows(IllegalArgumentException.class, () -> p.setTitolo("   "));
        assertThrows(IllegalArgumentException.class, () -> p.setPartecipantiAttesi(0));
        assertThrows(IllegalArgumentException.class, () -> p.setPartecipantiAttesi(-5));
        assertThrows(NullPointerException.class, () -> p.setAula(null));
        assertThrows(NullPointerException.class, () -> p.setDocente(null));
    }

    @Test
    @DisplayName("Gestione serie ricorrente (setIdSerie e isRicorrente)")
    void testSerieRicorrente() {
        Prenotazione p = new Prenotazione(
                "PREN-005", fasciaBase, tipologiaBase,
                "Lezione", 40, aulaBase, docenteBase
        );

        assertFalse(p.isRicorrente());
        assertNull(p.getIdSerie());

        p.setIdSerie("  SERIE-123  ");
        assertEquals("SERIE-123", p.getIdSerie());
        assertTrue(p.isRicorrente());

        p.setIdSerie("   ");
        assertNull(p.getIdSerie());
        assertFalse(p.isRicorrente());

        p.setIdSerie("SERIE-456");
        assertTrue(p.isRicorrente());
        p.setIdSerie(null);
        assertNull(p.getIdSerie());
        assertFalse(p.isRicorrente());
    }

    @Test
    @DisplayName("siSovrappone rileva correttamente sovrapposizioni, adiacenze e parametri nulli")
    void testSiSovrappone() {
        Prenotazione p = new Prenotazione(
                "PREN-006", fasciaBase, tipologiaBase,
                "Lezione", 40, aulaBase, docenteBase
        );

        FasciaOraria sovrapposta = new FasciaOraria(
                LocalDate.of(2026, 12, 15), LocalTime.of(10, 0), LocalTime.of(12, 0));
        FasciaOraria adiacente = new FasciaOraria(
                LocalDate.of(2026, 12, 15), LocalTime.of(11, 0), LocalTime.of(13, 0));
        FasciaOraria altroGiorno = new FasciaOraria(
                LocalDate.of(2026, 12, 16), LocalTime.of(9, 0), LocalTime.of(11, 0));

        assertTrue(p.siSovrappone(sovrapposta));
        assertFalse(p.siSovrappone(adiacente));
        assertFalse(p.siSovrappone(altroGiorno));
        assertThrows(NullPointerException.class, () -> p.siSovrappone(null));
    }

    @Test
    @DisplayName("equals e hashCode si basano esclusivamente sull'ID univoco")
    void testEqualsEHashCode() {
        Prenotazione p1 = new Prenotazione(
                "PREN-100", fasciaBase, tipologiaBase,
                "Lezione A", 30, aulaBase, docenteBase
        );
        Prenotazione p2 = new Prenotazione(
                "PREN-100", fasciaBase, tipologiaBase,
                "Lezione B", 50, aulaBase, docenteBase
        );
        Prenotazione pDiversa = new Prenotazione(
                "PREN-200", fasciaBase, tipologiaBase,
                "Lezione A", 30, aulaBase, docenteBase
        );

        assertEquals(p1, p1);
        assertEquals(p1, p2);
        assertEquals(p1.hashCode(), p2.hashCode());
        assertNotEquals(p1, pDiversa);
        assertNotEquals(p1, null);
        assertNotEquals(p1, "PREN-100");
    }

    @Test
    @DisplayName("toString restituisce il formato atteso")
    void testToString() {
        Prenotazione p = new Prenotazione(
                "PREN-007", fasciaBase, tipologiaBase,
                "Ingegneria del Software", 40, aulaBase, docenteBase
        );

        String atteso = fasciaBase + " | Aula P1 (F2-01) - Ingegneria del Software ["
                + docenteBase.getNominativoCompleto() + "]";
        assertEquals(atteso, p.toString());
    }
}