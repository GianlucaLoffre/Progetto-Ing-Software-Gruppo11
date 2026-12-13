/**
 * @file GestioneDocentiView.java
 * @brief Componente grafico (View) per la gestione dell'anagrafica dei docenti.
 *
 * Questa classe realizza la vista JavaFX preposta alla visualizzazione tabellare,
 * all'inserimento, alla modifica, all'eliminazione e al filtraggio dei docenti.
 * Espone metodi di facciata e getter pubblici verso {@link it.unisa.ingsoft.prenotazioni.controller.GestioneDocentiController},
 * mantenendo la vista disaccoppiata dalla logica di business.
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
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;

import java.util.List;

public class GestioneDocentiView {

    private static final String STYLE_CARD =
            "-fx-background-color: #ffffff; -fx-border-color: #cbd5e1; " +
                    "-fx-border-radius: 8; -fx-background-radius: 8;";

    private static final String STYLE_INPUT =
            "-fx-background-color: #f8fafc; -fx-border-color: #cbd5e1; " +
                    "-fx-border-radius: 5; -fx-background-radius: 5; -fx-padding: 5 8 5 8;";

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
     * Inizializza e dispone tutti i componenti grafici JavaFX della schermata docenti.
     */
    public GestioneDocentiView() {
        creaInterfaccia();
    }
    /**
     * @brief Restituisce il nodo radice del layout grafico della vista.
     * @return Il contenitore {@link Parent} radice della schermata.
     */
    public Parent getRoot() {
        return root;
    }

    private void creaInterfaccia() {
        root = new BorderPane();
        root.setPadding(new Insets(14));
        root.setStyle("-fx-background-color: #f1f5f9;");

        root.setTop(creaAreaSuperioreModulo());
        root.setCenter(creaAreaInferioreTabella());
    }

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

    private VBox creaAreaInferioreTabella() {
        Label titoloRegistro = new Label("ELENCO DOCENTI REGISTRATI");
        titoloRegistro.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        Region spaziatore = new Region();
        HBox.setHgrow(spaziatore, Priority.ALWAYS);

        Label labelFiltro = new Label("Cerca per Nominativo o e-mail:");
        labelFiltro.setStyle("-fx-font-weight: bold; -fx-text-fill: #334155;");

        filtroField = creaTextField("Digita cognome, nome o e-mail...");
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

    private Label creaEtichettaCampo(String testo) {
        Label label = new Label(testo);
        label.setStyle("-fx-font-weight: bold; -fx-text-fill: #334155; -fx-font-size: 12px;");
        return label;
    }

    private TextField creaTextField(String prompt) {
        TextField field = new TextField();
        field.setPromptText(prompt);
        field.setStyle(STYLE_INPUT);
        return field;
    }

    private Button creaPulsante(String testo, String bgColor, String textColor) {
        Button btn = new Button(testo);
        btn.setStyle("-fx-background-color: " + bgColor + "; -fx-text-fill: " + textColor + "; " +
                "-fx-font-weight: bold; -fx-font-size: 12px; -fx-padding: 7 16 7 16; " +
                "-fx-background-radius: 6; -fx-cursor: hand;");
        return btn;
    }

    private DropShadow creaOmbraCard() {
        DropShadow shadow = new DropShadow();
        shadow.setRadius(6);
        shadow.setOffsetY(2);
        shadow.setColor(Color.rgb(15, 23, 42, 0.06));
        return shadow;
    }

    // --- Metodi di utilità per il controller ---

    // --- Metodi di facciata per ridurre l'accoppiamento verso i widget interni ---

    /**
     * @brief Restituisce il docente attualmente selezionato nella tabella.
     * @return L'istanza di {@link Docente} selezionata, oppure null se nessuna riga è selezionata.
     */
    public Docente getDocenteSelezionato() {
        return tabellaDocenti != null ? tabellaDocenti.getSelectionModel().getSelectedItem() : null;
    }

    /**
     * @brief Aggiorna l'elenco dei docenti visualizzati nella tabella.
     * @param[in] docenti Lista aggiornata di {@link Docente} da mostrare a video.
     */
    public void aggiornaTabellaDocenti(List<Docente> docenti) {
        if (tabellaDocenti == null) {
            return;
        }
        tabellaDocenti.getItems().clear();
        if (docenti != null) {
            tabellaDocenti.getItems().addAll(docenti);
        }
        tabellaDocenti.getSelectionModel().clearSelection();
    }

    /**
     * @brief Azzera la selezione corrente nella tabella dei docenti.
     */
    public void deselezionaTabella() {
        if (tabellaDocenti != null) {
            tabellaDocenti.getSelectionModel().clearSelection();
        }
    }

    /**
     * @brief Popola i campi del form con i dati del docente selezionato, bloccando la modifica dell'email.
     * @param[in] docente L'istanza di {@link Docente} da caricare nel modulo.
     */
    public void popolaForm(Docente docente) {
        if (docente == null) {
            pulisciForm();
            return;
        }
        emailField.setText(docente.getEmail());
        emailField.setEditable(false);
        emailField.setDisable(true);

        cognomeField.setText(docente.getCognome());
        nomeField.setText(docente.getNome());
    }

    /**
     * @brief Svuota tutti i campi di input del form e riabilita il campo email.
     */
    public void pulisciForm() {
        emailField.clear();
        emailField.setEditable(true);
        emailField.setDisable(false);

        cognomeField.clear();
        nomeField.clear();
    }

    // --- Getter dei componenti grafici ---

    /** @brief Restituisce la tabella dell'elenco docenti. @return Controllo {@link TableView}. */
    public TableView<Docente> getTabellaDocenti() {
        return tabellaDocenti;
    }

    /** @brief Restituisce il campo di testo per l'email istituzionale. @return Controllo {@link TextField}. */
    public TextField getEmailField() {
        return emailField;
    }

    /** @brief Restituisce il campo di testo per il cognome del docente. @return Controllo {@link TextField}. */
    public TextField getCognomeField() {
        return cognomeField;
    }

    /** @brief Restituisce il campo di testo per il nome del docente. @return Controllo {@link TextField}. */
    public TextField getNomeField() {
        return nomeField;
    }

    /** @brief Restituisce il campo di testo per il filtro di ricerca. @return Controllo {@link TextField}. */
    public TextField getFiltroField() {
        return filtroField;
    }

    /** @brief Restituisce il pulsante di inserimento docente. @return Controllo {@link Button}. */
    public Button getInserisciButton() {
        return inserisciButton;
    }

    /** @brief Restituisce il pulsante di modifica docente. @return Controllo {@link Button}. */
    public Button getModificaButton() {
        return modificaButton;
    }

    /** @brief Restituisce il pulsante di eliminazione docente. @return Controllo {@link Button}. */
    public Button getEliminaButton() {
        return eliminaButton;
    }

    /** @brief Restituisce il pulsante di pulizia dei campi del form. @return Controllo {@link Button}. */
    public Button getPulisciButton() {
        return pulisciButton;
    }
}