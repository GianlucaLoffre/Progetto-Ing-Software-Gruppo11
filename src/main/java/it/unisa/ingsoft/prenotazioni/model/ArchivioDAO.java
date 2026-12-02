/**
 * @file ArchivioDAO.java
 * @brief Interfaccia Data Access Object (DAO) per la persistenza dei dati del sistema.
 *
 * Definisce il contratto astratto per il salvataggio e il recupero dello stato applicativo
 * (elenchi di aule, docenti e prenotazioni) su supporto permanente, nonché per
 * l'esportazione su file di testo del prospetto orario settimanale.
 * Consente di disaccoppiare la logica di dominio (Model) dal meccanismo concreto di persistenza
 * (file binario, database, ecc.) nel rispetto del Dependency Inversion Principle (DIP).
 *
 * @author Gruppo 11
 * @version 1.0
 */
package it.unisa.ingsoft.prenotazioni.model;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

public interface ArchivioDAO {

    /**
     * @brief Salva in modo atomico lo stato corrente del sistema sul supporto di memorizzazione persistente.
     *
     * @pre Le liste di aule, docenti e prenotazioni non devono essere nulle (possono essere vuote).
     * @post I dati passati vengono serializzati e scritti in modo permanente sul supporto di destinazione.
     *
     * @param[in] aule Elenco completo delle aule registrate da persistere.
     * @param[in] docenti Elenco completo dei docenti registrati da persistere.
     * @param[in] prenotazioni Elenco completo delle prenotazioni attive da persistere.
     * @throws IOException Se si verifica un errore durante le operazioni di scrittura su supporto persistente.
     */
    void salvaDati(List<Aula> aule, List<Docente> docenti, List<Prenotazione> prenotazioni) throws IOException;

    /**
     * @brief Carica dal supporto persistente l'elenco delle aule salvate in precedenza.
     *
     * @pre Il supporto di memorizzazione deve essere disponibile e leggibile.
     * @post Restituisce la lista delle aule recuperate; se nessun dato è presente, restituisce una lista vuota.
     *
     * @return Una lista di oggetti {@link Aula} deserializzati.
     * @throws IOException In caso di problemi di I/O o danneggiamento dei dati archiviati.
     * @throws ClassNotFoundException Se la classe serializzata non è presente nel runtime corrente.
     */
    List<Aula> caricaAule() throws IOException, ClassNotFoundException;

    /**
     * @brief Carica dal supporto persistente l'elenco dei docenti salvati in precedenza.
     *
     * @pre Il supporto di memorizzazione deve essere disponibile e leggibile.
     * @post Restituisce la lista dei docenti recuperati; se nessun dato è presente, restituisce una lista vuota.
     *
     * @return Una lista di oggetti {@link Docente} deserializzati.
     * @throws IOException In caso di problemi di I/O o danneggiamento dei dati archiviati.
     * @throws ClassNotFoundException Se la classe serializzata non è presente nel runtime corrente.
     */
    List<Docente> caricaDocenti() throws IOException, ClassNotFoundException;

    /**
     * @brief Carica dal supporto persistente l'elenco delle prenotazioni registrate in precedenza.
     *
     * @pre Il supporto di memorizzazione deve essere disponibile e leggibile.
     * @post Restituisce la lista delle prenotazioni recuperate; se nessun dato è presente, restituisce una lista vuota.
     *
     * @return Una lista di oggetti {@link Prenotazione} deserializzati.
     * @throws IOException In caso di problemi di I/O o danneggiamento dei dati archiviati.
     * @throws ClassNotFoundException Se la classe serializzata non è presente nel runtime corrente.
     */
    List<Prenotazione> caricaPrenotazioni() throws IOException, ClassNotFoundException;

    /**
     * @brief Esporta il prospetto dell'orario settimanale per una determinata aula in un file di testo formattato (.txt).
     *
     * @pre I parametri aula, lunediSettimana, prenotazioniSettimana e fileDestinazione non devono essere nulli.
     * @post Viene creato o sovrascritto il file di testo specificato, contenente il riepilogo orario della settimana.
     *
     * @param[in] aula L'aula oggetto dell'orario settimanale.
     * @param[in] lunediSettimana La data del lunedì che apre la settimana di riferimento.
     * @param[in] prenotazioniSettimana L'insieme delle prenotazioni programmate per quell'aula nell'intervallo specificato.
     * @param[in] fileDestinazione Il file fisico su disco in cui scrivere il documento.
     * @throws IOException Se si verifica un errore durante la creazione o la scrittura del file.
     */
    void esportaOrarioSettimanale(Aula aula, LocalDate lunediSettimana,
                                  List<Prenotazione> prenotazioniSettimana,
                                  File fileDestinazione) throws IOException;
}
