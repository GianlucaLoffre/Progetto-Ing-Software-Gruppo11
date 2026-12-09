/**
 * @file MainApp.java
 * @brief Classe principale di avvio (bootstrap) dell'applicazione JavaFX.
 *
 * Questa classe estende {@link javafx.application.Application} e funge da punto di ingresso
 * e orchestratore architetturale del sistema. È responsabile di inizializzare il livello
 * di persistenza (DAO), il modello di business, le viste grafiche e i relativi controller,
 * assemblando l'interfaccia a schede e gestendo il ciclo di vita dell'applicazione
 * (caricamento all'avvio e salvataggio allo spegnimento).
 *
 * @author Gruppo 11
 * @version 1.0
 */
package it.unisa.ingsoft.prenotazioni;

import it.unisa.ingsoft.prenotazioni.controller.GestioneAuleController;
import it.unisa.ingsoft.prenotazioni.controller.GestioneDocentiController;
import it.unisa.ingsoft.prenotazioni.controller.PrenotazioniController;
import it.unisa.ingsoft.prenotazioni.model.ArchivioDAO;
import it.unisa.ingsoft.prenotazioni.model.GestorePrenotazioni;
import it.unisa.ingsoft.prenotazioni.model.ServizioDipartimento;
import it.unisa.ingsoft.prenotazioni.persistence.GestoreArchivio;
import it.unisa.ingsoft.prenotazioni.view.GestioneAuleView;
import it.unisa.ingsoft.prenotazioni.view.GestioneDocentiView;
import it.unisa.ingsoft.prenotazioni.view.PrenotazioniView;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.Region;
import javafx.stage.Stage;

public class MainApp extends Application {

    private ServizioDipartimento modello;
    private ArchivioDAO archivioDAO;

    private GestioneAuleView auleView;
    private GestioneDocentiView docentiView;
    private PrenotazioniView prenotazioniView;

    private GestioneAuleController auleController;
    private GestioneDocentiController docentiController;
    private PrenotazioniController prenotazioniController;

    private TabPane rootTabPane;
    private String erroreCaricamentoIniziale = null;

    /**
     * @brief Metodo principale di avvio dell'applicazione Java standard.
     * <p>
     * Inoltra l'esecuzione al framework JavaFX mediante il metodo {@link #launch(String...)}.
     * @param[in] args Eventuali argomenti da riga di comando.
     */
    public static void main(String[] args) {
        launch(args);
    }

    /**
     * @throws Exception Se si verificano errori irreversibili durante l'inizializzazione o il caricamento dati.
     * @brief Fase di inizializzazione dell'applicazione prima della visualizzazione della GUI.
     * <p>
     * Viene invocato dal runtime JavaFX prima di {@link #start(Stage)}. Inizializza l'ambiente,
     * istanzia il DAO, il modello di business e tenta il caricamento iniziale dello stato
     * persistente dei dati da disco.
     */
    @Override
    public void init() throws Exception {
        super.init();
        initModel();
    }

    /**
     * @throws Exception Se si verificano eccezioni durante la costruzione della scena grafica.
     * @brief Punto di ingresso principale per l'interfaccia grafica JavaFX.
     * <p>
     * Inizializza le viste, i controller, costruisce la finestra principale con il layout
     * a schede (TabPane) e mostra lo stage primario all'operatore.
     * @param[in] primaryStage Il contenitore grafico primario fornito dalla piattaforma JavaFX.
     */
    @Override
    public void start(Stage primaryStage) throws Exception {
        // 1. Inizializzazione delle viste e collegamento con i rispettivi controller
        initViewsAndControllers();

        // 2. Costruzione del layout a schede (TabPane) principale
        TabPane rootLayout = buildMainLayout();

        // 3. Creazione della scena grafica e configurazione dello stage primario
        Scene scene = new Scene(rootLayout, 1024, 700);
        primaryStage.setTitle("Sistema Gestione Aule e Prenotazioni Dipartimentali");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(800);
        primaryStage.setMinHeight(600);

        // 4. Esposizione della finestra all'operatore
        primaryStage.show();

        // 5. Notifica grafica all'utente se l'archivio esistente risulta corrotto o illeggibile (NF1)
        if (this.erroreCaricamentoIniziale != null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.initOwner(primaryStage);
            alert.setTitle("Errore caricamento archivio");
            alert.setHeaderText("Impossibile leggere il file di archivio esistente");
            alert.setContentText(
                    "Il file potrebbe essere corrotto o non leggibile. "
                            + "Il sistema è stato avviato con un archivio vuoto.\n\nDettaglio: "
                            + this.erroreCaricamentoIniziale
            );
            alert.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
            alert.showAndWait();
        }
    }

