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
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.stage.Stage;

/**
 * @brief Punto di ingresso e classe principale dell'applicazione JavaFX, responsabile
 *        della gestione del ciclo di vita e del collegamento tra modello, viste, controller e persistenza.
 */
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

    /**
     * @brief Avvia l'applicazione JavaFX.
     * @param args Argomenti passati da riga di comando.
     */
    public static void main(String[] args) {
        launch(args);
    }

    /**
     * @brief Inizializza le risorse dell'applicazione prima dell'avvio dell'interfaccia grafica,
     *        istanziando persistenza, modello, viste e controller e caricando i dati salvati.
     * @throws Exception Se si verifica un errore durante l'inizializzazione o il caricamento dei dati.
     */
    @Override
    public void init() throws Exception {
    }

    /**
     * @brief Configura e visualizza la finestra principale dell'applicazione organizzata a schede.
     * @param primaryStage Finestra principale fornita dal runtime JavaFX.
     * @throws Exception Se si verifica un errore durante la creazione o visualizzazione della scena principale.
     */
    @Override
    public void start(Stage primaryStage) throws Exception {
    }

    /**
     * @brief Esegue le operazioni di chiusura dell'applicazione salvando i dati correnti su archivio persistente.
     * @throws Exception Se si verifica un errore durante il salvataggio dei dati in fase di chiusura.
     */
    @Override
    public void stop() throws Exception {
    }

    private void initModel() {
    }

    private void initViewsAndControllers() {
    }

    private TabPane buildMainLayout() {
        return null;
    }
}
