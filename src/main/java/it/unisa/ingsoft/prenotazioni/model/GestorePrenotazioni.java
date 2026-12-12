/**
 * @file GestorePrenotazioni.java
 * @brief Implementazione principale della logica di dominio e dei servizi applicativi del dipartimento.
 *
 * Questa classe realizza l'interfaccia contrattuale {@link ServizioDipartimento} e rappresenta il cuore
 * del Modello (Model) all'interno dell'architettura MVC. Coordina l'anagrafica delle aule e dei docenti,
 * gestisce il ciclo di vita delle prenotazioni (singole e ricorrenti), garantisce i vincoli di non
 * sovrapposizione temporale e di agibilità, e delega la persistenza permanente e l'esportazione degli
 * orari settimanali all'astrazione {@link ArchivioDAO}.
 *
 * @author Gruppo 11
 * @version 1.0
 */
package it.unisa.ingsoft.prenotazioni.model;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

public class GestorePrenotazioni implements ServizioDipartimento {

    /**
     * @brief Componente DAO impiegato per le operazioni di persistenza su file.
     */
    private final ArchivioDAO archivio;

    /**
     * @brief Registro in memoria delle aule dipartimentali.
     */
    private List<Aula> aule;

    /**
     * @brief Registro in memoria dei docenti del dipartimento.
     */
    private List<Docente> docenti;

    /**
     * @brief Elenco in memoria delle prenotazioni attive e storiche.
     */
    private List<Prenotazione> prenotazioni;

    /**
     * @brief Costruttore con iniezione della dipendenza per la persistenza.
     *
     * @pre archivio non deve essere nullo.
     * @post Il gestore viene inizializzato con il DAO configurato e le collezioni in memoria allocate.
     *
     * @param[in] archivio Istanza concreta del componente DAO conforme ad {@link ArchivioDAO}.
     * @throws NullPointerException Se l'archivio fornito è nullo.
     */
    public GestorePrenotazioni(ArchivioDAO archivio) {
        this.archivio = Objects.requireNonNull(archivio, "L'archivio DAO non può essere nullo.");
        this.aule = new ArrayList<>();
        this.docenti = new ArrayList<>();
        this.prenotazioni = new ArrayList<>();
    }

    /**
     * @brief Inserisce una nuova aula nell'anagrafica del dipartimento.
     *
     * Verifica l'univocità del codice identificativo e l'assenza di un'altra aula
     * con la stessa denominazione all'interno del medesimo edificio (FI1.1, ED1).
     *
     * @pre L'oggetto aula non deve essere nullo, il codice identificativo non deve essere già presente
     *      e non deve esistere un'aula con lo stesso nome nello stesso edificio.
     * @post L'aula viene registrata nel sistema e i dati vengono sincronizzati su archivio.
     *
     * @param[in] aula Oggetto {@link Aula} da aggiungere.
     * @return true se l'inserimento ha successo, false se il codice è duplicato o se esiste già
     *         un'aula con lo stesso nome nel medesimo edificio.
     */
    @Override
    public boolean aggiungiAula(Aula aula) {
        Objects.requireNonNull(aula, "L'aula da aggiungere non può essere nulla.");
        if (cercaAulaPerCodice(aula.getCodiceIdentificativo()) != null) {
            return false;
        }
        if (esisteAulaConStessoNomeInEdificio(aula.getNome(), aula.getEdificio(), null)) {
            return false;
        }
        aule.add(aula);
        sincronizzaArchivio();
        return true;
    }

