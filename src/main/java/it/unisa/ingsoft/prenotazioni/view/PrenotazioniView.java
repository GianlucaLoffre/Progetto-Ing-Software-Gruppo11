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
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Separator;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * @brief Vista grafica (livello Boundary/View) dedicata alla gestione delle prenotazioni dipartimentali.
 *
 * Costruisce ed espone i controlli JavaFX per la ricerca delle aule disponibili,
 * l'inserimento di prenotazioni singole o ricorrenti, la consultazione tramite filtri,
 * l'eliminazione e l'esportazione dell'orario settimanale. Non contiene logica applicativa,
 * delegando la gestione degli eventi al rispettivo controller.
 */
public class PrenotazioniView {

    /** @brief Regole di stile CSS condivise per i pannelli riquadrati (card) della vista. */
    private static final String STYLE_CARD =
            "-fx-background-color: #ffffff; -fx-border-color: #cbd5e1; " +
                    "-fx-border-radius: 8; -fx-background-radius: 8;";

    /** @brief Regole di stile CSS condivise per i campi di input testuali. */
    private static final String STYLE_INPUT =
            "-fx-background-color: #f8fafc; -fx-border-color: #cbd5e1; " +
                    "-fx-border-radius: 5; -fx-background-radius: 5; -fx-padding: 4 8 4 8;";

    /** @brief Regole di stile CSS condivise per i menu a tendina e i selettori di data. */
    private static final String STYLE_CONTROL =
            "-fx-background-color: #f8fafc; -fx-border-color: #cbd5e1; " +
                    "-fx-border-radius: 5; -fx-background-radius: 5;";

    /** @brief Formattatore standard italiano per la visualizzazione delle date in tabella. */
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    /** @brief Pannello radice del grafo di scena della vista Prenotazioni. */
    private BorderPane root;

    /** @brief Tabella centrale contenente il registro delle prenotazioni attive. */
    private TableView<Prenotazione> tabellaPrenotazioni;

    /** @brief Colonna della tabella relativa alla data dell'evento prenotato. */
    private TableColumn<Prenotazione, LocalDate> colonnaData;

    /** @brief Colonna della tabella relativa all'orario di inizio dell'attività. */
    private TableColumn<Prenotazione, LocalTime> colonnaOraInizio;

    /** @brief Colonna della tabella relativa all'orario di conclusione dell'attività. */
    private TableColumn<Prenotazione, LocalTime> colonnaOraFine;

    /** @brief Colonna della tabella relativa all'aula assegnata alla prenotazione. */
    private TableColumn<Prenotazione, String> colonnaAula;

    /** @brief Colonna della tabella relativa al docente responsabile dell'attività. */
    private TableColumn<Prenotazione, String> colonnaDocente;

    /** @brief Colonna della tabella relativa alla tipologia dell'attività didattica. */
    private TableColumn<Prenotazione, TipologiaAttivita> colonnaTipologia;

    /** @brief Colonna della tabella relativa al titolo o descrizione dell'evento. */
    private TableColumn<Prenotazione, String> colonnaTitolo;

    /** @brief Colonna della tabella relativa al numero stimato di partecipanti. */
    private TableColumn<Prenotazione, Integer> colonnaPartecipanti;

    /** @brief Colonna della tabella relativa all'identificativo dell'eventuale serie ricorrente. */
    private TableColumn<Prenotazione, String> colonnaSerie;

    /** @brief Selettore a tendina dell'aula disponibile da assegnare alla prenotazione. */
    private ComboBox<Aula> aulaComboBox;

    /** @brief Selettore della data per la ricerca disponibilità e l'inserimento. */
    private DatePicker dataRicercaPicker;

    /** @brief Selettore a tendina dell'orario di inizio (fascia 08:30 - 18:00 a passi di 30 minuti). */
    private ComboBox<LocalTime> oraInizioRicercaComboBox;

    /** @brief Selettore a tendina dell'orario di fine (fascia 09:00 - 18:30 a passi di 30 minuti). */
    private ComboBox<LocalTime> oraFineRicercaComboBox;

    /** @brief Campo di testo per indicare la capienza minima richiesta durante la ricerca aule. */
    private TextField capienzaMinimaRicercaField;

    /** @brief Pulsante per avviare la ricerca delle aule libere nella fascia oraria indicata. */
    private Button cercaAuleButton;

