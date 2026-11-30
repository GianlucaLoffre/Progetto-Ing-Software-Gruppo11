package it.unisa.ingsoft.prenotazioni.view;

import it.unisa.ingsoft.prenotazioni.model.Aula;
import it.unisa.ingsoft.prenotazioni.model.StatoAula;

import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;

/**
 * @brief Vista grafica JavaFX dedicata alla visualizzazione, ricerca e gestione
 *        delle aule universitarie e delle relative dotazioni.
 */
public class GestioneAuleView {

    private BorderPane root;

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

    /**
     * @brief Costruisce e inizializza la vista grafica per la gestione delle aule.
     */
    public GestioneAuleView() {
    }

    /**
     * @brief Restituisce il nodo radice del layout grafico della vista.
     * @return Nodo Parent radice della schermata di gestione aule.
     */
    public Parent getRoot() {
        return root;
    }

    private void creaInterfaccia() {
    }

    /**
     * @brief Restituisce la tabella che visualizza l'elenco delle aule.
     * @return Componente TableView contenente le aule.
     */
    public TableView<Aula> getTabellaAule() {
        return tabellaAule;
    }

    /**
     * @brief Restituisce il campo di testo per il codice identificativo dell'aula.
     * @return Componente TextField del codice aula.
     */
    public TextField getCodiceField() {
        return codiceField;
    }

    /**
     * @brief Restituisce il campo di testo per il nome dell'aula.
     * @return Componente TextField del nome aula.
     */
    public TextField getNomeField() {
        return nomeField;
    }

    /**
     * @brief Restituisce il campo di testo per l'edificio dell'aula.
     * @return Componente TextField dell'edificio.
     */
    public TextField getEdificioField() {
        return edificioField;
    }

    /**
     * @brief Restituisce il campo di testo per il piano dell'aula.
     * @return Componente TextField del piano.
     */
    public TextField getPianoField() {
        return pianoField;
    }

    /**
     * @brief Restituisce il campo di testo per la capienza dell'aula.
     * @return Componente TextField della capienza.
     */
    public TextField getCapienzaField() {
        return capienzaField;
    }

    /**
     * @brief Restituisce il selettore a tendina per lo stato operativo dell'aula.
     * @return Componente ComboBox con i valori di StatoAula.
     */
    public ComboBox<StatoAula> getStatoComboBox() {
        return statoComboBox;
    }

    /**
     * @brief Restituisce la casella di selezione per la dotazione proiettore.
     * @return Componente CheckBox relativo al proiettore.
     */
    public CheckBox getProiettoreCheckBox() {
        return proiettoreCheckBox;
    }

    /**
     * @brief Restituisce la casella di selezione per la lavagna interattiva multimediale (LIM).
     * @return Componente CheckBox relativo alla LIM.
     */
    public CheckBox getLimCheckBox() {
        return limCheckBox;
    }

    /**
     * @brief Restituisce la casella di selezione per la postazione PC docente.
     * @return Componente CheckBox relativo al PC docente.
     */
    public CheckBox getPcDocenteCheckBox() {
        return pcDocenteCheckBox;
    }

    /**
     * @brief Restituisce la casella di selezione per l'impianto audio.
     * @return Componente CheckBox relativo all'impianto audio.
     */
    public CheckBox getImpiantoAudioCheckBox() {
        return impiantoAudioCheckBox;
    }

    /**
     * @brief Restituisce la casella di selezione per le prese elettriche per gli studenti.
     * @return Componente CheckBox relativo alle prese studenti.
     */
    public CheckBox getPreseStudentiCheckBox() {
        return preseStudentiCheckBox;
    }

    /**
     * @brief Restituisce il campo di testo utilizzato per filtrare le aule per nome.
     * @return Componente TextField per il filtro di ricerca.
     */
    public TextField getFiltroNomeField() {
        return filtroNomeField;
    }

    /**
     * @brief Restituisce il pulsante per confermare l'inserimento di una nuova aula.
     * @return Componente Button di inserimento.
     */
    public Button getInserisciButton() {
        return inserisciButton;
    }

    /**
     * @brief Restituisce il pulsante per confermare la modifica dell'aula selezionata.
     * @return Componente Button di modifica.
     */
    public Button getModificaButton() {
        return modificaButton;
    }

    /**
     * @brief Restituisce il pulsante per eliminare l'aula selezionata.
     * @return Componente Button di eliminazione.
     */
    public Button getEliminaButton() {
        return eliminaButton;
    }

    /**
     * @brief Restituisce il pulsante per svuotare i campi del modulo e azzerare la selezione.
     * @return Componente Button di pulizia dei campi.
     */
    public Button getPulisciButton() {
        return pulisciButton;
    }
}