    /**
     * @brief Modifica i dati anagrafici o operativi di un'aula esistente.
     *
     * Verifica che l'eventuale nuovo nome non sia già assegnato a un'altra aula
     * nello stesso edificio (FI1.2, ED1).
     *
     * @pre L'aula specificata deve esistere nel registro (stesso codice identificativo).
     * @post I campi modificabili (nome, edificio, piano, capienza, stato, dotazioni) vengono aggiornati e salvati su disco.
     *
     * @param[in] aula Oggetto {@link Aula} contenente i dati aggiornati.
     * @return true se la modifica ha successo, false se l'aula non è stata trovata o se viola il vincolo nome/edificio.
     */
    @Override
    public boolean modificaAula(Aula aula) {
        Objects.requireNonNull(aula, "L'aula da modificare non può essere nulla.");
        Aula esistente = cercaAulaPerCodice(aula.getCodiceIdentificativo());
        if (esistente == null) {
            return false;
        }
        if (esisteAulaConStessoNomeInEdificio(aula.getNome(), aula.getEdificio(), esistente.getCodiceIdentificativo())) {
            return false;
        }
        esistente.setNome(aula.getNome());
        esistente.setEdificio(aula.getEdificio());
        esistente.setPiano(aula.getPiano());
        esistente.setCapienza(aula.getCapienza());
        esistente.setStato(aula.getStato());
        esistente.setDotazioni(aula.getDotazioni());
        sincronizzaArchivio();
        return true;
    }

    /**
     * @brief Rimuove un'aula dall'anagrafica dipartimentale se priva di prenotazioni future.
     *
     * Mantiene congelati i riferimenti storici dell'aula nelle eventuali prenotazioni passate (FI1.3, ED4).
     *
     * @pre Il codiceIdentificativo deve essere non nullo e corrispondere a un'aula censita.
     * @post Se non esistono prenotazioni odierne o future, l'aula viene rimossa dal catalogo attivo
     *       e lo stato viene salvato su disco.
     *
     * @param[in] codiceIdentificativo Il codice univoco dell'aula da rimuovere.
     * @return true se l'aula è stata eliminata, false se non esiste o se ha prenotazioni future.
     */
    @Override
    public boolean eliminaAula(String codiceIdentificativo) {
        if (codiceIdentificativo == null || codiceIdentificativo.isBlank()) {
            return false;
        }
        Aula daEliminare = cercaAulaPerCodice(codiceIdentificativo);
        if (daEliminare == null) {
            return false;
        }

        for (Prenotazione p : prenotazioni) {
            if (p.getAula().equals(daEliminare) && !p.getData().isBefore(LocalDate.now())) {
                return false;
            }
        }

        aule.remove(daEliminare);
        sincronizzaArchivio();
        return true;
    }

    /**
     * @brief Ricerca un'aula a partire dal suo codice identificativo univoco.
     *
     * @param[in] codiceIdentificativo Il codice dell'aula cercata.
     * @return L'oggetto {@link Aula} corrispondente, oppure null se non presente.
     */
    @Override
    public Aula cercaAulaPerCodice(String codiceIdentificativo) {
        if (codiceIdentificativo == null || codiceIdentificativo.isBlank()) {
            return null;
        }
        String codicePulito = codiceIdentificativo.trim();
        for (Aula aula : aule) {
            if (aula.getCodiceIdentificativo().equalsIgnoreCase(codicePulito)) {
                return aula;
            }
        }
        return null;
    }

    /**
     * @brief Restituisce l'elenco completo di tutte le aule censite.
     *
     * @return Una lista non modificabile di oggetti {@link Aula}.
     */
    @Override
    public List<Aula> getAule() {
        return Collections.unmodifiableList(new ArrayList<>(aule));
    }

    /**
     * @brief Filtra le aule in base a una stringa di ricerca sul nome o sul codice (case-insensitive).
     *
     * @param[in] query Sottostringa di ricerca; se nulla o vuota restituisce tutte le aule.
     * @return Lista delle aule il cui nome o codice identificativo contiene la query specificata.
     */
    @Override
    public List<Aula> filtraAulePerNome(String query) {
        if (query == null || query.isBlank()) {
            return getAule();
        }

        String testoCercato = query.trim().toLowerCase(Locale.ROOT);
        List<Aula> risultati = new ArrayList<>();

        for (Aula aula : aule) {
            String nome = aula.getNome().toLowerCase(Locale.ROOT);
            String codice = aula.getCodiceIdentificativo().toLowerCase(Locale.ROOT);

            if (nome.contains(testoCercato) || codice.contains(testoCercato)) {
                risultati.add(aula);
            }
        }

        return risultati;
    }

