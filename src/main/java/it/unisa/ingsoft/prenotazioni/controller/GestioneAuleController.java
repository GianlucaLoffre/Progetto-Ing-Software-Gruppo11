/**
 * @file GestioneAuleController.java
 * @brief Controller architetturale (Controller) per la gestione dell'anagrafica delle aule.
 *
 * Questa classe realizza il ruolo di Controller nel pattern architetturale MVC per il caso d'uso
 * di gestione delle aule (UC1). È responsabile di intercettare le azioni dell'operatore scatenate
 * sulla {@link GestioneAuleView}, validare i dati immessi nei form, coordinare le operazioni
 * di business invocando i servizi di {@link ServizioDipartimento} e sincronizzare la vista
 * aggiornando la tabella e visualizzando finestre di dialogo di errore o conferma.
 *
 * @author Gruppo 11
 * @version 1.0
 */
package it.unisa.ingsoft.prenotazioni.controller;

import it.unisa.ingsoft.prenotazioni.model.Aula;
import it.unisa.ingsoft.prenotazioni.model.Dotazioni;
import it.unisa.ingsoft.prenotazioni.model.ServizioDipartimento;
import it.unisa.ingsoft.prenotazioni.model.StatoAula;
import it.unisa.ingsoft.prenotazioni.view.GestioneAuleView;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.scene.control.Alert;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

public class GestioneAuleController {

    /**
     * @brief Riferimento al modello di business per l'invocazione delle operazioni applicative.
     */
    private final ServizioDipartimento modello;

    /**
     * @brief Riferimento alla vista grafica contenente i componenti dell'interfaccia utente.
     */
    private final GestioneAuleView vista;

    /**
     * @brief Costruttore con iniezione del modello di business e della vista associata.
     *
     * @pre modello e vista non devono essere nulli.
     * @post Il controller viene istanziato e collegato alla vista e al modello.
     *
     * @param[in] modello Istanza del servizio applicativo di dominio conforme a {@link ServizioDipartimento}.
     * @param[in] vista Istanza della schermata utente {@link GestioneAuleView}.
     * @throws NullPointerException Se modello o vista sono nulli.
     */
    public GestioneAuleController(ServizioDipartimento modello, GestioneAuleView vista) {
        this.modello = modello;
        this.vista = vista;
    }

    /**
     * @brief Restituisce la vista gestita dal controller.
     * @return L'istanza di {@link GestioneAuleView}.
     */
    public GestioneAuleView getVista() {
        return vista;
    }

    /**
     * @brief Inizializza il controller configurando i listener, gli event handler e popolando i dati iniziali.
     *
     * Registra i gestori degli eventi sui pulsanti e sui campi di testo della vista e
     * carica l'elenco iniziale delle aule censite nella tabella.
     */
    public void initController() {
        setupEventHandlers();
        aggiornaTabella();
    }

    /**
     * @brief Registra gli ascoltatori degli eventi (event handler e property change listener) sui componenti grafici della vista.
     */
    private void setupEventHandlers() {
        // 1. Gestione eventi click sui pulsanti di azione con espressioni lambda esplicite
        vista.getInserisciButton().setOnAction(event -> handleInserisciAula(event));
        vista.getModificaButton().setOnAction(event -> handleModificaAula(event));
        vista.getEliminaButton().setOnAction(event -> handleEliminaAula(event));
        vista.getPulisciButton().setOnAction(event -> handlePulisciCampi(event));

        // 2. Ascolto sul cambio di riga selezionata nella tabella
        vista.getTabellaAule().getSelectionModel().selectedItemProperty().addListener(
                (observable, vecchiaAula, nuovaAula) -> popolaCampiDaSelezione(nuovaAula)
        );

        // 3. Ascolto sulle modifiche al campo di testo di filtraggio
        vista.getFiltroNomeField().textProperty().addListener(
                (observable, vecchioTesto, nuovoTesto) -> handleFiltraAule()
        );
    }

