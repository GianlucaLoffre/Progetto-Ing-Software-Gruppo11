package it.unisa.ingsoft.prenotazioni.model;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

public class GestorePrenotazioni implements ServizioDipartimento {

    private final ArchivioDAO archivio;
    private List<Aula> aule;
    private List<Docente> docenti;
    private List<Prenotazione> prenotazioni;

    public GestorePrenotazioni(ArchivioDAO archivio) {
        this.archivio = archivio;
    }

    @Override
    public boolean aggiungiAula(Aula aula) {
        return false;
    }

    @Override
    public boolean modificaAula(Aula aula) {
        return false;
    }

    @Override
    public boolean eliminaAula(String codiceIdentificativo) {
        return false;
    }

    @Override
    public Aula cercaAulaPerCodice(String codiceIdentificativo) {
        return null;
    }

    @Override
    public List<Aula> getAule() {
        return null;
    }

    @Override
    public List<Aula> filtraAulePerNome(String query) {
        return null;
    }

    @Override
    public List<Aula> cercaAuleDisponibili(FasciaOraria fasciaOraria, int capienzaMinima) {
        return null;
    }

    @Override
    public boolean aggiungiDocente(Docente docente) {
        return false;
    }

    @Override
    public boolean modificaDocente(Docente docente) {
        return false;
    }

    @Override
    public boolean eliminaDocente(String email) {
        return false;
    }

    @Override
    public Docente cercaDocentePerEmail(String email) {
        return null;
    }

    @Override
    public List<Docente> getDocenti() {
        return null;
    }

    @Override
    public List<Docente> filtraDocentiPerNominativo(String query) {
        return null;
    }

    @Override
    public Prenotazione inserisciPrenotazioneSingola(Prenotazione prenotazione) {
        return null;
    }

    @Override
    public List<Prenotazione> inserisciPrenotazioneRicorrente(Prenotazione prenotazioneBase, LocalDate dataFine) {
        return null;
    }

    @Override
    public boolean eliminaPrenotazione(String idPrenotazione) {
        return false;
    }

    @Override
    public boolean eliminaSeriePrenotazioni(String idSerie) {
        return false;
    }

    @Override
    public boolean eliminaPrenotazioniFutureSerie(String idSerie, LocalDate aPartireDa) {
        return false;
    }

    @Override
    public List<Prenotazione> getPrenotazioni() {
        return null;
    }

    @Override
    public List<Prenotazione> filtraPrenotazioni(LocalDate data, String codiceAula, String emailDocente) {
        return null;
    }

    @Override
    public boolean verificaSovrapposizione(String codiceAula, FasciaOraria fasciaOraria, String idPrenotazioneEsclusa) {
        return false;
    }

    @Override
    public void caricaDati() throws IOException, ClassNotFoundException {
    }

    @Override
    public void salvaDati() throws IOException {
    }

    @Override
    public void esportaOrarioSettimanale(Aula aula, LocalDate lunediSettimana, File fileDestinazione) throws IOException {
    }
}