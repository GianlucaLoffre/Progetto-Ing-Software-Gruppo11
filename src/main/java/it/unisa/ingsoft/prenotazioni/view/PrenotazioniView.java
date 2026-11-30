package it.unisa.ingsoft.prenotazioni.view;

import it.unisa.ingsoft.prenotazioni.model.Aula;
import it.unisa.ingsoft.prenotazioni.model.Docente;
import it.unisa.ingsoft.prenotazioni.model.Prenotazione;
import it.unisa.ingsoft.prenotazioni.model.TipologiaAttivita;

import java.time.LocalDate;
import java.time.LocalTime;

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

public class PrenotazioniView {

    private BorderPane root;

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

    public PrenotazioniView() {
    }

    public Parent getRoot() {
        return root;
    }

    private void creaInterfaccia() {
    }

    public TableView<Prenotazione> getTabellaPrenotazioni() {
        return tabellaPrenotazioni;
    }

    public TableView<Aula> getTabellaAuleDisponibili() {
        return tabellaAuleDisponibili;
    }

    public DatePicker getDataRicercaPicker() {
        return dataRicercaPicker;
    }

    public ComboBox<LocalTime> getOraInizioRicercaComboBox() {
        return oraInizioRicercaComboBox;
    }

    public ComboBox<LocalTime> getOraFineRicercaComboBox() {
        return oraFineRicercaComboBox;
    }

    public TextField getCapienzaMinimaRicercaField() {
        return capienzaMinimaRicercaField;
    }

    public Button getCercaAuleButton() {
        return cercaAuleButton;
    }

    public TextField getTitoloField() {
        return titoloField;
    }

    public ComboBox<TipologiaAttivita> getTipologiaComboBox() {
        return tipologiaComboBox;
    }

    public ComboBox<Docente> getDocenteComboBox() {
        return docenteComboBox;
    }

    public TextField getPartecipantiField() {
        return partecipantiField;
    }

    public RadioButton getSingolaRadioButton() {
        return singolaRadioButton;
    }

    public RadioButton getRicorrenteRadioButton() {
        return ricorrenteRadioButton;
    }

    public ToggleGroup getTipoPrenotazioneGroup() {
        return tipoPrenotazioneGroup;
    }

    public DatePicker getDataFineSeriePicker() {
        return dataFineSeriePicker;
    }

    public Button getInserisciPrenotazioneButton() {
        return inserisciPrenotazioneButton;
    }

    public Button getEliminaPrenotazioneButton() {
        return eliminaPrenotazioneButton;
    }

    public Button getEsportaOrarioButton() {
        return esportaOrarioButton;
    }

    public DatePicker getFiltroDataPicker() {
        return filtroDataPicker;
    }

    public ComboBox<Aula> getFiltroAulaComboBox() {
        return filtroAulaComboBox;
    }

    public ComboBox<Docente> getFiltroDocenteComboBox() {
        return filtroDocenteComboBox;
    }

    public Button getResetFiltriButton() {
        return resetFiltriButton;
    }
}
