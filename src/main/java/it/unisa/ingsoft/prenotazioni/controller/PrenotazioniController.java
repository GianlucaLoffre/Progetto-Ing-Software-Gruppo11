/**
 * @file PrenotazioniController.java
 * @brief Controller architetturale (Controller) per la gestione delle prenotazioni delle aule.
 *
 * Questa classe realizza il ruolo di Controller nel pattern architetturale MVC per i casi d'uso
 * principali legati alle prenotazioni (UC4 Inserimento Prenotazione Singola, UC5 Inserimento
 * Prenotazione Ricorrente, UC7 Cancellazione Prenotazione, UC8 Esportazione Orario Settimanale).
 * È responsabile di coordinare l'interazione tra la {@link it.unisa.ingsoft.prenotazioni.view.PrenotazioniView}
 * e il modello {@link it.unisa.ingsoft.prenotazioni.model.ServizioDipartimento}, validando gli input
 * (orari 08:30-18:30, capienza, vincoli temporali), gestendo i dialoghi modali per le cancellazioni
 * di serie e innescando l'esportazione dei prospetti orari su file di testo (.txt).
 *
 * @author Gruppo 11
 * @version 1.0
 */
package it.unisa.ingsoft.prenotazioni.controller;

import it.unisa.ingsoft.prenotazioni.model.*;
import it.unisa.ingsoft.prenotazioni.view.PrenotazioniView;
import javafx.event.ActionEvent;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.stage.FileChooser;
import javafx.stage.Window;

