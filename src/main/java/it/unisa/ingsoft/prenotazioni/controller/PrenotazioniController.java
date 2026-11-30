package it.unisa.ingsoft.prenotazioni.controller;

import it.unisa.ingsoft.prenotazioni.model.Aula;
import it.unisa.ingsoft.prenotazioni.model.ServizioDipartimento;
import it.unisa.ingsoft.prenotazioni.view.PrenotazioniView;
import java.io.File;
import java.time.LocalDate;
import javafx.event.ActionEvent;

public class PrenotazioniController {

    private final ServizioDipartimento modello;
    private final PrenotazioniView vista;

    public PrenotazioniController(ServizioDipartimento modello, PrenotazioniView vista) {
        this.modello = modello;
        this.vista = vista;
    }

    public PrenotazioniView getVista() {
        return vista;
    }

    public void initController() {
    }

    private void setupEventHandlers() {
    }

    private void handleCercaAuleDisponibili(ActionEvent event) {
    }

    private void handleTipoPrenotazioneChanged(ActionEvent event) {
    }

    private void handleInserisciPrenotazione(ActionEvent event) {
    }

    private void handleEliminaPrenotazione(ActionEvent event) {
    }

    private void handleEsportaOrarioSettimanale(ActionEvent event) {
    }

    private void handleApplicaFiltri(ActionEvent event) {
    }

    private void handleResetFiltri(ActionEvent event) {
    }

    private void aggiornaTabellaPrenotazioni() {
    }

    private void popolaSelettoriOrario() {
    }

    private void mostraErrore(String titolo, String messaggio) {
    }

    private void mostraAvviso(String titolo, String messaggio) {
    }

    private boolean mostraConferma(String titolo, String messaggio) {
        return false;
    }

    private int mostraDialogoSceltaCancellazioneSerie() {
        return 0;
    }
}
