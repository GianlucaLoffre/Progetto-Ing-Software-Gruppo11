/**
 * @file PrenotazioniView.java
 * @brief Definizione della vista JavaFX per la gestione delle prenotazioni delle aule.
 * @author Gruppo 11
 * @version 1.0
 */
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

/**
 * @brief Vista grafica (livello Boundary/View) dedicata alla gestione delle prenotazioni dipartimentali.
 *
 * Costruisce ed espone i controlli JavaFX per la ricerca delle aule disponibili,
 * l'inserimento di prenotazioni singole o ricorrenti, la consultazione tramite filtri,
 * l'eliminazione e l'esportazione dell'orario settimanale. Non contiene logica applicativa,
 * delegando la gestione degli eventi al rispettivo controller.
 */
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

    /**
     * @brief Costruisce e inizializza l'interfaccia grafica della sezione prenotazioni.
     *
     * @post Tutti i componenti grafici JavaFX e il layout radice risultano istanziati e pronti per il binding con il controller.
     */
    public PrenotazioniView() {
    }

    /**
     * @brief Restituisce il nodo radice del layout grafico della vista.
     *
     * @return Nodo Parent radice da inserire nella scena principale dell'applicazione.
     */
    public Parent getRoot() {
        return root;
    }

    private void creaInterfaccia() {
    }

    /**
     * @brief Restituisce la tabella contenente l'elenco delle prenotazioni registrate.
     *
     * @return Controllo TableView associato agli oggetti Prenotazione.
     */
    public TableView<Prenotazione> getTabellaPrenotazioni() {
        return tabellaPrenotazioni;
    }

    /**
     * @brief Restituisce la tabella che visualizza le aule risultate disponibili dalla ricerca.
     *
     * @return Controllo TableView associato agli oggetti Aula disponibili.
     */
    public TableView<Aula> getTabellaAuleDisponibili() {
        return tabellaAuleDisponibili;
    }

    /**
     * @brief Restituisce il selettore della data per la ricerca delle aule disponibili.
     *
     * @return Controllo DatePicker per la data della prenotazione da ricercare.
     */
    public DatePicker getDataRicercaPicker() {
        return dataRicercaPicker;
    }

    /**
     * @brief Restituisce il menu a tendina per la selezione dell'ora di inizio nella ricerca aule.
     *
     * @return Controllo ComboBox contenente gli orari LocalTime selezionabili per l'inizio.
     */
    public ComboBox<LocalTime> getOraInizioRicercaComboBox() {
        return oraInizioRicercaComboBox;
    }

    /**
     * @brief Restituisce il menu a tendina per la selezione dell'ora di fine nella ricerca aule.
     *
     * @return Controllo ComboBox contenente gli orari LocalTime selezionabili per il termine.
     */
    public ComboBox<LocalTime> getOraFineRicercaComboBox() {
        return oraFineRicercaComboBox;
    }

    /**
     * @brief Restituisce il campo testuale per l'inserimento della capienza minima richiesta.
     *
     * @return Controllo TextField relativo al filtro di capienza minima dell'aula.
     */
    public TextField getCapienzaMinimaRicercaField() {
        return capienzaMinimaRicercaField;
    }

    /**
     * @brief Restituisce il pulsante che avvia la ricerca delle aule disponibili.
     *
     * @return Controllo Button per l'esecuzione della ricerca disponibilità.
     */
    public Button getCercaAuleButton() {
        return cercaAuleButton;
    }

    /**
     * @brief Restituisce il campo testuale per l'inserimento del titolo o descrizione dell'attività.
     *
     * @return Controllo TextField relativo al titolo della prenotazione.
     */
    public TextField getTitoloField() {
        return titoloField;
    }

    /**
     * @brief Restituisce il menu a tendina per la scelta della tipologia di attività.
     *
     * @return Controllo ComboBox associato ai valori dell'enumerativo TipologiaAttivita.
     */
    public ComboBox<TipologiaAttivita> getTipologiaComboBox() {
        return tipologiaComboBox;
    }

    /**
     * @brief Restituisce il menu a tendina per la selezione del docente richiedente.
     *
     * @return Controllo ComboBox contenente i docenti registrati nel sistema.
     */
    public ComboBox<Docente> getDocenteComboBox() {
        return docenteComboBox;
    }

    /**
     * @brief Restituisce il campo testuale per l'inserimento del numero di partecipanti attesi.
     *
     * @return Controllo TextField relativo ai partecipanti stimati.
     */
    public TextField getPartecipantiField() {
        return partecipantiField;
    }

    /**
     * @brief Restituisce il pulsante di opzione per selezionare una prenotazione singola.
     *
     * @return Controllo RadioButton relativo alla modalità di prenotazione singola.
     */
    public RadioButton getSingolaRadioButton() {
        return singolaRadioButton;
    }

    /**
     * @brief Restituisce il pulsante di opzione per selezionare una serie di prenotazioni ricorrenti.
     *
     * @return Controllo RadioButton relativo alla modalità di prenotazione ricorrente.
     */
    public RadioButton getRicorrenteRadioButton() {
        return ricorrenteRadioButton;
    }

    /**
     * @brief Restituisce il gruppo logico che rende mutualmente esclusiva la scelta tra prenotazione singola e ricorrente.
     *
     * @return Oggetto ToggleGroup associato ai pulsanti di scelta della tipologia di prenotazione.
     */
    public ToggleGroup getTipoPrenotazioneGroup() {
        return tipoPrenotazioneGroup;
    }

    /**
     * @brief Restituisce il selettore della data di fine per le prenotazioni ricorrenti.
     *
     * @return Controllo DatePicker per l'ultima data valida della serie settimanale.
     */
    public DatePicker getDataFineSeriePicker() {
        return dataFineSeriePicker;
    }

    /**
     * @brief Restituisce il pulsante di conferma per l'inserimento della prenotazione.
     *
     * @return Controllo Button per registrare una nuova prenotazione singola o ricorrente.
     */
    public Button getInserisciPrenotazioneButton() {
        return inserisciPrenotazioneButton;
    }

    /**
     * @brief Restituisce il pulsante per l'eliminazione della prenotazione o serie selezionata.
     *
     * @return Controllo Button per la cancellazione delle prenotazioni.
     */
    public Button getEliminaPrenotazioneButton() {
        return eliminaPrenotazioneButton;
    }

    /**
     * @brief Restituisce il pulsante per l'esportazione su file dell'orario settimanale di un'aula.
     *
     * @return Controllo Button per avviare l'esportazione dell'orario.
     */
    public Button getEsportaOrarioButton() {
        return esportaOrarioButton;
    }

    /**
     * @brief Restituisce il selettore della data utilizzato per filtrare l'elenco delle prenotazioni.
     *
     * @return Controllo DatePicker relativo al filtro per data.
     */
    public DatePicker getFiltroDataPicker() {
        return filtroDataPicker;
    }

    /**
     * @brief Restituisce il menu a tendina utilizzato per filtrare le prenotazioni per aula.
     *
     * @return Controllo ComboBox relativo al filtro per aula.
     */
    public ComboBox<Aula> getFiltroAulaComboBox() {
        return filtroAulaComboBox;
    }

    /**
     * @brief Restituisce il menu a tendina utilizzato per filtrare le prenotazioni per docente.
     *
     * @return Controllo ComboBox relativo al filtro per docente.
     */
    public ComboBox<Docente> getFiltroDocenteComboBox() {
        return filtroDocenteComboBox;
    }

    /**
     * @brief Restituisce il pulsante per azzerare tutti i filtri attivi sulla tabella delle prenotazioni.
     *
     * @return Controllo Button per il ripristino dei filtri di visualizzazione.
     */
    public Button getResetFiltriButton() {
        return resetFiltriButton;
    }
}