    /**
     * @brief Ricerca le aule disponibili che risultano agibili, prive di sovrapposizioni e con capienza idonea.
     *
     * Seleziona tutte le aule che soddisfano contemporaneamente i seguenti requisiti:
     * - stato operativo DISPONIBILE;
     * - capienza maggiore o uguale a quella minima richiesta;
     * - nessuna prenotazione attiva concomitante nell'intervallo specificato da fasciaOraria.
     *
     * @pre fasciaOraria non deve essere nulla e capienzaMinima deve essere >= 0.
     *
     * @param[in] fasciaOraria Intervallo di data e orari per il quale verificare la disponibilità.
     * @param[in] capienzaMinima Soglia minima di posti a sedere richiesta.
     * @return Lista ordinata delle aule idonee e libere.
     */
    @Override
    public List<Aula> cercaAuleDisponibili(FasciaOraria fasciaOraria, int capienzaMinima) {
        Objects.requireNonNull(fasciaOraria, "La fascia oraria non può essere nulla.");
        if (capienzaMinima < 0) {
            throw new IllegalArgumentException("La capienza minima non può essere negativa.");
        }
        return aule.stream()
                .filter(Aula::isAgibile)
                .filter(a -> a.getCapienza() >= capienzaMinima)
                .filter(a -> !verificaSovrapposizione(a.getCodiceIdentificativo(), fasciaOraria, null))
                .sorted(Comparator.comparingInt(Aula::getCapienza)
                        .thenComparing(Aula::getNome, String.CASE_INSENSITIVE_ORDER))
                .collect(Collectors.toList());
    }

    /**
     * @brief Inserisce un nuovo docente nell'anagrafica del dipartimento.
     *
     * @pre docente non nullo e indirizzo email istituzionale non precedentemente registrato.
     * @post Il docente viene aggiunto all'elenco e memorizzato su file.
     *
     * @param[in] docente Oggetto {@link Docente} da aggiungere.
     * @return true se l'inserimento ha successo, false se l'indirizzo email risulta già presente.
     */
    @Override
    public boolean aggiungiDocente(Docente docente) {
        Objects.requireNonNull(docente, "Il docente da aggiungere non può essere nullo.");
        if (cercaDocentePerEmail(docente.getEmail()) != null) {
            return false;
        }
        docenti.add(docente);
        sincronizzaArchivio();
        return true;
    }

    /**
     * @brief Aggiorna i dati anagrafici di un docente esistente.
     *
     * @pre Il docente deve esistere nel registro (ricerca basata su email).
     * @post I dati anagrafici (cognome, nome) vengono aggiornati e persistiti.
     *
     * @param[in] docente Oggetto {@link Docente} contenente le informazioni aggiornate.
     * @return true se la modifica ha successo, false se il docente non è stato individuato.
     */
    @Override
    public boolean modificaDocente(Docente docente) {
        Objects.requireNonNull(docente, "Il docente da modificare non può essere nullo.");
        Docente esistente = cercaDocentePerEmail(docente.getEmail());
        if (esistente == null) {
            return false;
        }
        esistente.setCognome(docente.getCognome());
        esistente.setNome(docente.getNome());
        sincronizzaArchivio();
        return true;
    }

    /**
     * @brief Cancella un docente dal sistema se non è responsabile di prenotazioni future.
     *
     * Mantiene congelati i riferimenti del docente nelle eventuali prenotazioni passate (FI2.3, ED4).
     *
     * @param[in] email Indirizzo email istituzionale del docente da eliminare.
     * @return true se il docente è stato eliminato con successo, false se non esiste o ha prenotazioni future.
     */
    @Override
    public boolean eliminaDocente(String email) {
        if (email == null || email.isBlank()) {
            return false;
        }
        Docente daEliminare = cercaDocentePerEmail(email);
        if (daEliminare == null) {
            return false;
        }

        for (Prenotazione p : prenotazioni) {
            if (p.getDocente().equals(daEliminare) && !p.getData().isBefore(LocalDate.now())) {
                return false;
            }
        }

        docenti.remove(daEliminare);
        sincronizzaArchivio();
        return true;
    }

