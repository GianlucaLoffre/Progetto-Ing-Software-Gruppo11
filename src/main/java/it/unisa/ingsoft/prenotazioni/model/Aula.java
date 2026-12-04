/**
 * @file Aula.java
 * @brief Entità di dominio che modella un'aula dipartimentale.
 *
 * Rappresenta un'aula fisica con codice univoco, denominazione, ubicazione (edificio e piano),
 * capienza massima di posti a sedere, stato operativo (disponibile o in manutenzione) e
 * insieme di dotazioni tecnologiche disponibili (proiettore, LIM, postazione docente, ecc.).
 * Implementa {@link java.io.Serializable} per consentire la persistenza binaria su disco.
 *
 * @author Gruppo 11
 * @version 1.0
 */
package it.unisa.ingsoft.prenotazioni.model;

import java.io.Serializable;
import java.util.Set;

public class Aula implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * @brief Codice alfanumerico univoco e immutabile che identifica l'aula.
     */
    private final String codiceIdentificativo;

    /**
     * @brief Denominazione dell'aula (es. "Aula F1", "Laboratorio Turing").
     */
    private String nome;

    /**
     * @brief Edificio o plesso in cui è situata l'aula.
     */
    private String edificio;

    /**
     * @brief Piano dell'edificio in cui si trova l'aula.
     */
    private int piano;

    /**
     * @brief Numero massimo di posti a sedere per gli studenti.
     */
    private int capienza;

    /**
     * @brief Stato operativo corrente dell'aula (es. AGIBILE, MANUTENZIONE).
     */
    private StatoAula stato;

    /**
     * @brief Insieme univoco delle dotazioni tecnologiche presenti nell'aula.
     */
    private Set<Dotazioni> dotazioni;

    /**
     * @brief Costruttore completo per l'inizializzazione di un'aula dipartimentale.
     *
     * @pre codiceIdentificativo, nome, edificio e stato non devono essere nulli;
     *      capienza deve essere un valore strettamente positivo (> 0).
     * @post L'oggetto Aula viene istanziato con tutti i campi impostati e l'insieme delle dotazioni inizializzato.
     *
     * @param[in] codiceIdentificativo Codice univoco assegnato all'aula.
     * @param[in] nome Denominazione o nome pubblico dell'aula.
     * @param[in] edificio Identificativo dell'edificio.
     * @param[in] piano Piano dell'edificio in cui è collocata l'aula.
     * @param[in] capienza Numero massimo di persone ospitabili (deve essere > 0).
     * @param[in] stato Stato di disponibilità iniziale dell'aula.
     * @param[in] dotazioni Insieme di risorse tecnologiche presenti nell'aula.
     * @throws IllegalArgumentException Se il codice è vuoto o se la capienza è minore o uguale a zero.
     * @throws NullPointerException Se uno qualsiasi dei parametri obbligatori è nullo.
     */
    public Aula(String codiceIdentificativo, String nome, String edificio, int piano,
                int capienza, StatoAula stato, Set<Dotazioni> dotazioni) {
        this.codiceIdentificativo = codiceIdentificativo;
        this.nome = nome;
        this.edificio = edificio;
        this.piano = piano;
        this.capienza = capienza;
        this.stato = stato;
        this.dotazioni = dotazioni;
    }

    /**
     * @brief Restituisce il codice identificativo univoco dell'aula.
     * @return Stringa contenente il codice aula.
     */
    public String getCodiceIdentificativo() {
        return codiceIdentificativo;
    }

    /**
     * @brief Restituisce il nome dell'aula.
     * @return Stringa contenente il nome dell'aula.
     */
    public String getNome() {
        return nome;
    }

    /**
     * @brief Imposta una nuova denominazione per l'aula.
     * @param[in] nome Nuova denominazione (non nulla e non vuota).
     */
    public void setNome(String nome) {
        this.nome = nome;
    }

    /**
     * @brief Restituisce l'edificio di appartenenza.
     * @return Stringa indicante l'edificio.
     */
    public String getEdificio() {
        return edificio;
    }

    /**
     * @brief Imposta l'edificio in cui si trova l'aula.
     * @param[in] edificio Nuova indicazione dell'edificio.
     */
    public void setEdificio(String edificio) {
        this.edificio = edificio;
    }

    /**
     * @brief Restituisce il piano dell'edificio.
     * @return Numero intero relativo al piano.
     */
    public int getPiano() {
        return piano;
    }

    /**
     * @brief Imposta il piano dell'aula.
     * @param[in] piano Valore intero del piano.
     */
    public void setPiano(int piano) {
        this.piano = piano;
    }

    /**
     * @brief Restituisce la capienza massima dell'aula.
     * @return Numero intero indicante i posti a sedere.
     */
    public int getCapienza() {
        return capienza;
    }

    /**
     * @brief Modifica la capienza massima dell'aula.
     * @pre capienza > 0.
     * @param[in] capienza Nuovo valore della capienza (strettamente positivo).
     * @throws IllegalArgumentException Se capienza <= 0.
     */
    public void setCapienza(int capienza) {
        this.capienza = capienza;
    }

    /**
     * @brief Restituisce lo stato operativo dell'aula.
     * @return Valore dell'enumerazione {@link StatoAula}.
     */
    public StatoAula getStato() {
        return stato;
    }

    /**
     * @brief Aggiorna lo stato operativo dell'aula.
     * @param[in] stato Nuovo stato da assegnare (non nullo).
     */
    public void setStato(StatoAula stato) {
        this.stato = stato;
    }

    /**
     * @brief Restituisce l'insieme delle dotazioni tecnologiche dell'aula.
     * @return {@link Set} di valori di tipo {@link Dotazioni}.
     */
    public Set<Dotazioni> getDotazioni() {
        return dotazioni;
    }

    /**
     * @brief Assegna un nuovo insieme di dotazioni tecnologiche all'aula.
     * @param[in] dotazioni Nuovo insieme di dotazioni.
     */
    public void setDotazioni(Set<Dotazioni> dotazioni) {
        this.dotazioni = dotazioni;
    }

    /**
     * @brief Aggiunge una dotazione tecnologica all'insieme di risorse dell'aula.
     *
     * @pre dotazione non deve essere nulla.
     * @post La dotazione è inclusa nell'insieme delle risorse dell'aula.
     *
     * @param[in] dotazione Elemento dell'enumerazione {@link Dotazioni} da aggiungere.
     * @return true se l'insieme non conteneva già la dotazione specificata, false altrimenti.
     */
    public boolean aggiungiDotazione(Dotazioni dotazione) {
        return false;
    }

    /**
     * @brief Rimuove una dotazione tecnologica dall'insieme di risorse dell'aula.
     *
     * @param[in] dotazione Elemento dell'enumerazione {@link Dotazioni} da rimuovere.
     * @return true se la dotazione era presente ed è stata rimossa con successo, false altrimenti.
     */
    public boolean rimuoviDotazione(Dotazioni dotazione) {
        return false;
    }

    /**
     * @brief Verifica se l'aula è attualmente agibile per ospitare prenotazioni ed eventi.
     *
     * Un'aula è considerata agibile se e solo se il suo stato corrisponde a {@link StatoAula#DISPONIBILE}.
     *
     * @return true se l'aula è agibile, false se risulta in manutenzione o non disponibile.
     */
    public boolean isAgibile() {
        return false;
    }

    /**
     * @brief Confronta due istanze di Aula verificandone l'uguaglianza logica.
     *
     * Due aule sono considerate identiche se possiedono il medesimo codice identificativo (case-insensitive).
     *
     * @param[in] o L'oggetto da confrontare con l'istanza corrente.
     * @return true se gli oggetti sono equivalenti, false altrimenti.
     */
    @Override
    public boolean equals(Object o) {
        return false;
    }

    /**
     * @brief Calcola il codice hash dell'aula basato sul codice identificativo univoco.
     *
     * @return Intero rappresentante l'hash code dell'oggetto.
     */
    @Override
    public int hashCode() {
        return 0;
    }

    /**
     * @brief Restituisce una rappresentazione testuale sintetica dell'aula.
     *
     * @return Stringa formattata con nome, codice, edificio e capienza dell'aula.
     */
    @Override
    public String toString() {
        return null;
    }
}