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
import javafx.scene.layout.Region;
import javafx.stage.FileChooser;
import javafx.stage.Window;

import java.io.File;
import java.io.IOException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class PrenotazioniController {

    private static final LocalTime ORA_APERTURA = LocalTime.of(8, 30);
    private static final LocalTime ORA_CHIUSURA = LocalTime.of(18, 30);

    private final ServizioDipartimento modello;
    private final PrenotazioniView vista;
    private boolean aggiornamentoFiltriInCorso = false;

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
        this.modello = Objects.requireNonNull(modello, "Il modello non può essere nullo.");
        this.vista = Objects.requireNonNull(vista, "La vista non può essere nulla.");
    }

    /**
     * @brief Restituisce la vista grafica gestita dal controller.
     * @return L'istanza di {@link PrenotazioniView}.
     */
    public PrenotazioniView getVista() {
        return vista;
    }

    /**
     * @brief Inizializza il controller configurando i listener, i selettori temporali,
     *        le anagrafiche nei menu a tendina e la tabella delle prenotazioni.
     */
    public void initController() {
        popolaSelettoriOrario();
        setupEventHandlers();
        aggiornaDatiAnagrafici();
        aggiornaTabellaPrenotazioni();
    }

    /**
     * @brief Ricarica gli elenchi di aule e docenti nei menu a tendina della vista.
     *
     * Da invocare all'avvio e al cambio scheda verso Prenotazioni per riflettere
     * eventuali inserimenti, modifiche o eliminazioni avvenuti nelle schede Aule e Docenti.
     */
    public void aggiornaDatiAnagrafici() {
        aggiornamentoFiltriInCorso = true;
        try {
            List<Docente> docenti = modello.getDocenti();
            List<Aula> aule = modello.getAule();

            aggiornaComboBox(vista.getAulaComboBox(), aule);
            aggiornaComboBox(vista.getDocenteComboBox(), docenti);
            aggiornaComboBox(vista.getFiltroAulaComboBox(), aule);
            aggiornaComboBox(vista.getFiltroDocenteComboBox(), docenti);
            aggiornaComboBox(vista.getEsportaAulaComboBox(), aule);
            vista.getTabellaPrenotazioni().refresh();
        } catch (Exception e) {
            mostraErrore("Errore caricamento anagrafiche",
                    "Impossibile aggiornare gli elenchi di aule e docenti: " + e.getMessage());
        } finally {
            aggiornamentoFiltriInCorso = false;
        }
    }

    private <T> void aggiornaComboBox(ComboBox<T> comboBox, List<T> elementi) {
        if (comboBox == null) {
            return;
        }
        T selezionato = comboBox.getValue();
        comboBox.getItems().setAll(elementi);
        int idx = selezionato != null ? elementi.indexOf(selezionato) : -1;
        comboBox.setValue(idx >= 0 ? elementi.get(idx) : null);
    }

    private void setupEventHandlers() {
        vista.getCercaAuleButton().setOnAction(this::handleCercaAuleDisponibili);
        vista.getInserisciPrenotazioneButton().setOnAction(this::handleInserisciPrenotazione);

        vista.getSingolaRadioButton().setOnAction(this::handleTipoPrenotazioneChanged);
        vista.getRicorrenteRadioButton().setOnAction(this::handleTipoPrenotazioneChanged);

        vista.getEliminaPrenotazioneButton().setOnAction(this::handleEliminaPrenotazione);
        vista.getEsportaOrarioButton().setOnAction(this::handleEsportaOrarioSettimanale);

        vista.getFiltroDataPicker().valueProperty().addListener((obs, vecchiaData, nuovaData) -> {
            if (!aggiornamentoFiltriInCorso) {
                applicaFiltri();
            }
        });
        vista.getFiltroAulaComboBox().valueProperty().addListener((obs, vecchiaAula, nuovaAula) -> {
            if (!aggiornamentoFiltriInCorso) {
                applicaFiltri();
            }
        });
        vista.getFiltroDocenteComboBox().valueProperty().addListener((obs, vecchioDocente, nuovoDocente) -> {
            if (!aggiornamentoFiltriInCorso) {
                applicaFiltri();
            }
        });
        vista.getResetFiltriButton().setOnAction(this::handleResetFiltri);
    }

    private void handleCercaAuleDisponibili(ActionEvent event) {
        LocalDate data = vista.getDataRicercaPicker().getValue();
        LocalTime oraInizio = vista.getOraInizioRicercaComboBox().getValue();
        LocalTime oraFine = vista.getOraFineRicercaComboBox().getValue();

        if (data == null || oraInizio == null || oraFine == null) {
            mostraErrore("Dati incompleti", "Selezionare data, ora di inizio e ora di fine per verificare la disponibilità.");
            return;
        }

        if (!validaFasciaOraria(oraInizio, oraFine)) {
            return;
        }

        Integer capienzaMinima = leggiCapienzaMinima();
        if (capienzaMinima == null) {
            return;
        }

        try {
            FasciaOraria fasciaOraria = new FasciaOraria(data, oraInizio, oraFine);
            List<Aula> auleDisponibili = modello.cercaAuleDisponibili(fasciaOraria, capienzaMinima);

            vista.getAulaComboBox().getItems().setAll(auleDisponibili);
            vista.getAulaComboBox().getSelectionModel().clearSelection();

            if (auleDisponibili.isEmpty()) {
                String messaggio = generaMessaggioNessunaDisponibilita(fasciaOraria, capienzaMinima);
                mostraAvviso("Nessuna disponibilità", messaggio);
            } else {
                int count = auleDisponibili.size();
                String testoAule = count == 1
                        ? "Trovata 1 aula disponibile"
                        : "Trovate " + count + " aule disponibili";
                mostraInfo("Ricerca completata", testoAule + ". Selezionarne una dal menu a tendina.");
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            mostraErrore("Errore ricerca aule", e.getMessage());
        } catch (Exception e) {
            mostraErrore("Errore di sistema", "Si è verificato un errore inatteso durante la ricerca: " + e.getMessage());
        }
    }

    private String generaMessaggioNessunaDisponibilita(FasciaOraria fasciaOraria, int capienzaMinima) {
        if (capienzaMinima > 0) {
            List<Aula> auleLibereSenzaCapienza = modello.cercaAuleDisponibili(fasciaOraria, 0);
            if (!auleLibereSenzaCapienza.isEmpty()) {
                int count = auleLibereSenzaCapienza.size();
                String auleLibere = count == 1 ? "1 aula libera" : count + " aule libere";
                return "Nessuna aula libera con almeno " + capienzaMinima
                        + " posti (" + auleLibere + " con meno posti).";
            }
        }
        return "Nessuna aula disponibile nella fascia oraria selezionata.";
    }

    private void handleTipoPrenotazioneChanged(ActionEvent event) {
        boolean isRicorrente = vista.getRicorrenteRadioButton() != null
                && vista.getRicorrenteRadioButton().isSelected();

        if (vista.getDataFineSeriePicker() != null) {
            vista.getDataFineSeriePicker().setDisable(!isRicorrente);
            if (!isRicorrente) {
                vista.getDataFineSeriePicker().setValue(null);
            }
        }
    }

    private void handleInserisciPrenotazione(ActionEvent event) {
        Aula aulaSelezionata = vista.getAulaComboBox().getValue();
        Docente docenteSelezionato = vista.getDocenteComboBox().getValue();
        String titolo = vista.getTitoloField().getText();
        LocalDate data = vista.getDataRicercaPicker().getValue();
        LocalTime oraInizio = vista.getOraInizioRicercaComboBox().getValue();
        LocalTime oraFine = vista.getOraFineRicercaComboBox().getValue();
        TipologiaAttivita tipologia = vista.getTipologiaComboBox() != null
                ? vista.getTipologiaComboBox().getValue()
                : TipologiaAttivita.LEZIONE;

        if (aulaSelezionata == null || docenteSelezionato == null ||
                titolo == null || titolo.trim().isEmpty() ||
                data == null || oraInizio == null || oraFine == null || tipologia == null) {
            mostraErrore("Campi obbligatori mancanti", "Selezionare aula, docente, data, orari, tipologia e inserire il titolo dell'attività.");
            return;
        }

        if (!validaFasciaOraria(oraInizio, oraFine)) {
            return;
        }

        Integer capienzaMinima = leggiCapienzaMinima();
        if (capienzaMinima == null) {
            return;
        }
        if (capienzaMinima > aulaSelezionata.getCapienza()) {
            mostraErrore("Capienza insufficiente",
                    "L'aula selezionata dispone di " + aulaSelezionata.getCapienza()
                            + " posti, inferiori ai " + capienzaMinima + " posti minimi richiesti.");
            return;
        }

        String partecipantiTesto = vista.getPartecipantiField() != null && vista.getPartecipantiField().getText() != null
                ? vista.getPartecipantiField().getText().trim()
                : "";
        Integer numeroPartecipanti = null;
        if (!partecipantiTesto.isEmpty()) {
            numeroPartecipanti = leggiNumeroPartecipanti(partecipantiTesto, aulaSelezionata);
            if (numeroPartecipanti == null) {
                return;
            }
        }

        boolean isRicorrente = vista.getRicorrenteRadioButton() != null && vista.getRicorrenteRadioButton().isSelected();
        LocalDate dataFineSerie = null;
        if (isRicorrente) {
            dataFineSerie = vista.getDataFineSeriePicker() != null ? vista.getDataFineSeriePicker().getValue() : null;
            if (dataFineSerie == null || !dataFineSerie.isAfter(data)) {
                mostraErrore("Data ricorrenza non valida", "Per una prenotazione ricorrente, indicare una data di termine successiva alla data di inizio.");
                return;
            }
        }

        try {
            Prenotazione prenotazione = creaPrenotazione(
                    data, oraInizio, oraFine, tipologia, titolo.trim(),
                    numeroPartecipanti, aulaSelezionata, docenteSelezionato
            );

            if (isRicorrente) {
                modello.inserisciPrenotazioneRicorrente(prenotazione, dataFineSerie);
                mostraInfo("Serie registrata", "La serie di prenotazioni ricorrenti è stata inserita con successo.");
            } else {
                modello.inserisciPrenotazioneSingola(prenotazione);
                mostraInfo("Prenotazione registrata", "La prenotazione singola è stata memorizzata con successo.");
            }

            aggiornaTabellaPrenotazioni();

            vista.getDataRicercaPicker().setValue(null);
            vista.getOraInizioRicercaComboBox().getSelectionModel().clearSelection();
            vista.getOraFineRicercaComboBox().getSelectionModel().clearSelection();
            vista.getCapienzaMinimaRicercaField().clear();
            vista.getAulaComboBox().getItems().setAll(modello.getAule());
            vista.getAulaComboBox().getSelectionModel().clearSelection();
            vista.getDocenteComboBox().getSelectionModel().clearSelection();
            if (vista.getTipologiaComboBox() != null) {
                vista.getTipologiaComboBox().setValue(TipologiaAttivita.LEZIONE);
            }
            vista.getTitoloField().clear();
            if (vista.getPartecipantiField() != null) {
                vista.getPartecipantiField().clear();
            }
            if (vista.getSingolaRadioButton() != null) {
                vista.getSingolaRadioButton().setSelected(true);
            }
            if (vista.getDataFineSeriePicker() != null) {
                vista.getDataFineSeriePicker().setValue(null);
                vista.getDataFineSeriePicker().setDisable(true);
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            mostraErrore("Impossibile registrare la prenotazione", e.getMessage());
        } catch (Exception e) {
            mostraErrore("Errore di sistema", "Si è verificato un errore inatteso durante la registrazione: " + e.getMessage());
        }
    }

    private void handleEliminaPrenotazione(ActionEvent event) {
        Prenotazione prenotazioneSelezionata = vista.getTabellaPrenotazioni().getSelectionModel().getSelectedItem();
        if (prenotazioneSelezionata == null) {
            mostraErrore("Nessuna selezione", "Selezionare una prenotazione dalla tabella prima di procedere con l'eliminazione.");
            return;
        }

        try {
            boolean eseguita = prenotazioneSelezionata.isRicorrente()
                    ? eliminaPrenotazioneRicorrente(prenotazioneSelezionata)
                    : eliminaPrenotazioneSingola(prenotazioneSelezionata);

            if (eseguita) {
                aggiornaTabellaPrenotazioni();
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            mostraErrore("Impossibile eliminare la prenotazione", e.getMessage());
        } catch (Exception e) {
            mostraErrore("Errore di sistema", "Si è verificato un errore inatteso durante l'eliminazione: " + e.getMessage());
        }
    }

    private void handleEsportaOrarioSettimanale(ActionEvent event) {
        Aula aulaSelezionata = vista.getEsportaAulaComboBox() != null
                ? vista.getEsportaAulaComboBox().getValue()
                : null;
        LocalDate dataRiferimento = vista.getEsportaSettimanaPicker() != null
                ? vista.getEsportaSettimanaPicker().getValue()
                : null;

        if (aulaSelezionata == null) {
            mostraErrore("Aula mancante", "Selezionare un'aula dal menu 'Esporta Aula' prima di procedere.");
            return;
        }

        if (dataRiferimento == null) {
            mostraErrore("Settimana mancante", "Selezionare una data nel campo 'Settimana' per individuare la settimana da esportare.");
            return;
        }

        LocalDate lunediSettimana = dataRiferimento.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate domenicaSettimana = lunediSettimana.plusDays(6);

        try {
            boolean haPrenotazioniSettimana = modello
                    .filtraPrenotazioni(null, aulaSelezionata.getCodiceIdentificativo(), null)
                    .stream()
                    .anyMatch(p -> !p.getData().isBefore(lunediSettimana) && !p.getData().isAfter(domenicaSettimana));

            if (!haPrenotazioniSettimana) {
                boolean esportaComunque = mostraConferma(
                        "Nessuna prenotazione nella settimana",
                        "Non sono presenti prenotazioni per l'aula " + aulaSelezionata.getNome()
                                + " nella settimana dal " + lunediSettimana + " al " + domenicaSettimana + ".\n"
                                + "Vuoi esportare comunque un prospetto orario privo di prenotazioni?"
                );
                if (!esportaComunque) {
                    return;
                }
            }
        } catch (Exception e) {
            mostraErrore("Errore verifica prenotazioni", "Impossibile verificare le prenotazioni della settimana: " + e.getMessage());
            return;
        }

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Salva prospetto orario settimanale");

        String nomeAulaSicuro = aulaSelezionata.getNome().replaceAll("[^a-zA-Z0-9_-]", "_");
        fileChooser.setInitialFileName("Orario_" + nomeAulaSicuro + "_" + lunediSettimana + ".txt");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("File di testo (*.txt)", "*.txt"));

        Window finestra = (vista.getRoot() != null && vista.getRoot().getScene() != null)
                ? vista.getRoot().getScene().getWindow()
                : null;
        File fileDestinazione = fileChooser.showSaveDialog(finestra);

        if (fileDestinazione == null) {
            return;
        }

        if (!fileDestinazione.getName().toLowerCase().endsWith(".txt")) {
            fileDestinazione = new File(fileDestinazione.getParentFile(), fileDestinazione.getName() + ".txt");
        }

        try {
            modello.esportaOrarioSettimanale(aulaSelezionata, lunediSettimana, fileDestinazione);
            mostraInfo("Esportazione riuscita",
                    "Il prospetto orario settimanale è stato salvato con successo in:\n" + fileDestinazione.getAbsolutePath());
        } catch (IllegalArgumentException | IllegalStateException e) {
            mostraErrore("Errore esportazione", e.getMessage());
        } catch (IOException e) {
            mostraErrore("Errore di I/O", "Impossibile scrivere il file di esportazione: " + e.getMessage());
        } catch (Exception e) {
            mostraErrore("Errore di sistema", "Si è verificato un errore inatteso durante il salvataggio: " + e.getMessage());
        }
    }

    private void applicaFiltri() {
        LocalDate dataFiltro = vista.getFiltroDataPicker() != null ? vista.getFiltroDataPicker().getValue() : null;
        Aula aulaFiltro = vista.getFiltroAulaComboBox() != null ? vista.getFiltroAulaComboBox().getValue() : null;
        Docente docenteFiltro = vista.getFiltroDocenteComboBox() != null ? vista.getFiltroDocenteComboBox().getValue() : null;

        String codiceAula = aulaFiltro != null ? aulaFiltro.getCodiceIdentificativo() : null;
        String emailDocente = docenteFiltro != null ? docenteFiltro.getEmail() : null;

        try {
            List<Prenotazione> prenotazioniFiltrate = modello.filtraPrenotazioni(dataFiltro, codiceAula, emailDocente);
            aggiornaContenutoTabella(prenotazioniFiltrate);
        } catch (IllegalArgumentException | IllegalStateException e) {
            mostraErrore("Errore filtraggio prenotazioni", e.getMessage());
        } catch (Exception e) {
            mostraErrore("Errore di sistema", "Si è verificato un errore inatteso durante il filtraggio: " + e.getMessage());
        }
    }

    private void handleResetFiltri(ActionEvent event) {
        aggiornamentoFiltriInCorso = true;
        try {
            if (vista.getFiltroDataPicker() != null) {
                vista.getFiltroDataPicker().setValue(null);
            }
            if (vista.getFiltroAulaComboBox() != null) {
                vista.getFiltroAulaComboBox().getSelectionModel().clearSelection();
                vista.getFiltroAulaComboBox().setValue(null);
            }
            if (vista.getFiltroDocenteComboBox() != null) {
                vista.getFiltroDocenteComboBox().getSelectionModel().clearSelection();
                vista.getFiltroDocenteComboBox().setValue(null);
            }
        } finally {
            aggiornamentoFiltriInCorso = false;
        }
        aggiornaTabellaPrenotazioni();
    }

    // --- Metodi di supporto coesi ---

    private boolean validaFasciaOraria(LocalTime oraInizio, LocalTime oraFine) {
        if (oraInizio.isBefore(ORA_APERTURA) || oraFine.isAfter(ORA_CHIUSURA)) {
            mostraErrore("Orario non valido", "L'orario deve essere compreso nella fascia di apertura del dipartimento (08:30 - 18:30).");
            return false;
        }
        if (!oraFine.isAfter(oraInizio)) {
            mostraErrore("Intervallo non valido", "L'orario di fine deve essere strettamente successivo all'orario di inizio.");
            return false;
        }
        return true;
    }

    private Integer leggiCapienzaMinima() {
        String capienzaStr = vista.getCapienzaMinimaRicercaField() != null
                && vista.getCapienzaMinimaRicercaField().getText() != null
                ? vista.getCapienzaMinimaRicercaField().getText().trim()
                : "";
        if (capienzaStr.isEmpty()) {
            return 0;
        }
        try {
            int capienzaMinima = Integer.parseInt(capienzaStr);
            if (capienzaMinima < 0) {
                mostraErrore("Capienza non valida", "La capienza minima deve essere un numero intero positivo.");
                return null;
            }
            return capienzaMinima;
        } catch (NumberFormatException e) {
            mostraErrore("Formato errato", "Inserire un valore numerico valido per la capienza minima.");
            return null;
        }
    }

    private Integer leggiNumeroPartecipanti(String testo, Aula aulaSelezionata) {
        try {
            int numeroPartecipanti = Integer.parseInt(testo);
            if (numeroPartecipanti <= 0) {
                mostraErrore("Dato non valido", "Il numero di partecipanti attesi deve essere maggiore di zero.");
                return null;
            }
            if (numeroPartecipanti > aulaSelezionata.getCapienza()) {
                mostraAvviso("Capienza superata",
                        "Attenzione: il numero di partecipanti attesi (" + numeroPartecipanti
                                + ") supera la capienza dell'aula (" + aulaSelezionata.getCapienza() + " posti).\n"
                                + "La prenotazione verrà comunque registrata.");
            }
            return numeroPartecipanti;
        } catch (NumberFormatException e) {
            mostraErrore("Formato non valido", "Inserire un valore numerico valido per i partecipanti.");
            return null;
        }
    }

    private Prenotazione creaPrenotazione(
            LocalDate data,
            LocalTime oraInizio,
            LocalTime oraFine,
            TipologiaAttivita tipologia,
            String titolo,
            Integer numeroPartecipanti,
            Aula aula,
            Docente docente
    ) {
        FasciaOraria fasciaOraria = new FasciaOraria(data, oraInizio, oraFine);
        String idTemporaneo = "PREN-" + System.currentTimeMillis();
        return new Prenotazione(
                idTemporaneo,
                fasciaOraria,
                tipologia,
                titolo,
                numeroPartecipanti,
                aula,
                docente
        );
    }

    private boolean eliminaPrenotazioneSingola(Prenotazione prenotazione) {
        boolean confermato = mostraConferma(
                "Conferma eliminazione",
                "Sei sicuro di voler eliminare definitivamente la prenotazione per '"
                        + prenotazione.getTitolo() + "' del "
                        + prenotazione.getData() + "?"
        );
        if (!confermato) {
            return false;
        }
        modello.eliminaPrenotazione(prenotazione.getId());
        mostraInfo("Eliminazione completata", "La prenotazione è stata eliminata con successo.");
        return true;
    }

    private boolean eliminaPrenotazioneRicorrente(Prenotazione prenotazione) {
        int scelta = mostraDialogoSceltaCancellazioneSerie();
        String idSerie = prenotazione.getIdSerie();

        switch (scelta) {
            case 1:
                modello.eliminaPrenotazione(prenotazione.getId());
                mostraInfo("Eliminazione completata", "L'occorrenza selezionata è stata eliminata.");
                return true;
            case 2:
                LocalDate dataSoglia = prenotazione.getFasciaOraria().getData();
                modello.eliminaPrenotazioniFutureSerie(idSerie, dataSoglia);
                mostraInfo("Eliminazione completata", "L'occorrenza e tutte le successive sono state eliminate.");
                return true;
            case 3:
                modello.eliminaSeriePrenotazioni(idSerie);
                mostraInfo("Eliminazione completata", "L'intera serie periodica è stata eliminata.");
                return true;
            default:
                return false;
        }
    }

    private void aggiornaTabellaPrenotazioni() {
        applicaFiltri();
    }

    private void aggiornaContenutoTabella(List<Prenotazione> prenotazioni) {
        vista.getTabellaPrenotazioni().getItems().setAll(prenotazioni);
        vista.getTabellaPrenotazioni().getSelectionModel().clearSelection();
    }

    private void popolaSelettoriOrario() {
        ComboBox<LocalTime> comboInizio = vista.getOraInizioRicercaComboBox();
        ComboBox<LocalTime> comboFine = vista.getOraFineRicercaComboBox();
        if (comboInizio == null || comboFine == null) {
            return;
        }

        comboInizio.getItems().clear();
        comboFine.getItems().clear();

        LocalTime orarioCorrente = ORA_APERTURA;
        while (!orarioCorrente.isAfter(ORA_CHIUSURA)) {
            if (orarioCorrente.isBefore(ORA_CHIUSURA)) {
                comboInizio.getItems().add(orarioCorrente);
            }
            if (orarioCorrente.isAfter(ORA_APERTURA)) {
                comboFine.getItems().add(orarioCorrente);
            }
            orarioCorrente = orarioCorrente.plusMinutes(30);
        }

        comboInizio.getSelectionModel().clearSelection();
        comboFine.getSelectionModel().clearSelection();
    }

    private void mostraAlert(Alert.AlertType tipo, String titolo, String messaggio) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titolo);
        alert.setHeaderText(null);
        alert.setContentText(messaggio);
        alert.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
        alert.showAndWait();
    }

    private void mostraInfo(String titolo, String messaggio) {
        mostraAlert(Alert.AlertType.INFORMATION, titolo, messaggio);
    }

    private void mostraErrore(String titolo, String messaggio) {
        mostraAlert(Alert.AlertType.ERROR, titolo, messaggio);
    }

    private void mostraAvviso(String titolo, String messaggio) {
        mostraAlert(Alert.AlertType.WARNING, titolo, messaggio);
    }

    private boolean mostraConferma(String titolo, String messaggio) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(titolo);
        alert.setHeaderText(null);
        alert.setContentText(messaggio);
        alert.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);

        Optional<ButtonType> risultato = alert.showAndWait();
        return risultato.isPresent() && risultato.get() == ButtonType.OK;
    }

    private int mostraDialogoSceltaCancellazioneSerie() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Cancellazione Prenotazione Ricorrente");
        alert.setHeaderText("La prenotazione fa parte di una serie periodica.");
        alert.setContentText("Seleziona l'ambito di eliminazione desiderato:");
        alert.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);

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

        return 0;
    }
}
