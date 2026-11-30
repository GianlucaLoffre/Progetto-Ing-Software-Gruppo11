package it.unisa.ingsoft.prenotazioni.controller;

import it.unisa.ingsoft.prenotazioni.model.Aula;
import it.unisa.ingsoft.prenotazioni.model.ServizioDipartimento;
import it.unisa.ingsoft.prenotazioni.view.GestioneAuleView;

import javafx.event.ActionEvent;

public class GestioneAuleController {

    private final ServizioDipartimento modello;
    private final GestioneAuleView vista;

    public GestioneAuleController(ServizioDipartimento modello, GestioneAuleView vista) {
        this.modello = modello;
        this.vista = vista;
    }

    public GestioneAuleView getVista() {
        return vista;
    }

    public void initController() {
    }

    private void setupEventHandlers() {
    }

    private void handleInserisciAula(ActionEvent event) {
    }

    private void handleModificaAula(ActionEvent event) {
    }

    private void handleEliminaAula(ActionEvent event) {
    }

    private void handlePulisciCampi(ActionEvent event) {
    }

    private void handleFiltraAule() {
    }

    private void aggiornaTabella() {
    }

    private void popolaCampiDaSelezione(Aula aula) {
    }

    private void mostraErrore(String titolo, String messaggio) {
    }

    private void mostraConferma(String titolo, String messaggio) {
    }
}