    /**
     * @brief Ricerca un docente tramite il suo indirizzo email istituzionale.
     *
     * @param[in] email L'indirizzo email del docente da cercare.
     * @return L'oggetto {@link Docente} corrispondente, oppure null se assente.
     */
    @Override
    public Docente cercaDocentePerEmail(String email) {
        if (email == null || email.isBlank()) {
            return null;
        }
        String emailPulita = email.trim();
        for (Docente docente : docenti) {
            if (docente.getEmail().equalsIgnoreCase(emailPulita)) {
                return docente;
            }
        }
        return null;
    }

    /**
     * @brief Restituisce l'elenco di tutti i docenti registrati ordinati alfabeticamente per cognome e nome (FI2.4).
     *
     * @return Una lista non modificabile e ordinata di oggetti {@link Docente}.
     */
    @Override
    public List<Docente> getDocenti() {
        List<Docente> ordinati = new ArrayList<>(docenti);
        ordinati.sort(Comparator.comparing(Docente::getCognome, String.CASE_INSENSITIVE_ORDER)
                .thenComparing(Docente::getNome, String.CASE_INSENSITIVE_ORDER));
        return Collections.unmodifiableList(ordinati);
    }

    /**
     * @brief Filtra l'elenco dei docenti per cognome, nome o email istituzionale (case-insensitive).
     *
     * @param[in] query Sottostringa di ricerca; se vuota o nulla restituisce tutti i docenti ordinati.
     * @return Lista dei docenti il cui nominativo o indirizzo email contiene il pattern specificato.
     */
    @Override
    public List<Docente> filtraDocentiPerNominativo(String query) {
        if (query == null || query.isBlank()) {
            return getDocenti();
        }

        String testoCercato = query.trim().toLowerCase(Locale.ROOT);
        List<Docente> risultati = new ArrayList<>();

        for (Docente docente : getDocenti()) {
            String cognomeNome = docente.getNominativoCompleto().toLowerCase(Locale.ROOT);
            String nomeCognome = (docente.getNome() + " " + docente.getCognome()).toLowerCase(Locale.ROOT);
            String email = docente.getEmail().toLowerCase(Locale.ROOT);

            if (cognomeNome.contains(testoCercato)
                    || nomeCognome.contains(testoCercato)
                    || email.contains(testoCercato)) {
                risultati.add(docente);
            }
        }

        return risultati;
    }

    /**
     * @brief Registra una prenotazione singola verificando agibilità dell'aula e assenza di conflitti temporali.
     *
     * @pre La prenotazione non deve essere nulla, l'aula associata deve risultare agibile e
     *      non devono sussistere sovrapposizioni orarie né per l'aula né per il docente incaricato.
     * @post La prenotazione viene inserita nell'elenco attivo e salvata su archivio persistente.
     *
     * @param[in] prenotazione Oggetto {@link Prenotazione} da inserire.
     * @return L'istanza di prenotazione registrata.
     * @throws NullPointerException Se prenotazione è null.
     * @throws IllegalStateException Se l'aula richiesta è in manutenzione o non agibile.
     * @throws IllegalArgumentException Se l'aula o il docente sono già impegnati nell'intervallo temporale.
     */
    @Override
    public Prenotazione inserisciPrenotazioneSingola(Prenotazione prenotazione) {
        Objects.requireNonNull(prenotazione, "La prenotazione non può essere nulla.");

        Aula aula = prenotazione.getAula();
        if (!aula.isAgibile()) {
            throw new IllegalStateException(
                    "L'aula " + aula.getCodiceIdentificativo() + " non è attualmente agibile.");
        }
        if (verificaSovrapposizione(aula.getCodiceIdentificativo(), prenotazione.getFasciaOraria(), null)) {
            throw new IllegalArgumentException(
                    "L'aula " + aula.getCodiceIdentificativo() + " è già occupata nella fascia oraria indicata.");
        }
        if (verificaSovrapposizioneDocente(prenotazione.getDocente().getEmail(), prenotazione.getFasciaOraria(), null)) {
            throw new IllegalArgumentException(
                    "Il docente " + prenotazione.getDocente().getNominativoCompleto()
                            + " ha già un impegno nella fascia oraria indicata.");
        }

        prenotazioni.add(prenotazione);
        sincronizzaArchivio();
        return prenotazione;
    }

