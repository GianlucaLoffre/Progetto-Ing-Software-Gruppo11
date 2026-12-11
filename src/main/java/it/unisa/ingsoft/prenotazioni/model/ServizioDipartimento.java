/**
 * @file ServizioDipartimento.java
 * @brief Interfaccia del contratto di servizio per il dominio applicativo del dipartimento.
 *
 * Definisce l'insieme completo delle operazioni pubbliche offerte dalla logica di business (Model)
 * per la gestione di aule, docenti, prenotazioni (singole e ricorrenti), verifiche di sovrapposizione,
 * persistenza dei dati ed esportazione dei prospetti orari settimanali.
 * Rappresenta il punto di contatto astratto tra i controller dell'interfaccia utente e il modello,
 * garantendo un basso accoppiamento e la piena sostituibilità delle implementazioni.
 *
 * @author Gruppo 11
 * @version 1.0
 */
package it.unisa.ingsoft.prenotazioni.model;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

public interface ServizioDipartimento {

    /**
     * @brief Inserisce una nuova aula nell'anagrafica dipartimentale.
     *
     * @pre aula non deve essere nulla; il codice identificativo dell'aula non deve essere già presente nel registro.
     * @post L'aula viene registrata nel sistema e i dati vengono sincronizzati sul supporto permanente.
     *
     * @param[in] aula L'oggetto {@link Aula} da registrare.
     * @return true se l'aula è stata aggiunta con successo, false se esiste già un'aula con lo stesso codice.
     */
    boolean aggiungiAula(Aula aula);

    /**
     * @brief Modifica le proprietà di un'aula esistente.
     *
     * @pre L'aula identificata dal codice deve essere già presente a sistema.
     * @post I dati anagrafici e operativi dell'aula vengono aggiornati e persistiti.
     *
     * @param[in] aula Oggetto {@link Aula} contenente le informazioni aggiornate.
     * @return true se l'aula è stata individuata e aggiornata, false altrimenti.
     */
    boolean modificaAula(Aula aula);

    /**
     * @brief Elimina un'aula dall'anagrafica del dipartimento.
     *
     * @pre codiceIdentificativo non nullo.
     * @post L'aula associata al codice viene rimossa dal sistema.
     *
     * @param[in] codiceIdentificativo Il codice univoco dell'aula da eliminare.
     * @return true se l'aula è stata eliminata, false se il codice non corrisponde ad alcuna aula registrata.
     */
    boolean eliminaAula(String codiceIdentificativo);

    /**
     * @brief Ricerca un'aula a partire dal suo codice identificativo univoco.
     *
     * @param[in] codiceIdentificativo Codice dell'aula da cercare.
     * @return L'istanza di {@link Aula} corrispondente, oppure null se inesistente.
     */
    Aula cercaAulaPerCodice(String codiceIdentificativo);

    /**
     * @brief Restituisce la lista di tutte le aule censite nel dipartimento.
     *
     * @return Una lista di oggetti {@link Aula}.
     */
    List<Aula> getAule();

    /**
     * @brief Filtra le aule in base alla corrispondenza parziale della denominazione.
     *
     * @param[in] query Sottostringa di ricerca sul nome; se nulla o vuota restituisce l'elenco completo.
     * @return Lista delle aule la cui denominazione contiene la sequenza di caratteri cercata.
     */
    List<Aula> filtraAulePerNome(String query);

    /**
     * @brief Ricerca le aule agibili e prive di sovrapposizioni orarie che soddisfano la capienza minima.
     *
     * @pre fasciaOraria non deve essere nulla; capienzaMinima deve essere >= 0.
     *
     * @param[in] fasciaOraria Intervallo temporale (giorno e orari) per cui verificare la disponibilità.
     * @param[in] capienzaMinima Numero minimo di posti a sedere richiesti.
     * @return Lista delle aule disponibili che soddisfano i requisiti di filtro.
     */
    List<Aula> cercaAuleDisponibili(FasciaOraria fasciaOraria, int capienzaMinima);

