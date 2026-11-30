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

    public GestioneDocentiView() {
    }

    public Parent getRoot() {
        return root;
    }

    private void creaInterfaccia() {
    }

    public TableView<Docente> getTabellaDocenti() {
        return tabellaDocenti;
    }

    public TextField getEmailField() {
        return emailField;
    }

    public TextField getCognomeField() {
        return cognomeField;
    }

    public TextField getNomeField() {
        return nomeField;
    }

    public TextField getFiltroField() {
        return filtroField;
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
