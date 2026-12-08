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
import it.unisa.ingsoft.prenotazioni.model.Dotazioni;
import it.unisa.ingsoft.prenotazioni.model.StatoAula;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.TableCell;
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

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class GestioneAuleView {

    /** @brief Regole di stile CSS condivise per i pannelli riquadrati (card) della vista. */
    private static final String STYLE_CARD =
            "-fx-background-color: #ffffff; -fx-border-color: #cbd5e1; " +
                    "-fx-border-radius: 8; -fx-background-radius: 8;";

    /** @brief Regole di stile CSS condivise per i campi di input testuali. */
    private static final String STYLE_INPUT =
            "-fx-background-color: #f8fafc; -fx-border-color: #cbd5e1; " +
                    "-fx-border-radius: 5; -fx-background-radius: 5; -fx-padding: 5 8 5 8;";

    /** @brief Pannello radice della vista Gestione Aule. */
    private BorderPane root;

    /** @brief Tabella centrale per la visualizzazione dell'elenco delle aule. */
    private TableView<Aula> tabellaAule;

    /** @brief Colonna della tabella relativa al codice identificativo dell'aula. */
    private TableColumn<Aula, String> colonnaCodice;

    /** @brief Colonna della tabella relativa alla denominazione dell'aula. */
    private TableColumn<Aula, String> colonnaNome;

    /** @brief Colonna della tabella relativa all'edificio di ubicazione. */
    private TableColumn<Aula, String> colonnaEdificio;

    /** @brief Colonna della tabella relativa al piano dell'edificio. */
    private TableColumn<Aula, Integer> colonnaPiano;

    /** @brief Colonna della tabella relativa alla capienza massima in posti a sedere. */
    private TableColumn<Aula, Integer> colonnaCapienza;

    /** @brief Colonna della tabella relativa allo stato operativo dell'aula. */
    private TableColumn<Aula, StatoAula> colonnaStato;

    /** @brief Colonna della tabella relativa al riepilogo delle dotazioni tecnologiche. */
    private TableColumn<Aula, String> colonnaDotazioni;

    /** @brief Campo di testo per il codice identificativo univoco dell'aula. */
    private TextField codiceField;

    /** @brief Campo di testo per il nome o denominazione dell'aula. */
    private TextField nomeField;

    /** @brief Campo di testo per l'edificio in cui si trova l'aula. */
    private TextField edificioField;

    /** @brief Campo di testo per il piano dell'edificio. */
    private TextField pianoField;

    /** @brief Campo di testo per la capienza massima di posti a sedere. */
    private TextField capienzaField;

    /** @brief Selettore a tendina per lo stato operativo dell'aula. */
    private ComboBox<StatoAula> statoComboBox;

    /** @brief Casella di spunta per la presenza del videoproiettore. */
    private CheckBox proiettoreCheckBox;

    /** @brief Casella di spunta per la presenza della Lavagna Interattiva Multimediale (LIM). */
    private CheckBox limCheckBox;

    /** @brief Casella di spunta per la presenza della postazione PC docente. */
    private CheckBox pcDocenteCheckBox;

    /** @brief Casella di spunta per la presenza dell'impianto audio. */
    private CheckBox impiantoAudioCheckBox;

    /** @brief Casella di spunta per la presenza delle prese elettriche per gli studenti. */
    private CheckBox preseStudentiCheckBox;

    /** @brief Campo di testo per il filtraggio rapido delle aule per nome o codice. */
    private TextField filtroNomeField;

    /** @brief Pulsante per confermare l'inserimento di una nuova aula. */
    private Button inserisciButton;

    /** @brief Pulsante per salvare le modifiche apportate all'aula selezionata. */
    private Button modificaButton;

    /** @brief Pulsante per eliminare l'aula selezionata dalla tabella. */
    private Button eliminaButton;

    /** @brief Pulsante per svuotare i campi del modulo e azzerare la selezione. */
    private Button pulisciButton;

    /**
     * @brief Costruttore di default della vista GestioneAuleView.
     *
     * Inizializza i componenti grafici richiamando la costruzione del layout
     * e impostando le relative proprietà visive.
     */
    public GestioneAuleView() {
        creaInterfaccia();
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
     * Organizza la schermata in due macro-aree verticali coerenti con il documento di progettazione:
     * l'area superiore dedicata al modulo anagrafico ("DATI AULA") e ai pulsanti di comando,
     * e l'area inferiore dedicata alla ricerca rapida e alla tabella delle aule.
     */
    private void creaInterfaccia() {
        root = new BorderPane();
        root.setPadding(new Insets(14));
        root.setStyle("-fx-background-color: #f1f5f9;");

        root.setTop(creaAreaSuperioreModulo());
        root.setCenter(creaAreaInferioreTabella());
    }

    /**
     * @brief Costruisce l'area superiore contenente il modulo anagrafico "DATI AULA",
     *        le dotazioni tecnologiche e i pulsanti CRUD.
     *
     * @return Il contenitore {@link VBox} dell'area superiore.
     */
    private VBox creaAreaSuperioreModulo() {
        Label titoloSezione = new Label("DATI AULA");
        titoloSezione.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        Label sottotitolo = new Label("Inserisci i dati di una nuova aula oppure seleziona una riga dalla tabella per modificarla");
        sottotitolo.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748b;");

        HBox headerCard = new HBox(10, titoloSezione, sottotitolo);
        headerCard.setAlignment(Pos.BASELINE_LEFT);

        GridPane grigliaDati = new GridPane();
        grigliaDati.setHgap(12);
        grigliaDati.setVgap(8);

        ColumnConstraints colLabel1 = new ColumnConstraints();
        colLabel1.setMinWidth(95);
        ColumnConstraints colInput1 = new ColumnConstraints();
        colInput1.setPrefWidth(175);
        colInput1.setHgrow(Priority.ALWAYS);

        ColumnConstraints colLabel2 = new ColumnConstraints();
        colLabel2.setMinWidth(105);
        ColumnConstraints colInput2 = new ColumnConstraints();
        colInput2.setPrefWidth(175);
        colInput2.setHgrow(Priority.ALWAYS);

        grigliaDati.getColumnConstraints().addAll(colLabel1, colInput1, colLabel2, colInput2);

        codiceField = creaTextField("Es. F1");
        nomeField = creaTextField("Es. Aula Magna");
        edificioField = creaTextField("Es. Edificio F");
        pianoField = creaTextField("Es. 1");
        capienzaField = creaTextField("Es. 250");

        statoComboBox = new ComboBox<>();
        statoComboBox.getItems().addAll(StatoAula.values());
        statoComboBox.setValue(StatoAula.DISPONIBILE);
        statoComboBox.setMaxWidth(Double.MAX_VALUE);
        statoComboBox.setStyle("-fx-background-color: #f8fafc; -fx-border-color: #cbd5e1; -fx-border-radius: 5; -fx-background-radius: 5;");

        grigliaDati.add(creaEtichettaCampo("Codice Aula:"), 0, 0);
        grigliaDati.add(codiceField, 1, 0);
        grigliaDati.add(creaEtichettaCampo("Nome Aula:"), 2, 0);
        grigliaDati.add(nomeField, 3, 0);

        grigliaDati.add(creaEtichettaCampo("Edificio:"), 0, 1);
        grigliaDati.add(edificioField, 1, 1);
        grigliaDati.add(creaEtichettaCampo("Piano:"), 2, 1);
        grigliaDati.add(pianoField, 3, 1);

        grigliaDati.add(creaEtichettaCampo("Capienza Posti:"), 0, 2);
        grigliaDati.add(capienzaField, 1, 2);
        grigliaDati.add(creaEtichettaCampo("Stato Operativo:"), 2, 2);
        grigliaDati.add(statoComboBox, 3, 2);

        HBox.setHgrow(grigliaDati, Priority.ALWAYS);

        Label titoloDotazioni = new Label("Dotazioni Tecnologiche:");
        titoloDotazioni.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #334155;");

        proiettoreCheckBox = new CheckBox("Videoproiettore");
        limCheckBox = new CheckBox("LIM");
        pcDocenteCheckBox = new CheckBox("PC Docente");
        impiantoAudioCheckBox = new CheckBox("Impianto Audio");
        preseStudentiCheckBox = new CheckBox("Prese Studenti");

        GridPane grigliaDotazioni = new GridPane();
        grigliaDotazioni.setHgap(14);
        grigliaDotazioni.setVgap(6);
        grigliaDotazioni.add(proiettoreCheckBox, 0, 0);
        grigliaDotazioni.add(limCheckBox, 1, 0);
        grigliaDotazioni.add(pcDocenteCheckBox, 0, 1);
        grigliaDotazioni.add(impiantoAudioCheckBox, 1, 1);
        grigliaDotazioni.add(preseStudentiCheckBox, 0, 2, 2, 1);

        VBox boxDotazioni = new VBox(6, titoloDotazioni, grigliaDotazioni);
        boxDotazioni.setPadding(new Insets(8, 12, 8, 12));
        boxDotazioni.setStyle("-fx-background-color: #f8fafc; -fx-border-color: #e2e8f0; -fx-border-radius: 6; -fx-background-radius: 6;");

        Separator separatoreVerticale = new Separator(Orientation.VERTICAL);

        HBox corpoForm = new HBox(16, grigliaDati, separatoreVerticale, boxDotazioni);
        corpoForm.setAlignment(Pos.CENTER_LEFT);

        inserisciButton = creaPulsante("Inserisci Aula", "#2563eb", "#ffffff");
        modificaButton = creaPulsante("Modifica Aula", "#0d9488", "#ffffff");
        eliminaButton = creaPulsante("Elimina Aula", "#dc2626", "#ffffff");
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
                corpoForm,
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
     * @brief Costruisce l'area inferiore dedicata al filtro di ricerca e alla tabella delle aule.
     *
     * @return Il contenitore {@link VBox} dell'area inferiore.
     */
    private VBox creaAreaInferioreTabella() {
        Label titoloRegistro = new Label("ELENCO AULE REGISTRATE");
        titoloRegistro.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        Region spaziatore = new Region();
        HBox.setHgrow(spaziatore, Priority.ALWAYS);

        Label labelFiltro = new Label("Cerca per Nome o Codice:");
        labelFiltro.setStyle("-fx-font-weight: bold; -fx-text-fill: #334155;");

        filtroNomeField = creaTextField("Digita nome o codice aula...");
        filtroNomeField.setPrefWidth(240);

        HBox barraRicerca = new HBox(10, titoloRegistro, spaziatore, labelFiltro, filtroNomeField);
        barraRicerca.setAlignment(Pos.CENTER_LEFT);

        tabellaAule = new TableView<>();
        tabellaAule.setPlaceholder(new Label("Nessuna aula presente in archivio."));
        tabellaAule.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tabellaAule.setFixedCellSize(34);
        tabellaAule.setStyle("-fx-border-color: #e2e8f0; -fx-border-radius: 5;");

        colonnaCodice = new TableColumn<>("Codice");
        colonnaCodice.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getCodiceIdentificativo()));
        colonnaCodice.setMinWidth(80);
        colonnaCodice.setMaxWidth(110);

        colonnaNome = new TableColumn<>("Nome");
        colonnaNome.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getNome()));
        colonnaNome.setMinWidth(130);

        colonnaEdificio = new TableColumn<>("Edificio");
        colonnaEdificio.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getEdificio()));
        colonnaEdificio.setMinWidth(100);

        colonnaPiano = new TableColumn<>("Piano");
        colonnaPiano.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().getPiano()));
        colonnaPiano.setMinWidth(60);
        colonnaPiano.setMaxWidth(75);
        colonnaPiano.setStyle("-fx-alignment: CENTER;");

        colonnaCapienza = new TableColumn<>("Posti");
        colonnaCapienza.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().getCapienza()));
        colonnaCapienza.setMinWidth(70);
        colonnaCapienza.setMaxWidth(85);
        colonnaCapienza.setStyle("-fx-alignment: CENTER;");

        colonnaStato = new TableColumn<>("Stato");
        colonnaStato.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().getStato()));
        colonnaStato.setMinWidth(145);
        colonnaStato.setMaxWidth(165);
        colonnaStato.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(StatoAula item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                } else {
                    Label badge = new Label(item.name());
                    if (item == StatoAula.DISPONIBILE) {
                        badge.setStyle("-fx-background-color: #dcfce7; -fx-text-fill: #15803d; " +
                                "-fx-font-weight: bold; -fx-font-size: 11px; -fx-padding: 3 8 3 8; -fx-background-radius: 10;");
                    } else {
                        badge.setStyle("-fx-background-color: #fef3c7; -fx-text-fill: #b45309; " +
                                "-fx-font-weight: bold; -fx-font-size: 11px; -fx-padding: 3 8 3 8; -fx-background-radius: 10;");
                    }
                    setGraphic(badge);
                    setAlignment(Pos.CENTER);
                }
            }
        });

        colonnaDotazioni = new TableColumn<>("Dotazioni");
        colonnaDotazioni.setCellValueFactory(cell -> new SimpleStringProperty(formattaDotazioni(cell.getValue().getDotazioni())));
        colonnaDotazioni.setMinWidth(180);

        tabellaAule.getColumns().addAll(
                List.of(colonnaCodice, colonnaNome, colonnaEdificio, colonnaPiano, colonnaCapienza, colonnaStato, colonnaDotazioni)
        );

        VBox cardInferiore = new VBox(10, barraRicerca, tabellaAule);
        VBox.setVgrow(tabellaAule, Priority.ALWAYS);
        cardInferiore.setPadding(new Insets(12, 16, 14, 16));
        cardInferiore.setStyle(STYLE_CARD);
        cardInferiore.setEffect(creaOmbraCard());

        return cardInferiore;
    }

    /**
     * @brief Crea un'etichetta formattata per i campi del modulo di inserimento.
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
     * @brief Formatta l'insieme delle dotazioni tecnologiche di un'aula in una stringa leggibile.
     *
     * @param[in] dotazioni L'insieme di {@link Dotazioni} possedute dall'aula.
     * @return Stringa con i nomi delle dotazioni separati da virgola, oppure "Nessuna" se l'insieme è vuoto.
     */
    private String formattaDotazioni(Set<Dotazioni> dotazioni) {
        if (dotazioni == null || dotazioni.isEmpty()) {
            return "Nessuna";
        }
        List<String> nomi = new ArrayList<>();
        if (dotazioni.contains(Dotazioni.PROIETTORE)) {
            nomi.add("Proiettore");
        }
        if (dotazioni.contains(Dotazioni.LAVAGNA_INTERATTIVA_MULTIMEDIALE)) {
            nomi.add("LIM");
        }
        if (dotazioni.contains(Dotazioni.PC_DOCENTE)) {
            nomi.add("PC Docente");
        }
        if (dotazioni.contains(Dotazioni.IMPIANTO_AUDIO)) {
            nomi.add("Audio");
        }
        if (dotazioni.contains(Dotazioni.PRESE_STUDENTI)) {
            nomi.add("Prese");
        }
        return String.join(", ", nomi);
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
     * @brief Restituisce il campo di testo per la ricerca rapida e il filtraggio delle aule per nome o codice.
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