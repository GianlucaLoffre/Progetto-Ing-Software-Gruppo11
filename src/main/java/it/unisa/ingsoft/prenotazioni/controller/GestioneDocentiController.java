package it.unisa.ingsoft.prenotazioni.controller;

import it.unisa.ingsoft.prenotazioni.model.Docente;
import it.unisa.ingsoft.prenotazioni.model.ServizioDipartimento;

import javafx.event.ActionEvent;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;

public class GestioneDocentiController {

    private ServizioDipartimento modello;

    private BorderPane view;

    private TableView<Docente> tabellaDocenti;
    private TableColumn<Docente, String> colonnaEmail;
    private TableColumn<Docente, String> colonnaCognome;
    private TableColumn<Docente, String> colonnaNome;

    private TextField emailField;
    private TextField cognomeField;
    private TextField nomeField;
    private TextField filtroField;

    private Button inserisciButton;
    private Button modificaButton;
    private Button eliminaButton;
    private Button pulisciButton;

    public GestioneDocentiController(ServizioDipartimento modello) {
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

    private void handleInserisciDocente(ActionEvent event) {
    }

    private void handleModificaDocente(ActionEvent event) {
    }

    private void handleEliminaDocente(ActionEvent event) {
    }

    private void handlePulisciCampi(ActionEvent event) {
    }

    private void handleFiltraDocenti() {
    }

    private void aggiornaTabella() {
    }

    private void popolaCampiDaSelezione(Docente docente) {
    }

    private void mostraErrore(String titolo, String messaggio) {
    }

    private void mostraConferma(String titolo, String messaggio) {
    }
}