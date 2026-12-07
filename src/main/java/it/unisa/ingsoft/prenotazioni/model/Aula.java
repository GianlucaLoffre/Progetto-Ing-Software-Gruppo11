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
import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Objects;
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
     * @brief Stato operativo corrente dell'aula (es. DISPONIBILE, IN_MANUTENZIONE).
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
        Objects.requireNonNull(codiceIdentificativo, "Il codice identificativo non può essere nullo.");
        Objects.requireNonNull(nome, "Il nome dell'aula non può essere nullo.");
        Objects.requireNonNull(edificio, "L'edificio non può essere nullo.");
        Objects.requireNonNull(stato, "Lo stato dell'aula non può essere nullo.");

        if (codiceIdentificativo.isBlank()) {
            throw new IllegalArgumentException("Il codice identificativo non può essere vuoto.");
        }
        if (nome.isBlank()) {
            throw new IllegalArgumentException("Il nome dell'aula non può essere vuoto.");
        }
        if (edificio.isBlank()) {
            throw new IllegalArgumentException("L'edificio non può essere vuoto.");
        }
        if (capienza <= 0) {
            throw new IllegalArgumentException("La capienza deve essere maggiore di zero.");
        }

        this.codiceIdentificativo = codiceIdentificativo.trim();
        this.nome = nome.trim();
        this.edificio = edificio.trim();
        this.piano = piano;
        this.capienza = capienza;
        this.stato = stato;
        this.dotazioni = (dotazioni == null) ? new HashSet<>() : new HashSet<>(dotazioni);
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
        Objects.requireNonNull(nome, "Il nome dell'aula non può essere nullo.");
        if (nome.isBlank()) {
            throw new IllegalArgumentException("Il nome dell'aula non può essere vuoto.");
        }
        this.nome = nome.trim();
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
        Objects.requireNonNull(edificio, "L'edificio non può essere nullo.");
        if (edificio.isBlank()) {
            throw new IllegalArgumentException("L'edificio non può essere vuoto.");
        }
        this.edificio = edificio.trim();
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
        if (capienza <= 0) {
            throw new IllegalArgumentException("La capienza deve essere maggiore di zero.");
        }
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
        Objects.requireNonNull(stato, "Lo stato dell'aula non può essere nullo.");
        this.stato = stato;
    }

    /**
     * @brief Restituisce l'insieme delle dotazioni tecnologiche dell'aula.
     * @return {@link Set} non modificabile di valori di tipo {@link Dotazioni}.
     */
    public Set<Dotazioni> getDotazioni() {
        return Collections.unmodifiableSet(dotazioni);
    }

    /**
     * @brief Assegna un nuovo insieme di dotazioni tecnologiche all'aula.
     * @param[in] dotazioni Nuovo insieme di dotazioni.
     */
    public void setDotazioni(Set<Dotazioni> dotazioni) {
        this.dotazioni = (dotazioni == null) ? new HashSet<>() : new HashSet<>(dotazioni);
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
        Objects.requireNonNull(dotazione, "La dotazione non può essere nulla.");
        return this.dotazioni.add(dotazione);
    }

    /**
     * @brief Rimuove una dotazione tecnologica dall'insieme di risorse dell'aula.
     *
     * @param[in] dotazione Elemento dell'enumerazione {@link Dotazioni} da rimuovere.
     * @return true se la dotazione era presente ed è stata rimossa con successo, false altrimenti.
     */
    public boolean rimuoviDotazione(Dotazioni dotazione) {
        return this.dotazioni.remove(dotazione);
    }

    /**
     * @brief Verifica se l'aula è attualmente agibile per ospitare prenotazioni ed eventi.
     *
     * Un'aula è considerata agibile se e solo se il suo stato corrisponde a {@link StatoAula#DISPONIBILE}.
     *
     * @return true se l'aula è agibile, false se risulta in manutenzione o non disponibile.
     */
    public boolean isAgibile() {
        return this.stato == StatoAula.DISPONIBILE;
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
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Aula altra = (Aula) o;
        return codiceIdentificativo.equalsIgnoreCase(altra.codiceIdentificativo);
    }

    /**
     * @brief Calcola il codice hash dell'aula basato sul codice identificativo univoco.
     *
     * @return Intero rappresentante l'hash code dell'oggetto.
     */
    @Override
    public int hashCode() {
        return Objects.hash(codiceIdentificativo.toLowerCase(Locale.ROOT));
    }

    /**
     * @brief Restituisce una rappresentazione testuale sintetica dell'aula.
     *
     * @return Stringa formattata con nome, codice, edificio e capienza dell'aula.
     */
    @Override
    public String toString() {
        return nome + " (" + codiceIdentificativo + ") - " + edificio + " [" + capienza + " posti]";
    }
}