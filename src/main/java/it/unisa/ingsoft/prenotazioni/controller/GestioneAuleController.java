package it.unisa.ingsoft.prenotazioni.controller;

import it.unisa.ingsoft.prenotazioni.model.Aula;
import it.unisa.ingsoft.prenotazioni.model.Dotazioni;
import it.unisa.ingsoft.prenotazioni.model.ServizioDipartimento;
import it.unisa.ingsoft.prenotazioni.model.StatoAula;

import javafx.event.ActionEvent;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;

public class GestioneAuleController {

    private ServizioDipartimento modello;

    private BorderPane view;

    private TableView<Aula> tabellaAule;
    private TableColumn<Aula, String> colonnaCodice;
    private TableColumn<Aula, String> colonnaNome;
    private TableColumn<Aula, String> colonnaEdificio;
    private TableColumn<Aula, Integer> colonnaPiano;
    private TableColumn<Aula, Integer> colonnaCapienza;
    private TableColumn<Aula, StatoAula> colonnaStato;
    private TableColumn<Aula, String> colonnaDotazioni;

    private TextField codiceField;
    private TextField nomeField;
    private TextField edificioField;
    private TextField pianoField;
    private TextField capienzaField;
    private ComboBox<StatoAula> statoComboBox;

    private CheckBox proiettoreCheckBox;
    private CheckBox limCheckBox;
    private CheckBox pcDocenteCheckBox;
    private CheckBox impiantoAudioCheckBox;
    private CheckBox preseStudentiCheckBox;

    private TextField filtroNomeField;

    private Button inserisciButton;
    private Button modificaButton;
    private Button eliminaButton;
    private Button pulisciButton;

    public GestioneAuleController(ServizioDipartimento modello) {
        this.modello = modello;
    }

    public Parent getView() {
        return view;
    }

    public void setModello(ServizioDipartimento modello) {
        this.modello = modello;
    }

    private void initUI() {
    }

    private void setupEventHandlers() {
    }

    private void handleInserisciAula(ActionEvent event) {
    }

    private void handleModificaAula(ActionEvent event) {
    }

    private void handleEliminaAula(ActionEvent event) {
    }

    private void handlePulisciCampi(ActionEvent event) {
    }

    private void handleFiltraAule() {
    }

    private void aggiornaTabella() {
    }

    private void popolaCampiDaSelezione(Aula aula) {
    }

    private void mostraErrore(String titolo, String messaggio) {
    }

    private void mostraConferma(String titolo, String messaggio) {
    }
}