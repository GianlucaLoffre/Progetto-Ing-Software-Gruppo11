/**
 * @file GestioneDocentiView.java
 * @brief Componente grafico (View) per la gestione dell'anagrafica dei docenti.
 *
 * Questa classe realizza la vista JavaFX preposta alla visualizzazione tabellare,
 * all'inserimento, alla modifica, all'eliminazione e al filtraggio per nominativo o e-mail dei docenti.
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
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

import java.util.List;

public class GestioneDocentiView {

    /** @brief Regole di stile CSS condivise per i pannelli riquadrati (card) della vista. */
    private static final String STYLE_CARD =
            "-fx-background-color: #ffffff; -fx-border-color: #cbd5e1; " +
                    "-fx-border-radius: 8; -fx-background-radius: 8;";

    /** @brief Regole di stile CSS condivise per i campi di input testuali. */
    private static final String STYLE_INPUT =
            "-fx-background-color: #f8fafc; -fx-border-color: #cbd5e1; " +
                    "-fx-border-radius: 5; -fx-background-radius: 5; -fx-padding: 5 8 5 8;";

    /** @brief Pannello radice del grafo di scena della vista Gestione Docenti. */
    private BorderPane root;

    /** @brief Tabella centrale per la visualizzazione dell'anagrafica dei docenti. */
    private TableView<Docente> tabellaDocenti;

    /** @brief Colonna della tabella relativa all'indirizzo email istituzionale del docente. */
    private TableColumn<Docente, String> colonnaEmail;

    /** @brief Colonna della tabella relativa al cognome del docente. */
    private TableColumn<Docente, String> colonnaCognome;

    /** @brief Colonna della tabella relativa al nome del docente. */
    private TableColumn<Docente, String> colonnaNome;

    /** @brief Campo di testo per l'indirizzo email istituzionale (chiave primaria univoca). */
    private TextField emailField;

    /** @brief Campo di testo per il cognome del docente. */
    private TextField cognomeField;

    /** @brief Campo di testo per il nome del docente. */
    private TextField nomeField;

    /** @brief Campo di testo per il filtraggio dinamico dei docenti per nominativo o email. */
    private TextField filtroField;

    /** @brief Pulsante per confermare l'inserimento di un nuovo docente. */
    private Button inserisciButton;

    /** @brief Pulsante per salvare le modifiche ai dati anagrafici del docente selezionato. */
    private Button modificaButton;

    /** @brief Pulsante per eliminare il docente selezionato dalla tabella. */
    private Button eliminaButton;

    /** @brief Pulsante per svuotare i campi del modulo e riabilitare l'inserimento. */
    private Button pulisciButton;

    /**
     * @brief Costruttore di default della vista GestioneDocentiView.
     *
     * Inizializza i componenti grafici delegando al metodo {@link #creaInterfaccia()}
     * la creazione e l'organizzazione del layout.
     */
    public GestioneDocentiView() {
        creaInterfaccia();
    }

    /**
     * @brief Restituisce il nodo radice (root) del grafo di scena della vista.
     *
     * @return Il componente {@link Parent} (nello specifico {@link BorderPane}) contenitore dell'interfaccia.
     */
    public Parent getRoot() {
        return root;
    }

    /**
     * @brief Costruisce la gerarchia visiva dei componenti dell'interfaccia utente.
     *
     * Organizza la schermata in due macro-aree verticali coerenti con il documento di progettazione:
     * l'area superiore dedicata al modulo anagrafico ("DATI DOCENTE") e ai pulsanti di comando,
     * e l'area inferiore dedicata alla ricerca rapida e alla tabella dei docenti.
     */
    private void creaInterfaccia() {
        root = new BorderPane();
        root.setPadding(new Insets(14));
        root.setStyle("-fx-background-color: #f1f5f9;");

        root.setTop(creaAreaSuperioreModulo());
        root.setCenter(creaAreaInferioreTabella());
    }

    /**
     * @brief Costruisce l'area superiore contenente il modulo anagrafico "DATI DOCENTE"
     *        e i pulsanti per le operazioni CRUD.
     *
     * @return Il contenitore {@link VBox} dell'area superiore.
     */
    private VBox creaAreaSuperioreModulo() {
        Label titoloSezione = new Label("DATI DOCENTE");
        titoloSezione.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        Label sottotitolo = new Label("Inserisci un nuovo docente oppure seleziona una riga dalla tabella per modificarne i dati");
        sottotitolo.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748b;");

        HBox headerCard = new HBox(10, titoloSezione, sottotitolo);
        headerCard.setAlignment(Pos.BASELINE_LEFT);

        GridPane grigliaDati = new GridPane();
        grigliaDati.setHgap(14);
        grigliaDati.setVgap(10);

        ColumnConstraints colLabel1 = new ColumnConstraints();
        colLabel1.setMinWidth(130);
        ColumnConstraints colInput1 = new ColumnConstraints();
        colInput1.setPrefWidth(240);
        colInput1.setHgrow(Priority.ALWAYS);

        ColumnConstraints colLabel2 = new ColumnConstraints();
        colLabel2.setMinWidth(75);
        ColumnConstraints colInput2 = new ColumnConstraints();
        colInput2.setPrefWidth(240);
        colInput2.setHgrow(Priority.ALWAYS);

        grigliaDati.getColumnConstraints().addAll(colLabel1, colInput1, colLabel2, colInput2);

        emailField = creaTextField("Es. mrossi@unisa.it");
        cognomeField = creaTextField("Es. Rossi");
        nomeField = creaTextField("Es. Mario");

        grigliaDati.add(creaEtichettaCampo("Email Istituzionale:"), 0, 0);
        grigliaDati.add(emailField, 1, 0, 3, 1);

        grigliaDati.add(creaEtichettaCampo("Cognome:"), 0, 1);
        grigliaDati.add(cognomeField, 1, 1);
        grigliaDati.add(creaEtichettaCampo("Nome:"), 2, 1);
        grigliaDati.add(nomeField, 3, 1);

        inserisciButton = creaPulsante("Inserisci Docente", "#2563eb", "#ffffff");
        modificaButton = creaPulsante("Modifica Docente", "#0d9488", "#ffffff");
        eliminaButton = creaPulsante("Elimina Docente", "#dc2626", "#ffffff");
        pulisciButton = creaPulsante("Pulisci Campi", "#e2e8f0", "#1e293b");

        Region spaziatorePulsanti = new Region();
        HBox.setHgrow(spaziatorePulsanti, Priority.ALWAYS);

        HBox barraPulsanti = new HBox(10,
                spaziatorePulsanti,
                inserisciButton,
                modificaButton,
                eliminaButton,
                pulisciButton
        );
        barraPulsanti.setAlignment(Pos.CENTER_RIGHT);

        VBox cardSuperiore = new VBox(10,
                headerCard,
                new Separator(),
                grigliaDati,
                new Separator(),
                barraPulsanti
        );
        cardSuperiore.setPadding(new Insets(12, 16, 12, 16));
        cardSuperiore.setStyle(STYLE_CARD);
        cardSuperiore.setEffect(creaOmbraCard());
        BorderPane.setMargin(cardSuperiore, new Insets(0, 0, 12, 0));

        return cardSuperiore;
    }

    /**
     * @brief Costruisce l'area inferiore dedicata alla barra di ricerca e alla tabella dei docenti.
     *
     * @return Il contenitore {@link VBox} dell'area inferiore.
     */
    private VBox creaAreaInferioreTabella() {
        Label titoloRegistro = new Label("ELENCO DOCENTI REGISTRATI");
        titoloRegistro.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        Region spaziatore = new Region();
        HBox.setHgrow(spaziatore, Priority.ALWAYS);

        Label labelFiltro = new Label("Cerca per Nominativo o Email:");
        labelFiltro.setStyle("-fx-font-weight: bold; -fx-text-fill: #334155;");

        filtroField = creaTextField("Digita cognome, nome o email...");
        filtroField.setPrefWidth(260);

        HBox barraRicerca = new HBox(10, titoloRegistro, spaziatore, labelFiltro, filtroField);
        barraRicerca.setAlignment(Pos.CENTER_LEFT);

        tabellaDocenti = new TableView<>();
        tabellaDocenti.setPlaceholder(new Label("Nessun docente presente in archivio."));
        tabellaDocenti.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tabellaDocenti.setFixedCellSize(34);
        tabellaDocenti.setStyle("-fx-border-color: #e2e8f0; -fx-border-radius: 5;");

        colonnaEmail = new TableColumn<>("Email Istituzionale");
        colonnaEmail.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getEmail()));
        colonnaEmail.setMinWidth(240);

        colonnaCognome = new TableColumn<>("Cognome");
        colonnaCognome.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getCognome()));
        colonnaCognome.setMinWidth(180);

        colonnaNome = new TableColumn<>("Nome");
        colonnaNome.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getNome()));
        colonnaNome.setMinWidth(180);

        tabellaDocenti.getColumns().addAll(List.of(colonnaEmail, colonnaCognome, colonnaNome));

        VBox cardInferiore = new VBox(10, barraRicerca, tabellaDocenti);
        VBox.setVgrow(tabellaDocenti, Priority.ALWAYS);
        cardInferiore.setPadding(new Insets(12, 16, 14, 16));
        cardInferiore.setStyle(STYLE_CARD);
        cardInferiore.setEffect(creaOmbraCard());

        return cardInferiore;
    }

    /**
     * @brief Crea un'etichetta formattata per i campi del modulo anagrafico.
     *
     * @param[in] testo Il testo dell'etichetta.
     * @return Il controllo {@link Label} configurato.
     */
    private Label creaEtichettaCampo(String testo) {
        Label label = new Label(testo);
        label.setStyle("-fx-font-weight: bold; -fx-text-fill: #334155; -fx-font-size: 12px;");
        return label;
    }

    /**
     * @brief Crea un campo di testo stilizzato con testo segnaposto.
     *
     * @param[in] prompt Il testo segnaposto mostrato quando il campo è vuoto.
     * @return Il controllo {@link TextField} configurato.
     */
    private TextField creaTextField(String prompt) {
        TextField field = new TextField();
        field.setPromptText(prompt);
        field.setStyle(STYLE_INPUT);
        return field;
    }

    /**
     * @brief Crea un pulsante stilizzato con colore di sfondo e colore del testo personalizzati.
     *
     * @param[in] testo Etichetta testuale del pulsante.
     * @param[in] bgColor Codice colore esadecimale dello sfondo.
     * @param[in] textColor Codice colore esadecimale del testo.
     * @return Il controllo {@link Button} configurato.
     */
    private Button creaPulsante(String testo, String bgColor, String textColor) {
        Button btn = new Button(testo);
        btn.setStyle("-fx-background-color: " + bgColor + "; -fx-text-fill: " + textColor + "; " +
                "-fx-font-weight: bold; -fx-font-size: 12px; -fx-padding: 7 16 7 16; " +
                "-fx-background-radius: 6; -fx-cursor: hand;");
        return btn;
    }

    /**
     * @brief Genera un effetto di ombreggiatura leggera per i pannelli card dell'interfaccia.
     *
     * @return L'istanza di {@link DropShadow} configurata.
     */
    private DropShadow creaOmbraCard() {
        DropShadow shadow = new DropShadow();
        shadow.setRadius(6);
        shadow.setOffsetY(2);
        shadow.setColor(Color.rgb(15, 23, 42, 0.06));
        return shadow;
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
     * @brief Restituisce il campo di testo dedicato al filtraggio dinamico per cognome, nome o email.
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