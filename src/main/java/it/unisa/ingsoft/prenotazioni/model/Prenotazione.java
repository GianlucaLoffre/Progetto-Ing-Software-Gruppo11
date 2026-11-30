package it.unisa.ingsoft.prenotazioni.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * @brief Rappresenta una prenotazione di un'aula universitaria associata a un docente,
 *        una fascia oraria e una specifica attività.
 */
public class Prenotazione implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String id;
    private FasciaOraria fasciaOraria;
    private TipologiaAttivita tipologia;
    private String titolo;
    private Integer partecipantiAttesi;

    private Aula aula;
    private Docente docente;
    private String idSerie;

    /**
     * @brief Costruisce una nuova istanza di Prenotazione con i dettagli specificati.
     * @param id Identificativo univoco della prenotazione.
     * @param fasciaOraria Fascia oraria in cui si svolge la prenotazione.
     * @param tipologia Tipologia di attività prevista per la prenotazione.
     * @param titolo Titolo o descrizione sintetica dell'attività.
     * @param partecipantiAttesi Numero stimato di partecipanti (può essere null se non specificato).
     * @param aula Aula assegnata alla prenotazione.
     * @param docente Docente responsabile della prenotazione.
     */
    public Prenotazione(String id, FasciaOraria fasciaOraria, TipologiaAttivita tipologia,
                        String titolo, Integer partecipantiAttesi, Aula aula, Docente docente) {
        this.id = id;
        this.fasciaOraria = fasciaOraria;
        this.tipologia = tipologia;
        this.titolo = titolo;
        this.partecipantiAttesi = partecipantiAttesi;
        this.aula = aula;
        this.docente = docente;
    }

    /**
     * @brief Restituisce l'identificativo univoco della prenotazione.
     * @return Identificativo della prenotazione.
     */
    public String getId() {
        return id;
    }

    /**
     * @brief Restituisce la fascia oraria associata alla prenotazione.
     * @return Fascia oraria della prenotazione.
     */
    public FasciaOraria getFasciaOraria() {
        return fasciaOraria;
    }

    /**
     * @brief Imposta la fascia oraria associata alla prenotazione.
     * @param fasciaOraria Nuova fascia oraria da assegnare alla prenotazione.
     */
    public void setFasciaOraria(FasciaOraria fasciaOraria) {
        this.fasciaOraria = fasciaOraria;
    }

    /**
     * @brief Restituisce la data in cui è fissata la prenotazione.
     * @return Data della prenotazione.
     */
    public LocalDate getData() {
        return null;
    }

    /**
     * @brief Restituisce l'orario di inizio della prenotazione.
     * @return Orario di inizio.
     */
    public LocalTime getOraInizio() {
        return null;
    }

    /**
     * @brief Restituisce l'orario di fine della prenotazione.
     * @return Orario di fine.
     */
    public LocalTime getOraFine() {
        return null;
    }

    /**
     * @brief Restituisce la tipologia di attività della prenotazione.
     * @return Tipologia di attività.
     */
    public TipologiaAttivita getTipologia() {
        return tipologia;
    }

    /**
     * @brief Imposta la tipologia di attività della prenotazione.
     * @param tipologia Nuova tipologia di attività da assegnare.
     */
    public void setTipologia(TipologiaAttivita tipologia) {
        this.tipologia = tipologia;
    }

    /**
     * @brief Restituisce il titolo dell'attività prenotata.
     * @return Titolo della prenotazione.
     */
    public String getTitolo() {
        return titolo;
    }

    /**
     * @brief Imposta il titolo dell'attività prenotata.
     * @param titolo Nuovo titolo da assegnare alla prenotazione.
     */
    public void setTitolo(String titolo) {
        this.titolo = titolo;
    }

    /**
     * @brief Restituisce il numero di partecipanti attesi.
     * @return Numero di partecipanti attesi, oppure null se non indicato.
     */
    public Integer getPartecipantiAttesi() {
        return partecipantiAttesi;
    }

    /**
     * @brief Imposta il numero di partecipanti attesi.
     * @param partecipantiAttesi Nuovo numero di partecipanti attesi.
     */
    public void setPartecipantiAttesi(Integer partecipantiAttesi) {
        this.partecipantiAttesi = partecipantiAttesi;
    }

    /**
     * @brief Restituisce l'aula associata alla prenotazione.
     * @return Aula prenotata.
     */
    public Aula getAula() {
        return aula;
    }

    /**
     * @brief Imposta l'aula associata alla prenotazione.
     * @param aula Nuova aula da assegnare alla prenotazione.
     */
    public void setAula(Aula aula) {
        this.aula = aula;
    }

    /**
     * @brief Restituisce il docente responsabile della prenotazione.
     * @return Docente associato alla prenotazione.
     */
    public Docente getDocente() {
        return docente;
    }

    /**
     * @brief Imposta il docente responsabile della prenotazione.
     * @param docente Nuovo docente da assegnare alla prenotazione.
     */
    public void setDocente(Docente docente) {
        this.docente = docente;
    }

    /**
     * @brief Restituisce l'identificativo della serie ricorrente a cui appartiene la prenotazione.
     * @return Identificativo della serie ricorrente, oppure null se la prenotazione è singola.
     */
    public String getIdSerie() {
        return idSerie;
    }

    /**
     * @brief Imposta l'identificativo della serie ricorrente a cui appartiene la prenotazione.
     * @param idSerie Identificativo della serie da associare alla prenotazione.
     */
    public void setIdSerie(String idSerie) {
        this.idSerie = idSerie;
    }

    /**
     * @brief Verifica se la prenotazione fa parte di una serie ricorrente.
     * @return true se la prenotazione è ricorrente, false se è singola.
     */
    public boolean isRicorrente() {
        return false;
    }

    /**
     * @brief Verifica se la fascia oraria di questa prenotazione si sovrappone con quella specificata.
     * @param altraFascia Fascia oraria da confrontare con quella della prenotazione.
     * @return true se le fasce orarie si sovrappongono, false altrimenti.
     */
    public boolean siSovrappone(FasciaOraria altraFascia) {
        return false;
    }

    /**
     * @brief Confronta questa prenotazione con un altro oggetto per verificarne l'uguaglianza.
     * @param o Oggetto da confrontare con la prenotazione corrente.
     * @return true se gli oggetti rappresentano la stessa prenotazione, false altrimenti.
     */
    @Override
    public boolean equals(Object o) {
        return false;
    }

    /**
     * @brief Restituisce il codice hash della prenotazione.
     * @return Valore intero rappresentante l'hash della prenotazione.
     */
    @Override
    public int hashCode() {
        return 0;
    }

    /**
     * @brief Restituisce una rappresentazione testuale della prenotazione.
     * @return Stringa descrittiva della prenotazione.
     */
    @Override
    public String toString() {
        return null;
    }
}