    /** @brief Campo di testo per il titolo dell'evento o dell'insegnamento. */
    private TextField titoloField;

    /** @brief Selettore a tendina per la tipologia dell'attività (Lezione, Esame, Seminario, Altro). */
    private ComboBox<TipologiaAttivita> tipologiaComboBox;

    /** @brief Selettore a tendina del docente richiedente la prenotazione. */
    private ComboBox<Docente> docenteComboBox;

    /** @brief Campo di testo opzionale per il numero di partecipanti attesi. */
    private TextField partecipantiField;

    /** @brief Pulsante di opzione per prenotazione singola (non ricorrente). */
    private RadioButton singolaRadioButton;

    /** @brief Pulsante di opzione per prenotazione ricorrente a cadenza settimanale. */
    private RadioButton ricorrenteRadioButton;

    /** @brief Gruppo logico per rendere mutualmente esclusiva la scelta tra singola e ricorrente. */
    private ToggleGroup tipoPrenotazioneGroup;

    /** @brief Selettore della data di termine per le serie di prenotazioni ricorrenti. */
    private DatePicker dataFineSeriePicker;

    /** @brief Pulsante primario per confermare e registrare la nuova prenotazione. */
    private Button inserisciPrenotazioneButton;

    /** @brief Pulsante per eliminare la prenotazione (o serie) selezionata nella tabella. */
    private Button eliminaPrenotazioneButton;

    /** @brief Selettore a tendina dell'aula di cui esportare l'orario settimanale. */
    private ComboBox<Aula> esportaAulaComboBox;

    /** @brief Selettore della data di riferimento per individuare la settimana da esportare. */
    private DatePicker esportaSettimanaPicker;

    /** @brief Pulsante per esportare su file di testo (.txt) il prospetto orario settimanale. */
    private Button esportaOrarioButton;

    /** @brief Selettore di data per il filtraggio rapido del registro prenotazioni. */
    private DatePicker filtroDataPicker;

    /** @brief Selettore di aula per il filtraggio rapido del registro prenotazioni. */
    private ComboBox<Aula> filtroAulaComboBox;

    /** @brief Selettore di docente per il filtraggio rapido del registro prenotazioni. */
    private ComboBox<Docente> filtroDocenteComboBox;

    /** @brief Pulsante per azzerare tutti i filtri applicati al registro prenotazioni. */
    private Button resetFiltriButton;

    /**
     * @brief Costruisce e inizializza l'interfaccia grafica della sezione prenotazioni.
     *
     * @post Tutti i componenti grafici JavaFX e il layout radice risultano istanziati e pronti per il binding con il controller.
     */
    public PrenotazioniView() {
        creaInterfaccia();
    }

    /**
     * @brief Restituisce il nodo radice del layout grafico della vista.
     *
     * @return Nodo Parent radice da inserire nella scena principale dell'applicazione.
     */
    public Parent getRoot() {
        return root;
    }

    /**
     * @brief Costruisce e organizza le tre macro-sezioni verticali della schermata prenotazioni.
     */
    private void creaInterfaccia() {
        root = new BorderPane();
        root.setPadding(new Insets(12));
        root.setStyle("-fx-background-color: #f1f5f9;");

        root.setTop(creaSezioneNuovaPrenotazione());
        root.setCenter(creaSezioneRegistroEFiltri());
        root.setBottom(creaSezioneAzioniEdEsportazione());
    }

