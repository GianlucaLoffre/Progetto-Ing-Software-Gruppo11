package it.unisa.ingsoft.prenotazioni;

import it.unisa.ingsoft.prenotazioni.controller.GestioneAuleController;
import it.unisa.ingsoft.prenotazioni.controller.GestioneDocentiController;
import it.unisa.ingsoft.prenotazioni.controller.PrenotazioniController;
import it.unisa.ingsoft.prenotazioni.model.ServizioDipartimento;
import it.unisa.ingsoft.prenotazioni.model.ArchivioDAO;

import javafx.application.Application;
import javafx.scene.control.TabPane;
import javafx.stage.Stage;

public class MainApp extends Application {

    private ServizioDipartimento modello;
    private ArchivioDAO archivioDAO;

    private GestioneAuleController auleController;
    private GestioneDocentiController docentiController;
    private PrenotazioniController prenotazioniController;

    private TabPane rootTabPane;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void init() throws Exception {
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
    }

    @Override
    public void stop() throws Exception {
    }

    private void initModel() {
    }

    private void initControllers() {
    }

    private TabPane buildMainLayout() {
        return null;
    }
}