    /**
     * @brief Inserisce un nuovo docente nell'anagrafica del dipartimento.
     *
     * @pre docente non nullo; l'indirizzo email non deve risultare già associato ad altro docente censito.
     * @post Il docente viene registrato nel sistema e salvato su supporto permanente.
     *
     * @param[in] docente Oggetto {@link Docente} da aggiungere.
     * @return true se l'inserimento ha avuto successo, false se l'email risulta già registrata.
     */
    boolean aggiungiDocente(Docente docente);

    /**
     * @brief Aggiorna i dati anagrafici di un docente censito.
     *
     * @pre Il docente deve esistere nel registro (stesso indirizzo email).
     * @post I dati anagrafici del docente vengono modificati e persistiti.
     *
     * @param[in] docente Oggetto {@link Docente} con le informazioni anagrafiche aggiornate.
     * @return true se l'aggiornamento è avvenuto con successo, false se il docente non è stato trovato.
     */
    boolean modificaDocente(Docente docente);

    /**
     * @brief Elimina un docente dall'anagrafica del dipartimento.
     *
     * @param[in] email Indirizzo email istituzionale del docente da eliminare.
     * @return true se il docente è stato eliminato con successo, false altrimenti.
     */
    boolean eliminaDocente(String email);

    /**
     * @brief Ricerca un docente tramite il suo indirizzo email istituzionale.
     *
     * @param[in] email Indirizzo email univoco del docente.
     * @return L'istanza di {@link Docente} individuata, oppure null se non presente.
     */
    Docente cercaDocentePerEmail(String email);

    /**
     * @brief Restituisce l'elenco di tutti i docenti registrati.
     *
     * @return Una lista di oggetti {@link Docente}.
     */
    List<Docente> getDocenti();

    /**
     * @brief Filtra i docenti in base al nominativo (cognome o nome).
     *
     * @param[in] query Sottostringa di ricerca; se nulla o vuota restituisce tutti i docenti.
     * @return Lista dei docenti il cui nominativo contiene la sequenza specificata.
     */
    List<Docente> filtraDocentiPerNominativo(String query);

    /**
     * @brief Inserisce una nuova prenotazione singola verificando i vincoli di agibilità e disponibilità.
     *
     * @pre prenotazione non nulla; l'aula associata deve risultare agibile;
     *      non devono sussistere conflitti o sovrapposizioni orarie né per l'aula né per il docente.
     * @post La prenotazione viene inserita nell'elenco attivo e salvata sul supporto permanente.
     *
     * @param[in] prenotazione L'oggetto {@link Prenotazione} da registrare nel sistema.
     * @return La prenotazione effettivamente registrata.
     * @throws NullPointerException Se prenotazione è null.
     * @throws IllegalStateException Se l'aula richiesta non è agibile.
     * @throws IllegalArgumentException Se l'aula o il docente sono già impegnati nella fascia oraria.
     */
    Prenotazione inserisciPrenotazioneSingola(Prenotazione prenotazione);

    /**
     * @brief Genera e registra una serie di prenotazioni periodiche con cadenza settimanale.
     *
     * @pre prenotazioneBase e dataFine non nulli; dataFine posteriore alla data della prima occorrenza.
     * @post Tutte le occorrenze settimanali valide vengono create con un idSerie condiviso e persistite su disco.
     *
     * @param[in] prenotazioneBase Modello della prima occorrenza della serie.
     * @param[in] dataFine Data limite fino alla quale ripetere la prenotazione a intervalli settimanali.
     * @return Lista contenente tutte le istanze di {@link Prenotazione} generate e registrate.
     * @throws IllegalArgumentException Se dataFine precede la data di inizio o se si verificano conflitti orari insanabili.
     */
    List<Prenotazione> inserisciPrenotazioneRicorrente(Prenotazione prenotazioneBase, LocalDate dataFine);

    /**
     * @brief Cancella una singola prenotazione dal sistema.
     *
     * @pre idPrenotazione non nullo.
     * @post La prenotazione viene eliminata dal registro attivo e lo stato aggiornato viene salvato su archivio.
     *
     * @param[in] idPrenotazione Identificativo alfanumerico univoco della prenotazione da revocare.
     * @return true se la cancellazione ha avuto successo, false se la prenotazione non è stata trovata.
     */
    boolean eliminaPrenotazione(String idPrenotazione);