    /**
     * @brief Costruisce la card superiore "NUOVA PRENOTAZIONE" per la ricerca disponibilità
     *        e l'inserimento di prenotazioni singole o ricorrenti.
     *
     * @return Il contenitore {@link VBox} della sezione superiore.
     */
    private VBox creaSezioneNuovaPrenotazione() {
        Label titoloSezione = new Label("NUOVA PRENOTAZIONE");
        titoloSezione.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        Label sottotitolo = new Label("1. Cerca le aule libere per fascia oraria   2. Completa i dettagli dell'attività e conferma");
        sottotitolo.setStyle("-fx-font-size: 11px; -fx-text-fill: #64748b;");

        HBox headerCard = new HBox(10, titoloSezione, sottotitolo);
        headerCard.setAlignment(Pos.BASELINE_LEFT);

        // Riga 1: Ricerca disponibilità aule
        dataRicercaPicker = new DatePicker();
        dataRicercaPicker.setPromptText("gg/mm/aaaa");
        dataRicercaPicker.setPrefWidth(130);
        dataRicercaPicker.setStyle(STYLE_CONTROL);

        oraInizioRicercaComboBox = new ComboBox<>();
        oraInizioRicercaComboBox.setPromptText("Inizio");
        oraInizioRicercaComboBox.setPrefWidth(95);
        oraInizioRicercaComboBox.setStyle(STYLE_CONTROL);

        oraFineRicercaComboBox = new ComboBox<>();
        oraFineRicercaComboBox.setPromptText("Fine");
        oraFineRicercaComboBox.setPrefWidth(95);
        oraFineRicercaComboBox.setStyle(STYLE_CONTROL);

        popolaFasceOrarie();

        capienzaMinimaRicercaField = creaTextField("Es. 50");
        capienzaMinimaRicercaField.setPrefWidth(75);

        cercaAuleButton = creaPulsante("Cerca Aule Libere", "#0284c7", "#ffffff");

        Region spaziatoreRiga1 = new Region();
        HBox.setHgrow(spaziatoreRiga1, Priority.ALWAYS);

        HBox rigaRicerca = new HBox(8,
                creaEtichettaCampo("Data:"), dataRicercaPicker,
                creaEtichettaCampo("Dalle:"), oraInizioRicercaComboBox,
                creaEtichettaCampo("Alle:"), oraFineRicercaComboBox,
                creaEtichettaCampo("Posti min:"), capienzaMinimaRicercaField,
                spaziatoreRiga1,
                cercaAuleButton
        );
        rigaRicerca.setAlignment(Pos.CENTER_LEFT);

        // Riga 2: Assegnazione Aula, Docente e Tipologia
        aulaComboBox = new ComboBox<>();
        aulaComboBox.setPromptText("Seleziona aula disponibile...");
        aulaComboBox.setPrefWidth(250);
        aulaComboBox.setStyle(STYLE_CONTROL);
        configuraFormatoAula(aulaComboBox);

        docenteComboBox = new ComboBox<>();
        docenteComboBox.setPromptText("Seleziona docente...");
        docenteComboBox.setPrefWidth(250);
        docenteComboBox.setStyle(STYLE_CONTROL);
        configuraFormatoDocente(docenteComboBox);

        tipologiaComboBox = new ComboBox<>();
        tipologiaComboBox.getItems().addAll(TipologiaAttivita.values());
        tipologiaComboBox.setValue(TipologiaAttivita.LEZIONE);
        tipologiaComboBox.setPrefWidth(135);
        tipologiaComboBox.setStyle(STYLE_CONTROL);

        HBox.setHgrow(aulaComboBox, Priority.ALWAYS);
        HBox.setHgrow(docenteComboBox, Priority.ALWAYS);

        HBox rigaRisorse = new HBox(8,
                creaEtichettaCampo("Aula Assegnata:"), aulaComboBox,
                creaEtichettaCampo("Docente:"), docenteComboBox,
                creaEtichettaCampo("Tipologia:"), tipologiaComboBox
        );
        rigaRisorse.setAlignment(Pos.CENTER_LEFT);

        // Riga 3: Titolo, Partecipanti, Modalità ricorrenza e Conferma
        titoloField = creaTextField("Es. Lezione Ingegneria del Software");
        titoloField.setPrefWidth(210);
        HBox.setHgrow(titoloField, Priority.ALWAYS);

        partecipantiField = creaTextField("Opz.");
        partecipantiField.setPrefWidth(65);

        tipoPrenotazioneGroup = new ToggleGroup();
        singolaRadioButton = new RadioButton("Singola");
        singolaRadioButton.setToggleGroup(tipoPrenotazioneGroup);
        singolaRadioButton.setSelected(true);

        ricorrenteRadioButton = new RadioButton("Ricorrente settimanale");
        ricorrenteRadioButton.setToggleGroup(tipoPrenotazioneGroup);

        dataFineSeriePicker = new DatePicker();
        dataFineSeriePicker.setPromptText("Fine serie");
        dataFineSeriePicker.setPrefWidth(125);
        dataFineSeriePicker.setDisable(true);
        dataFineSeriePicker.setStyle(STYLE_CONTROL);

        inserisciPrenotazioneButton = creaPulsante("Conferma Prenotazione", "#2563eb", "#ffffff");

        HBox rigaDettagli = new HBox(8,
                creaEtichettaCampo("Titolo Evento:"), titoloField,
                creaEtichettaCampo("Partecipanti:"), partecipantiField,
                creaEtichettaCampo("Modalità:"), singolaRadioButton, ricorrenteRadioButton,
                creaEtichettaCampo("Fino al:"), dataFineSeriePicker,
                inserisciPrenotazioneButton
        );
        rigaDettagli.setAlignment(Pos.CENTER_LEFT);

        VBox cardSuperiore = new VBox(8,
                headerCard,
                new Separator(),
                rigaRicerca,
                rigaRisorse,
                rigaDettagli
        );
        cardSuperiore.setPadding(new Insets(10, 14, 10, 14));
        cardSuperiore.setStyle(STYLE_CARD);
        cardSuperiore.setEffect(creaOmbraCard());
        BorderPane.setMargin(cardSuperiore, new Insets(0, 0, 10, 0));

        return cardSuperiore;
    }

