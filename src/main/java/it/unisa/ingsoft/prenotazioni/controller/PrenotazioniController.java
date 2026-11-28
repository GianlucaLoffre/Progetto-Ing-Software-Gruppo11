package it.unisa.ingsoft.prenotazioni.controller;

import it.unisa.ingsoft.prenotazioni.model.Aula;
import it.unisa.ingsoft.prenotazioni.model.Docente;
import it.unisa.ingsoft.prenotazioni.model.Prenotazione;
import it.unisa.ingsoft.prenotazioni.model.ServizioDipartimento;
import it.unisa.ingsoft.prenotazioni.model.TipologiaAttivita;

import java.io.File;
import java.time.LocalDate;
import java.time.LocalTime;

import javafx.event.ActionEvent;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;

public class PrenotazioniController {

    private ServizioDipartimento modello;

    private BorderPane view;

    private TableView<Prenotazione> tabellaPrenotazioni;
    private TableColumn<Prenotazione, String> colonnaId;
    private TableColumn<Prenotazione, LocalDate> colonnaData;
    private TableColumn<Prenotazione, LocalTime> colonnaOraInizio;
    private TableColumn<Prenotazione, LocalTime> colonnaOraFine;
    private TableColumn<Prenotazione, String> colonnaAula;
    private TableColumn<Prenotazione, String> colonnaDocente;
    private TableColumn<Prenotazione, TipologiaAttivita> colonnaTipologia;
    private TableColumn<Prenotazione, String> colonnaTitolo;
    private TableColumn<Prenotazione, Integer> colonnaPartecipanti;
    private TableColumn<Prenotazione, String> colonnaSerie;

    private TableView<Aula> tabellaAuleDisponibili;
    private TableColumn<Aula, String> colonnaDisponibileNome;
    private TableColumn<Aula, Integer> colonnaDisponibileCapienza;
    private TableColumn<Aula, String> colonnaDisponibileDotazioni;

    private DatePicker dataRicercaPicker;
    private ComboBox<LocalTime> oraInizioRicercaComboBox;
    private ComboBox<LocalTime> oraFineRicercaComboBox;
    private TextField capienzaMinimaRicercaField;
    private Button cercaAuleButton;

    private TextField titoloField;
    private ComboBox<TipologiaAttivita> tipologiaComboBox;
    private ComboBox<Docente> docenteComboBox;
    private TextField partecipantiField;

    private RadioButton singolaRadioButton;
    private RadioButton ricorrenteRadioButton;
    private ToggleGroup tipoPrenotazioneGroup;
    private DatePicker dataFineSeriePicker;

    private Button inserisciPrenotazioneButton;
    private Button eliminaPrenotazioneButton;
    private Button esportaOrarioButton;

    private DatePicker filtroDataPicker;
    private ComboBox<Aula> filtroAulaComboBox;
    private ComboBox<Docente> filtroDocenteComboBox;
    private Button resetFiltriButton;

    public PrenotazioniController(ServizioDipartimento modello) {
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

    private void handleCercaAuleDisponibili(ActionEvent event) {
    }

    private void handleTipoPrenotazioneChanged(ActionEvent event) {
    }

    private void handleInserisciPrenotazione(ActionEvent event) {
    }

    private void handleEliminaPrenotazione(ActionEvent event) {
    }

    private void handleEsportaOrarioSettimanale(ActionEvent event) {
    }

    private void handleApplicaFiltri(ActionEvent event) {
    }

    private void handleResetFiltri(ActionEvent event) {
    }

    private void aggiornaTabellaPrenotazioni() {
    }

    private void popolaSelettoriOrario() {
    }

    private void mostraErrore(String titolo, String messaggio) {
    }

    private void mostraAvviso(String titolo, String messaggio) {
    }

    private boolean mostraConferma(String titolo, String messaggio) {
        return false;
    }

    private int mostraDialogoSceltaCancellazioneSerie() {
        return 0;
    }

    private File apriFileChooserSalvataggio() {
        return null;
    }
}
