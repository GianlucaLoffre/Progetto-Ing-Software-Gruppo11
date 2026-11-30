package it.unisa.ingsoft.prenotazioni.model;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

/**
 * @brief Interfaccia per la gestione della persistenza e dell'esportazione dei dati dell'archivio.
 */
public interface ArchivioDAO {

    /**
     * @brief Salva in modo persistente gli elenchi di aule, docenti e prenotazioni.
     * @param aule Lista delle aule da salvare.
     * @param docenti Lista dei docenti da salvare.
     * @param prenotazioni Lista delle prenotazioni da salvare.
     * @throws IOException Se si verifica un errore durante la scrittura su file.
     */
    void salvaDati(List<Aula> aule, List<Docente> docenti, List<Prenotazione> prenotazioni) throws IOException;

    /**
     * @brief Carica l'elenco delle aule salvate nell'archivio.
     * @return Lista delle aule caricate.
     * @throws IOException Se si verifica un errore durante la lettura del file.
     * @throws ClassNotFoundException Se la classe degli oggetti deserializzati non viene trovata.
     */
    List<Aula> caricaAule() throws IOException, ClassNotFoundException;

    /**
     * @brief Carica l'elenco dei docenti salvati nell'archivio.
     * @return Lista dei docenti caricati.
     * @throws IOException Se si verifica un errore durante la lettura del file.
     * @throws ClassNotFoundException Se la classe degli oggetti deserializzati non viene trovata.
     */
    List<Docente> caricaDocenti() throws IOException, ClassNotFoundException;

    /**
     * @brief Carica l'elenco delle prenotazioni salvate nell'archivio.
     * @return Lista delle prenotazioni caricate.
     * @throws IOException Se si verifica un errore durante la lettura del file.
     * @throws ClassNotFoundException Se la classe degli oggetti deserializzati non viene trovata.
     */
    List<Prenotazione> caricaPrenotazioni() throws IOException, ClassNotFoundException;

    /**
     * @brief Esporta su file il prospetto orario settimanale di una specifica aula.
     * @param aula Aula di riferimento per il prospetto orario.
     * @param lunediSettimana Data del lunedì di inizio della settimana selezionata.
     * @param prenotazioniSettimana Lista delle prenotazioni relative alla settimana e all'aula indicate.
     * @param fileDestinazione File su cui esportare il prospetto orario.
     * @throws IOException Se si verifica un errore durante la scrittura del file di destinazione.
     */
    void esportaOrarioSettimanale(Aula aula, LocalDate lunediSettimana,
            List<Prenotazione> prenotazioniSettimana,
            File fileDestinazione) throws IOException;

}