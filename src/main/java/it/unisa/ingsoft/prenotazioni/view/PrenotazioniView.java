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
 * @brief Vista grafica JavaFX dedicata alla ricerca delle aule disponibili,
 *        all'inserimento di prenotazioni singole o ricorrenti, al filtraggio
 *        dell'archivio prenotazioni e all'esportazione degli orari settimanali.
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
     * @brief Costruisce e inizializza la vista grafica per la gestione delle prenotazioni.
     */
    public PrenotazioniView() {
    }

    /**
     * @brief Restituisce il nodo radice del layout grafico della vista.
     * @return Nodo Parent radice della schermata di gestione prenotazioni.
     */
    public Parent getRoot() {
        return root;
    }

    private void creaInterfaccia() {
    }

    /**
     * @brief Restituisce la tabella che visualizza l'elenco delle prenotazioni registrate.
     * @return Componente TableView contenente le prenotazioni.
     */
    public TableView<Prenotazione> getTabellaPrenotazioni() {
        return tabellaPrenotazioni;
    }

    /**
     * @brief Restituisce la tabella che mostra le aule disponibili risultanti dalla ricerca.
     * @return Componente TableView contenente le aule disponibili.
     */
    public TableView<Aula> getTabellaAuleDisponibili() {
        return tabellaAuleDisponibili;
    }

    /**
     * @brief Restituisce il selettore di data per la ricerca delle aule disponibili.
     * @return Componente DatePicker per la data di ricerca.
     */
    public DatePicker getDataRicercaPicker() {
        return dataRicercaPicker;
    }

    /**
     * @brief Restituisce il selettore a tendina per l'orario di inizio nella ricerca aule.
     * @return Componente ComboBox con gli orari di inizio disponibili.
     */
    public ComboBox<LocalTime> getOraInizioRicercaComboBox() {
        return oraInizioRicercaComboBox;
    }

    /**
     * @brief Restituisce il selettore a tendina per l'orario di fine nella ricerca aule.
     * @return Componente ComboBox con gli orari di fine disponibili.
     */
    public ComboBox<LocalTime> getOraFineRicercaComboBox() {
        return oraFineRicercaComboBox;
    }

    /**
     * @brief Restituisce il campo di testo per la capienza minima richiesta nella ricerca aule.
     * @return Componente TextField per la capienza minima.
     */
    public TextField getCapienzaMinimaRicercaField() {
        return capienzaMinimaRicercaField;
    }

    /**
     * @brief Restituisce il pulsante per avviare la ricerca delle aule disponibili.
     * @return Componente Button di ricerca aule.
     */
    public Button getCercaAuleButton() {
        return cercaAuleButton;
    }

    /**
     * @brief Restituisce il campo di testo per il titolo dell'attività da prenotare.
     * @return Componente TextField del titolo della prenotazione.
     */
    public TextField getTitoloField() {
        return titoloField;
    }

    /**
     * @brief Restituisce il selettore a tendina per la tipologia di attività della prenotazione.
     * @return Componente ComboBox con i valori di TipologiaAttivita.
     */
    public ComboBox<TipologiaAttivita> getTipologiaComboBox() {
        return tipologiaComboBox;
    }

    /**
     * @brief Restituisce il selettore a tendina per scegliere il docente responsabile della prenotazione.
     * @return Componente ComboBox contenente i docenti registrati.
     */
    public ComboBox<Docente> getDocenteComboBox() {
        return docenteComboBox;
    }

    /**
     * @brief Restituisce il campo di testo per il numero stimato di partecipanti.
     * @return Componente TextField dei partecipanti attesi.
     */
    public TextField getPartecipantiField() {
        return partecipantiField;
    }

    /**
     * @brief Restituisce il pulsante di opzione per selezionare una prenotazione singola.
     * @return Componente RadioButton per prenotazione singola.
     */
    public RadioButton getSingolaRadioButton() {
        return singolaRadioButton;
    }

    /**
     * @brief Restituisce il pulsante di opzione per selezionare una serie di prenotazioni ricorrenti.
     * @return Componente RadioButton per prenotazione ricorrente.
     */
    public RadioButton getRicorrenteRadioButton() {
        return ricorrenteRadioButton;
    }

    /**
     * @brief Restituisce il gruppo logico che gestisce l'esclusività tra prenotazione singola e ricorrente.
     * @return Componente ToggleGroup dei pulsanti di tipo prenotazione.
     */
    public ToggleGroup getTipoPrenotazioneGroup() {
        return tipoPrenotazioneGroup;
    }

    /**
     * @brief Restituisce il selettore di data per indicare la fine di una serie ricorrente.
     * @return Componente DatePicker per la data finale della serie.
     */
    public DatePicker getDataFineSeriePicker() {
        return dataFineSeriePicker;
    }

    /**
     * @brief Restituisce il pulsante per confermare l'inserimento della prenotazione.
     * @return Componente Button di inserimento prenotazione.
     */
    public Button getInserisciPrenotazioneButton() {
        return inserisciPrenotazioneButton;
    }

    /**
     * @brief Restituisce il pulsante per eliminare la prenotazione o la serie selezionata.
     * @return Componente Button di eliminazione prenotazione.
     */
    public Button getEliminaPrenotazioneButton() {
        return eliminaPrenotazioneButton;
    }

    /**
     * @brief Restituisce il pulsante per esportare su file il prospetto orario settimanale.
     * @return Componente Button di esportazione orario.
     */
    public Button getEsportaOrarioButton() {
        return esportaOrarioButton;
    }

    /**
     * @brief Restituisce il selettore di data per filtrare le prenotazioni visualizzate.
     * @return Componente DatePicker del filtro data.
     */
    public DatePicker getFiltroDataPicker() {
        return filtroDataPicker;
    }

    /**
     * @brief Restituisce il selettore a tendina per filtrare le prenotazioni per aula.
     * @return Componente ComboBox del filtro aula.
     */
    public ComboBox<Aula> getFiltroAulaComboBox() {
        return filtroAulaComboBox;
    }

    /**
     * @brief Restituisce il selettore a tendina per filtrare le prenotazioni per docente.
     * @return Componente ComboBox del filtro docente.
     */
    public ComboBox<Docente> getFiltroDocenteComboBox() {
        return filtroDocenteComboBox;
    }

    /**
     * @brief Restituisce il pulsante per azzerare tutti i filtri attivi sulla tabella prenotazioni.
     * @return Componente Button di reset dei filtri.
     */
    public Button getResetFiltriButton() {
        return resetFiltriButton;
    }
}
