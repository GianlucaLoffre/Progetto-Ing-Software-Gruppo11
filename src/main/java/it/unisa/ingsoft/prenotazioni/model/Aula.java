package it.unisa.ingsoft.prenotazioni.model;

import java.io.Serializable;
import java.util.Set;

/**
 * @brief Rappresenta un'aula universitaria gestita dal sistema di prenotazioni.
 */
public class Aula implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String codiceIdentificativo;
    private String nome;
    private String edificio;
    private int piano;
    private int capienza;
    private StatoAula stato;
    private Set<Dotazioni> dotazioni;

    /**
     * @brief Costruisce una nuova istanza di Aula con i dati specificati.
     * @param codiceIdentificativo Codice univoco che identifica l'aula.
     * @param nome Nome o denominazione dell'aula.
     * @param edificio Edificio in cui si trova l'aula.
     * @param piano Piano dell'edificio in cui è situata l'aula.
     * @param capienza Numero massimo di posti disponibili nell'aula.
     * @param stato Stato corrente dell'aula.
     * @param dotazioni Insieme delle dotazioni tecniche presenti nell'aula.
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
     * @return Codice identificativo dell'aula.
     */
    public String getCodiceIdentificativo() {
        return codiceIdentificativo;
    }

    /**
     * @brief Restituisce il nome dell'aula.
     * @return Nome dell'aula.
     */
    public String getNome() {
        return nome;
    }

    /**
     * @brief Imposta il nome dell'aula.
     * @param nome Nuovo nome da assegnare all'aula.
     */
    public void setNome(String nome) {
        this.nome = nome;
    }

    /**
     * @brief Restituisce l'edificio in cui si trova l'aula.
     * @return Nome o sigla dell'edificio.
     */
    public String getEdificio() {
        return edificio;
    }

    /**
     * @brief Imposta l'edificio in cui si trova l'aula.
     * @param edificio Nuovo edificio da assegnare all'aula.
     */
    public void setEdificio(String edificio) {
        this.edificio = edificio;
    }

    /**
     * @brief Restituisce il piano in cui è situata l'aula.
     * @return Numero del piano.
     */
    public int getPiano() {
        return piano;
    }

    /**
     * @brief Imposta il piano in cui è situata l'aula.
     * @param piano Nuovo numero di piano da assegnare all'aula.
     */
    public void setPiano(int piano) {
        this.piano = piano;
    }

    /**
     * @brief Restituisce la capienza massima dell'aula.
     * @return Numero massimo di posti disponibili.
     */
    public int getCapienza() {
        return capienza;
    }

    /**
     * @brief Imposta la capienza massima dell'aula.
     * @param capienza Nuovo numero massimo di posti disponibili.
     */
    public void setCapienza(int capienza) {
        this.capienza = capienza;
    }

    /**
     * @brief Restituisce lo stato attuale dell'aula.
     * @return Stato corrente dell'aula.
     */
    public StatoAula getStato() {
        return stato;
    }

    /**
     * @brief Imposta lo stato attuale dell'aula.
     * @param stato Nuovo stato da assegnare all'aula.
     */
    public void setStato(StatoAula stato) {
        this.stato = stato;
    }

    /**
     * @brief Restituisce l'insieme delle dotazioni presenti nell'aula.
     * @return Insieme delle dotazioni dell'aula.
     */
    public Set<Dotazioni> getDotazioni() {
        return dotazioni;
    }

    /**
     * @brief Imposta l'insieme delle dotazioni presenti nell'aula.
     * @param dotazioni Nuovo insieme di dotazioni da associare all'aula.
     */
    public void setDotazioni(Set<Dotazioni> dotazioni) {
        this.dotazioni = dotazioni;
    }

    /**
     * @brief Aggiunge una dotazione all'aula.
     * @param dotazione Dotazione da aggiungere.
     * @return true se la dotazione è stata aggiunta con successo, false altrimenti.
     */
    public boolean aggiungiDotazione(Dotazioni dotazione) {
        return false;
    }

    /**
     * @brief Rimuove una dotazione dall'aula.
     * @param dotazione Dotazione da rimuovere.
     * @return true se la dotazione è stata rimossa con successo, false altrimenti.
     */
    public boolean rimuoviDotazione(Dotazioni dotazione) {
        return false;
    }

    /**
     * @brief Verifica se l'aula è attualmente agibile e prenotabile.
     * @return true se l'aula è agibile, false altrimenti.
     */
    public boolean isAgibile() {
        return false;
    }

    /**
     * @brief Confronta questa aula con un altro oggetto per verificarne l'uguaglianza.
     * @param o Oggetto da confrontare con l'aula corrente.
     * @return true se gli oggetti rappresentano la stessa aula, false altrimenti.
     */
    @Override
    public boolean equals(Object o) {
        return false;
    }

    /**
     * @brief Restituisce il codice hash dell'aula.
     * @return Valore intero rappresentante l'hash dell'aula.
     */
    @Override
    public int hashCode() {
        return 0;
    }

    /**
     * @brief Restituisce una rappresentazione testuale dell'aula.
     * @return Stringa descrittiva dell'aula.
     */
    @Override
    public String toString() {
        return null;
    }
}