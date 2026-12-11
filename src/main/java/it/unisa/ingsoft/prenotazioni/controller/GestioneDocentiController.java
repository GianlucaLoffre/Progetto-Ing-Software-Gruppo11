/**
 * @file GestioneDocentiController.java
 * @brief Controller architetturale (Controller) per la gestione dell'anagrafica dei docenti.
 *
 * Questa classe realizza il ruolo di Controller nel pattern architetturale MVC per il caso d'uso
 * di gestione dell'anagrafica docenti (UC2). È responsabile di intercettare le azioni dell'operatore
 * provenienti dalla {@link GestioneDocentiView}, validare i dati immessi, invocare i metodi di
 * business su {@link ServizioDipartimento} e aggiornare lo stato della vista.
 *
 * @author Gruppo 11
 * @version 1.0
 */
package it.unisa.ingsoft.prenotazioni.controller;

import it.unisa.ingsoft.prenotazioni.model.Docente;
import it.unisa.ingsoft.prenotazioni.model.ServizioDipartimento;
import it.unisa.ingsoft.prenotazioni.view.GestioneDocentiView;
import javafx.event.ActionEvent;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class GestioneDocentiController {

    private final ServizioDipartimento modello;
    private final GestioneDocentiView vista;

    /**
     * @brief Costruttore con iniezione del modello di business e della vista associata.
     *
     * @param[in] modello Istanza del servizio applicativo di dominio conforme a {@link ServizioDipartimento}.
     * @param[in] vista Istanza della schermata utente {@link GestioneDocentiView}.
     * @throws NullPointerException Se modello o vista sono nulli.
     */
    public GestioneDocentiController(ServizioDipartimento modello, GestioneDocentiView vista) {
        this.modello = Objects.requireNonNull(modello, "Il modello non può essere nullo.");
        this.vista = Objects.requireNonNull(vista, "La vista non può essere nulla.");
    }
    /**
     * @brief Restituisce la vista grafica gestita dal controller.
     * @return L'istanza di {@link GestioneDocentiView}.
     */
    public GestioneDocentiView getVista() {
        return vista;
    }
    /**
     * @brief Inizializza il controller configurando i listener degli eventi e popolando la tabella dei docenti.
     */
    public void initController() {
        setupEventHandlers();
        aggiornaTabella();
    }

    private void setupEventHandlers() {
        vista.getInserisciButton().setOnAction(this::handleInserisciDocente);
        vista.getModificaButton().setOnAction(this::handleModificaDocente);
        vista.getEliminaButton().setOnAction(this::handleEliminaDocente);
        vista.getPulisciButton().setOnAction(this::handlePulisciCampi);

        vista.getTabellaDocenti().getSelectionModel().selectedItemProperty().addListener(
                (obs, vecchioDocente, nuovoDocente) -> popolaCampiDaSelezione(nuovoDocente)
        );

        vista.getFiltroField().textProperty().addListener(
                (obs, vecchioTesto, nuovoTesto) -> filtraDocenti()
        );
    }

    private void handleInserisciDocente(ActionEvent event) {
        Docente nuovoDocente = costruisciDocenteDaForm(vista.getEmailField().getText());
        if (nuovoDocente == null) {
            return;
        }

        try {
            boolean inserito = modello.aggiungiDocente(nuovoDocente);
            if (!inserito) {
                mostraErrore("Errore inserimento docente",
                        "Esiste già un docente registrato con l'email '" + nuovoDocente.getEmail() + "'.");
                return;
            }
            aggiornaTabella();
            pulisciCampi();
            mostraInfo("Inserimento completato",
                    "Il docente " + nuovoDocente.getNominativoCompleto() + " è stato registrato con successo.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            mostraErrore("Errore inserimento docente", e.getMessage());
        } catch (Exception e) {
            mostraErrore("Errore di sistema", "Si è verificato un errore inatteso durante l'inserimento: " + e.getMessage());
        }
    }

    private void handleModificaDocente(ActionEvent event) {
        Docente docenteSelezionato = vista.getDocenteSelezionato();
        if (docenteSelezionato == null) {
            mostraErrore("Nessuna selezione", "Selezionare un docente dalla tabella prima di procedere con la modifica.");
            return;
        }

        Docente docenteAggiornato = costruisciDocenteDaForm(docenteSelezionato.getEmail());
        if (docenteAggiornato == null) {
            return;
        }

        try {
            boolean modificato = modello.modificaDocente(docenteAggiornato);
            if (!modificato) {
                mostraErrore("Errore modifica docente",
                        "Impossibile aggiornare il docente '" + docenteAggiornato.getEmail() + "'.");
                return;
            }
            aggiornaTabella();
            mostraInfo("Modifica completata",
                    "I dati del docente " + docenteAggiornato.getNominativoCompleto() + " sono stati aggiornati con successo.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            mostraErrore("Errore modifica docente", e.getMessage());
        } catch (Exception e) {
            mostraErrore("Errore di sistema", "Si è verificato un errore inatteso durante la modifica: " + e.getMessage());
        }
    }

    private void handleEliminaDocente(ActionEvent event) {
        Docente docenteSelezionato = vista.getDocenteSelezionato();
        if (docenteSelezionato == null) {
            mostraErrore("Nessuna selezione", "Selezionare un docente dalla tabella prima di procedere con l'eliminazione.");
            return;
        }

        boolean confermato = mostraConferma(
                "Conferma eliminazione",
                "Sei sicuro di voler eliminare definitivamente il docente " + docenteSelezionato.getNominativoCompleto() + "?"
        );
        if (!confermato) {
            return;
        }

        try {
            boolean eliminato = modello.eliminaDocente(docenteSelezionato.getEmail());
            if (!eliminato) {
                if (modello.cercaDocentePerEmail(docenteSelezionato.getEmail()) != null) {
                    mostraErrore("Impossibile eliminare il docente",
                            "Il docente " + docenteSelezionato.getNominativoCompleto()
                                    + " ha prenotazioni future attive e non può essere eliminato.");
                } else {
                    mostraErrore("Impossibile eliminare il docente",
                            "Il docente '" + docenteSelezionato.getEmail() + "' non è stato trovato in archivio.");
                }
                return;
            }
            aggiornaTabella();
            pulisciCampi();
            mostraInfo("Eliminazione completata", "Il docente è stato rimosso con successo dall'archivio.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            mostraErrore("Impossibile eliminare il docente", e.getMessage());
        } catch (Exception e) {
            mostraErrore("Errore di sistema", "Si è verificato un errore inatteso durante l'eliminazione: " + e.getMessage());
        }
    }

    private void handlePulisciCampi(ActionEvent event) {
        pulisciCampi();
    }

    // --- Metodi di supporto coesi ---

    private Docente costruisciDocenteDaForm(String email) {
        String cognome = vista.getCognomeField().getText();
        String nome = vista.getNomeField().getText();

        if (email == null || email.trim().isEmpty() ||
                cognome == null || cognome.trim().isEmpty() ||
                nome == null || nome.trim().isEmpty()) {
            mostraErrore("Campi obbligatori mancanti", "Compilare tutti i campi (Email, Cognome e Nome) prima di procedere.");
            return null;
        }

        try {
            return new Docente(email, cognome, nome);
        } catch (IllegalArgumentException e) {
            mostraErrore("Dati non validi", e.getMessage());
            return null;
        }
    }

    private void pulisciCampi() {
        vista.deselezionaTabella();
        vista.pulisciForm();
    }

    private void filtraDocenti() {
        String query = vista.getFiltroField().getText();
        try {
            List<Docente> docentiFiltrati = modello.filtraDocentiPerNominativo(query);
            vista.aggiornaTabellaDocenti(docentiFiltrati);
        } catch (Exception e) {
            mostraErrore("Errore durante il filtraggio", "Impossibile filtrare i docenti: " + e.getMessage());
        }
    }

    private void aggiornaTabella() {
        try {
            vista.aggiornaTabellaDocenti(modello.getDocenti());
        } catch (Exception e) {
            mostraErrore("Errore caricamento dati", "Impossibile caricare l'elenco dei docenti: " + e.getMessage());
        }
    }

    private void popolaCampiDaSelezione(Docente docente) {
        if (docente == null) {
            vista.pulisciForm();
        } else {
            vista.popolaForm(docente);
        }
    }

    private void mostraErrore(String titolo, String messaggio) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titolo);
        alert.setHeaderText(null);
        alert.setContentText(messaggio);
        alert.showAndWait();
    }

    private void mostraInfo(String titolo, String messaggio) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titolo);
        alert.setHeaderText(null);
        alert.setContentText(messaggio);
        alert.showAndWait();
    }

    private boolean mostraConferma(String titolo, String messaggio) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(titolo);
        alert.setHeaderText(null);
        alert.setContentText(messaggio);

        Optional<ButtonType> risultato = alert.showAndWait();
        return risultato.isPresent() && risultato.get() == ButtonType.OK;
    }
}