    /**
     * @throws Exception Se si verificano errori durante le operazioni di chiusura o salvataggio.
     * @brief Gestione della fase di arresto dell'applicazione.
     * <p>
     * Viene invocato automaticamente dal framework alla chiusura dell'interfaccia grafica.
     * Ha la responsabilità di invocare la persistenza finale dei dati per garantirne
     * l'integrità prima della terminazione del processo.
     */
    @Override
    public void stop() throws Exception {
        try {
            if (modello != null) {
                modello.salvaDati();
            }
        } catch (Exception e) {
            System.err.println("Errore critico durante il salvataggio dei dati all'arresto: " + e.getMessage());
        } finally {
            super.stop();
        }
    }

    /**
     * @brief Inizializza il componente DAO di persistenza e il modello di dominio applicativo.
     * <p>
     * Applica il pattern di Dependency Injection, passando l'istanza concreta di {@link ArchivioDAO}
     * all'implementazione di {@link ServizioDipartimento}.
     */
    private void initModel() {
        // 1. Istanza concreta di ArchivioDAO (controlla i costruttori di GestoreArchivio per eventuali parametri)
        this.archivioDAO = new GestoreArchivio();

        // 2. Dependency Injection: iniezione di ArchivioDAO in GestorePrenotazioni
        this.modello = new GestorePrenotazioni(this.archivioDAO);

        // 3. Caricamento dello stato persistito iniziale
        try {
            this.modello.caricaDati();
        } catch (Exception e) {
            this.erroreCaricamentoIniziale = e.getMessage();
            System.err.println("Attenzione: Inizializzazione con archivio vuoto o dati non caricati: " + e.getMessage());
        }
    }

    /**
     * @brief Istanzia le viste dell'interfaccia utente e i rispettivi controller architetturali.
     * <p>
     * Collega ciascun controller al modello condiviso e alla vista associata, registrando
     * i relativi listener ed event handler.
     */
    private void initViewsAndControllers() {
        // 1. Modulo Gestione Aule
        this.auleView = new GestioneAuleView();
        this.auleController = new GestioneAuleController(this.modello, this.auleView);
        this.auleController.initController();

        // 2. Modulo Gestione Docenti
        this.docentiView = new GestioneDocentiView();
        this.docentiController = new GestioneDocentiController(this.modello, this.docentiView);
        this.docentiController.initController();

        // 3. Modulo Gestione Prenotazioni
        this.prenotazioniView = new PrenotazioniView();
        this.prenotazioniController = new PrenotazioniController(this.modello, this.prenotazioniView);
        this.prenotazioniController.initController();
    }

    /**
     * @return Il componente {@link TabPane} root della scena grafica.
     * @brief Costruisce il contenitore principale a schede dell'applicazione.
     * <p>
     * Assembla le schede per la Gestione Aule, la Gestione Docenti e la Gestione Prenotazioni,
     * organizzando la navigazione per l'operatore.
     */
    private TabPane buildMainLayout() {
        TabPane tabPane = new TabPane();

        // Scheda 1: Gestione Aule
        Tab tabAule = new Tab("Aule", this.auleView.getRoot());
        tabAule.setClosable(false);

        // Scheda 2: Gestione Docenti
        Tab tabDocenti = new Tab("Docenti", this.docentiView.getRoot());
        tabDocenti.setClosable(false);

        // Scheda 3: Gestione Prenotazioni
        Tab tabPrenotazioni = new Tab("Prenotazioni", this.prenotazioniView.getRoot());
        tabPrenotazioni.setClosable(false);
        tabPrenotazioni.setOnSelectionChanged(event -> {
            if (tabPrenotazioni.isSelected()) {
                this.prenotazioniController.aggiornaDatiAnagrafici();
            }
        });

        // Aggiunta delle schede al contenitore principale
        tabPane.getTabs().addAll(tabAule, tabDocenti, tabPrenotazioni);

        this.rootTabPane = tabPane;
        return tabPane;
    }
}
