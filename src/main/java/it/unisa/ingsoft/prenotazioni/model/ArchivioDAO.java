package it.unisa.ingsoft.prenotazioni.model;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

public interface ArchivioDAO {

    void salvaDati(List<Aula> aule, List<Docente> docenti, List<Prenotazione> prenotazioni) throws IOException;

    List<Aula> caricaAule() throws IOException, ClassNotFoundException;

    List<Docente> caricaDocenti() throws IOException, ClassNotFoundException;

    List<Prenotazione> caricaPrenotazioni() throws IOException, ClassNotFoundException;

    void esportaOrarioSettimanale(Aula aula, LocalDate lunediSettimana,
                                  List<Prenotazione> prenotazioniSettimana,
                                  File fileDestinazione) throws IOException;
}
