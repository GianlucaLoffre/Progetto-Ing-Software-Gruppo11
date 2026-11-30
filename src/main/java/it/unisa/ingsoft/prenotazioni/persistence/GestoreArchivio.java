package it.unisa.ingsoft.prenotazioni.persistence;

import it.unisa.ingsoft.prenotazioni.model.ArchivioDAO;
import it.unisa.ingsoft.prenotazioni.model.Aula;
import it.unisa.ingsoft.prenotazioni.model.Docente;
import it.unisa.ingsoft.prenotazioni.model.Prenotazione;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

/**
 * @brief Implementazione concreta di ArchivioDAO che gestisce la persistenza dei dati
 *        tramite serializzazione binaria su file e l'esportazione degli orari settimanali.
 */
public class GestoreArchivio implements ArchivioDAO {

    private final File fileArchivio;

    /**
     * @brief Costruisce una nuova istanza di GestoreArchivio utilizzando il file di default
     *        "archivio_prenotazioni.dat".
     */
    public GestoreArchivio() {
        this.fileArchivio = new File("archivio_prenotazioni.dat");
    }

    /**
     * @brief Costruisce una nuova istanza di GestoreArchivio associata al file specificato.
     * @param fileArchivio File utilizzato per la memorizzazione persistente dei dati.
     */
    public GestoreArchivio(File fileArchivio) {
        this.fileArchivio = fileArchivio;
    }

    /**
     * @brief Costruisce una nuova istanza di GestoreArchivio a partire dal percorso del file indicato.
     * @param percorsoFile Percorso del file di archivio su file system.
     */
    public GestoreArchivio(String percorsoFile) {
        this.fileArchivio = new File(percorsoFile);
    }

    /**
     * @brief Restituisce il riferimento al file utilizzato per l'archivio persistente.
     * @return Oggetto File rappresentante l'archivio.
     */
    public File getFileArchivio() {
        return fileArchivio;
    }

    /**
     * @brief Salva in modo persistente gli elenchi di aule, docenti e prenotazioni.
     * @param aule Lista delle aule da salvare.
     * @param docenti Lista dei docenti da salvare.
     * @param prenotazioni Lista delle prenotazioni da salvare.
     * @throws IOException Se si verifica un errore durante la scrittura su file.
     */
    @Override
    public void salvaDati(List<Aula> aule, List<Docente> docenti, List<Prenotazione> prenotazioni) throws IOException {
    }

    /**
     * @brief Carica l'elenco delle aule salvate nell'archivio.
     * @return Lista delle aule caricate.
     * @throws IOException Se si verifica un errore durante la lettura del file.
     * @throws ClassNotFoundException Se la classe degli oggetti deserializzati non viene trovata.
     */
    @Override
    public List<Aula> caricaAule() throws IOException, ClassNotFoundException {
        return null;
    }

    /**
     * @brief Carica l'elenco dei docenti salvati nell'archivio.
     * @return Lista dei docenti caricati.
     * @throws IOException Se si verifica un errore durante la lettura del file.
     * @throws ClassNotFoundException Se la classe degli oggetti deserializzati non viene trovata.
     */
    @Override
    public List<Docente> caricaDocenti() throws IOException, ClassNotFoundException {
        return null;
    }

    /**
     * @brief Carica l'elenco delle prenotazioni salvate nell'archivio.
     * @return Lista delle prenotazioni caricate.
     * @throws IOException Se si verifica un errore durante la lettura del file.
     * @throws ClassNotFoundException Se la classe degli oggetti deserializzati non viene trovata.
     */
    @Override
    public List<Prenotazione> caricaPrenotazioni() throws IOException, ClassNotFoundException {
        return null;
    }

    /**
     * @brief Esporta su file il prospetto orario settimanale di una specifica aula.
     * @param aula Aula di riferimento per il prospetto orario.
     * @param lunediSettimana Data del lunedì di inizio della settimana selezionata.
     * @param prenotazioniSettimana Lista delle prenotazioni relative alla settimana e all'aula indicate.
     * @param fileDestinazione File su cui esportare il prospetto orario.
     * @throws IOException Se si verifica un errore durante la scrittura del file di destinazione.
     */
    @Override
    public void esportaOrarioSettimanale(Aula aula, LocalDate lunediSettimana,
                                         List<Prenotazione> prenotazioniSettimana,
                                         File fileDestinazione) throws IOException {
    }

    private void scriviCsvOrario(File file, Aula aula, LocalDate lunedi, List<Prenotazione> prenotazioni) throws IOException {
    }
}