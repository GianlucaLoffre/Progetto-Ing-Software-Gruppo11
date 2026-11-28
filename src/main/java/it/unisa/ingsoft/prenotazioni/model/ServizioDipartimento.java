package it.unisa.ingsoft.prenotazioni.model;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

public interface ServizioDipartimento {

    boolean aggiungiAula(Aula aula);

    boolean modificaAula(Aula aula);

    boolean eliminaAula(String codiceIdentificativo);

    Aula cercaAulaPerCodice(String codiceIdentificativo);

    List<Aula> getAule();

    List<Aula> filtraAulePerNome(String query);

    List<Aula> cercaAuleDisponibili(FasciaOraria fasciaOraria, int capienzaMinima);

    boolean aggiungiDocente(Docente docente);

    boolean modificaDocente(Docente docente);

    boolean eliminaDocente(String email);

    Docente cercaDocentePerEmail(String email);

    List<Docente> getDocenti();

    List<Docente> filtraDocentiPerNominativo(String query);

    Prenotazione inserisciPrenotazioneSingola(Prenotazione prenotazione);

    List<Prenotazione> inserisciPrenotazioneRicorrente(Prenotazione prenotazioneBase, LocalDate dataFine);

    boolean eliminaPrenotazione(String idPrenotazione);

    boolean eliminaSeriePrenotazioni(String idSerie);

    boolean eliminaPrenotazioniFutureSerie(String idSerie, LocalDate aPartireDa);

    List<Prenotazione> getPrenotazioni();

    List<Prenotazione> filtraPrenotazioni(LocalDate data, String codiceAula, String emailDocente);

    boolean verificaSovrapposizione(String codiceAula, FasciaOraria fasciaOraria, String idPrenotazioneEsclusa);

    void caricaDati() throws IOException, ClassNotFoundException;

    void salvaDati() throws IOException;

    void esportaOrarioSettimanale(Aula aula, LocalDate lunediSettimana, File fileDestinazione) throws IOException;
}
