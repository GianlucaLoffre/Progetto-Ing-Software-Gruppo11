/**
 * @file GestioneDocentiView.java
 * @brief Componente grafico (View) per la gestione dell'anagrafica dei docenti.
 *
 * Questa classe realizza la vista JavaFX preposta alla visualizzazione tabellare,
 * all'inserimento, alla modifica, all'eliminazione e al filtraggio per nominativo dei docenti.
 * In conformità al pattern architetturale MVC, la classe incapsula i componenti grafici
 * ed espone i relativi metodi getter pubblici verso {@link it.unisa.ingsoft.prenotazioni.controller.GestioneDocentiController},
 * consentendo la registrazione degli ascoltatori degli eventi e la sincronizzazione
 * dei dati senza introdurre accoppiamento con la logica di business.
 *
 * @author Gruppo 11
 * @version 1.0
 */
package it.unisa.ingsoft.prenotazioni.view;

import it.unisa.ingsoft.prenotazioni.model.Docente;

import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;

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
     * @brief Costruttore di default della vista GestioneDocentiView.
     *
     * Inizializza i componenti grafici delegando al metodo {@link #creaInterfaccia()}
     * la creazione e l'organizzazione del layout.
     */
    public GestioneDocentiView() {
    }

    /**
     * @brief Restituisce il nodo radice (root) del grafo di scena della vista.
     *
     * @return Il componente {@link Parent} (nello specifico {@link BorderPane}) contenente l'interfaccia.
     */
    public Parent getRoot() {
        return root;
    }

    /**
     * @brief Costruisce la gerarchia visiva dei componenti dell'interfaccia utente.
     *
     * Configura la tabella con le colonne per email, cognome e nome, il modulo laterale
     * di immissione dati e la sezione superiore per il filtraggio rapido dei docenti.
     */
    private void creaInterfaccia() {
    }

    /**
     * @brief Restituisce la tabella contenente l'elenco dei docenti.
     *
     * @return Il controllo {@link TableView} associato alle istanze di {@link Docente}.
     */
    public TableView<Docente> getTabellaDocenti() {
        return tabellaDocenti;
    }

    /**
     * @brief Restituisce il campo di testo per l'inserimento dell'indirizzo email istituzionale del docente.
     *
     * @return Il controllo {@link TextField} dell'email.
     */
    public TextField getEmailField() {
        return emailField;
    }

    /**
     * @brief Restituisce il campo di testo per l'inserimento del cognome del docente.
     *
     * @return Il controllo {@link TextField} del cognome.
     */
    public TextField getCognomeField() {
        return cognomeField;
    }

    /**
     * @brief Restituisce il campo di testo per l'inserimento del nome del docente.
     *
     * @return Il controllo {@link TextField} del nome.
     */
    public TextField getNomeField() {
        return nomeField;
    }

    /**
     * @brief Restituisce il campo di testo dedicato al filtraggio dinamico per cognome o nome.
     *
     * @return Il controllo {@link TextField} del filtro di ricerca.
     */
    public TextField getFiltroField() {
        return filtroField;
    }

    /**
     * @brief Restituisce il pulsante per confermare l'inserimento di un nuovo docente.
     *
     * @return Il controllo {@link Button} di inserimento.
     */
    public Button getInserisciButton() {
        return inserisciButton;
    }

    /**
     * @brief Restituisce il pulsante per confermare la modifica dei dati del docente selezionato.
     *
     * @return Il controllo {@link Button} di modifica.
     */
    public Button getModificaButton() {
        return modificaButton;
    }

    /**
     * @brief Restituisce il pulsante per eliminare il docente selezionato.
     *
     * @return Il controllo {@link Button} di cancellazione.
     */
    public Button getEliminaButton() {
        return eliminaButton;
    }

    /**
     * @brief Restituisce il pulsante per pulire e reimpostare i campi del modulo di input.
     *
     * @return Il controllo {@link Button} di reset.
     */
    public Button getPulisciButton() {
        return pulisciButton;
    }
}