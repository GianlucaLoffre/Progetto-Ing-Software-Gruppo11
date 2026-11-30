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

    public GestioneAuleView() {
    }

    public Parent getRoot() {
        return root;
    }

    private void creaInterfaccia() {
    }

    public TableView<Aula> getTabellaAule() {
        return tabellaAule;
    }

    public TextField getCodiceField() {
        return codiceField;
    }

    public TextField getNomeField() {
        return nomeField;
    }

    public TextField getEdificioField() {
        return edificioField;
    }

    public TextField getPianoField() {
        return pianoField;
    }

    public TextField getCapienzaField() {
        return capienzaField;
    }

    public ComboBox<StatoAula> getStatoComboBox() {
        return statoComboBox;
    }

    public CheckBox getProiettoreCheckBox() {
        return proiettoreCheckBox;
    }

    public CheckBox getLimCheckBox() {
        return limCheckBox;
    }

    public CheckBox getPcDocenteCheckBox() {
        return pcDocenteCheckBox;
    }

    public CheckBox getImpiantoAudioCheckBox() {
        return impiantoAudioCheckBox;
    }

    public CheckBox getPreseStudentiCheckBox() {
        return preseStudentiCheckBox;
    }

    public TextField getFiltroNomeField() {
        return filtroNomeField;
    }

    public Button getInserisciButton() {
        return inserisciButton;
    }

    public Button getModificaButton() {
        return modificaButton;
    }

    public Button getEliminaButton() {
        return eliminaButton;
    }

    public Button getPulisciButton() {
        return pulisciButton;
    }
}
