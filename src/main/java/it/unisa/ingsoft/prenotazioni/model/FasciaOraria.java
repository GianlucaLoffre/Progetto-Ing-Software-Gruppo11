package it.unisa.ingsoft.prenotazioni.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * @brief Rappresenta una fascia oraria composta da una data, un'ora di inizio e un'ora di fine.
 */
public class FasciaOraria implements Serializable {

    private static final long serialVersionUID = 1L;

    private LocalDate data;
    private LocalTime oraInizio;
    private LocalTime oraFine;

    /**
     * @brief Costruisce una nuova istanza di FasciaOraria con data e intervallo orario specificati.
     * @param data Data a cui si riferisce la fascia oraria.
     * @param oraInizio Orario di inizio della fascia.
     * @param oraFine Orario di fine della fascia.
     */
    public FasciaOraria(LocalDate data, LocalTime oraInizio, LocalTime oraFine) {
        this.data = data;
        this.oraInizio = oraInizio;
        this.oraFine = oraFine;
    }

    /**
     * @brief Restituisce la data della fascia oraria.
     * @return Data della fascia oraria.
     */
    public LocalDate getData() {
        return data;
    }

    /**
     * @brief Imposta la data della fascia oraria.
     * @param data Nuova data da assegnare alla fascia oraria.
     */
    public void setData(LocalDate data) {
        this.data = data;
    }

    /**
     * @brief Restituisce l'orario di inizio della fascia oraria.
     * @return Orario di inizio.
     */
    public LocalTime getOraInizio() {
        return oraInizio;
    }

    /**
     * @brief Imposta l'orario di inizio della fascia oraria.
     * @param oraInizio Nuovo orario di inizio da assegnare.
     */
    public void setOraInizio(LocalTime oraInizio) {
        this.oraInizio = oraInizio;
    }

    /**
     * @brief Restituisce l'orario di fine della fascia oraria.
     * @return Orario di fine.
     */
    public LocalTime getOraFine() {
        return oraFine;
    }

    /**
     * @brief Imposta l'orario di fine della fascia oraria.
     * @param oraFine Nuovo orario di fine da assegnare.
     */
    public void setOraFine(LocalTime oraFine) {
        this.oraFine = oraFine;
    }

    /**
     * @brief Verifica se questa fascia oraria si sovrappone temporalmente con un'altra.
     * @param altra Altra fascia oraria con cui verificare l'eventuale sovrapposizione.
     * @return true se le due fasce orarie si sovrappongono nella stessa data, false altrimenti.
     */
    public boolean siSovrappone(FasciaOraria altra) {
        return false;
    }

    /**
     * @brief Confronta questa fascia oraria con un altro oggetto per verificarne l'uguaglianza.
     * @param o Oggetto da confrontare con la fascia oraria corrente.
     * @return true se gli oggetti rappresentano la stessa fascia oraria, false altrimenti.
     */
    @Override
    public boolean equals(Object o) {
        return false;
    }

    /**
     * @brief Restituisce il codice hash della fascia oraria.
     * @return Valore intero rappresentante l'hash della fascia oraria.
     */
    @Override
    public int hashCode() {
        return 0;
    }

    /**
     * @brief Restituisce una rappresentazione testuale della fascia oraria.
     * @return Stringa descrittiva della fascia oraria.
     */
    @Override
    public String toString() {
        return null;
    }
}