    /**
     * @brief Popola i menu a tendina degli orari di inizio e fine con intervalli di 30 minuti.
     *
     * Inserisce gli orari di inizio nella fascia 08:30 - 18:00 e gli orari di fine
     * nella fascia 09:00 - 18:30, procedendo a passi di 30 minuti.
     */
    private void popolaFasceOrarie() {
        LocalTime corrente = LocalTime.of(8, 30);
        LocalTime fineGiornata = LocalTime.of(18, 30);
        while (corrente.isBefore(fineGiornata)) {
            oraInizioRicercaComboBox.getItems().add(corrente);
            LocalTime successivo = corrente.plusMinutes(30);
            oraFineRicercaComboBox.getItems().add(successivo);
            corrente = successivo;
        }
    }

    /**
     * @brief Costruisce la card centrale contenente la barra "FILTRI REGISTRO"
     *        e la tabella delle prenotazioni registrate.
     *
     * @return Il contenitore {@link VBox} della sezione centrale.
     */
    private VBox creaSezioneRegistroEFiltri() {
        Label titoloFiltri = new Label("FILTRI REGISTRO");
        titoloFiltri.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        filtroDataPicker = new DatePicker();
        filtroDataPicker.setPromptText("Tutte le date");
        filtroDataPicker.setPrefWidth(130);
        filtroDataPicker.setStyle(STYLE_CONTROL);

        filtroAulaComboBox = new ComboBox<>();
        filtroAulaComboBox.setPromptText("Tutte le aule");
        filtroAulaComboBox.setPrefWidth(185);
        filtroAulaComboBox.setStyle(STYLE_CONTROL);
        configuraFormatoAula(filtroAulaComboBox);

        filtroDocenteComboBox = new ComboBox<>();
        filtroDocenteComboBox.setPromptText("Tutti i docenti");
        filtroDocenteComboBox.setPrefWidth(195);
        filtroDocenteComboBox.setStyle(STYLE_CONTROL);
        configuraFormatoDocente(filtroDocenteComboBox);

        resetFiltriButton = creaPulsante("Reset Filtri", "#e2e8f0", "#1e293b");

        Region spaziatore = new Region();
        HBox.setHgrow(spaziatore, Priority.ALWAYS);

        HBox barraFiltri = new HBox(8,
                titoloFiltri,
                spaziatore,
                creaEtichettaCampo("Data:"), filtroDataPicker,
                creaEtichettaCampo("Aula:"), filtroAulaComboBox,
                creaEtichettaCampo("Docente:"), filtroDocenteComboBox,
                resetFiltriButton
        );
        barraFiltri.setAlignment(Pos.CENTER_LEFT);

        tabellaPrenotazioni = new TableView<>();
        tabellaPrenotazioni.setPlaceholder(new Label("Nessuna prenotazione trovata."));
        tabellaPrenotazioni.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tabellaPrenotazioni.setFixedCellSize(32);
        tabellaPrenotazioni.setStyle("-fx-border-color: #e2e8f0; -fx-border-radius: 5;");

        colonnaData = new TableColumn<>("Data");
        colonnaData.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().getData()));
        colonnaData.setMinWidth(90);
        colonnaData.setMaxWidth(100);
        colonnaData.setStyle("-fx-alignment: CENTER;");
        colonnaData.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.format(FORMATO_DATA));
            }
        });

        colonnaOraInizio = new TableColumn<>("Inizio");
        colonnaOraInizio.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().getOraInizio()));
        colonnaOraInizio.setMinWidth(60);
        colonnaOraInizio.setMaxWidth(70);
        colonnaOraInizio.setStyle("-fx-alignment: CENTER;");

        colonnaOraFine = new TableColumn<>("Fine");
        colonnaOraFine.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().getOraFine()));
        colonnaOraFine.setMinWidth(60);
        colonnaOraFine.setMaxWidth(70);
        colonnaOraFine.setStyle("-fx-alignment: CENTER;");

        colonnaAula = new TableColumn<>("Aula");
        colonnaAula.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getAula() != null ? cell.getValue().getAula().getCodiceIdentificativo() : "-"
        ));
        colonnaAula.setMinWidth(65);
        colonnaAula.setMaxWidth(85);
        colonnaAula.setStyle("-fx-alignment: CENTER;");

        colonnaDocente = new TableColumn<>("Docente");
        colonnaDocente.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getDocente() != null ? cell.getValue().getDocente().getNominativoCompleto() : "-"
        ));
        colonnaDocente.setMinWidth(135);

        colonnaTitolo = new TableColumn<>("Titolo");
        colonnaTitolo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getTitolo()));
        colonnaTitolo.setMinWidth(175);

        colonnaTipologia = new TableColumn<>("Tipologia");
        colonnaTipologia.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().getTipologia()));
        colonnaTipologia.setMinWidth(90);
        colonnaTipologia.setMaxWidth(105);
        colonnaTipologia.setStyle("-fx-alignment: CENTER;");

        colonnaPartecipanti = new TableColumn<>("Partecipanti");
        colonnaPartecipanti.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().getPartecipantiAttesi()));
        colonnaPartecipanti.setMinWidth(80);
        colonnaPartecipanti.setMaxWidth(95);
        colonnaPartecipanti.setStyle("-fx-alignment: CENTER;");
        colonnaPartecipanti.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setText(null);
                } else if (item == null || item <= 0) {
                    setText("-");
                } else {
                    setText(String.valueOf(item));
                }
            }
        });

        colonnaSerie = new TableColumn<>("Serie");
        colonnaSerie.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().isRicorrente() ? cell.getValue().getIdSerie() : "-"
        ));
        colonnaSerie.setMinWidth(100);
        colonnaSerie.setMaxWidth(125);
        colonnaSerie.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                } else if ("-".equals(item)) {
                    setGraphic(null);
                    setText("-");
                    setAlignment(Pos.CENTER);
                } else {
                    Label badge = new Label(item);
                    badge.setStyle("-fx-background-color: #e0f2fe; -fx-text-fill: #0369a1; " +
                            "-fx-font-weight: bold; -fx-font-size: 10px; -fx-padding: 2 7 2 7; -fx-background-radius: 10;");
                    setGraphic(badge);
                    setText(null);
                    setAlignment(Pos.CENTER);
                }
            }
        });

        tabellaPrenotazioni.getColumns().addAll(
                List.of(colonnaData, colonnaOraInizio, colonnaOraFine, colonnaAula,
                        colonnaDocente, colonnaTitolo, colonnaTipologia, colonnaPartecipanti, colonnaSerie)
        );

        VBox cardCentrale = new VBox(8, barraFiltri, tabellaPrenotazioni);
        VBox.setVgrow(tabellaPrenotazioni, Priority.ALWAYS);
        cardCentrale.setPadding(new Insets(10, 14, 10, 14));
        cardCentrale.setStyle(STYLE_CARD);
        cardCentrale.setEffect(creaOmbraCard());

        return cardCentrale;
    }

    /**
     * @brief Costruisce la barra inferiore dedicata alla cancellazione della prenotazione selezionata
     *        e ai controlli per l'esportazione del prospetto orario settimanale.
     *
     * @return Il contenitore {@link HBox} della sezione inferiore.
     */
    private HBox creaSezioneAzioniEdEsportazione() {
        eliminaPrenotazioneButton = creaPulsante("Elimina Prenotazione Selezionata", "#dc2626", "#ffffff");

        Region spaziatore = new Region();
        HBox.setHgrow(spaziatore, Priority.ALWAYS);

        esportaAulaComboBox = new ComboBox<>();
        esportaAulaComboBox.setPromptText("Seleziona aula...");
        esportaAulaComboBox.setPrefWidth(190);
        esportaAulaComboBox.setStyle(STYLE_CONTROL);
        configuraFormatoAula(esportaAulaComboBox);

        esportaSettimanaPicker = new DatePicker();
        esportaSettimanaPicker.setPromptText("gg/mm/aaaa");
        esportaSettimanaPicker.setPrefWidth(130);
        esportaSettimanaPicker.setStyle(STYLE_CONTROL);

        esportaOrarioButton = creaPulsante("Esporta Orario Settimanale (.txt)", "#0d9488", "#ffffff");

        HBox barraInferiore = new HBox(8,
                eliminaPrenotazioneButton,
                spaziatore,
                creaEtichettaCampo("Esporta Aula:"), esportaAulaComboBox,
                creaEtichettaCampo("Settimana:"), esportaSettimanaPicker,
                esportaOrarioButton
        );
        barraInferiore.setAlignment(Pos.CENTER_LEFT);
        barraInferiore.setPadding(new Insets(9, 14, 9, 14));
        barraInferiore.setStyle(STYLE_CARD);
        barraInferiore.setEffect(creaOmbraCard());
        BorderPane.setMargin(barraInferiore, new Insets(10, 0, 0, 0));

        return barraInferiore;
    }

    /**
     * @brief Configura la visualizzazione testuale degli oggetti {@link Aula} all'interno di un {@link ComboBox}.
     *
     * @param[in] comboBox Il menu a tendina da formattare.
     */
    private void configuraFormatoAula(ComboBox<Aula> comboBox) {
        comboBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(Aula aula) {
                if (aula == null) {
                    return "";
                }
                return aula.getCodiceIdentificativo() + " (" + aula.getNome() + " - " + aula.getCapienza() + " posti)";
            }

            @Override
            public Aula fromString(String string) {
                return null;
            }
        });
    }

    /**
     * @brief Configura la visualizzazione testuale degli oggetti {@link Docente} all'interno di un {@link ComboBox}.
     *
     * @param[in] comboBox Il menu a tendina da formattare.
     */
    private void configuraFormatoDocente(ComboBox<Docente> comboBox) {
        comboBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(Docente docente) {
                if (docente == null) {
                    return "";
                }
                return docente.getNominativoCompleto() + " (" + docente.getEmail() + ")";
            }

            @Override
            public Docente fromString(String string) {
                return null;
            }
        });
    }

    /**
     * @brief Crea un'etichetta formattata per i campi della vista.
     *
     * @param[in] testo Il testo dell'etichetta.
     * @return Il controllo {@link Label} configurato.
     */
    private Label creaEtichettaCampo(String testo) {
        Label label = new Label(testo);
        label.setStyle("-fx-font-weight: bold; -fx-text-fill: #334155; -fx-font-size: 11px;");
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
                "-fx-font-weight: bold; -fx-font-size: 11px; -fx-padding: 6 13 6 13; " +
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
     * @brief Restituisce la tabella contenente l'elenco delle prenotazioni registrate.
     *
     * @return Controllo TableView associato agli oggetti Prenotazione.
     */
    public TableView<Prenotazione> getTabellaPrenotazioni() {
        return tabellaPrenotazioni;
    }

    /**
     * @brief Restituisce il menu a tendina per la selezione dell'aula disponibile.
     *
     * @return Controllo ComboBox associato agli oggetti Aula disponibili.
     */
    public ComboBox<Aula> getAulaComboBox() {
        return aulaComboBox;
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
     * @brief Restituisce il menu a tendina per la selezione dell'ora di inizio (08:30 - 18:00 a passi di 30 minuti).
     *
     * @return Controllo ComboBox contenente gli orari LocalTime selezionabili per l'inizio.
     */
    public ComboBox<LocalTime> getOraInizioRicercaComboBox() {
        return oraInizioRicercaComboBox;
    }

    /**
     * @brief Restituisce il menu a tendina per la selezione dell'ora di fine (09:00 - 18:30 a passi di 30 minuti).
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
     * @brief Restituisce il menu a tendina per selezionare l'aula di cui esportare l'orario settimanale.
     *
     * @return Controllo ComboBox associato a tutte le aule registrate.
     */
    public ComboBox<Aula> getEsportaAulaComboBox() {
        return esportaAulaComboBox;
    }

    /**
     * @brief Restituisce il selettore della data utilizzato per individuare la settimana da esportare.
     *
     * @return Controllo DatePicker relativo alla settimana di esportazione.
     */
    public DatePicker getEsportaSettimanaPicker() {
        return esportaSettimanaPicker;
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