    /**
     * @brief Genera e inserisce una serie di prenotazioni ricorrenti a cadenza settimanale.
     *
     * Itera a intervalli di sette giorni a partire dalla data iniziale di prenotazioneBase
     * fino al raggiungimento di dataFine compresa, associando a ciascuna istanza un identificativo
     * di serie comune e verificando l'assenza di conflitti orari per ciascuna data.
     *
     * @pre prenotazioneBase e dataFine non nulli; dataFine successiva alla data iniziale.
     * @post Tutte le occorrenze settimanali valide vengono inserite e salvate su disco.
     *
     * @param[in] prenotazioneBase Modello della prima occorrenza (con orario, aula, docente e motivazione).
     * @param[in] dataFine Data limite fino alla quale ripetere la ricorrenza settimanale.
     * @return Lista di tutte le istanze di {@link Prenotazione} effettivamente create e registrate.
     * @throws IllegalArgumentException Se dataFine non è successiva alla data iniziale o se si riscontrano conflitti.
     */
    @Override
    public List<Prenotazione> inserisciPrenotazioneRicorrente(Prenotazione prenotazioneBase, LocalDate dataFine) {
        Objects.requireNonNull(prenotazioneBase, "La prenotazione base non può essere nulla.");
        Objects.requireNonNull(dataFine, "La data di fine ricorrenza non può essere nulla.");

        LocalDate dataInizio = prenotazioneBase.getData();
        if (!dataFine.isAfter(dataInizio)) {
            throw new IllegalArgumentException(
                    "La data di fine ricorrenza deve essere successiva alla data iniziale.");
        }

        Aula aula = prenotazioneBase.getAula();
        if (!aula.isAgibile()) {
            throw new IllegalStateException(
                    "L'aula " + aula.getCodiceIdentificativo() + " non è attualmente agibile.");
        }

        String idSerie = UUID.randomUUID().toString();
        List<Prenotazione> occorrenzeDaInserire = new ArrayList<>();

        LocalDate dataCorrente = dataInizio;
        while (!dataCorrente.isAfter(dataFine)) {
            FasciaOraria fasciaOccorrenza = new FasciaOraria(
                    dataCorrente,
                    prenotazioneBase.getOraInizio(),
                    prenotazioneBase.getOraFine()
            );

            if (verificaSovrapposizione(aula.getCodiceIdentificativo(), fasciaOccorrenza, null)) {
                throw new IllegalArgumentException(
                        "Conflitto aula rilevato in data " + dataCorrente + " per la serie ricorrente.");
            }
            if (verificaSovrapposizioneDocente(prenotazioneBase.getDocente().getEmail(), fasciaOccorrenza, null)) {
                throw new IllegalArgumentException(
                        "Conflitto docente rilevato in data " + dataCorrente + " per la serie ricorrente.");
            }

            String idOccorrenza = dataCorrente.equals(dataInizio)
                    ? prenotazioneBase.getId()
                    : UUID.randomUUID().toString();

            Prenotazione occorrenza = new Prenotazione(
                    idOccorrenza,
                    fasciaOccorrenza,
                    prenotazioneBase.getTipologia(),
                    prenotazioneBase.getTitolo(),
                    prenotazioneBase.getPartecipantiAttesi(),
                    aula,
                    prenotazioneBase.getDocente()
            );
            occorrenza.setIdSerie(idSerie);
            occorrenzeDaInserire.add(occorrenza);

            dataCorrente = dataCorrente.plusWeeks(1);
        }

        prenotazioni.addAll(occorrenzeDaInserire);
        sincronizzaArchivio();
        return Collections.unmodifiableList(occorrenzeDaInserire);
    }

