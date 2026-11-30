package it.unisa.ingsoft.prenotazioni.model;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

/**
 * @brief Interfaccia di servizio che definisce il contratto pubblico per la gestione
 *        di aule, docenti, prenotazioni e persistenza dei dati del dipartimento.
 */
public interface ServizioDipartimento {

    /**
     * @brief Aggiunge una nuova aula al sistema.
     * @param aula Aula da inserire.
     * @return true se l'aula è stata aggiunta con successo, false altrimenti.
     */
    boolean aggiungiAula(Aula aula);

    /**
     * @brief Modifica i dati di un'aula già presente nel sistema.
     * @param aula Aula con i dati aggiornati.
     * @return true se la modifica è andata a buon fine, false altrimenti.
     */
    boolean modificaAula(Aula aula);

    /**
     * @brief Elimina un'aula dal sistema a partire dal suo codice identificativo.
     * @param codiceIdentificativo Codice univoco dell'aula da eliminare.
     * @return true se l'aula è stata eliminata con successo, false altrimenti.
     */
    boolean eliminaAula(String codiceIdentificativo);

    /**
     * @brief Ricerca un'aula tramite il suo codice identificativo.
     * @param codiceIdentificativo Codice univoco dell'aula da cercare.
     * @return L'aula trovata, oppure null se non esiste alcuna corrispondenza.
     */
    Aula cercaAulaPerCodice(String codiceIdentificativo);

    /**
     * @brief Restituisce l'elenco completo di tutte le aule registrate.
     * @return Lista delle aule presenti nel sistema.
     */
    List<Aula> getAule();

    /**
     * @brief Filtra le aule il cui nome corrisponde al criterio di ricerca indicato.
     * @param query Testo da cercare nel nome dell'aula.
     * @return Lista delle aule che soddisfano il filtro.
     */
    List<Aula> filtraAulePerNome(String query);

    /**
     * @brief Ricerca le aule agibili e libere nella fascia oraria indicata con almeno la capienza richiesta.
     * @param fasciaOraria Fascia oraria in cui verificare la disponibilità.
     * @param capienzaMinima Numero minimo di posti richiesti.
     * @return Lista delle aule disponibili che rispettano i requisiti.
     */
    List<Aula> cercaAuleDisponibili(FasciaOraria fasciaOraria, int capienzaMinima);

    /**
     * @brief Aggiunge un nuovo docente al sistema.
     * @param docente Docente da inserire.
     * @return true se il docente è stato aggiunto con successo, false altrimenti.
     */
    boolean aggiungiDocente(Docente docente);

    /**
     * @brief Modifica i dati di un docente già presente nel sistema.
     * @param docente Docente con i dati aggiornati.
     * @return true se la modifica è andata a buon fine, false altrimenti.
     */
    boolean modificaDocente(Docente docente);

    /**
     * @brief Elimina un docente dal sistema a partire dal suo indirizzo email.
     * @param email Indirizzo email univoco del docente da eliminare.
     * @return true se il docente è stato eliminato con successo, false altrimenti.
     */
    boolean eliminaDocente(String email);

    /**
     * @brief Ricerca un docente tramite il suo indirizzo email.
     * @param email Indirizzo email univoco del docente da cercare.
     * @return Il docente trovato, oppure null se non esiste alcuna corrispondenza.
     */
    Docente cercaDocentePerEmail(String email);

    /**
     * @brief Restituisce l'elenco completo di tutti i docenti registrati.
     * @return Lista dei docenti presenti nel sistema.
     */
    List<Docente> getDocenti();

    /**
     * @brief Filtra i docenti il cui nominativo corrisponde al criterio di ricerca indicato.
     * @param query Testo da cercare nel nome o cognome del docente.
     * @return Lista dei docenti che soddisfano il filtro.
     */
    List<Docente> filtraDocentiPerNominativo(String query);

    /**
     * @brief Inserisce una singola prenotazione previa verifica dei vincoli di dominio.
     * @param prenotazione Prenotazione da registrare.
     * @return La prenotazione inserita, oppure null se l'inserimento non è consentito.
     */
    Prenotazione inserisciPrenotazioneSingola(Prenotazione prenotazione);

