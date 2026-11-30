package it.unisa.ingsoft.prenotazioni.view;

import it.unisa.ingsoft.prenotazioni.model.Docente;

import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;

/**
 * @brief Vista grafica JavaFX dedicata alla visualizzazione, ricerca e gestione
 *        dell'anagrafica dei docenti universitari.
 */
public class GestioneDocentiView {

    private BorderPane root;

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

    /**
     * @brief Costruisce e inizializza la vista grafica per la gestione dei docenti.
     */
    public GestioneDocentiView() {
    }

    /**
     * @brief Restituisce il nodo radice del layout grafico della vista.
     * @return Nodo Parent radice della schermata di gestione docenti.
     */
    public Parent getRoot() {
        return root;
    }

    private void creaInterfaccia() {
    }

    /**
     * @brief Restituisce la tabella che visualizza l'elenco dei docenti.
     * @return Componente TableView contenente i docenti.
     */
    public TableView<Docente> getTabellaDocenti() {
        return tabellaDocenti;
    }

    /**
     * @brief Restituisce il campo di testo per l'indirizzo email istituzionale del docente.
     * @return Componente TextField dell'email.
     */
    public TextField getEmailField() {
        return emailField;
    }

    /**
     * @brief Restituisce il campo di testo per il cognome del docente.
     * @return Componente TextField del cognome.
     */
    public TextField getCognomeField() {
        return cognomeField;
    }

    /**
     * @brief Restituisce il campo di testo per il nome del docente.
     * @return Componente TextField del nome.
     */
    public TextField getNomeField() {
        return nomeField;
    }

    /**
     * @brief Restituisce il campo di testo utilizzato per filtrare i docenti per nominativo.
     * @return Componente TextField per il filtro di ricerca.
     */
    public TextField getFiltroField() {
        return filtroField;
    }

    /**
     * @brief Restituisce il pulsante per confermare l'inserimento di un nuovo docente.
     * @return Componente Button di inserimento.
     */
    public Button getInserisciButton() {
        return inserisciButton;
    }

    /**
     * @brief Restituisce il pulsante per confermare la modifica del docente selezionato.
     * @return Componente Button di modifica.
     */
    public Button getModificaButton() {
        return modificaButton;
    }

    /**
     * @brief Restituisce il pulsante per eliminare il docente selezionato.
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