    /**
     * @brief Elimina una singola prenotazione dal sistema tramite il suo identificativo univoco.
     *
     * @pre idPrenotazione non nullo.
     * @post La prenotazione viene rimossa dall'elenco e lo stato aggiornato viene salvato su archivio.
     *
     * @param[in] idPrenotazione Stringa univoca identificativa della prenotazione.
     * @return true se la prenotazione è stata trovata ed eliminata, false altrimenti.
     */
    @Override
    public boolean eliminaPrenotazione(String idPrenotazione) {
        Objects.requireNonNull(idPrenotazione, "L'ID della prenotazione non può essere nullo.");
        boolean rimossa = prenotazioni.removeIf(p -> p.getId().equals(idPrenotazione));
        if (rimossa) {
            sincronizzaArchivio();
        }
        return rimossa;
    }

    /**
     * @brief Elimina l'intera serie di prenotazioni ricorrenti associate a un identificativo di serie.
     *
     * @pre idSerie non nullo.
     * @post Tutte le prenotazioni appartenenti alla serie vengono rimosse dal sistema.
     *
     * @param[in] idSerie Identificativo univoco della serie periodica.
     * @return true se almeno una prenotazione della serie è stata eliminata, false se l'idSerie non esiste.
     */
    @Override
    public boolean eliminaSeriePrenotazioni(String idSerie) {
        Objects.requireNonNull(idSerie, "L'ID della serie non può essere nullo.");
        boolean rimossa = prenotazioni.removeIf(p -> idSerie.equals(p.getIdSerie()));
        if (rimossa) {
            sincronizzaArchivio();
        }
        return rimossa;
    }

    /**
     * @brief Elimina le sole occorrenze future di una serie ricorrente a partire da una data specificata.
     *
     * Le prenotazioni passate della stessa serie vengono preservate nello storico.
     *
     * @pre idSerie e aPartireDa non nulli.
     * @post Vengono rimosse le prenotazioni della serie aventi data >= aPartireDa.
     *
     * @param[in] idSerie Identificativo della serie periodica.
     * @param[in] aPartireDa Data a partire dalla quale revocare le ricorrenze.
     * @return true se almeno una prenotazione futura è stata rimossa, false altrimenti.
     */
    @Override
    public boolean eliminaPrenotazioniFutureSerie(String idSerie, LocalDate aPartireDa) {
        Objects.requireNonNull(idSerie, "L'ID della serie non può essere nullo.");
        Objects.requireNonNull(aPartireDa, "La data di riferimento non può essere nulla.");
        boolean rimossa = prenotazioni.removeIf(
                p -> idSerie.equals(p.getIdSerie()) && !p.getData().isBefore(aPartireDa)
        );
        if (rimossa) {
            sincronizzaArchivio();
        }
        return rimossa;
    }

    /**
     * @brief Restituisce l'elenco di tutte le prenotazioni ordinate cronologicamente per data e ora (FI3.7).
     *
     * @return Una lista non modificabile e ordinata di oggetti {@link Prenotazione}.
     */
    @Override
    public List<Prenotazione> getPrenotazioni() {
        List<Prenotazione> ordinate = new ArrayList<>(prenotazioni);
        ordinate.sort(Comparator.comparing(Prenotazione::getData)
                .thenComparing(Prenotazione::getOraInizio));
        return Collections.unmodifiableList(ordinate);
    }

