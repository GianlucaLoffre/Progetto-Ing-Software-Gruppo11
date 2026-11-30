package it.unisa.ingsoft.prenotazioni.controller;

import it.unisa.ingsoft.prenotazioni.model.Docente;
import it.unisa.ingsoft.prenotazioni.model.ServizioDipartimento;
import it.unisa.ingsoft.prenotazioni.view.GestioneDocentiView;

import javafx.event.ActionEvent;

public class GestioneDocentiController {

    private final ServizioDipartimento modello;
    private final GestioneDocentiView vista;

    public GestioneDocentiController(ServizioDipartimento modello, GestioneDocentiView vista) {
        this.modello = modello;
        this.vista = vista;
    }

    public GestioneDocentiView getVista() {
        return vista;
    }

    public void initController() {
    }

    private void setupEventHandlers() {
    }

    private void handleInserisciDocente(ActionEvent event) {
    }

    private void handleModificaDocente(ActionEvent event) {
    }

    private void handleEliminaDocente(ActionEvent event) {
    }

    private void handlePulisciCampi(ActionEvent event) {
    }

    private void handleFiltraDocenti() {
    }

    private void aggiornaTabella() {
    }

    private void popolaCampiDaSelezione(Docente docente) {
    }

    private void mostraErrore(String titolo, String messaggio) {
    }

    private void mostraConferma(String titolo, String messaggio) {
    }
}