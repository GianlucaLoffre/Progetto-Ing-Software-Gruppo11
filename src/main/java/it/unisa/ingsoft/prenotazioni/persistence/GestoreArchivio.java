package it.unisa.ingsoft.prenotazioni.persistence;

import it.unisa.ingsoft.prenotazioni.model.Aula;
import it.unisa.ingsoft.prenotazioni.model.Docente;
import it.unisa.ingsoft.prenotazioni.model.Prenotazione;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

public class GestoreArchivio implements ArchivioDAO {
    @Override
    public void salvaDati(List<Aula> aule, List<Docente> docenti, List<Prenotazione> prenotazioni) throws IOException {

    }

    @Override
    public List<Aula> caricaAule() throws IOException, ClassNotFoundException {
        return List.of();
    }

    @Override
    public List<Docente> caricaDocenti() throws IOException, ClassNotFoundException {
        return List.of();
    }

    @Override
    public List<Prenotazione> caricaPrenotazioni() throws IOException, ClassNotFoundException {
        return List.of();
    }

    @Override
    public void esportaOrarioSettimanale(Aula aula, LocalDate lunediSettimana, List<Prenotazione> prenotazioniSettimana, File fileDestinazione) throws IOException {

    }
}