    /**
     * @brief Gestore dell'evento di clic sul pulsante di inserimento aula.
     *
     * Raccoglie i dati dal modulo di input, effettua la validazione di formato e vincoli
     * (es. capienza > 0, campi obbligatori presenti), istanzia l'oggetto {@link Aula}
     * e richiede l'inserimento al modello.
     *
     * @param[in] event L'evento di azione generato dal componente grafico.
     */
    private void handleInserisciAula(ActionEvent event) {
        String codice = vista.getCodiceField().getText();
        String nome = vista.getNomeField().getText();
        String edificio = vista.getEdificioField().getText();
        String pianoStr = vista.getPianoField().getText();
        String capienzaStr = vista.getCapienzaField().getText();
        StatoAula stato = vista.getStatoComboBox().getValue();

        // 1. Validazione campi obbligatori
        if (codice == null || codice.trim().isEmpty() ||
                nome == null || nome.trim().isEmpty() ||
                edificio == null || edificio.trim().isEmpty() ||
                pianoStr == null || pianoStr.trim().isEmpty() ||
                capienzaStr == null || capienzaStr.trim().isEmpty() ||
                stato == null) {
            mostraErrore("Campi obbligatori mancanti", "Compilare tutti i campi del modulo prima di confermare l'inserimento.");
            return;
        }

        codice = codice.trim();
        nome = nome.trim();
        edificio = edificio.trim();

        // 2. Validazione numerica di piano e capienza (> 0)
        int piano;
        int capienza;
        try {
            piano = Integer.parseInt(pianoStr.trim());
        } catch (NumberFormatException e) {
            mostraErrore("Formato non valido", "Il campo 'Piano' deve essere un numero intero valido.");
            return;
        }

        try {
            capienza = Integer.parseInt(capienzaStr.trim());
            if (capienza <= 0) {
                mostraErrore("Dato non valido", "La capienza dell'aula deve essere maggiore di zero.");
                return;
            }
        } catch (NumberFormatException e) {
            mostraErrore("Formato non valido", "Il campo 'Capienza' deve essere un valore numerico intero.");
            return;
        }

        // 3. Creazione dell'insieme dotazioni e dell'istanza Aula
        Set<Dotazioni> dotazioniSelezionate = EnumSet.noneOf(Dotazioni.class);
        if (vista.getProiettoreCheckBox().isSelected()) {
            dotazioniSelezionate.add(Dotazioni.PROIETTORE);
        }
        if (vista.getLimCheckBox().isSelected()) {
            dotazioniSelezionate.add(Dotazioni.LAVAGNA_INTERATTIVA_MULTIMEDIALE);
        }
        if (vista.getPcDocenteCheckBox().isSelected()) {
            dotazioniSelezionate.add(Dotazioni.PC_DOCENTE);
        }
        if (vista.getImpiantoAudioCheckBox().isSelected()) {
            dotazioniSelezionate.add(Dotazioni.IMPIANTO_AUDIO);
        }
        if (vista.getPreseStudentiCheckBox().isSelected()) {
            dotazioniSelezionate.add(Dotazioni.PRESE_STUDENTI);
        }

        Aula nuovaAula = new Aula(codice, nome, edificio, piano, capienza, stato, dotazioniSelezionate);

        // 4. Inserimento nel modello e aggiornamento interfaccia
        try {
            boolean inserita = modello.aggiungiAula(nuovaAula);
            if (!inserita) {
                mostraErrore("Errore inserimento aula", "Esiste già un'aula con codice '" + codice + "'.");
                return;
            }
            aggiornaTabella();
            handlePulisciCampi(null);
            mostraConferma("Inserimento completato", "L'aula '" + codice + "' è stata inserita con successo.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            mostraErrore("Errore inserimento aula", e.getMessage());
        } catch (Exception e) {
            mostraErrore("Errore di sistema", "Si è verificato un errore inatteso: " + e.getMessage());
        }
    }


    /**
     * @brief Gestore dell'evento di clic sul pulsante di modifica aula.
     *
     * Acquisisce i campi aggiornati dall'interfaccia e richiede al modello l'aggiornamento
     * dell'aula selezionata, notificando l'esito all'operatore.
     *
     * @param[in] event L'evento di azione generato dal componente grafico.
     */
    private void handleModificaAula(ActionEvent event) {
        Aula aulaSelezionata = vista.getTabellaAule().getSelectionModel().getSelectedItem();
        if (aulaSelezionata == null) {
            mostraErrore("Nessuna selezione", "Selezionare un'aula dalla tabella prima di procedere con la modifica.");
            return;
        }

        String nome = vista.getNomeField().getText();
        String edificio = vista.getEdificioField().getText();
        String pianoStr = vista.getPianoField().getText();
        String capienzaStr = vista.getCapienzaField().getText();
        StatoAula stato = vista.getStatoComboBox().getValue();

        // 1. Validazione presenza campi obbligatori
        if (nome == null || nome.trim().isEmpty() ||
                edificio == null || edificio.trim().isEmpty() ||
                pianoStr == null || pianoStr.trim().isEmpty() ||
                capienzaStr == null || capienzaStr.trim().isEmpty() ||
                stato == null) {
            mostraErrore("Campi obbligatori mancanti", "Compilare tutti i campi del modulo per completare la modifica.");
            return;
        }

        nome = nome.trim();
        edificio = edificio.trim();

        // 2. Validazione numerica di piano e capienza (> 0)
        int piano;
        int capienza;
        try {
            piano = Integer.parseInt(pianoStr.trim());
        } catch (NumberFormatException e) {
            mostraErrore("Formato non valido", "Il campo 'Piano' deve contenere un numero intero valido.");
            return;
        }

        try {
            capienza = Integer.parseInt(capienzaStr.trim());
            if (capienza <= 0) {
                mostraErrore("Dato non valido", "La capienza dell'aula deve essere maggiore di zero (> 0).");
                return;
            }
        } catch (NumberFormatException e) {
            mostraErrore("Formato non valido", "Il campo 'Capienza' deve contenere un valore numerico intero.");
            return;
        }

        // 3. Creazione dell'istanza aggiornata preservando il codice identificativo univoco
        String codiceId = aulaSelezionata.getCodiceIdentificativo();
        Set<Dotazioni> dotazioniSelezionate = EnumSet.noneOf(Dotazioni.class);
        if (vista.getProiettoreCheckBox().isSelected()) {
            dotazioniSelezionate.add(Dotazioni.PROIETTORE);
        }
        if (vista.getLimCheckBox().isSelected()) {
            dotazioniSelezionate.add(Dotazioni.LAVAGNA_INTERATTIVA_MULTIMEDIALE);
        }
        if (vista.getPcDocenteCheckBox().isSelected()) {
            dotazioniSelezionate.add(Dotazioni.PC_DOCENTE);
        }
        if (vista.getImpiantoAudioCheckBox().isSelected()) {
            dotazioniSelezionate.add(Dotazioni.IMPIANTO_AUDIO);
        }
        if (vista.getPreseStudentiCheckBox().isSelected()) {
            dotazioniSelezionate.add(Dotazioni.PRESE_STUDENTI);
        }

        Aula aulaAggiornata = new Aula(codiceId, nome, edificio, piano, capienza, stato, dotazioniSelezionate);

        // 4. Invocazione dell'aggiornamento sul modello e notifica all'utente
        try {
            boolean modificata = modello.modificaAula(aulaAggiornata);
            if (!modificata) {
                mostraErrore("Errore modifica aula", "Impossibile aggiornare l'aula '" + codiceId + "'.");
                return;
            }
            aggiornaTabella();
            mostraConferma("Modifica completata", "I dati dell'aula '" + codiceId + "' sono stati aggiornati con successo.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            mostraErrore("Errore modifica aula", e.getMessage());
        } catch (Exception e) {
            mostraErrore("Errore di sistema", "Si è verificato un errore inatteso durante la modifica: " + e.getMessage());
        }
    }

    /**
     * @brief Gestore dell'evento di clic sul pulsante di eliminazione aula.
     *
     * Mostra una richiesta di conferma all'operatore e, in caso affermativo, invoca
     * l'eliminazione dell'aula selezionata sul modello aggiornando la visualizzazione.
     *
     * @param[in] event L'evento di azione generato dal componente grafico.
     */
    private void handleEliminaAula(ActionEvent event) {
        Aula aulaSelezionata = vista.getTabellaAule().getSelectionModel().getSelectedItem();
        if (aulaSelezionata == null) {
            mostraErrore("Nessuna selezione", "Selezionare un'aula dalla tabella prima di procedere con l'eliminazione.");
            return;
        }

        String codiceId = aulaSelezionata.getCodiceIdentificativo();

        // 1. Richiesta di conferma esplicita all'operatore (IU2)
        Alert dialogConferma = new Alert(Alert.AlertType.CONFIRMATION);
        dialogConferma.setTitle("Conferma eliminazione");
        dialogConferma.setHeaderText("Eliminazione aula '" + codiceId + "'");
        dialogConferma.setContentText("Sei sicuro di voler eliminare definitivamente l'aula selezionata?\n" +
                "Tutti i dati associati all'anagrafica dell'aula verranno rimossi.");

        java.util.Optional<javafx.scene.control.ButtonType> risultato = dialogConferma.showAndWait();
        if (risultato.isEmpty() || risultato.get() != javafx.scene.control.ButtonType.OK) {
            return; // Operazione annullata dall'utente
        }

        // 2. Esecuzione dell'eliminazione sul modello e aggiornamento interfaccia
        try {
            boolean eliminata = modello.eliminaAula(codiceId);
            if (!eliminata) {
                mostraErrore("Impossibile eliminare l'aula",
                        "L'aula '" + codiceId + "' non può essere eliminata perché ha prenotazioni future attive.");
                return;
            }
            aggiornaTabella();
            handlePulisciCampi(null);
            mostraConferma("Eliminazione completata", "L'aula '" + codiceId + "' è stata eliminata con successo.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            mostraErrore("Impossibile eliminare l'aula", e.getMessage());
        } catch (Exception e) {
            mostraErrore("Errore di sistema", "Si è verificato un errore inatteso durante l'eliminazione: " + e.getMessage());
        }
    }
    /**
     * @brief Reimposta tutti i campi del modulo di immissione dati dell'aula e deseleziona la tabella.
     *
     * @param[in] event L'evento di azione generato dal pulsante di reset.
     */
    private void handlePulisciCampi(ActionEvent event) {
        // 1. Svuotamento dei campi di testo
        vista.getCodiceField().clear();
        vista.getNomeField().clear();
        vista.getEdificioField().clear();
        vista.getPianoField().clear();
        vista.getCapienzaField().clear();

        // 2. Riabilitazione del campo codice (nel caso fosse stato disabilitato in fase di selezione per modifica)
        vista.getCodiceField().setEditable(true);
        vista.getCodiceField().setDisable(false);

        // 3. Ripristino del selettore di stato al valore predefinito
        vista.getStatoComboBox().setValue(StatoAula.DISPONIBILE);

        // 4. Deselezione di tutte le caselle di spunta delle dotazioni
        vista.getProiettoreCheckBox().setSelected(false);
        vista.getLimCheckBox().setSelected(false);
        vista.getPcDocenteCheckBox().setSelected(false);
        vista.getImpiantoAudioCheckBox().setSelected(false);
        vista.getPreseStudentiCheckBox().setSelected(false);

        // 5. Azzeramento della selezione nella tabella
        vista.getTabellaAule().getSelectionModel().clearSelection();
    }


    /**
     * @brief Filtra dinamicamente le aule visualizzate nella tabella in base al testo immesso nel campo di ricerca.
     */
    private void handleFiltraAule() {
        String testoFiltro = vista.getFiltroNomeField().getText();

        try {
            List<Aula> auleFiltrate;
            if (testoFiltro == null || testoFiltro.trim().isEmpty()) {
                auleFiltrate = modello.getAule();
            } else {
                auleFiltrate = modello.filtraAulePerNome(testoFiltro.trim());
            }

            ObservableList<Aula> datiTabella = FXCollections.observableArrayList(auleFiltrate);
            vista.getTabellaAule().setItems(datiTabella);
            vista.getTabellaAule().getSelectionModel().clearSelection();
        } catch (Exception e) {
            mostraErrore("Errore durante il filtraggio", "Impossibile filtrare le aule: " + e.getMessage());
        }
    }

    /**
     * @brief Ricarica l'elenco aggiornato delle aule dal modello di dominio nella tabella della vista.
     */
    private void aggiornaTabella() {
        try {
            List<Aula> elencoAule = modello.getAule();
            ObservableList<Aula> datiTabella = FXCollections.observableArrayList(elencoAule);

            vista.getTabellaAule().setItems(datiTabella);
            vista.getTabellaAule().refresh();
            vista.getTabellaAule().getSelectionModel().clearSelection();
        } catch (Exception e) {
            mostraErrore("Errore caricamento dati",
                    "Impossibile recuperare l'elenco delle aule dall'archivio: " + e.getMessage());
        }
    }

    /**
     * @brief Popola i campi del form di inserimento/modifica con i dati dell'aula selezionata dall'operatore nella tabella.
     *
     * @param[in] aula L'istanza di {@link Aula} selezionata.
     */
    private void popolaCampiDaSelezione(Aula aula) {
        if (aula == null) {
            handlePulisciCampi(null);
            return;
        }

        // 1. Popolamento dei campi testuali
        vista.getCodiceField().setText(aula.getCodiceIdentificativo());
        vista.getNomeField().setText(aula.getNome());
        vista.getEdificioField().setText(aula.getEdificio());
        vista.getPianoField().setText(String.valueOf(aula.getPiano()));
        vista.getCapienzaField().setText(String.valueOf(aula.getCapienza()));

        // 2. Disabilitazione del codice identificativo durante la modifica (chiave immutabile)
        vista.getCodiceField().setEditable(false);
        vista.getCodiceField().setDisable(true);

        // 3. Impostazione dello stato operativo nel ComboBox
        vista.getStatoComboBox().setValue(aula.getStato());

        // 4. Aggiornamento dello stato dei CheckBox in base alle dotazioni possedute
        Set<Dotazioni> dotazioni = aula.getDotazioni();
        vista.getProiettoreCheckBox().setSelected(dotazioni != null && dotazioni.contains(Dotazioni.PROIETTORE));
        vista.getLimCheckBox().setSelected(dotazioni != null && dotazioni.contains(Dotazioni.LAVAGNA_INTERATTIVA_MULTIMEDIALE));
        vista.getPcDocenteCheckBox().setSelected(dotazioni != null && dotazioni.contains(Dotazioni.PC_DOCENTE));
        vista.getImpiantoAudioCheckBox().setSelected(dotazioni != null && dotazioni.contains(Dotazioni.IMPIANTO_AUDIO));
        vista.getPreseStudentiCheckBox().setSelected(dotazioni != null && dotazioni.contains(Dotazioni.PRESE_STUDENTI));
    }
    /**
     * @brief Visualizza una finestra modale di dialogo (Alert) per la segnalazione di errori o violazione di vincoli.
     *
     * @param[in] Titolo della finestra di dialogo.
     * @param[in] messaggio Testo descrittivo del problema riscontrato.
     */
    private void mostraErrore(String titolo, String messaggio) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titolo);
        alert.setHeaderText(null);
        alert.setContentText(messaggio);
        alert.showAndWait();
    }

    /**
     * @brief Visualizza una finestra modale di dialogo (Alert) per notificare il successo di un'operazione all'operatore.
     *
     * @param[in] Titolo della finestra informativa.
     * @param[in] messaggio Testo di conferma dell'avvenuta esecuzione.
     */
    private void mostraConferma(String titolo, String messaggio) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titolo);
        alert.setHeaderText(null);
        alert.setContentText(messaggio);
        alert.showAndWait();
    }
}