    /**
     * @brief Filtra le prenotazioni applicando una combinazione facoltativa di criteri (data, aula, docente).
     *
     * @param[in] data Filtro per giorno specifico (opzionale, null per ignorare).
     * @param[in] codiceAula Filtro per aula (opzionale, null per ignorare).
     * @param[in] emailDocente Filtro per docente incaricato (opzionale, null per ignorare).
     * @return Lista delle prenotazioni che soddisfano tutti i criteri non nulli forniti, ordinate cronologicamente.
     */
    @Override
    public List<Prenotazione> filtraPrenotazioni(LocalDate data, String codiceAula, String emailDocente) {
        boolean filtraAula = codiceAula != null && !codiceAula.isBlank();
        boolean filtraDocente = emailDocente != null && !emailDocente.isBlank();
        String codicePulito = filtraAula ? codiceAula.trim() : null;
        String emailPulita = filtraDocente ? emailDocente.trim() : null;

        return prenotazioni.stream()
                .filter(p -> data == null || p.getData().equals(data))
                .filter(p -> !filtraAula || p.getAula().getCodiceIdentificativo().equalsIgnoreCase(codicePulito))
                .filter(p -> !filtraDocente || p.getDocente().getEmail().equalsIgnoreCase(emailPulita))
                .sorted(Comparator.comparing(Prenotazione::getData)
                        .thenComparing(Prenotazione::getOraInizio))
                .collect(Collectors.toList());
    }

    /**
     * @brief Verifica se una determinata aula risulta occupata in un intervallo temporale.
     *
     * @param[in] codiceAula Identificativo dell'aula da controllare.
     * @param[in] fasciaOraria Intervallo temporale (data, orario di inizio e fine) da verificare.
     * @param[in] idPrenotazioneEsclusa Identificativo di un'eventuale prenotazione da escludere (utile in modifica), oppure null.
     * @return true se esiste una sovrapposizione oraria per l'aula, false se l'aula è libera.
     */
    @Override
    public boolean verificaSovrapposizione(String codiceAula, FasciaOraria fasciaOraria, String idPrenotazioneEsclusa) {
        Objects.requireNonNull(codiceAula, "Il codice dell'aula non può essere nullo.");
        Objects.requireNonNull(fasciaOraria, "La fascia oraria non può essere nulla.");

        String codicePulito = codiceAula.trim();
        for (Prenotazione p : prenotazioni) {
            if (idPrenotazioneEsclusa != null && p.getId().equals(idPrenotazioneEsclusa)) {
                continue;
            }
            if (p.getAula().getCodiceIdentificativo().equalsIgnoreCase(codicePulito)
                    && p.siSovrappone(fasciaOraria)) {
                return true;
            }
        }
        return false;
    }

    /**
     * @brief Ripristina lo stato dell'applicazione caricando i dati persistiti tramite il DAO.
     *
     * Inizializza gli elenchi in memoria recuperando aule, docenti e prenotazioni dal file permanente.
     *
     * @throws IOException Se si riscontrano problemi di lettura dal supporto di memorizzazione.
     * @throws ClassNotFoundException Se le classi serializzate non corrispondono a quelle correnti.
     */
    @Override
    public void caricaDati() throws IOException, ClassNotFoundException {
        List<Aula> auleCaricate = archivio.caricaAule();
        List<Docente> docentiCaricati = archivio.caricaDocenti();
        List<Prenotazione> prenotazioniCaricate = archivio.caricaPrenotazioni();

        this.aule = (auleCaricate != null) ? new ArrayList<>(auleCaricate) : new ArrayList<>();
        this.docenti = (docentiCaricati != null) ? new ArrayList<>(docentiCaricati) : new ArrayList<>();
        this.prenotazioni = (prenotazioniCaricate != null) ? new ArrayList<>(prenotazioniCaricate) : new ArrayList<>();

        for (Prenotazione p : this.prenotazioni) {
            Aula aulaAttiva = cercaAulaPerCodice(p.getAula().getCodiceIdentificativo());
            if (aulaAttiva != null) {
                p.setAula(aulaAttiva);
            }
            Docente docenteAttivo = cercaDocentePerEmail(p.getDocente().getEmail());
            if (docenteAttivo != null) {
                p.setDocente(docenteAttivo);
            }
        }
    }

