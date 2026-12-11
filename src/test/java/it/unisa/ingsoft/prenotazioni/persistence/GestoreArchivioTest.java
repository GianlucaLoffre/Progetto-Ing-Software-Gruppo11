package it.unisa.ingsoft.prenotazioni.persistence;

import it.unisa.ingsoft.prenotazioni.model.Aula;
import it.unisa.ingsoft.prenotazioni.model.Docente;
import it.unisa.ingsoft.prenotazioni.model.FasciaOraria;
import it.unisa.ingsoft.prenotazioni.model.Prenotazione;
import it.unisa.ingsoft.prenotazioni.model.StatoAula;
import it.unisa.ingsoft.prenotazioni.model.TipologiaAttivita;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

public class GestoreArchivioTest {

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("Costruttori validi e gestione parametri nulli o vuoti")
    void testCostruttori() {
        GestoreArchivio defaultArchivio = new GestoreArchivio();
        assertEquals("archivio_prenotazioni.dat", defaultArchivio.getFileArchivio().getName());

        File fileCustom = tempDir.resolve("custom.dat").toFile();
        GestoreArchivio daFile = new GestoreArchivio(fileCustom);
        assertEquals(fileCustom, daFile.getFileArchivio());

        GestoreArchivio daStringa = new GestoreArchivio("  " + fileCustom.getAbsolutePath() + "  ");
        assertEquals(fileCustom.getAbsolutePath(), daStringa.getFileArchivio().getAbsolutePath());

        assertThrows(NullPointerException.class, () -> new GestoreArchivio((File) null));
        assertThrows(NullPointerException.class, () -> new GestoreArchivio((String) null));
        assertThrows(IllegalArgumentException.class, () -> new GestoreArchivio("   "));
    }

    @Test
    @DisplayName("Caricamento da file inesistente restituisce liste vuote senza errori")
    void testCaricamentoFileInesistente() throws IOException, ClassNotFoundException {
        File fileMancante = tempDir.resolve("non_esiste.dat").toFile();
        GestoreArchivio gestore = new GestoreArchivio(fileMancante);

        assertTrue(gestore.caricaAule().isEmpty());
        assertTrue(gestore.caricaDocenti().isEmpty());
        assertTrue(gestore.caricaPrenotazioni().isEmpty());
    }

    @Test
    @DisplayName("Salvataggio e ricaricamento completo su disco (inclusa creazione cartelle e pulizia file .tmp)")
    void testSalvaECaricaDati() throws IOException, ClassNotFoundException {
        File fileArchivio = tempDir.resolve("sottocartella/archivio_test.dat").toFile();
        GestoreArchivio gestore = new GestoreArchivio(fileArchivio);

        Aula aula = new Aula("F2-01", "P1", "F", 1, 60, StatoAula.DISPONIBILE, null);
        Docente docente = new Docente("m.rossi@unisa.it", "Rossi", "Mario");
        FasciaOraria fascia = new FasciaOraria(
                LocalDate.of(2027, 1, 12), LocalTime.of(9, 0), LocalTime.of(11, 0));
        Prenotazione prenotazione = new Prenotazione(
                "P-001", fascia, TipologiaAttivita.values()[0], "Ingegneria del Software", 45, aula, docente);
        prenotazione.setIdSerie("SERIE-01");

        gestore.salvaDati(List.of(aula), List.of(docente), List.of(prenotazione));

        assertTrue(fileArchivio.exists());
        assertFalse(new File(fileArchivio.getAbsolutePath() + ".tmp").exists());

        List<Aula> auleCaricate = gestore.caricaAule();
        List<Docente> docentiCaricati = gestore.caricaDocenti();
        List<Prenotazione> prenotazioniCaricate = gestore.caricaPrenotazioni();

        assertEquals(1, auleCaricate.size());
        assertEquals(aula, auleCaricate.get(0));

        assertEquals(1, docentiCaricati.size());
        assertEquals(docente, docentiCaricati.get(0));

        assertEquals(1, prenotazioniCaricate.size());
        assertEquals(prenotazione, prenotazioniCaricate.get(0));
        assertEquals("SERIE-01", prenotazioniCaricate.get(0).getIdSerie());
        assertTrue(prenotazioniCaricate.get(0).isRicorrente());
    }

    @Test
    @DisplayName("salvaDati con liste nulle lancia NullPointerException")
    void testSalvaDatiParametriNulli() {
        GestoreArchivio gestore = new GestoreArchivio(tempDir.resolve("null_test.dat").toFile());

        assertThrows(NullPointerException.class, () ->
                gestore.salvaDati(null, Collections.emptyList(), Collections.emptyList()));
        assertThrows(NullPointerException.class, () ->
                gestore.salvaDati(Collections.emptyList(), null, Collections.emptyList()));
        assertThrows(NullPointerException.class, () ->
                gestore.salvaDati(Collections.emptyList(), Collections.emptyList(), null));
    }

    @Test
    @DisplayName("Caricamento da file binario corrotto lancia IOException")
    void testCaricamentoFileCorrotto() throws IOException {
        Path fileCorrotto = tempDir.resolve("corrotto.dat");
        Files.writeString(fileCorrotto, "contenuto non serializzato valido", StandardCharsets.UTF_8);

        GestoreArchivio gestore = new GestoreArchivio(fileCorrotto.toFile());

        assertThrows(IOException.class, gestore::caricaAule);
    }