    /**
     * @brief Cancella tutte le prenotazioni facenti parte della medesima serie periodica.
     *
     * @pre idSerie non nullo.
     * @post Tutte le occorrenze associate a idSerie vengono rimosse dal sistema.
     *
     * @param[in] idSerie Identificativo univoco della serie periodica.
     * @return true se almeno una prenotazione della serie è stata rimossa, false se l'identificativo non esiste.
     */
    boolean eliminaSeriePrenotazioni(String idSerie);

    /**
     * @brief Cancella le sole occorrenze future di una serie periodica a partire da una data specificata.
     *
     * Le prenotazioni antecedenti alla data specificata vengono conservate nello storico.
     *
     * @pre idSerie e aPartireDa non nulli.
     * @post Vengono eliminate tutte le prenotazioni della serie aventi data >= aPartireDa.
     *
     * @param[in] idSerie Identificativo della serie ricorrente.
     * @param[in] aPartireDa Data soglia a partire dalla quale revocare le ricorrenze.
     * @return true se almeno una prenotazione futura è stata eliminata, false altrimenti.
     */
    boolean eliminaPrenotazioniFutureSerie(String idSerie, LocalDate aPartireDa);

    /**
     * @brief Restituisce l'elenco completo delle prenotazioni attive a sistema.
     *
     * @return Una lista di oggetti {@link Prenotazione}.
     */
    List<Prenotazione> getPrenotazioni();

    /**
     * @brief Filtra le prenotazioni applicando una combinazione di criteri opzionali.
     *
     * @param[in] data Giorno specifico per cui filtrare (opzionale, null per ignorare).
     * @param[in] codiceAula Codice aula per cui filtrare (opzionale, null per ignorare).
     * @param[in] emailDocente Email del docente per cui filtrare (opzionale, null per ignorare).
     * @return Lista delle prenotazioni che soddisfano contemporaneamente tutti i filtri non nulli forniti.
     */
    List<Prenotazione> filtraPrenotazioni(LocalDate data, String codiceAula, String emailDocente);

    /**
     * @brief Verifica se per una determinata aula sussiste una sovrapposizione temporale.
     *
     * @param[in] codiceAula Identificativo dell'aula da verificare.
     * @param[in] fasciaOraria Intervallo temporale (data, orario inizio, orario fine) da controllare.
     * @param[in] idPrenotazioneEsclusa Identificativo di un'eventuale prenotazione da escludere dal controllo (es. in modifica), oppure null.
     * @return true se l'aula risulta già occupata nell'intervallo temporale specificato, false altrimenti.
     */
    boolean verificaSovrapposizione(String codiceAula, FasciaOraria fasciaOraria, String idPrenotazioneEsclusa);

    /**
     * @brief Carica dal supporto permanente lo stato salvato dell'applicazione.
     *
     * Inizializza i registri in memoria di aule, docenti e prenotazioni.
     *
     * @throws IOException Se si verificano anomalie di lettura durante il caricamento.
     * @throws ClassNotFoundException Se la classe serializzata non è reperibile nel runtime.
     */
    void caricaDati() throws IOException, ClassNotFoundException;

    /**
     * @brief Salva lo stato corrente dei dati applicativi sul supporto permanente.
     *
     * @throws IOException Se si verificano errori di scrittura durante la memorizzazione persistente.
     */
    void salvaDati() throws IOException;

    /**
     * @brief Esporta il prospetto orario settimanale delle prenotazioni di un'aula in un file di testo (.txt).
     *
     * @pre aula, lunediSettimana e fileDestinazione non devono essere nulli.
     * @post Viene generato un file di testo leggibile contenente le attività della settimana da lunedì a domenica.
     *
     * @param[in] aula L'aula di cui redigere l'orario settimanale.
     * @param[in] lunediSettimana Data del lunedì iniziale della settimana di riferimento.
     * @param[in] fileDestinazione File fisico su disco in cui scrivere il documento formattato.
     * @throws IOException Se si verifica un errore durante la generazione o la scrittura del file.
     */
    void esportaOrarioSettimanale(Aula aula, LocalDate lunediSettimana, File fileDestinazione) throws IOException;
}