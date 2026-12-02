/**
 * @file Prenotazione.java
 * @brief Entità di dominio che rappresenta una prenotazione di un'aula dipartimentale.
 *
 * Questa classe modella la registrazione dell'occupazione di un'aula per una data fascia oraria,
 * specificando l'attività didattica o istituzionale, il titolo dell'evento, la stima dei partecipanti,
 * l'aula assegnata e il docente responsabile. Gestisce inoltre l'appartenenza a serie ricorrenti
 * mediante l'identificativo opzionale `idSerie`.
 * Implementa {@link java.io.Serializable} per supportare la persistenza binaria su disco.
 *
 * @author Gruppo 11
 * @version 1.0
 */
package it.unisa.ingsoft.prenotazioni.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;

public class Prenotazione implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * @brief Identificativo univoco e immutabile della prenotazione (es. generato tramite UUID).
     */
    private final String id;

    /**
     * @brief Intervallo temporale (data, orario di inizio e orario di fine) della prenotazione.
     */
    private FasciaOraria fasciaOraria;

    /**
     * @brief Tipologia didattica o istituzionale dell'attività programmata.
     */
    private TipologiaAttivita tipologia;

    /**
     * @brief Titolo o denominazione dell'evento/insegnamento (es. "Ingegneria del Software").
     */
    private String titolo;

    /**
     * @brief Numero stimato di partecipanti attesi (opzionale, null se non specificato).
     */
    private Integer partecipantiAttesi;

    /**
     * @brief L'aula universitaria assegnata alla prenotazione.
     */
    private Aula aula;

    /**
     * @brief Il docente incaricato o responsabile della prenotazione.
     */
    private Docente docente;

    /**
     * @brief Identificativo comune della serie ricorrente di appartenenza (null se prenotazione singola).
     */
    private String idSerie;

    /**
     * @brief Costruttore completo per l'inizializzazione di una nuova prenotazione.
     *
     * @pre id, fasciaOraria, tipologia, titolo, aula e docente non devono essere nulli;
     *      titolo non deve essere una stringa vuota;
     *      se specificato, partecipantiAttesi deve essere strettamente positivo (> 0).
     * @post Viene istanziata una prenotazione singola valida con idSerie nullo.
     *
     * @param[in] id Identificativo alfanumerico univoco della prenotazione.
     * @param[in] fasciaOraria Intervallo temporale in cui si svolgerà l'attività.
     * @param[in] tipologia Categoria dell'evento (es. LEZIONE, ESAME, SEMINARIO).
     * @param[in] titolo Oggetto o nome dell'insegnamento/evento.
     * @param[in] partecipantiAttesi Stima del numero di persone presenti (può essere null).
     * @param[in] aula L'aula assegnata alla prenotazione.
     * @param[in] docente Il docente responsabile dell'evento.
     * @throws NullPointerException Se uno qualsiasi dei parametri obbligatori è nullo.
     * @throws IllegalArgumentException Se titolo è vuoto o se partecipantiAttesi è minore o uguale a zero.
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
     * @return Stringa contenente l'ID univoco.
     */
    public String getId() {
        return id;
    }

    /**
     * @brief Restituisce la fascia oraria associata alla prenotazione.
     * @return Istanza di {@link FasciaOraria} corrispondente all'evento.
     */
    public FasciaOraria getFasciaOraria() {
        return fasciaOraria;
    }

    /**
     * @brief Modifica la fascia oraria della prenotazione.
     * @pre fasciaOraria non deve essere nulla.
     * @param[in] fasciaOraria Il nuovo intervallo temporale da assegnare.
     * @throws NullPointerException Se la nuova fascia oraria è nulla.
     */
    public void setFasciaOraria(FasciaOraria fasciaOraria) {
        this.fasciaOraria = fasciaOraria;
    }

    /**
     * @brief Metodo helper per ottenere direttamente la data di svolgimento della prenotazione.
     * @return Oggetto {@link LocalDate} ricavato dall'oggetto {@link FasciaOraria}.
     */
    public LocalDate getData() {
        return null;
    }

    /**
     * @brief Metodo helper per ottenere direttamente l'orario di inizio della prenotazione.
     * @return Oggetto {@link LocalTime} di inizio ricavato dall'oggetto {@link FasciaOraria}.
     */
    public LocalTime getOraInizio() {
        return null;
    }

    /**
     * @brief Metodo helper per ottenere direttamente l'orario di conclusione della prenotazione.
     * @return Oggetto {@link LocalTime} di fine ricavato dall'oggetto {@link FasciaOraria}.
     */
    public LocalTime getOraFine() {
        return null;
    }

    /**
     * @brief Restituisce la tipologia di attività della prenotazione.
     * @return Valore dell'enumerazione {@link TipologiaAttivita}.
     */
    public TipologiaAttivita getTipologia() {
        return tipologia;
    }

    /**
     * @brief Aggiorna la tipologia dell'attività.
     * @param[in] tipologia Nuova tipologia da impostare.
     */
    public void setTipologia(TipologiaAttivita tipologia) {
        this.tipologia = tipologia;
    }

    /**
     * @brief Restituisce il titolo o nome dell'evento prenotato.
     * @return Stringa contenente il titolo.
     */
    public String getTitolo() {
        return titolo;
    }

    /**
     * @brief Modifica il titolo dell'evento.
     * @pre titolo non nullo e non vuoto.
     * @param[in] titolo Nuovo titolo della prenotazione.
     */
    public void setTitolo(String titolo) {
        this.titolo = titolo;
    }

    /**
     * @brief Restituisce il numero di partecipanti attesi per l'evento.
     * @return Intero rappresentante la stima dei presenti, oppure null se non indicata.
     */
    public Integer getPartecipantiAttesi() {
        return partecipantiAttesi;
    }

    /**
     * @brief Imposta o aggiorna il numero di partecipanti attesi.
     * @pre Se valorizzato, partecipantiAttesi deve essere > 0.
     * @param[in] partecipantiAttesi Nuovo numero di partecipanti (può essere null).
     */
    public void setPartecipantiAttesi(Integer partecipantiAttesi) {
        this.partecipantiAttesi = partecipantiAttesi;
    }

    /**
     * @brief Restituisce l'aula dipartimentale associata alla prenotazione.
     * @return Oggetto {@link Aula} assegnato.
     */
    public Aula getAula() {
        return aula;
    }

    /**
     * @brief Modifica l'aula assegnata alla prenotazione.
     * @param[in] aula Nuova aula da associare (non nulla).
     */
    public void setAula(Aula aula) {
        this.aula = aula;
    }

    /**
     * @brief Restituisce il docente titolare della prenotazione.
     * @return Oggetto {@link Docente} responsabile.
     */
    public Docente getDocente() {
        return docente;
    }

    /**
     * @brief Modifica il docente titolare della prenotazione.
     * @param[in] docente Nuovo docente da associare (non nullo).
     */
    public void setDocente(Docente docente) {
        this.docente = docente;
    }

    /**
     * @brief Restituisce l'identificativo della serie ricorrente a cui appartiene la prenotazione.
     * @return Stringa rappresentante l'ID della serie, oppure null se si tratta di prenotazione singola.
     */
    public String getIdSerie() {
        return idSerie;
    }

    /**
     * @brief Assegna l'identificativo di una serie ricorrente alla prenotazione.
     * @param[in] idSerie Identificativo della serie periodica.
     */
    public void setIdSerie(String idSerie) {
        this.idSerie = idSerie;
    }

    /**
     * @brief Verifica se l'istanza corrente appartiene a una serie periodica ricorrente.
     *
     * Una prenotazione è considerata ricorrente se e solo se il campo `idSerie` non è nullo e non è vuoto.
     *
     * @return true se la prenotazione fa parte di una serie periodica, false se è un'occorrenza singola.
     */
    public boolean isRicorrente() {
        return false;
    }

    /**
     * @brief Verifica se l'orario della prenotazione corrente si sovrappone a una determinata fascia oraria.
     *
     * Delega il calcolo al metodo {@link FasciaOraria#siSovrappone(FasciaOraria)}.
     *
     * @pre altraFascia non deve essere nulla.
     *
     * @param[in] altraFascia L'intervallo temporale da verificare.
     * @return true se sussiste sovrapposizione oraria, false altrimenti.
     */
    public boolean siSovrappone(FasciaOraria altraFascia) {
        return false;
    }

    /**
     * @brief Verifica l'uguaglianza logica tra due prenotazioni.
     *
     * Due prenotazioni sono identiche se condividono il medesimo identificativo alfanumerico univoco.
     *
     * @param[in] o Oggetto da confrontare con l'istanza corrente.
     * @return true se gli identificativi corrispondono, false altrimenti.
     */
    @Override
    public boolean equals(Object o) {
        return false;
    }

    /**
     * @brief Calcola il valore hash code basato sull'identificativo univoco della prenotazione.
     * @return Intero rappresentante l'hash code dell'oggetto.
     */
    @Override
    public int hashCode() {
        return 0;
    }

    /**
     * @brief Restituisce una rappresentazione descrittiva in formato testo della prenotazione.
     * @return Stringa formattata con data, orari, aula, titolo e docente.
     */
    @Override
    public String toString() {
        return null;
    }
}