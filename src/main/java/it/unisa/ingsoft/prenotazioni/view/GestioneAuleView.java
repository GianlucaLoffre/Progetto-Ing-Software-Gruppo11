/**
 * @file GestioneAuleView.java
 * @brief Componente grafico (View) per la gestione dell'anagrafica delle aule dipartimentali.
 *
 * Questa classe realizza la vista JavaFX dedicata alla visualizzazione tabellare,
 * all'inserimento, alla modifica, all'eliminazione e al filtraggio delle aule.
 * All'interno del pattern MVC, espone tramite metodi getter pubblici i controlli
 * grafici (pulsanti, campi di testo, tabelle, caselle di selezione) necessari al
 * rispettivo {@link it.unisa.ingsoft.prenotazioni.controller.GestioneAuleController}
 * per la registrazione degli event handler e il data binding, mantenendo la vista
 * completamente disaccoppiata dalla logica di business.
 *
 * @author Gruppo 11
 * @version 1.0
 */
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
     * @brief Costruttore di default della vista GestioneAuleView.
     *
     * Inizializza i componenti grafici richiamando la costruzione del layout
     * e impostando le relative proprietà visive.
     */
    public GestioneAuleView() {
    }

    /**
     * @brief Restituisce il nodo radice (root) del grafo di scena della vista.
     *
     * @return Il componente {@link Parent} (nello specifico {@link BorderPane}) contenitore della schermata.
     */
    public Parent getRoot() {
        return root;
    }

    /**
     * @brief Metodo interno preposto alla creazione e disposizione degli elementi dell'interfaccia utente.
     *
     * Configura il pannello principale, la tabella delle aule con le relative colonne,
     * il form laterale di input per i dettagli dell'aula e la barra superiore di ricerca/filtro.
     */
    private void creaInterfaccia() {
    }

    /**
     * @brief Restituisce la tabella contenente l'elenco delle aule visualizzate.
     *
     * @return Il controllo {@link TableView} associato alle istanze di {@link Aula}.
     */
    public TableView<Aula> getTabellaAule() {
        return tabellaAule;
    }

    /**
     * @brief Restituisce il campo di testo per l'inserimento o visualizzazione del codice identificativo dell'aula.
     *
     * @return Il controllo {@link TextField} del codice aula.
     */
    public TextField getCodiceField() {
        return codiceField;
    }

    /**
     * @brief Restituisce il campo di testo per il nome o denominazione dell'aula.
     *
     * @return Il controllo {@link TextField} del nome aula.
     */
    public TextField getNomeField() {
        return nomeField;
    }

    /**
     * @brief Restituisce il campo di testo per l'edificio in cui è ubicata l'aula.
     *
     * @return Il controllo {@link TextField} dell'edificio.
     */
    public TextField getEdificioField() {
        return edificioField;
    }

    /**
     * @brief Restituisce il campo di testo per il piano dell'edificio.
     *
     * @return Il controllo {@link TextField} del piano.
     */
    public TextField getPianoField() {
        return pianoField;
    }

    /**
     * @brief Restituisce il campo di testo per la capienza massima di persone ospitabili.
     *
     * @return Il controllo {@link TextField} della capienza.
     */
    public TextField getCapienzaField() {
        return capienzaField;
    }

    /**
     * @brief Restituisce il menu a tendina per la selezione dello stato operativo dell'aula.
     *
     * @return Il controllo {@link ComboBox} contenente i valori dell'enumerazione {@link StatoAula}.
     */
    public ComboBox<StatoAula> getStatoComboBox() {
        return statoComboBox;
    }

    /**
     * @brief Restituisce la casella di spunta per la dotazione del videoproiettore.
     *
     * @return Il controllo {@link CheckBox} relativo al proiettore.
     */
    public CheckBox getProiettoreCheckBox() {
        return proiettoreCheckBox;
    }

    /**
     * @brief Restituisce la casella di spunta per la dotazione della Lavagna Interattiva Multimediale (LIM).
     *
     * @return Il controllo {@link CheckBox} relativo alla LIM.
     */
    public CheckBox getLimCheckBox() {
        return limCheckBox;
    }

    /**
     * @brief Restituisce la casella di spunta per la dotazione della postazione PC per il docente.
     *
     * @return Il controllo {@link CheckBox} relativo al PC docente.
     */
    public CheckBox getPcDocenteCheckBox() {
        return pcDocenteCheckBox;
    }

    /**
     * @brief Restituisce la casella di spunta per la dotazione dell'impianto audio con microfono.
     *
     * @return Il controllo {@link CheckBox} relativo all'impianto audio.
     */
    public CheckBox getImpiantoAudioCheckBox() {
        return impiantoAudioCheckBox;
    }

    /**
     * @brief Restituisce la casella di spunta per la presenza di prese elettriche per gli studenti.
     *
     * @return Il controllo {@link CheckBox} relativo alle prese elettriche.
     */
    public CheckBox getPreseStudentiCheckBox() {
        return preseStudentiCheckBox;
    }

    /**
     * @brief Restituisce il campo di testo per la ricerca rapida e il filtraggio delle aule per nome.
     *
     * @return Il controllo {@link TextField} del filtro di ricerca.
     */
    public TextField getFiltroNomeField() {
        return filtroNomeField;
    }

    /**
     * @brief Restituisce il pulsante per confermare l'inserimento di una nuova aula.
     *
     * @return Il controllo {@link Button} di inserimento.
     */
    public Button getInserisciButton() {
        return inserisciButton;
    }

    /**
     * @brief Restituisce il pulsante per applicare le modifiche all'aula selezionata.
     *
     * @return Il controllo {@link Button} di modifica.
     */
    public Button getModificaButton() {
        return modificaButton;
    }

    /**
     * @brief Restituisce il pulsante per richiedere l'eliminazione dell'aula selezionata.
     *
     * @return Il controllo {@link Button} di cancellazione.
     */
    public Button getEliminaButton() {
        return eliminaButton;
    }

    /**
     * @brief Restituisce il pulsante per pulire e resettare tutti i campi del modulo di input.
     *
     * @return Il controllo {@link Button} di reset form.
     */
    public Button getPulisciButton() {
        return pulisciButton;
    }
}