    /**
     * @brief Salva lo stato corrente in memoria (aule, docenti, prenotazioni) tramite il DAO.
     *
     * @throws IOException Se si verifica un errore durante la serializzazione o la scrittura su file.
     */
    @Override
    public void salvaDati() throws IOException {
        archivio.salvaDati(
                new ArrayList<>(aule),
                new ArrayList<>(docenti),
                new ArrayList<>(prenotazioni)
        );
    }

    /**
     * @brief Estrae le prenotazioni della settimana per un'aula e ne richiede l'esportazione in formato testo (.txt).
     *
     * Filtra le prenotazioni dell'aula comprese tra il lunedì indicato e la domenica successiva,
     * ordinandole cronologicamente e delegando la scrittura del prospetto ad {@link ArchivioDAO}.
     *
     * @pre aula, lunediSettimana e fileDestinazione non nulli.
     * @post Il fileDestinazione viene scritto con il prospetto orario dell'aula per la settimana.
     *
     * @param[in] aula L'aula di cui compilare l'orario.
     * @param[in] lunediSettimana La data del lunedì iniziale della settimana.
     * @param[in] fileDestinazione File su disco in cui salvare il testo formattato.
     * @throws IOException Se si verifica un errore durante l'esportazione del file.
     */
    @Override
    public void esportaOrarioSettimanale(Aula aula, LocalDate lunediSettimana, File fileDestinazione) throws IOException {
        Objects.requireNonNull(aula, "L'aula non può essere nulla.");
        Objects.requireNonNull(lunediSettimana, "La data del lunedì non può essere nulla.");
        Objects.requireNonNull(fileDestinazione, "Il file di destinazione non può essere nullo.");

        LocalDate domenicaSettimana = lunediSettimana.plusDays(6);
        List<Prenotazione> prenotazioniSettimana = prenotazioni.stream()
                .filter(p -> p.getAula().equals(aula))
                .filter(p -> !p.getData().isBefore(lunediSettimana) && !p.getData().isAfter(domenicaSettimana))
                .sorted(Comparator.comparing(Prenotazione::getData)
                        .thenComparing(Prenotazione::getOraInizio))
                .collect(Collectors.toList());

        archivio.esportaOrarioSettimanale(aula, lunediSettimana, prenotazioniSettimana, fileDestinazione);
    }

    /**
     * @brief Verifica se esiste già un'aula con lo stesso nome all'interno del medesimo edificio.
     */
    private boolean esisteAulaConStessoNomeInEdificio(String nome, String edificio, String codiceEscluso) {
        String nomePulito = nome.trim();
        String edificioPulito = edificio.trim();
        for (Aula a : aule) {
            if (codiceEscluso != null && a.getCodiceIdentificativo().equalsIgnoreCase(codiceEscluso.trim())) {
                continue;
            }
            if (a.getEdificio().trim().equalsIgnoreCase(edificioPulito)
                    && a.getNome().trim().equalsIgnoreCase(nomePulito)) {
                return true;
            }
        }
        return false;
    }

    /**
     * @brief Verifica se un docente è già impegnato in una determinata fascia oraria.
     */
    private boolean verificaSovrapposizioneDocente(String emailDocente, FasciaOraria fasciaOraria,
                                                   String idPrenotazioneEsclusa) {
        String emailPulita = emailDocente.trim();
        for (Prenotazione p : prenotazioni) {
            if (idPrenotazioneEsclusa != null && p.getId().equals(idPrenotazioneEsclusa)) {
                continue;
            }
            if (p.getDocente().getEmail().equalsIgnoreCase(emailPulita)
                    && p.siSovrappone(fasciaOraria)) {
                return true;
            }
        }
        return false;
    }

    /**
     * @brief Sincronizza automaticamente lo stato in memoria con il DAO dopo le modifiche CRUD.
     */
    private void sincronizzaArchivio() {
        try {
            salvaDati();
        } catch (IOException e) {
            System.err.println("Errore durante il salvataggio automatico dei dati: " + e.getMessage());
        }
    }
}