    /**
     * @brief Inserisce una serie di prenotazioni ricorrenti a partire da una prenotazione base fino alla data finale.
     * @param prenotazioneBase Prenotazione iniziale che definisce aula, docente, attività e fascia oraria.
     * @param dataFine Data entro cui ripetere la prenotazione ricorrente.
     * @return Lista delle prenotazioni create nella serie.
     */
    List<Prenotazione> inserisciPrenotazioneRicorrente(Prenotazione prenotazioneBase, LocalDate dataFine);

    /**
     * @brief Elimina una singola prenotazione a partire dal suo identificativo.
     * @param idPrenotazione Identificativo univoco della prenotazione da eliminare.
     * @return true se la prenotazione è stata eliminata con successo, false altrimenti.
     */
    boolean eliminaPrenotazione(String idPrenotazione);

    /**
     * @brief Elimina tutte le prenotazioni appartenenti a una specifica serie ricorrente.
     * @param idSerie Identificativo della serie ricorrente da eliminare.
     * @return true se almeno una prenotazione della serie è stata eliminata, false altrimenti.
     */
    boolean eliminaSeriePrenotazioni(String idSerie);

    /**
     * @brief Elimina le prenotazioni di una serie ricorrente a partire da una data specificata.
     * @param idSerie Identificativo della serie ricorrente.
     * @param aPartireDa Data iniziale (inclusa) da cui eliminare le occorrenze future.
     * @return true se almeno una prenotazione è stata eliminata, false altrimenti.
     */
    boolean eliminaPrenotazioniFutureSerie(String idSerie, LocalDate aPartireDa);

    /**
     * @brief Restituisce l'elenco completo di tutte le prenotazioni registrate.
     * @return Lista delle prenotazioni presenti nel sistema.
     */
    List<Prenotazione> getPrenotazioni();

    /**
     * @brief Filtra le prenotazioni in base a data, codice dell'aula ed email del docente.
     * @param data Data su cui filtrare le prenotazioni (può essere null se non specificata).
     * @param codiceAula Codice identificativo dell'aula su cui filtrare (può essere null se non specificato).
     * @param emailDocente Email del docente su cui filtrare (può essere null se non specificata).
     * @return Lista delle prenotazioni che soddisfano i criteri di filtro impostati.
     */
    List<Prenotazione> filtraPrenotazioni(LocalDate data, String codiceAula, String emailDocente);

    /**
     * @brief Verifica se esiste una sovrapposizione di prenotazioni per un'aula in una determinata fascia oraria.
     * @param codiceAula Codice identificativo dell'aula da controllare.
     * @param fasciaOraria Fascia oraria da verificare.
     * @param idPrenotazioneEsclusa Identificativo di una eventuale prenotazione da escludere dal controllo (può essere null).
     * @return true se è presente una sovrapposizione, false altrimenti.
     */
    boolean verificaSovrapposizione(String codiceAula, FasciaOraria fasciaOraria, String idPrenotazioneEsclusa);

    /**
     * @brief Carica in memoria aule, docenti e prenotazioni dall'archivio persistente.
     * @throws IOException Se si verifica un errore durante la lettura dei file di archivio.
     * @throws ClassNotFoundException Se la classe degli oggetti deserializzati non viene trovata.
     */
    void caricaDati() throws IOException, ClassNotFoundException;

    /**
     * @brief Salva su archivio persistente lo stato corrente di aule, docenti e prenotazioni.
     * @throws IOException Se si verifica un errore durante la scrittura su file.
     */
    void salvaDati() throws IOException;

    /**
     * @brief Esporta su file il prospetto orario settimanale relativo a una specifica aula.
     * @param aula Aula per cui generare il prospetto settimanale.
     * @param lunediSettimana Data del lunedì di inizio della settimana selezionata.
     * @param fileDestinazione File di destinazione su cui salvare il prospetto esportato.
     * @throws IOException Se si verifica un errore durante la scrittura del file.
     */
    void esportaOrarioSettimanale(Aula aula, LocalDate lunediSettimana, File fileDestinazione) throws IOException;
}