    @Test
    @DisplayName("Esportazione orario settimanale con attività ordinate, partecipanti e tag [Ricorrente]")
    void testEsportaOrarioSettimanaleConAttivita() throws IOException {
        GestoreArchivio gestore = new GestoreArchivio(tempDir.resolve("archivio.dat").toFile());

        Aula aula = new Aula("F2-02", "P2", "F", 1, 60, StatoAula.DISPONIBILE, null);
        Docente docente = new Docente("m.rossi@unisa.it", "Rossi", "Mario");
        TipologiaAttivita tipologia = TipologiaAttivita.values()[0];
        LocalDate lunedi = LocalDate.of(2027, 1, 11);

        // Due prenotazioni nello stesso giorno in ordine inverso per verificare l'ordinamento per oraInizio
        Prenotazione pPomeriggio = new Prenotazione(
                "P-2",
                new FasciaOraria(lunedi, LocalTime.of(15, 0), LocalTime.of(17, 0)),
                tipologia, "Laboratorio", null, aula, docente
        );
        Prenotazione pMattina = new Prenotazione(
                "P-1",
                new FasciaOraria(lunedi, LocalTime.of(9, 0), LocalTime.of(11, 0)),
                tipologia, "Lezione Teorica", 50, aula, docente
        );
        pMattina.setIdSerie("SERIE-TEST");

        File fileExport = tempDir.resolve("export/orario_p2.txt").toFile();
        gestore.esportaOrarioSettimanale(aula, lunedi, List.of(pPomeriggio, pMattina), fileExport);

        assertTrue(fileExport.exists());
        String contenuto = Files.readString(fileExport.toPath(), StandardCharsets.UTF_8);

        assertTrue(contenuto.contains("PROSPETTO ORARIO SETTIMANALE AULA"));
        assertTrue(contenuto.contains("Aula:       P2 (F2-02)"));
        assertTrue(contenuto.contains("Settimana:  dal 11/01/2027 al 17/01/2027"));
        assertTrue(contenuto.contains("LUNEDI 11/01/2027"));
        assertTrue(contenuto.contains("DOMENICA 17/01/2027"));
        assertTrue(contenuto.contains("09:00 - 11:00 | [" + tipologia + "] Lezione Teorica - Docente: "
                + docente.getNominativoCompleto() + " (Partecipanti: 50) [Ricorrente]"));
        assertTrue(contenuto.contains("15:00 - 17:00 | [" + tipologia + "] Laboratorio - Docente: "
                + docente.getNominativoCompleto()));

        // Verifica che la lezione delle 09:00 compaia prima di quella delle 15:00
        assertTrue(contenuto.indexOf("09:00 - 11:00") < contenuto.indexOf("15:00 - 17:00"));
        // I giorni senza impegni devono riportare la dicitura prevista
        assertTrue(contenuto.contains("Nessuna attività programmata."));
    }

    @Test
    @DisplayName("Esportazione orario di una settimana vuota include tutti i 7 giorni senza attività")
    void testEsportaOrarioSettimanaVuota() throws IOException {
        GestoreArchivio gestore = new GestoreArchivio(tempDir.resolve("archivio.dat").toFile());
        Aula aula = new Aula("F2-02", "P2", "F", 1, 60, StatoAula.DISPONIBILE, null);
        LocalDate lunedi = LocalDate.of(2027, 1, 11);
        File fileExport = tempDir.resolve("orario_vuoto.txt").toFile();

        gestore.esportaOrarioSettimanale(aula, lunedi, Collections.emptyList(), fileExport);

        String contenuto = Files.readString(fileExport.toPath(), StandardCharsets.UTF_8);
        assertTrue(contenuto.contains("LUNEDI 11/01/2027"));
        assertTrue(contenuto.contains("MARTEDI 12/01/2027"));
        assertTrue(contenuto.contains("MERCOLEDI 13/01/2027"));
        assertTrue(contenuto.contains("GIOVEDI 14/01/2027"));
        assertTrue(contenuto.contains("VENERDI 15/01/2027"));
        assertTrue(contenuto.contains("SABATO 16/01/2027"));
        assertTrue(contenuto.contains("DOMENICA 17/01/2027"));
        assertTrue(contenuto.contains("Nessuna attività programmata."));
    }

    @Test
    @DisplayName("esportaOrarioSettimanale rifiuta parametri nulli e date che non sono lunedì")
    void testEsportaOrarioValidazioneParametri() {
        GestoreArchivio gestore = new GestoreArchivio(tempDir.resolve("archivio.dat").toFile());
        Aula aula = new Aula("F2-02", "P2", "F", 1, 60, StatoAula.DISPONIBILE, null);
        LocalDate lunedi = LocalDate.of(2027, 1, 11);
        LocalDate martedi = LocalDate.of(2027, 1, 12);
        File fileExport = tempDir.resolve("export_invalido.txt").toFile();

        assertThrows(NullPointerException.class, () ->
                gestore.esportaOrarioSettimanale(null, lunedi, Collections.emptyList(), fileExport));
        assertThrows(NullPointerException.class, () ->
                gestore.esportaOrarioSettimanale(aula, null, Collections.emptyList(), fileExport));
        assertThrows(NullPointerException.class, () ->
                gestore.esportaOrarioSettimanale(aula, lunedi, null, fileExport));
        assertThrows(NullPointerException.class, () ->
                gestore.esportaOrarioSettimanale(aula, lunedi, Collections.emptyList(), null));
        assertThrows(IllegalArgumentException.class, () ->
                gestore.esportaOrarioSettimanale(aula, martedi, Collections.emptyList(), fileExport));
    }
}