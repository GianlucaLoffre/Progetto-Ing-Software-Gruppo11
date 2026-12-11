package it.unisa.ingsoft.prenotazioni.model;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class GestorePrenotazioniTest {

    private ArchivioDAOStub daoStub;
    private GestorePrenotazioni gestore;

    private Aula aulaF1;
    private Aula aulaF2;
    private Docente docenteRossi;
    private Docente docenteBianchi;
    private TipologiaAttivita tipologiaBase;

    /**
     * Stub in-memory di ArchivioDAO per isolare i test di unità dal disco.
     */
    private static class ArchivioDAOStub implements ArchivioDAO {

        List<Aula> auleSalvate = new ArrayList<>();
        List<Docente> docentiSalvati = new ArrayList<>();
        List<Prenotazione> prenotazioniSalvate = new ArrayList<>();
        int chiamateSalva = 0;

        Aula ultimaAulaEsportata;
        LocalDate ultimoLunediEsportato;
        List<Prenotazione> ultimePrenotazioniEsportate;
        File ultimoFileEsportato;

        @Override
        public void salvaDati(List<Aula> aule, List<Docente> docenti, List<Prenotazione> prenotazioni) throws IOException {
            this.auleSalvate = new ArrayList<>(aule);
            this.docentiSalvati = new ArrayList<>(docenti);
            this.prenotazioniSalvate = new ArrayList<>(prenotazioni);
            this.chiamateSalva++;
        }

        @Override
        public List<Aula> caricaAule() throws IOException, ClassNotFoundException {
            return new ArrayList<>(auleSalvate);
        }

        @Override
        public List<Docente> caricaDocenti() throws IOException, ClassNotFoundException {
            return new ArrayList<>(docentiSalvati);
        }

        @Override
        public List<Prenotazione> caricaPrenotazioni() throws IOException, ClassNotFoundException {
            return new ArrayList<>(prenotazioniSalvate);
        }

        @Override
        public void esportaOrarioSettimanale(Aula aula, LocalDate lunediSettimana,
                                             List<Prenotazione> prenotazioniSettimana,
                                             File fileDestinazione) throws IOException {
            this.ultimaAulaEsportata = aula;
            this.ultimoLunediEsportato = lunediSettimana;
            this.ultimePrenotazioniEsportate = new ArrayList<>(prenotazioniSettimana);
            this.ultimoFileEsportato = fileDestinazione;
        }
    }

    private StatoAula getStatoNonDisponibile() {
        for (StatoAula s : StatoAula.values()) {
            if (s != StatoAula.DISPONIBILE) {
                return s;
            }
        }
        fail("Nessuno stato diverso da DISPONIBILE definito in StatoAula");
        return null;
    }

    @BeforeEach
    void setUp() {
        daoStub = new ArchivioDAOStub();
        gestore = new GestorePrenotazioni(daoStub);

        aulaF1 = new Aula("F2-01", "P1", "Edificio F", 1, 60, StatoAula.DISPONIBILE, null);
        aulaF2 = new Aula("F2-02", "P2", "Edificio F", 1, 100, StatoAula.DISPONIBILE, null);
        docenteRossi = new Docente("m.rossi@unisa.it", "Rossi", "Mario");
        docenteBianchi = new Docente("l.bianchi@unisa.it", "Bianchi", "Luca");
        tipologiaBase = TipologiaAttivita.values()[0];
    }

    // ==================== COSTRUTTORE ====================

    @Test
    @DisplayName("Costruttore con ArchivioDAO nullo lancia NullPointerException")
    void testCostruttoreArchivioNullo() {
        assertThrows(NullPointerException.class, () -> new GestorePrenotazioni(null));
    }

    // ==================== GESTIONE AULE (UC1) ====================

    @Test
    @DisplayName("Aggiunta aula valida, rifiuto codice duplicato e rifiuto stesso nome nello stesso edificio")
    void testAggiungiAula() {
        assertTrue(gestore.aggiungiAula(aulaF1));
        assertEquals(1, gestore.getAule().size());
        assertEquals(1, daoStub.chiamateSalva);

        // Stesso codice (case-insensitive) -> rifiutato
        Aula codiceDuplicato = new Aula("f2-01", "Altra", "Edificio E", 2, 50, StatoAula.DISPONIBILE, null);
        assertFalse(gestore.aggiungiAula(codiceDuplicato));

        // Stesso nome nello stesso edificio (case-insensitive) -> rifiutato
        Aula nomeDuplicatoStessoEdificio = new Aula("F2-99", "p1", "edificio f", 2, 50, StatoAula.DISPONIBILE, null);
        assertFalse(gestore.aggiungiAula(nomeDuplicatoStessoEdificio));

        // Stesso nome in edificio diverso -> consentito
        Aula stessoNomeAltroEdificio = new Aula("E1-01", "P1", "Edificio E", 1, 50, StatoAula.DISPONIBILE, null);
        assertTrue(gestore.aggiungiAula(stessoNomeAltroEdificio));
        assertEquals(2, gestore.getAule().size());

        assertThrows(NullPointerException.class, () -> gestore.aggiungiAula(null));
    }

    @Test
    @DisplayName("Modifica aula esistente, inesistente e controllo vincolo nome/edificio")
    void testModificaAula() {
        gestore.aggiungiAula(aulaF1);
        gestore.aggiungiAula(aulaF2);

        // Modifica valida mantenendo lo stesso codice
        Aula aggiornata = new Aula("F2-01", "P1 Ristrutturata", "Edificio F", 2, 80, getStatoNonDisponibile(), null);
        assertTrue(gestore.modificaAula(aggiornata));
        Aula recuperata = gestore.cercaAulaPerCodice("F2-01");
        assertEquals("P1 Ristrutturata", recuperata.getNome());
        assertEquals(80, recuperata.getCapienza());
        assertFalse(recuperata.isAgibile());

        // Tentativo di rinominare F2-01 come F2-02 nello stesso edificio -> rifiutato
        Aula conflittoNome = new Aula("F2-01", "P2", "Edificio F", 1, 80, StatoAula.DISPONIBILE, null);
        assertFalse(gestore.modificaAula(conflittoNome));

        // Modifica di aula inesistente -> false
        Aula inesistente = new Aula("X9-99", "Fantasma", "Edificio X", 0, 20, StatoAula.DISPONIBILE, null);
        assertFalse(gestore.modificaAula(inesistente));
    }

    @Test
    @DisplayName("Eliminazione aula: bloccata con prenotazioni future, consentita con sole prenotazioni passate")
    void testEliminaAula() {
        gestore.aggiungiAula(aulaF1);
        gestore.aggiungiDocente(docenteRossi);

        // Aula inesistente o codice vuoto
        assertFalse(gestore.eliminaAula(null));
        assertFalse(gestore.eliminaAula("   "));
        assertFalse(gestore.eliminaAula("INESISTENTE"));

        // Prenotazione futura blocca l'eliminazione
        FasciaOraria fasciaFutura = new FasciaOraria(
                LocalDate.now().plusDays(5), LocalTime.of(9, 0), LocalTime.of(11, 0));
        Prenotazione pFutura = new Prenotazione("P-FUT", fasciaFutura, tipologiaBase, "Lezione", 30, aulaF1, docenteRossi);
        gestore.inserisciPrenotazioneSingola(pFutura);

        assertFalse(gestore.eliminaAula("F2-01"));
        assertNotNull(gestore.cercaAulaPerCodice("F2-01"));

        // Rimuovo la futura e inserisco una prenotazione passata: eliminazione consentita
        gestore.eliminaPrenotazione("P-FUT");
        FasciaOraria fasciaPassata = new FasciaOraria(
                LocalDate.now().minusDays(5), LocalTime.of(9, 0), LocalTime.of(11, 0));
        Prenotazione pPassata = new Prenotazione("P-PASS", fasciaPassata, tipologiaBase, "Storico", 30, aulaF1, docenteRossi);
        gestore.inserisciPrenotazioneSingola(pPassata);

        assertTrue(gestore.eliminaAula("F2-01"));
        assertNull(gestore.cercaAulaPerCodice("F2-01"));
        assertEquals(1, gestore.getPrenotazioni().size());
    }

    @Test
    @DisplayName("Ricerca e filtro aule per nome/codice")
    void testFiltraAulePerNome() {
        gestore.aggiungiAula(aulaF1);
        gestore.aggiungiAula(aulaF2);

        assertEquals(2, gestore.filtraAulePerNome(null).size());
        assertEquals(2, gestore.filtraAulePerNome("  ").size());
        assertEquals(1, gestore.filtraAulePerNome("p2").size());
        assertEquals(1, gestore.filtraAulePerNome("f2-01").size());
        assertTrue(gestore.filtraAulePerNome("ZZZ").isEmpty());
    }

    @Test
    @DisplayName("Ricerca aule disponibili filtra per agibilità, capienza, sovrapposizioni e ordina per capienza")
    void testCercaAuleDisponibili() {
        Aula aulaGrande = new Aula("F2-03", "Aula Magna", "Edificio F", 0, 150, StatoAula.DISPONIBILE, null);
        Aula aulaManutenzione = new Aula("F2-04", "Lab Chiuso", "Edificio F", 1, 200, getStatoNonDisponibile(), null);

        gestore.aggiungiAula(aulaGrande);
        gestore.aggiungiAula(aulaF2); // 100 posti
        gestore.aggiungiAula(aulaF1); // 60 posti
        gestore.aggiungiAula(aulaManutenzione);
        gestore.aggiungiDocente(docenteRossi);

        LocalDate data = LocalDate.of(2027, 2, 10);
        FasciaOraria fascia = new FasciaOraria(data, LocalTime.of(9, 0), LocalTime.of(11, 0));

        // Occupo aulaF2 (100 posti) nella fascia richiesta
        gestore.inserisciPrenotazioneSingola(
                new Prenotazione("P-1", fascia, tipologiaBase, "Esame", 50, aulaF2, docenteRossi));

        // Richiedo almeno 50 posti: restano aulaF1 (60) e aulaGrande (150), ordinate per capienza crescente
        List<Aula> libere = gestore.cercaAuleDisponibili(fascia, 50);
        assertEquals(2, libere.size());
        assertEquals(aulaF1, libere.get(0));
        assertEquals(aulaGrande, libere.get(1));

        // Richiedo almeno 120 posti: resta solo aulaGrande
        List<Aula> libereGrandi = gestore.cercaAuleDisponibili(fascia, 120);
        assertEquals(1, libereGrandi.size());
        assertEquals(aulaGrande, libereGrandi.get(0));

        assertThrows(NullPointerException.class, () -> gestore.cercaAuleDisponibili(null, 10));
        assertThrows(IllegalArgumentException.class, () -> gestore.cercaAuleDisponibili(fascia, -1));
    }

    // ==================== GESTIONE DOCENTI (UC2) ====================

    @Test
    @DisplayName("CRUD docenti, ordinamento alfabetico e filtro nominativo/email")
    void testGestioneDocenti() {
        assertTrue(gestore.aggiungiDocente(docenteRossi));
        assertTrue(gestore.aggiungiDocente(docenteBianchi));
        // Email duplicata (case-insensitive)
        assertFalse(gestore.aggiungiDocente(new Docente("M.ROSSI@UNISA.IT", "Altro", "Nome")));

        // getDocenti() restituisce lista ordinata per cognome (Bianchi prima di Rossi)
        List<Docente> ordinati = gestore.getDocenti();
        assertEquals(2, ordinati.size());
        assertEquals(docenteBianchi, ordinati.get(0));
        assertEquals(docenteRossi, ordinati.get(1));
        assertThrows(UnsupportedOperationException.class, () -> ordinati.clear());

        // Modifica docente
        assertTrue(gestore.modificaDocente(new Docente("m.rossi@unisa.it", "Rossi", "Mariano")));
        assertEquals("Mariano", gestore.cercaDocentePerEmail("m.rossi@unisa.it").getNome());
        assertFalse(gestore.modificaDocente(new Docente("inesistente@unisa.it", "Verdi", "G")));

        // Filtro per cognome, nome e email
        assertEquals(1, gestore.filtraDocentiPerNominativo("bianchi").size());
        assertEquals(1, gestore.filtraDocentiPerNominativo("mariano rossi").size());
        assertEquals(1, gestore.filtraDocentiPerNominativo("l.bianchi@").size());
        assertEquals(2, gestore.filtraDocentiPerNominativo("").size());
    }

    @Test
    @DisplayName("Eliminazione docente: bloccata con prenotazioni future, consentita con sole passate")
    void testEliminaDocente() {
        gestore.aggiungiAula(aulaF1);
        gestore.aggiungiDocente(docenteRossi);

        FasciaOraria fasciaFutura = new FasciaOraria(
                LocalDate.now().plusDays(3), LocalTime.of(10, 0), LocalTime.of(12, 0));
        gestore.inserisciPrenotazioneSingola(
                new Prenotazione("P-DOC-FUT", fasciaFutura, tipologiaBase, "Lezione", 20, aulaF1, docenteRossi));

        assertFalse(gestore.eliminaDocente("m.rossi@unisa.it"));

        gestore.eliminaPrenotazione("P-DOC-FUT");
        FasciaOraria fasciaPassata = new FasciaOraria(
                LocalDate.now().minusDays(3), LocalTime.of(10, 0), LocalTime.of(12, 0));
        gestore.inserisciPrenotazioneSingola(
                new Prenotazione("P-DOC-PASS", fasciaPassata, tipologiaBase, "Storico", 20, aulaF1, docenteRossi));

        assertTrue(gestore.eliminaDocente("m.rossi@unisa.it"));
        assertNull(gestore.cercaDocentePerEmail("m.rossi@unisa.it"));
    }

    // ==================== PRENOTAZIONI SINGOLE E CONFLITTI (UC4) ====================

    @Test
    @DisplayName("Inserimento prenotazione singola valida, fasce adiacenti e rilevamento conflitti aula/docente/agibilità")
    void testInserisciPrenotazioneSingolaEConflitti() {
        gestore.aggiungiAula(aulaF1);
        gestore.aggiungiAula(aulaF2);
        gestore.aggiungiDocente(docenteRossi);
        gestore.aggiungiDocente(docenteBianchi);

        LocalDate data = LocalDate.of(2027, 3, 10);
        FasciaOraria fascia1 = new FasciaOraria(data, LocalTime.of(9, 0), LocalTime.of(11, 0));
        FasciaOraria fasciaSovrapposta = new FasciaOraria(data, LocalTime.of(10, 0), LocalTime.of(12, 0));
        FasciaOraria fasciaAdiacente = new FasciaOraria(data, LocalTime.of(11, 0), LocalTime.of(13, 0));

        Prenotazione p1 = new Prenotazione("P-1", fascia1, tipologiaBase, "Lezione 1", 40, aulaF1, docenteRossi);
        assertEquals(p1, gestore.inserisciPrenotazioneSingola(p1));

        // Conflitto aula (stessa aula, altro docente, fascia sovrapposta)
        Prenotazione conflittoAula = new Prenotazione("P-2", fasciaSovrapposta, tipologiaBase, "Conflitto Aula", 30, aulaF1, docenteBianchi);
        assertThrows(IllegalArgumentException.class, () -> gestore.inserisciPrenotazioneSingola(conflittoAula));

        // Conflitto docente (altra aula, stesso docente, fascia sovrapposta)
        Prenotazione conflittoDocente = new Prenotazione("P-3", fasciaSovrapposta, tipologiaBase, "Conflitto Docente", 30, aulaF2, docenteRossi);
        assertThrows(IllegalArgumentException.class, () -> gestore.inserisciPrenotazioneSingola(conflittoDocente));

        // Fascia adiacente sulla stessa aula e stesso docente -> consentita
        Prenotazione adiacente = new Prenotazione("P-4", fasciaAdiacente, tipologiaBase, "Lezione 2", 40, aulaF1, docenteRossi);
        assertDoesNotThrow(() -> gestore.inserisciPrenotazioneSingola(adiacente));
        assertEquals(2, gestore.getPrenotazioni().size());

        // Aula non agibile -> IllegalStateException
        Aula aulaNonAgibile = new Aula("F2-99", "Chiusa", "Edificio F", 1, 50, getStatoNonDisponibile(), null);
        Prenotazione suAulaChiusa = new Prenotazione("P-5", fascia1, tipologiaBase, "Test", 10, aulaNonAgibile, docenteBianchi);
        assertThrows(IllegalStateException.class, () -> gestore.inserisciPrenotazioneSingola(suAulaChiusa));
    }

    // ==================== PRENOTAZIONI RICORRENTI (UC5) ====================

    @Test
    @DisplayName("Inserimento serie ricorrente settimanale genera tutte le occorrenze con stesso idSerie")
    void testInserisciPrenotazioneRicorrenteValida() {
        gestore.aggiungiAula(aulaF1);
        gestore.aggiungiDocente(docenteRossi);

        LocalDate inizio = LocalDate.of(2027, 4, 5);
        LocalDate fine = LocalDate.of(2027, 4, 19); // 3 occorrenze: 5, 12, 19 aprile
        FasciaOraria fasciaBase = new FasciaOraria(inizio, LocalTime.of(14, 0), LocalTime.of(16, 0));
        Prenotazione base = new Prenotazione("P-BASE", fasciaBase, tipologiaBase, "Corso Settimanale", 50, aulaF1, docenteRossi);

        List<Prenotazione> create = gestore.inserisciPrenotazioneRicorrente(base, fine);

        assertEquals(3, create.size());
        assertEquals(3, gestore.getPrenotazioni().size());
        assertEquals("P-BASE", create.get(0).getId());
        assertEquals(LocalDate.of(2027, 4, 5), create.get(0).getData());
        assertEquals(LocalDate.of(2027, 4, 12), create.get(1).getData());
        assertEquals(LocalDate.of(2027, 4, 19), create.get(2).getData());

        String idSerie = create.get(0).getIdSerie();
        assertNotNull(idSerie);
        assertTrue(create.stream().allMatch(p -> idSerie.equals(p.getIdSerie()) && p.isRicorrente()));
    }

    @Test
    @DisplayName("Prenotazione ricorrente: atomicità in caso di conflitto su data intermedia e validazione dataFine")
    void testInserisciPrenotazioneRicorrenteConflittoEAtomicita() {
        gestore.aggiungiAula(aulaF1);
        gestore.aggiungiDocente(docenteRossi);
        gestore.aggiungiDocente(docenteBianchi);

        LocalDate inizio = LocalDate.of(2027, 5, 3);
        LocalDate secondaSettimana = LocalDate.of(2027, 5, 10);
        LocalDate fine = LocalDate.of(2027, 5, 17);

        // dataFine <= dataInizio -> IllegalArgumentException
        Prenotazione base = new Prenotazione("P-SERIE",
                new FasciaOraria(inizio, LocalTime.of(9, 0), LocalTime.of(11, 0)),
                tipologiaBase, "Corso", 40, aulaF1, docenteRossi);
        assertThrows(IllegalArgumentException.class, () -> gestore.inserisciPrenotazioneRicorrente(base, inizio));
        assertThrows(IllegalArgumentException.class, () -> gestore.inserisciPrenotazioneRicorrente(base, inizio.minusDays(1)));

        // Occupo la seconda settimana con un'altra prenotazione
        Prenotazione blocco = new Prenotazione("P-BLOCCO",
                new FasciaOraria(secondaSettimana, LocalTime.of(10, 0), LocalTime.of(12, 0)),
                tipologiaBase, "Esame", 30, aulaF1, docenteBianchi);
        gestore.inserisciPrenotazioneSingola(blocco);

        // La serie deve fallire e NON deve inserire nemmeno la prima occorrenza (atomicità)
        assertThrows(IllegalArgumentException.class, () -> gestore.inserisciPrenotazioneRicorrente(base, fine));
        assertEquals(1, gestore.getPrenotazioni().size());
        assertEquals("P-BLOCCO", gestore.getPrenotazioni().get(0).getId());
    }

    // ==================== ELIMINAZIONE SERIE (UC6) ====================

    @Test
    @DisplayName("Eliminazione occorrenze future di una serie ed eliminazione intera serie")
    void testEliminaSerieEFuture() {
        gestore.aggiungiAula(aulaF1);
        gestore.aggiungiDocente(docenteRossi);

        LocalDate d1 = LocalDate.of(2027, 6, 7);
        LocalDate d2 = LocalDate.of(2027, 6, 14);
        LocalDate d3 = LocalDate.of(2027, 6, 21);

        Prenotazione base = new Prenotazione("P-S1",
                new FasciaOraria(d1, LocalTime.of(9, 0), LocalTime.of(11, 0)),
                tipologiaBase, "Corso", 30, aulaF1, docenteRossi);
        List<Prenotazione> serie = gestore.inserisciPrenotazioneRicorrente(base, d3);
        String idSerie = serie.get(0).getIdSerie();

        // Elimino le occorrenze dal 14 giugno in poi: resta solo quella del 7 giugno
        assertTrue(gestore.eliminaPrenotazioniFutureSerie(idSerie, d2));
        assertEquals(1, gestore.getPrenotazioni().size());
        assertEquals(d1, gestore.getPrenotazioni().get(0).getData());

        // Elimino il resto della serie
        assertTrue(gestore.eliminaSeriePrenotazioni(idSerie));
        assertTrue(gestore.getPrenotazioni().isEmpty());
        assertFalse(gestore.eliminaSeriePrenotazioni("SERIE-INESISTENTE"));
    }

    // ==================== FILTRI, ORDINAMENTO E SOVRAPPOSIZIONE (UC7) ====================

    @Test
    @DisplayName("Filtri combinati prenotazioni, ordinamento cronologico e verificaSovrapposizione con esclusione ID")
    void testFiltriESovrapposizione() {
        gestore.aggiungiAula(aulaF1);
        gestore.aggiungiAula(aulaF2);
        gestore.aggiungiDocente(docenteRossi);
        gestore.aggiungiDocente(docenteBianchi);

        LocalDate d1 = LocalDate.of(2027, 7, 1);
        LocalDate d2 = LocalDate.of(2027, 7, 2);

        Prenotazione pTardi = new Prenotazione("P-TARDI",
                new FasciaOraria(d1, LocalTime.of(15, 0), LocalTime.of(17, 0)),
                tipologiaBase, "Pomeriggio", 20, aulaF1, docenteRossi);
        Prenotazione pPresto = new Prenotazione("P-PRESTO",
                new FasciaOraria(d1, LocalTime.of(9, 0), LocalTime.of(11, 0)),
                tipologiaBase, "Mattina", 20, aulaF2, docenteBianchi);
        Prenotazione pGiorno2 = new Prenotazione("P-G2",
                new FasciaOraria(d2, LocalTime.of(9, 0), LocalTime.of(11, 0)),
                tipologiaBase, "Giorno 2", 20, aulaF1, docenteBianchi);

        gestore.inserisciPrenotazioneSingola(pTardi);
        gestore.inserisciPrenotazioneSingola(pPresto);
        gestore.inserisciPrenotazioneSingola(pGiorno2);

        // Ordinamento cronologico
        List<Prenotazione> tutte = gestore.getPrenotazioni();
        assertEquals("P-PRESTO", tutte.get(0).getId());
        assertEquals("P-TARDI", tutte.get(1).getId());
        assertEquals("P-G2", tutte.get(2).getId());

        // Filtri combinati
        assertEquals(2, gestore.filtraPrenotazioni(d1, null, null).size());
        assertEquals(2, gestore.filtraPrenotazioni(null, "f2-01", null).size());
        assertEquals(2, gestore.filtraPrenotazioni(null, null, "l.bianchi@unisa.it").size());
        assertEquals(1, gestore.filtraPrenotazioni(d1, "F2-01", "m.rossi@unisa.it").size());

        // verificaSovrapposizione con e senza idPrenotazioneEsclusa
        FasciaOraria stessaFascia = new FasciaOraria(d1, LocalTime.of(15, 0), LocalTime.of(17, 0));
        assertTrue(gestore.verificaSovrapposizione("F2-01", stessaFascia, null));
        assertFalse(gestore.verificaSovrapposizione("F2-01", stessaFascia, "P-TARDI"));
    }

    // ==================== PERSISTENZA E ESPORTAZIONE (UC8) ====================

    @Test
    @DisplayName("Salvataggio e ricaricamento dati tramite ArchivioDAO")
    void testSalvaECaricaDati() throws IOException, ClassNotFoundException {
        gestore.aggiungiAula(aulaF1);
        gestore.aggiungiDocente(docenteRossi);
        Prenotazione p = new Prenotazione("P-PERS",
                new FasciaOraria(LocalDate.of(2027, 9, 10), LocalTime.of(9, 0), LocalTime.of(11, 0)),
                tipologiaBase, "Test Persistenza", 30, aulaF1, docenteRossi);
        gestore.inserisciPrenotazioneSingola(p);

        gestore.salvaDati();

        // Nuovo gestore collegato allo stesso DAO recupera tutto lo stato
        GestorePrenotazioni nuovoGestore = new GestorePrenotazioni(daoStub);
        nuovoGestore.caricaDati();

        assertEquals(1, nuovoGestore.getAule().size());
        assertEquals(1, nuovoGestore.getDocenti().size());
        assertEquals(1, nuovoGestore.getPrenotazioni().size());
        assertEquals("P-PERS", nuovoGestore.getPrenotazioni().get(0).getId());
    }

    @Test
    @DisplayName("Esportazione orario settimanale seleziona solo l'aula e la settimana richieste in ordine cronologico")
    void testEsportaOrarioSettimanale() throws IOException {
        gestore.aggiungiAula(aulaF1);
        gestore.aggiungiAula(aulaF2);
        gestore.aggiungiDocente(docenteRossi);

        LocalDate lunedi = LocalDate.of(2026, 12, 14); // Lunedì -> Domenica 20/12/2026

        // In settimana, su aulaF1 (in ordine inverso per testare ordinamento)
        Prenotazione pGiovedi = new Prenotazione("P-GIO",
                new FasciaOraria(LocalDate.of(2026, 12, 17), LocalTime.of(15, 0), LocalTime.of(17, 0)),
                tipologiaBase, "Giovedi", 40, aulaF1, docenteRossi);
        Prenotazione pMartedi = new Prenotazione("P-MAR",
                new FasciaOraria(LocalDate.of(2026, 12, 15), LocalTime.of(9, 0), LocalTime.of(11, 0)),
                tipologiaBase, "Martedi", 40, aulaF1, docenteRossi);
        // In settimana, ma su altra aula (aulaF2) -> deve essere esclusa
        Prenotazione pAltraAula = new Prenotazione("P-F2",
                new FasciaOraria(LocalDate.of(2026, 12, 16), LocalTime.of(9, 0), LocalTime.of(11, 0)),
                tipologiaBase, "Altra Aula", 40, aulaF2, docenteRossi);
        // Su aulaF1, ma fuori settimana -> deve essere esclusa
        Prenotazione pFuoriSettimana = new Prenotazione("P-OUT",
                new FasciaOraria(LocalDate.of(2026, 12, 21), LocalTime.of(9, 0), LocalTime.of(11, 0)),
                tipologiaBase, "Settimana Dopo", 40, aulaF1, docenteRossi);

        gestore.inserisciPrenotazioneSingola(pGiovedi);
        gestore.inserisciPrenotazioneSingola(pMartedi);
        gestore.inserisciPrenotazioneSingola(pAltraAula);
        gestore.inserisciPrenotazioneSingola(pFuoriSettimana);

        File fileFittizio = new File("orario_test.txt");
        gestore.esportaOrarioSettimanale(aulaF1, lunedi, fileFittizio);

        assertEquals(aulaF1, daoStub.ultimaAulaEsportata);
        assertEquals(lunedi, daoStub.ultimoLunediEsportato);
        assertEquals(fileFittizio, daoStub.ultimoFileEsportato);
        assertEquals(2, daoStub.ultimePrenotazioniEsportate.size());
        assertEquals("P-MAR", daoStub.ultimePrenotazioniEsportate.get(0).getId());
        assertEquals("P-GIO", daoStub.ultimePrenotazioniEsportate.get(1).getId());

        // Settimana vuota -> lista vuota passata al DAO senza errori
        gestore.esportaOrarioSettimanale(aulaF1, LocalDate.of(2027, 1, 11), fileFittizio);
        assertTrue(daoStub.ultimePrenotazioniEsportate.isEmpty());

        assertThrows(NullPointerException.class, () -> gestore.esportaOrarioSettimanale(null, lunedi, fileFittizio));
        assertThrows(NullPointerException.class, () -> gestore.esportaOrarioSettimanale(aulaF1, null, fileFittizio));
        assertThrows(NullPointerException.class, () -> gestore.esportaOrarioSettimanale(aulaF1, lunedi, null));
    }
}