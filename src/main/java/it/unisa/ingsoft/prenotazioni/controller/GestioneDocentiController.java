/**
 * @file GestioneDocentiController.java
 * @brief Controller architetturale (Controller) per la gestione dell'anagrafica dei docenti.
 *
 * Questa classe realizza il ruolo di Controller nel pattern architetturale MVC per il caso d'uso
 * di gestione dell'anagrafica docenti (UC2). È responsabile di intercettare le azioni dell'operatore
 * provenienti dalla {@link GestioneDocentiView}, validare i dati immessi (formato email istituzionale,
 * campi obbligatori di cognome e nome), invocare i metodi di business su {@link ServizioDipartimento}
 * e aggiornare lo stato della vista (popolamento della tabella, reset del form, finestre di notifica).
 *
 * @author Gruppo 11
 * @version 1.0
 */
package it.unisa.ingsoft.prenotazioni.controller;

import it.unisa.ingsoft.prenotazioni.model.Docente;
import it.unisa.ingsoft.prenotazioni.model.ServizioDipartimento;
import it.unisa.ingsoft.prenotazioni.view.GestioneDocentiView;
import javafx.event.ActionEvent;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

import java.util.List;
import java.util.Optional;

public class GestioneDocentiController {

    /**
     * @brief Riferimento al modello di business per l'esecuzione delle operazioni di dominio.
     */
    private final ServizioDipartimento modello;

    /**
     * @brief Riferimento alla vista grafica per l'accesso ai componenti di interazione utente.
     */
    private final GestioneDocentiView vista;

    /**
     * @brief Costruttore con iniezione del modello di business e della vista associata.
     *
     * @pre modello e vista non devono essere nulli.
     * @post Il controller viene istanziato e collegato ai componenti MVC corrispondenti.
     *
     * @param[in] modello Istanza del servizio applicativo di dominio conforme a {@link ServizioDipartimento}.
     * @param[in] vista Istanza della schermata utente {@link GestioneDocentiView}.
     * @throws NullPointerException Se modello o vista sono nulli.
     */
    public GestioneDocentiController(ServizioDipartimento modello, GestioneDocentiView vista) {
        this.modello = modello;
        this.vista = vista;
    }

    /**
     * @brief Restituisce la vista gestita dal controller.
     * @return L'istanza di {@link GestioneDocentiView}.
     */
    public GestioneDocentiView getVista() {
        return vista;
    }

    /**
     * @brief Inizializza il controller registrando gli event handler e popolando i dati della tabella.
     *
     * Collega gli ascoltatori agli elementi della vista (pulsanti, tabella e campo di ricerca)
     * e carica l'elenco iniziale dei docenti censiti.
     */
    public void initController() {
        setupEventHandlers();
        aggiornaTabella();
    }

    /**
     * @brief Configura gli ascoltatori degli eventi (event handler e property change listener) sui componenti della vista.
     */
    private void setupEventHandlers() {
        // 1. Gestione eventi click sui pulsanti di azione con lambda esplicite
        vista.getInserisciButton().setOnAction(event -> handleInserisciDocente(event));
        vista.getModificaButton().setOnAction(event -> handleModificaDocente(event));
        vista.getEliminaButton().setOnAction(event -> handleEliminaDocente(event));
        vista.getPulisciButton().setOnAction(event -> handlePulisciCampi(event));

        // 2. Ascolto sul cambio di riga selezionata nella tabella docenti
        vista.getTabellaDocenti().getSelectionModel().selectedItemProperty().addListener(
                (observable, vecchioDocente, nuovoDocente) -> popolaCampiDaSelezione(nuovoDocente)
        );

        // 3. Ascolto sulle modifiche al campo di testo di ricerca/filtro
        vista.getFiltroField().textProperty().addListener(
                (observable, vecchioTesto, nuovoTesto) -> handleFiltraDocenti()
        );
    }