import java.io.File;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public class PrenotazioniController {

    /**
     * @brief Riferimento al modello di business per l'esecuzione delle operazioni di dominio.
     */
    private final ServizioDipartimento modello;

    /**
     * @brief Riferimento alla vista grafica per l'accesso ai componenti interattivi dell'interfaccia.
     */
    private final PrenotazioniView vista;

    /**
     * @brief Costruttore con iniezione del modello di business e della vista associata.
     *
     * @pre modello e vista non devono essere nulli.
     * @post Il controller viene istanziato e collegato ai componenti MVC corrispondenti.
     *
     * @param[in] modello Istanza del servizio applicativo di dominio conforme a {@link ServizioDipartimento}.
     * @param[in] vista Istanza della schermata utente {@link PrenotazioniView}.
     * @throws NullPointerException Se modello o vista sono nulli.
     */
    public PrenotazioniController(ServizioDipartimento modello, PrenotazioniView vista) {
        this.modello = modello;
        this.vista = vista;
    }

    /**
     * @brief Restituisce la vista grafica gestita dal controller.
     * @return L'istanza di {@link PrenotazioniView}.
     */
    public PrenotazioniView getVista() {
        return vista;
    }

    /**
     * @brief Inizializza il controller configurando i listener, i selettori temporali e la tabella delle prenotazioni.
     *
     * Popola i menu a tendina degli orari e dei docenti/aule, configura i listener per gli eventi
     * grafici e carica lo stato iniziale delle prenotazioni attive.
     */
    public void initController() {
        popolaSelettoriOrario();
        setupEventHandlers();
        aggiornaTabellaPrenotazioni();
    }

    /**
     * @brief Registra gli ascoltatori degli eventi (event handler e property change listener) sui componenti della vista.
     */
    private void setupEventHandlers() {
        // 1. Ricerca aule disponibili e inserimento prenotazione
        vista.getCercaAuleButton().setOnAction(event -> handleCercaAuleDisponibili(event));
        vista.getInserisciPrenotazioneButton().setOnAction(event -> handleInserisciPrenotazione(event));

        // 2. Cambio modalità singola / ricorrente
        vista.getSingolaRadioButton().setOnAction(event -> handleTipoPrenotazioneChanged(event));
        vista.getRicorrenteRadioButton().setOnAction(event -> handleTipoPrenotazioneChanged(event));

        // 3. Eliminazione prenotazione ed esportazione orario settimanale
        vista.getEliminaPrenotazioneButton().setOnAction(event -> handleEliminaPrenotazione(event));
        vista.getEsportaOrarioButton().setOnAction(event -> handleEsportaOrarioSettimanale(event));

        // 4. Filtraggio dinamico e reset filtri
        vista.getFiltroDataPicker().valueProperty().addListener(
                (obs, vecchiaData, nuovaData) -> handleApplicaFiltri(null)
        );
        vista.getFiltroAulaComboBox().valueProperty().addListener(
                (obs, vecchiaAula, nuovaAula) -> handleApplicaFiltri(null)
        );
        vista.getFiltroDocenteComboBox().valueProperty().addListener(
                (obs, vecchioDocente, nuovoDocente) -> handleApplicaFiltri(null)
        );
        vista.getResetFiltriButton().setOnAction(event -> handleResetFiltri(event));
    }

    /**
     * @brief Gestore dell'evento di ricerca delle aule disponibili.
     *
     * Raccoglie la data, l'orario di inizio/fine e la capienza minima richiesta,
     * interroga il modello per individuare le aule idonee e prive di conflitti,
     * e ne aggiorna l'elenco di selezione nella vista.
     *
     * @param[in] event L'evento di azione scatenato dal pulsante di ricerca disponibilità.
     */
    private void handleCercaAuleDisponibili(ActionEvent event) {
        LocalDate data = vista.getDataRicercaPicker().getValue();
        LocalTime oraInizio = vista.getOraInizioRicercaComboBox().getValue();
        LocalTime oraFine = vista.getOraFineRicercaComboBox().getValue();
        String capienzaStr = vista.getCapienzaMinimaRicercaField() != null
                ? vista.getCapienzaMinimaRicercaField().getText()
                : null;

        // 1. Validazione selezione temporale obbligatoria (FI3.1)
        if (data == null || oraInizio == null || oraFine == null) {
            mostraErrore("Dati incompleti", "Selezionare data, ora di inizio e ora di fine per verificare la disponibilità.");
            return;
        }

        // 2. Validazione vincoli temporali (FI3.4: apertura 08:30 - 18:30 e fine > inizio)
        LocalTime apertura = LocalTime.of(8, 30);
        LocalTime chiusura = LocalTime.of(18, 30);

        if (oraInizio.isBefore(apertura) || oraFine.isAfter(chiusura)) {
            mostraErrore("Orario non valido", "L'orario richiesto deve essere compreso nella fascia di apertura del dipartimento (08:30 - 18:30).");
            return;
        }

        if (!oraFine.isAfter(oraInizio)) {
            mostraErrore("Intervallo non valido", "L'orario di fine deve essere strettamente successivo all'orario di inizio.");
            return;
        }

        // 3. Parsing e controllo del filtro capienza minima (se presente e valorizzato)
        int capienzaMinima = 0;
        if (capienzaStr != null && !capienzaStr.trim().isEmpty()) {
            try {
                capienzaMinima = Integer.parseInt(capienzaStr.trim());
                if (capienzaMinima < 0) {
                    mostraErrore("Capienza non valida", "La capienza minima deve essere un numero intero positivo.");
                    return;
                }
            } catch (NumberFormatException e) {
                mostraErrore("Formato errato", "Inserire un valore numerico valido per la capienza minima.");
                return;
            }
        }

        // 4. Interrogazione del modello di business
        try {
            FasciaOraria fasciaOraria = new FasciaOraria(data, oraInizio, oraFine);
            List<Aula> auleDisponibili = modello.cercaAuleDisponibili(fasciaOraria, capienzaMinima);

            // Aggiornamento diretto del ComboBox delle aule tramite getItems()
            vista.getAulaComboBox().getItems().clear();
            vista.getAulaComboBox().getItems().addAll(auleDisponibili);
            vista.getAulaComboBox().getSelectionModel().clearSelection();

            // 5. Notifica all'operatore
            if (auleDisponibili.isEmpty()) {
                mostraAvviso("Nessuna disponibilità", "Non risultano aule disponibili per la fascia oraria selezionata.");
            } else {
                mostraConferma("Ricerca completata", "Trovate " + auleDisponibili.size() + " aule disponibili. Selezionarne una dal menu a tendina.");
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            mostraErrore("Errore ricerca aule", e.getMessage());
        } catch (Exception e) {
            mostraErrore("Errore di sistema", "Si è verificato un errore inatteso durante la ricerca: " + e.getMessage());
        }
    }

    /**
     * @brief Gestore del cambio di selezione tra prenotazione singola e ricorrente.
     *
     * Abilita o disabilita dinamicamente i controlli dell'interfaccia dedicati alla ricorrenza
     * (es. il date picker per la data di fine serie periodica).
     *
     * @param[in] event L'evento di selezione scatenato dai selettori (es. RadioButton).
     */
    private void handleTipoPrenotazioneChanged(ActionEvent event) {
        // Verifica se è attiva la modalità ricorrente
        boolean isRicorrente = vista.getRicorrenteRadioButton() != null
                && vista.getRicorrenteRadioButton().isSelected();

        // Abilita o disabilita il DatePicker della data di fine serie periodica
        if (vista.getDataFineSeriePicker() != null) {
            vista.getDataFineSeriePicker().setDisable(!isRicorrente);

            // Se si torna a singola, ripulisce l'eventuale data impostata per evitare ambiguità
            if (!isRicorrente) {
                vista.getDataFineSeriePicker().setValue(null);
            }
        }
    }

    /**
     * @brief Gestore dell'evento di conferma per l'inserimento di una prenotazione.
     *
     * Valida i campi inseriti (fascia oraria compresa tra le 08:30 e le 18:30, ora inizio < ora fine,
     * aula selezionata, docente incaricato, titolo presente) e distingue tra prenotazione
     * singola e serie periodica, delegando la registrazione al modello e gestendo eventuali eccezioni di conflitto.
     *
     * @param[in] event L'evento di azione scatenato dal pulsante di conferma prenotazione.
     */
    private void handleInserisciPrenotazione(ActionEvent event) {
        // 1. Acquisizione dei dati dai componenti grafici della vista
        Aula aulaSelezionata = vista.getAulaComboBox().getValue();
        Docente docenteSelezionato = vista.getDocenteComboBox().getValue();
        String titolo = vista.getTitoloField().getText();
        LocalDate data = vista.getDataRicercaPicker().getValue();
        LocalTime oraInizio = vista.getOraInizioRicercaComboBox().getValue();
        LocalTime oraFine = vista.getOraFineRicercaComboBox().getValue();
        TipologiaAttivita tipologia = vista.getTipologiaComboBox() != null
                ? vista.getTipologiaComboBox().getValue()
                : TipologiaAttivita.LEZIONE;

        // 2. Validazione dei campi obbligatori di base
        if (aulaSelezionata == null || docenteSelezionato == null ||
                titolo == null || titolo.trim().isEmpty() ||
                data == null || oraInizio == null || oraFine == null || tipologia == null) {
            mostraErrore("Campi obbligatori mancanti", "Selezionare aula, docente, data, orari, tipologia e inserire il titolo dell'attività.");
            return;
        }

        titolo = titolo.trim();

        // 3. Controllo dei vincoli orari: apertura 08:30 - 18:30 e inizio < fine (FI3.4)
        LocalTime apertura = LocalTime.of(8, 30);
        LocalTime chiusura = LocalTime.of(18, 30);

        if (oraInizio.isBefore(apertura) || oraFine.isAfter(chiusura)) {
            mostraErrore("Orario non consentito", "Le prenotazioni possono essere effettuate solo negli orari di apertura (08:30 - 18:30).");
            return;
        }

        if (!oraFine.isAfter(oraInizio)) {
            mostraErrore("Intervallo orario non valido", "L'orario di fine deve essere successivo all'orario di inizio.");
            return;
        }

        // 4. Gestione facoltativa del numero partecipanti e avviso capienza (FI3.10)
        int numeroPartecipanti = 0;
        if (vista.getPartecipantiField() != null && !vista.getPartecipantiField().getText().trim().isEmpty()) {
            try {
                numeroPartecipanti = Integer.parseInt(vista.getPartecipantiField().getText().trim());
                if (numeroPartecipanti < 0) {
                    mostraErrore("Dato non valido", "Il numero di partecipanti deve essere un intero positivo.");
                    return;
                }
                if (numeroPartecipanti > aulaSelezionata.getCapienza()) {
                    mostraAvviso("Attenzione: Capienza superata",
                            "Il numero di partecipanti attesi (" + numeroPartecipanti + ") supera la capienza dell'aula (" + aulaSelezionata.getCapienza() + ").");
                }
            } catch (NumberFormatException e) {
                mostraErrore("Formato non valido", "Inserire un valore numerico valido per i partecipanti.");
                return;
            }
        }

        // 5. Rilevazione tipologia prenotazione (singola o ricorrente)
        boolean isRicorrente = vista.getRicorrenteRadioButton() != null && vista.getRicorrenteRadioButton().isSelected();
        LocalDate dataFineSerie = null;
        if (isRicorrente) {
            dataFineSerie = vista.getDataFineSeriePicker() != null ? vista.getDataFineSeriePicker().getValue() : null;
            if (dataFineSerie == null || !dataFineSerie.isAfter(data)) {
                mostraErrore("Data ricorrenza non valida", "Per una prenotazione ricorrente, indicare una data di termine successiva alla data di inizio.");
                return;
            }
        }

        // 6. Costruzione dell'oggetto Prenotazione e invocazione del modello
        try {
            FasciaOraria fasciaOraria = new FasciaOraria(data, oraInizio, oraFine);
            String idTemporaneo = "PREN-" + System.currentTimeMillis();
            Prenotazione prenotazione = new Prenotazione(
                    idTemporaneo,
                    fasciaOraria,
                    tipologia,
                    titolo,
                    numeroPartecipanti,
                    aulaSelezionata,
                    docenteSelezionato
            );

            if (isRicorrente) {
                modello.inserisciPrenotazioneRicorrente(prenotazione, dataFineSerie);
                mostraConferma("Serie registrata", "La serie di prenotazioni ricorrenti è stata inserita con successo.");
            } else {
                modello.inserisciPrenotazioneSingola(prenotazione);
                mostraConferma("Prenotazione registrata", "La prenotazione singola è stata memorizzata con successo.");
            }

            aggiornaTabellaPrenotazioni();
        } catch (IllegalArgumentException | IllegalStateException e) {
            mostraErrore("Impossibile registrare la prenotazione", e.getMessage());
        } catch (Exception e) {
            mostraErrore("Errore di sistema", "Si è verificato un errore inatteso durante la registrazione: " + e.getMessage());
        }
    }

    /**
     * @brief Gestore dell'evento di eliminazione di una prenotazione selezionata.
     *
     * Se la prenotazione fa parte di una serie ricorrente, apre un dialogo modale consentendo
     * all'operatore di scegliere se eliminare solo la singola occorrenza, tutte le occorrenze
     * future a partire da quella data, oppure l'intera serie.
     *
     * @param[in] event L'evento di azione scatenato dal pulsante di cancellazione.
     */
    private void handleEliminaPrenotazione(ActionEvent event) {
        // 1. Recupero della prenotazione selezionata nella tabella
        Prenotazione prenotazioneSelezionata = vista.getTabellaPrenotazioni().getSelectionModel().getSelectedItem();
        if (prenotazioneSelezionata == null) {
            mostraErrore("Nessuna selezione", "Selezionare una prenotazione dalla tabella prima di procedere con l'eliminazione.");
            return;
        }

        try {
            // 2. Caso A: La prenotazione fa parte di una serie periodica ricorrente (FI3.8, UC7)
            if (prenotazioneSelezionata.isRicorrente()) {
                int scelta = mostraDialogoSceltaCancellazioneSerie();
                String idSerie = prenotazioneSelezionata.getIdSerie();

                switch (scelta) {
                    case 1:
                        // Cancella solo la singola istanza selezionata
                        modello.eliminaPrenotazione(prenotazioneSelezionata.getId());
                        mostraAvviso("Eliminazione completata", "L'occorrenza selezionata è stata eliminata.");
                        break;

                    case 2:
                        // Cancella l'istanza selezionata e tutte quelle future
                        LocalDate dataSoglia = prenotazioneSelezionata.getFasciaOraria().getData();
                        modello.eliminaPrenotazioniFutureSerie(idSerie, dataSoglia);
                        mostraAvviso("Eliminazione completata", "L'occorrenza e tutte le successive sono state eliminate.");
                        break;

                    case 3:
                        // Cancella l'intera serie periodica
                        modello.eliminaSeriePrenotazioni(idSerie);
                        mostraAvviso("Eliminazione completata", "L'intera serie periodica è stata eliminata.");
                        break;

                    default:
                        // Scelta 0 o chiusura del dialogo: operazione annullata
                        return;
                }

            } else {
                // 3. Caso B: Prenotazione singola standard con richiesta di conferma classica
                boolean confermato = mostraConferma(
                        "Conferma eliminazione",
                        "Sei sicuro di voler eliminare definitivamente la prenotazione per '"
                                + prenotazioneSelezionata.getTitolo() + "' del "
                                + prenotazioneSelezionata.getData() + "?"
                );

                if (!confermato) {
                    return; // L'operatore ha premuto Annulla
                }

                modello.eliminaPrenotazione(prenotazioneSelezionata.getId());
                mostraAvviso("Eliminazione completata", "La prenotazione è stata eliminata con successo.");
            }

            // 4. Sincronizzazione della tabella
            aggiornaTabellaPrenotazioni();

        } catch (IllegalArgumentException | IllegalStateException e) {
            mostraErrore("Impossibile eliminare la prenotazione", e.getMessage());
        } catch (Exception e) {
            mostraErrore("Errore di sistema", "Si è verificato un errore inatteso durante l'eliminazione: " + e.getMessage());
        }
    }

    /**
     * @brief Gestore dell'evento per l'esportazione del prospetto orario settimanale su file .txt.
     *
     * Apre un selettore di file nativo (FileChooser), acquisisce l'aula e la settimana di riferimento,
     * e richiede al modello la generazione del prospetto testuale formattato.
     *
     * @param[in] event L'evento di azione scatenato dal pulsante di esportazione orario.
     */
    private void handleEsportaOrarioSettimanale(ActionEvent event) {
        Aula aulaSelezionata = vista.getAulaComboBox().getValue();
        LocalDate dataRiferimento = vista.getDataRicercaPicker().getValue();

        // 1. Controllo dei campi obbligatori per l'esportazione
        if (aulaSelezionata == null) {
            mostraErrore("Aula mancante", "Selezionare l'aula per cui si desidera esportare il prospetto settimanale.");
            return;
        }

        if (dataRiferimento == null) {
            mostraErrore("Data mancante", "Selezionare una data appartenente alla settimana di interesse.");
            return;
        }

        // 2. Configurazione del selettore di file nativo (FileChooser)
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Salva prospetto orario settimanale");

        String nomeDefault = "Orario_" + aulaSelezionata.getNome() + "_" + dataRiferimento + ".txt";
        fileChooser.setInitialFileName(nomeDefault);

        FileChooser.ExtensionFilter filtroTesto = new FileChooser.ExtensionFilter("File di testo (*.txt)", "*.txt");
        fileChooser.getExtensionFilters().add(filtroTesto);

        Window finestra = vista.getAulaComboBox().getScene() != null
                ? vista.getAulaComboBox().getScene().getWindow()
                : null;
        File fileDestinazione = fileChooser.showSaveDialog(finestra);

        if (fileDestinazione == null) {
            return; // L'operatore ha annullato il dialogo di salvataggio
        }

        if (!fileDestinazione.getName().toLowerCase().endsWith(".txt")) {
            fileDestinazione = new File(fileDestinazione.getParentFile(), fileDestinazione.getName() + ".txt");
        }

        // 3. Invocazione dell'esportazione sul modello di business
        try {
            modello.esportaOrarioSettimanale(aulaSelezionata, dataRiferimento, fileDestinazione);
            mostraConferma("Esportazione riuscita",
                    "Il prospetto orario settimanale è stato salvato con successo in:\n" + fileDestinazione.getAbsolutePath());
        } catch (IllegalArgumentException | IllegalStateException e) {
            mostraErrore("Errore esportazione", e.getMessage());
        } catch (Exception e) {
            mostraErrore("Errore di sistema", "Si è verificato un errore inatteso durante il salvataggio: " + e.getMessage());
        }
    }
    /**
     * @brief Applica i criteri di filtraggio selezionati (data, aula, docente) alla tabella delle prenotazioni.
     *
     * @param[in] event L'evento di azione scatenato dal pulsante di applicazione filtri.
     */
    private void handleApplicaFiltri(ActionEvent event) {
        // 1. Acquisizione dei valori impostati nei filtri della vista
        LocalDate dataFiltro = vista.getFiltroDataPicker() != null ? vista.getFiltroDataPicker().getValue() : null;
        Aula aulaFiltro = vista.getFiltroAulaComboBox() != null ? vista.getFiltroAulaComboBox().getValue() : null;
        Docente docenteFiltro = vista.getFiltroDocenteComboBox() != null ? vista.getFiltroDocenteComboBox().getValue() : null;

        String codiceAula = aulaFiltro != null ? aulaFiltro.getCodiceIdentificativo() : null;
        String emailDocente = docenteFiltro != null ? docenteFiltro.getEmail() : null;

        // 2. Interrogazione del modello di business con i criteri impostati (FI3.9, UC6)
        try {
            List<Prenotazione> prenotazioniFiltrate = modello.filtraPrenotazioni(dataFiltro, codiceAula, emailDocente);

            // 3. Aggiornamento diretto della tabella tramite getItems()
            vista.getTabellaPrenotazioni().getItems().clear();
            vista.getTabellaPrenotazioni().getItems().addAll(prenotazioniFiltrate);
            vista.getTabellaPrenotazioni().getSelectionModel().clearSelection();

            // 4. Notifica o gestione del caso di nessun risultato
            if (prenotazioniFiltrate.isEmpty()) {
                mostraAvviso("Nessun risultato", "Nessuna prenotazione corrisponde ai criteri di filtro selezionati.");
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            mostraErrore("Errore filtraggio prenotazioni", e.getMessage());
        } catch (Exception e) {
            mostraErrore("Errore di sistema", "Si è verificato un errore inatteso durante il filtraggio: " + e.getMessage());
        }
    }

    /**
     * @brief Reimposta tutti i campi del modulo di filtraggio e ricarica l'elenco completo delle prenotazioni.
     *
     * @param[in] event L'evento di azione scatenato dal pulsante di reset filtri.
     */
    private void handleResetFiltri(ActionEvent event) {
        // 1. Ripristino del selettore di data del filtro
        if (vista.getFiltroDataPicker() != null) {
            vista.getFiltroDataPicker().setValue(null);
        }

        // 2. Ripristino dei menu a tendina di filtro aula e docente
        if (vista.getFiltroAulaComboBox() != null) {
            vista.getFiltroAulaComboBox().getSelectionModel().clearSelection();
            vista.getFiltroAulaComboBox().setValue(null);
        }

        if (vista.getFiltroDocenteComboBox() != null) {
            vista.getFiltroDocenteComboBox().getSelectionModel().clearSelection();
            vista.getFiltroDocenteComboBox().setValue(null);
        }

        // 3. Ricaricamento dell'elenco completo delle prenotazioni nella tabella
        aggiornaTabellaPrenotazioni();
    }


    /**
     * @brief Sincronizza e ricarica l'elenco delle prenotazioni attive all'interno della tabella della vista.
     *
     * Recupera l'elenco aggiornato delle prenotazioni registrate interrogando {@link ServizioDipartimento#getPrenotazioni()},
     * svuota e ripopola la collezione degli elementi della tabella grafica, e azzera la selezione attiva.
     */
    private void aggiornaTabellaPrenotazioni() {
        try {
            List<Prenotazione> elencoPrenotazioni = modello.getPrenotazioni();

            // Aggiornamento diretto della tabella della vista tramite getItems()
            vista.getTabellaPrenotazioni().getItems().clear();
            vista.getTabellaPrenotazioni().getItems().addAll(elencoPrenotazioni);

            // Reset della selezione per prevenire inconsistenze visive
            vista.getTabellaPrenotazioni().getSelectionModel().clearSelection();
        } catch (Exception e) {
            mostraErrore("Errore caricamento dati", "Impossibile aggiornare l'elenco delle prenotazioni: " + e.getMessage());
        }
    }

    /**
     * @brief Inizializza i selettori degli orari popolando le fasce orarie conformi alle direttive (08:30 - 18:30).
     */
    private void popolaSelettoriOrario() {
        LocalTime apertura = LocalTime.of(8, 30);
        LocalTime chiusura = LocalTime.of(18, 30);

        ComboBox<LocalTime> comboInizio = vista.getOraInizioRicercaComboBox();
        ComboBox<LocalTime> comboFine = vista.getOraFineRicercaComboBox();
        if (comboInizio == null || comboFine == null) {
            return;
        }

        // 1. Svuota le opzioni precedentemente presenti nei ComboBox
        comboInizio.getItems().clear();
        comboFine.getItems().clear();

        // 2. Generazione e popolamento degli slot orari a passi di 30 minuti
        LocalTime orarioCorrente = apertura;
        while (!orarioCorrente.isAfter(chiusura)) {
            // Per l'orario di inizio: da 08:30 fino a 18:00
            if (orarioCorrente.isBefore(chiusura)) {
                comboInizio.getItems().add(orarioCorrente);
            }

            // Per l'orario di fine: da 09:00 fino a 18:30
            if (orarioCorrente.isAfter(apertura)) {
                comboFine.getItems().add(orarioCorrente);
            }

            orarioCorrente = orarioCorrente.plusMinutes(30);
        }

        // 3. Reset delle selezioni correnti
        comboInizio.getSelectionModel().clearSelection();
        comboFine.getSelectionModel().clearSelection();
    }

    /**
     * @brief Visualizza una finestra di dialogo (Alert) di errore per segnalare fallimenti o violazioni di vincoli.
     *
     * @param[in] titolo Titolo della finestra di errore.
     * @param[in] messaggio Descrizione del problema riscontrato.
     */
    private void mostraErrore(String titolo, String messaggio) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titolo);
        alert.setHeaderText(null);
        alert.setContentText(messaggio);
        alert.showAndWait();
    }

    /**
     * @brief Visualizza una finestra di avviso (Warning Alert) per condizioni anomale non bloccanti.
     *
     * @param[in] titolo Titolo dell'avviso.
     * @param[in] messaggio Testo del messaggio di avvertimento.
     */
    private void mostraAvviso(String titolo, String messaggio) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(titolo);
        alert.setHeaderText(null);
        alert.setContentText(messaggio);
        alert.showAndWait();
    }

    /**
     * @brief Visualizza una finestra di dialogo modale di conferma e restituisce la scelta dell'utente.
     *
     * @param[in] titolo Titolo del messaggio di richiesta conferma.
     * @param[in] messaggio Testo con la richiesta di conferma dell'azione.
     * @return true se l'utente ha premuto OK/Conferma, false in caso di annullamento.
     */
    private boolean mostraConferma(String titolo, String messaggio) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(titolo);
        alert.setHeaderText(null);
        alert.setContentText(messaggio);

        Optional<ButtonType> risultato = alert.showAndWait();
        return risultato.isPresent() && risultato.get() == ButtonType.OK;
    }

    /**
     * @brief Mostra una finestra di dialogo modale a scelta multipla per la cancellazione di prenotazioni ricorrenti.
     *
     * Consente all'operatore di selezionare l'ambito di cancellazione:
     * - Opzione 1: Cancella solo la singola istanza selezionata;
     * - Opzione 2: Cancella tutte le istanze future della serie;
     * - Opzione 3: Cancella l'intera serie periodica;
     * - Opzione 0: Annulla l'operazione.
     *
     * @return Codice numerico indicante la scelta operata dall'utente.
     */
    private int mostraDialogoSceltaCancellazioneSerie() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Cancellazione Prenotazione Ricorrente");
        alert.setHeaderText("La prenotazione fa parte di una serie periodica.");
        alert.setContentText("Seleziona l'ambito di eliminazione desiderato:");

        ButtonType btnSingola = new ButtonType("Solo questa occorrenza");
        ButtonType btnFuture = new ButtonType("Questa e le future");
        ButtonType btnTutte = new ButtonType("Tutta la serie");
        ButtonType btnAnnulla = new ButtonType("Annulla", ButtonBar.ButtonData.CANCEL_CLOSE);

        alert.getButtonTypes().setAll(btnSingola, btnFuture, btnTutte, btnAnnulla);

        Optional<ButtonType> scelta = alert.showAndWait();

        if (scelta.isPresent()) {
            ButtonType btnScelto = scelta.get();
            if (btnScelto == btnSingola) {
                return 1;
            } else if (btnScelto == btnFuture) {
                return 2;
            } else if (btnScelto == btnTutte) {
                return 3;
            }
        }

        return 0; // Annullamento o chiusura della finestra modale
    }
}