    /**
     * @brief Verifica se una stringa rispetta la struttura minima di un'email (es. utente@dominio.it).
     *
     * @param email La stringa dell'email da verificare.
     * @return true se l'email contiene esattamente una '@', almeno un '.' dopo di essa e nessun carattere spazio, false altrimenti.
     */
    private boolean isEmailValida(String email) {
        if (email == null || email.isEmpty()) {
            return false;
        }

        int contaChiocciole = 0;
        int indiceChiocciola = -1;

        // Scansione carattere per carattere con un ciclo for
        for (int i = 0; i < email.length(); i++) {
            char c = email.charAt(i);

            // Un'email non può contenere spazi
            if (c == ' ') {
                return false;
            }

            if (c == '@') {
                contaChiocciole++;
                indiceChiocciola = i;
            }
        }

        // Deve esserci esattamente una sola chiocciola
        if (contaChiocciole != 1) {
            return false;
        }

        // La chiocciola non può essere il primo o l'ultimo carattere
        if (indiceChiocciola == 0 || indiceChiocciola == email.length() - 1) {
            return false;
        }

        // Deve esserci almeno un punto dopo la chiocciola (e non attaccato ad essa o alla fine)
        int indicePunto = email.indexOf('.', indiceChiocciola + 2);
        if (indicePunto == -1 || indicePunto == email.length() - 1) {
            return false;
        }

        return true;
    }
    private void handleInserisciDocente(ActionEvent event) {
        String cognome = vista.getCognomeField().getText();
        String nome = vista.getNomeField().getText();
        String email = vista.getEmailField().getText();

        // 1. Controllo campi obbligatori
        if (cognome == null || cognome.isEmpty() ||
                nome == null || nome.isEmpty() ||
                email == null || email.isEmpty()) {
            mostraErrore("Campi obbligatori mancanti", "Compilare tutti i campi (Cognome, Nome ed Email) prima di procedere.");
            return;
        }

        // 2. Controllo formato email tramite metodo di verifica
        if (!isEmailValida(email)) {
            mostraErrore("Formato email non valido", "Inserire un indirizzo email corretto (es. nome.cognome@unisa.it).");
            return;
        }

        // 3. Creazione del docente e inserimento nel modello
        Docente nuovoDocente = new Docente(cognome, nome, email);

        try {
            modello.aggiungiDocente(nuovoDocente);
            aggiornaTabella();
            handlePulisciCampi(null);
            mostraConferma("Inserimento completato", "Il docente " + cognome + " " + nome + " è stato registrato con successo.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            mostraErrore("Errore inserimento docente", e.getMessage());
        } catch (Exception e) {
            mostraErrore("Errore di sistema", "Si è verificato un errore inatteso durante l'inserimento: " + e.getMessage());
        }
    }

    /**
     * @brief Gestore dell'evento di clic sul pulsante di modifica docente.
     *
     * Acquisisce i dati aggiornati dal form e richiede al modello l'aggiornamento
     * dell'anagrafica del docente selezionato, notificando l'esito all'operatore.
     *
     * @param[in] event L'evento di azione scatenato dal componente grafico.
     */
    private void handleModificaDocente(ActionEvent event) {
        Docente docenteSelezionato = vista.getTabellaDocenti().getSelectionModel().getSelectedItem();
        if (docenteSelezionato == null) {
            mostraErrore("Nessuna selezione", "Selezionare un docente dalla tabella prima di procedere con la modifica.");
            return;
        }

        String cognome = vista.getCognomeField().getText();
        String nome = vista.getNomeField().getText();

        // 1. Controllo presenza dei campi obbligatori
        if (cognome == null || cognome.isEmpty() ||
                nome == null || nome.isEmpty()) {
            mostraErrore("Campi obbligatori mancanti", "Compilare i campi Cognome e Nome per completare la modifica.");
            return;
        }

        // 2. Creazione dell'istanza aggiornata preservando l'email (chiave primaria immutabile)
        Docente docenteAggiornato = new Docente(cognome, nome, docenteSelezionato.getEmail());

        // 3. Invocazione dell'aggiornamento sul modello e notifica all'utente
        try {
            modello.modificaDocente(docenteAggiornato);
            aggiornaTabella();
            mostraConferma("Modifica completata", "I dati del docente " + cognome + " " + nome + " sono stati aggiornati con successo.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            mostraErrore("Errore modifica docente", e.getMessage());
        } catch (Exception e) {
            mostraErrore("Errore di sistema", "Si è verificato un errore inatteso durante la modifica: " + e.getMessage());
        }
    }

    /**
     * @brief Gestore dell'evento di clic sul pulsante di eliminazione docente.
     *
     * Richiede conferma all'operatore tramite un messaggio di avviso e, se confermato,
     * invoca l'eliminazione del docente sul modello di dominio, aggiornando la tabella.
     *
     * @param[in] event L'evento di azione scatenato dal componente grafico.
     */
    private void handleEliminaDocente(ActionEvent event) {
        Docente docenteSelezionato = vista.getTabellaDocenti().getSelectionModel().getSelectedItem();
        if (docenteSelezionato == null) {
            mostraErrore("Nessuna selezione", "Selezionare un docente dalla tabella prima di procedere con l'eliminazione.");
            return;
        }

        // 1. Richiesta di conferma all'operatore tramite Alert modale (IU2)
        Alert dialogConferma = new Alert(Alert.AlertType.CONFIRMATION);
        dialogConferma.setTitle("Conferma eliminazione");
        dialogConferma.setHeaderText("Eliminazione docente: " + docenteSelezionato.getCognome() + " " + docenteSelezionato.getNome());
        dialogConferma.setContentText("Sei sicuro di voler eliminare definitivamente il docente selezionato?\n" +
                "Tutti i dati anagrafici associati verranno rimossi dall'archivio.");

        Optional<ButtonType> risultato = dialogConferma.showAndWait();
        if (risultato.isEmpty() || risultato.get() != ButtonType.OK) {
            return; // Operazione annullata dall'operatore
        }

        // 2. Invocazione dell'eliminazione sul modello
        try {
            modello.eliminaDocente(docenteSelezionato.getEmail());
            aggiornaTabella();
            handlePulisciCampi(null);
            mostraConferma("Eliminazione completata", "Il docente è stato rimosso con successo dall'archivio.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            mostraErrore("Impossibile eliminare il docente", e.getMessage());
        } catch (Exception e) {
            mostraErrore("Errore di sistema", "Si è verificato un errore inatteso durante l'eliminazione: " + e.getMessage());
        }
    }

    /**
     * @brief Pulisce tutti i campi del form di immissione dati del docente e deseleziona la tabella.
     *
     * @param[in] event L'evento di azione scatenato dal pulsante di reset.
     */
    private void handlePulisciCampi(ActionEvent event) {
        // 1. Svuotamento dei campi di testo del modulo
        vista.getCognomeField().clear();
        vista.getNomeField().clear();
        vista.getEmailField().clear();

        // 2. Riabilitazione del campo email per consentire nuovi inserimenti
        vista.getEmailField().setEditable(true);
        vista.getEmailField().setDisable(false);

        // 3. Azzeramento della selezione corrente nella tabella
        vista.getTabellaDocenti().getSelectionModel().clearSelection();
    }

    /**
     * @brief Filtra dinamicamente i docenti visualizzati nella tabella in base al testo immesso nel campo di ricerca per nominativo.
     */
    private void handleFiltraDocenti() {
        String query = vista.getFiltroField().getText();

        try {
            List<Docente> docentiFiltrati = modello.filtraDocentiPerNominativo(query);

            // Aggiornamento diretto tramite getItems()
            vista.getTabellaDocenti().getItems().clear();
            vista.getTabellaDocenti().getItems().addAll(docentiFiltrati);

            vista.getTabellaDocenti().getSelectionModel().clearSelection();
        } catch (Exception e) {
            mostraErrore("Errore durante il filtraggio", "Impossibile filtrare i docenti: " + e.getMessage());
        }
    }

    /**
     * @brief Ricarica l'elenco aggiornato dei docenti dal modello di business nella tabella della vista.
     */
    private void aggiornaTabella() {
        try {
            List<Docente> elencoDocenti = modello.getDocenti();

            // Aggiornamento diretto tramite getItems()
            vista.getTabellaDocenti().getItems().clear();
            vista.getTabellaDocenti().getItems().addAll(elencoDocenti);

            vista.getTabellaDocenti().getSelectionModel().clearSelection();
        } catch (Exception e) {
            mostraErrore("Errore caricamento dati", "Impossibile caricare l'elenco dei docenti: " + e.getMessage());
        }
    }

    /**
     * @brief Popola i campi del form di dettaglio con i dati del docente selezionato dall'operatore nella tabella.
     *
     * @param[in] docente L'istanza di {@link Docente} selezionata.
     */
    private void popolaCampiDaSelezione(Docente docente) {
        if (docente == null) {
            handlePulisciCampi(null);
            return;
        }

        // 1. Popolamento dei campi di testo con i dati del docente selezionato
        vista.getCognomeField().setText(docente.getCognome());
        vista.getNomeField().setText(docente.getNome());
        vista.getEmailField().setText(docente.getEmail());

        // 2. Disabilitazione del campo email per impedire la modifica della chiave identificativa (ED2)
        vista.getEmailField().setEditable(false);
        vista.getEmailField().setDisable(true);
    }

    /**
     * @brief Mostra una finestra modale di dialogo (Alert) di tipo errore per segnalare fallimenti o violazioni di vincoli.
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
     * @brief Mostra una finestra modale di dialogo (Alert) di tipo informativo per notificare il successo di un'operazione.
     *
     * @param[in] titolo Titolo del messaggio di conferma.
     * @param[in] messaggio Testo di avvenuta operazione.
     */
    private void mostraConferma(String titolo, String messaggio) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titolo);
        alert.setHeaderText(null);
        alert.setContentText(messaggio);
        alert.showAndWait();
    }
}