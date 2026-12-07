/**
 * @file FasciaOraria.java
 * @brief Entità di dominio che modella un intervallo temporale definito da data, ora di inizio e ora di fine.
 *
 * Questa classe incapsula le informazioni cronologiche di un evento o prenotazione, garantendo
 * il rispetto dei vincoli di orario dell'ateneo (apertura ore 08:30 e chiusura ore 18:30)
 * e offrendo la logica di calcolo per rilevare eventuali conflitti o sovrapposizioni temporali.
 * Implementa {@link java.io.Serializable} per supportare la persistenza binaria su disco.
 *
 * @author Gruppo 11
 * @version 1.0
 */
package it.unisa.ingsoft.prenotazioni.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

public class FasciaOraria implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * @brief Orario minimo consentito per l'inizio di una fascia oraria (08:30).
     */
    public static final LocalTime ORA_APERTURA = LocalTime.of(8, 30);

    /**
     * @brief Orario massimo consentito per la fine di una fascia oraria (18:30).
     */
    public static final LocalTime ORA_CHIUSURA = LocalTime.of(18, 30);

    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FORMATO_ORA = DateTimeFormatter.ofPattern("HH:mm");

    /**
     * @brief Data solare in cui è programmata la fascia oraria.
     */
    private LocalDate data;

    /**
     * @brief Orario di inizio della fascia temporale (compreso tra le 08:30 e le 18:30).
     */
    private LocalTime oraInizio;

    /**
     * @brief Orario di conclusione della fascia temporale (compreso tra le 08:30 e le 18:30 e successivo a oraInizio).
     */
    private LocalTime oraFine;

    /**
     * @brief Costruttore completo per l'inizializzazione di un intervallo di fascia oraria.
     *
     * @pre data, oraInizio e oraFine non devono essere nulli;
     *      oraInizio deve essere >= 08:30;
     *      oraFine deve essere <= 18:30;
     *      oraFine deve essere strettamente successiva a oraInizio (oraFine > oraInizio).
     * @post Viene istanziata una fascia oraria valida e coerente.
     *
     * @param[in] data Giorno della prenotazione.
     * @param[in] oraInizio Orario di avvio.
     * @param[in] oraFine Orario di termine.
     * @throws NullPointerException Se uno qualsiasi dei parametri è nullo.
     * @throws IllegalArgumentException Se gli orari non rispettano la finestra 08:30-18:30 o se oraFine <= oraInizio.
     */
    public FasciaOraria(LocalDate data, LocalTime oraInizio, LocalTime oraFine) {
        Objects.requireNonNull(data, "La data non può essere nulla.");
        Objects.requireNonNull(oraInizio, "L'orario di inizio non può essere nullo.");
        Objects.requireNonNull(oraFine, "L'orario di fine non può essere nullo.");

        if (oraInizio.isBefore(ORA_APERTURA) || oraFine.isAfter(ORA_CHIUSURA)) {
            throw new IllegalArgumentException(
                    "Gli orari devono essere compresi nella finestra 08:30 - 18:30.");
        }
        if (!oraFine.isAfter(oraInizio)) {
            throw new IllegalArgumentException(
                    "L'orario di fine deve essere strettamente successivo all'orario di inizio.");
        }

        this.data = data;
        this.oraInizio = oraInizio;
        this.oraFine = oraFine;
    }

    /**
     * @brief Restituisce la data della fascia oraria.
     * @return Oggetto {@link LocalDate} corrispondente al giorno dell'intervallo.
     */
    public LocalDate getData() {
        return data;
    }

    /**
     * @brief Imposta la data della fascia oraria.
     * @pre data non deve essere nulla.
     * @param[in] data Nuova data solare da assegnare.
     * @throws NullPointerException Se la data fornita è nulla.
     */
    public void setData(LocalDate data) {
        Objects.requireNonNull(data, "La data non può essere nulla.");
        this.data = data;
    }

    /**
     * @brief Restituisce l'orario di inizio.
     * @return Oggetto {@link LocalTime} indicante l'inizio della fascia.
     */
    public LocalTime getOraInizio() {
        return oraInizio;
    }

    /**
     * @brief Imposta l'orario di inizio della fascia oraria.
     * @pre oraInizio non deve essere nulla, deve essere >= 08:30 e antecedente a oraFine.
     * @param[in] oraInizio Nuovo orario di inizio.
     * @throws IllegalArgumentException Se l'orario non è valido o incompatibile con oraFine.
     */
    public void setOraInizio(LocalTime oraInizio) {
        if (oraInizio == null || oraInizio.isBefore(ORA_APERTURA) || !oraInizio.isBefore(this.oraFine)) {
            throw new IllegalArgumentException(
                    "L'orario di inizio deve essere >= 08:30 e strettamente antecedente all'orario di fine.");
        }
        this.oraInizio = oraInizio;
    }

    /**
     * @brief Restituisce l'orario di fine.
     * @return Oggetto {@link LocalTime} indicante la conclusione della fascia.
     */
    public LocalTime getOraFine() {
        return oraFine;
    }

    /**
     * @brief Imposta l'orario di fine della fascia oraria.
     * @pre oraFine non deve essere nulla, deve essere <= 18:30 e successiva a oraInizio.
     * @param[in] oraFine Nuovo orario di conclusione.
     * @throws IllegalArgumentException Se l'orario non è valido o incompatibile con oraInizio.
     */
    public void setOraFine(LocalTime oraFine) {
        if (oraFine == null || oraFine.isAfter(ORA_CHIUSURA) || !oraFine.isAfter(this.oraInizio)) {
            throw new IllegalArgumentException(
                    "L'orario di fine deve essere <= 18:30 e strettamente successivo all'orario di inizio.");
        }
        this.oraFine = oraFine;
    }

    /**
     * @brief Verifica se l'intervallo temporale corrente si sovrappone a quello di un'altra fascia oraria.
     *
     * Due fasce orarie sono considerate in conflitto se condividono la medesima data solare e se
     * i rispettivi intervalli orari hanno un'intersezione non nulla. In accordo con il dominio
     * applicativo, l'intervallo è semichiuso a sinistra e aperto a destra [inizio, fine): due fasce
     * consecutive in cui una termina esattamente quando l'altra comincia (es. 10:30-12:30 e 12:30-14:30)
     * non generano sovrapposizione.
     *
     * @pre altra non deve essere nulla.
     * @post Restituisce true se sussiste una sovrapposizione temporale parziale o totale, false altrimenti.
     *
     * @param[in] altra L'altra istanza di {@link FasciaOraria} da verificare.
     * @return true se le fasce orarie si sovrappongono, false altrimenti.
     * @throws NullPointerException Se l'oggetto altra passato come parametro è nullo.
     */
    public boolean siSovrappone(FasciaOraria altra) {
        Objects.requireNonNull(altra, "La fascia oraria da confrontare non può essere nulla.");
        if (!this.data.equals(altra.data)) {
            return false;
        }
        return this.oraInizio.isBefore(altra.oraFine) && altra.oraInizio.isBefore(this.oraFine);
    }

    /**
     * @brief Verifica l'uguaglianza logica tra due fasce orarie.
     *
     * Due istanze sono considerate uguali se e solo se presentano la stessa data,
     * la medesima ora di inizio e la stessa ora di fine.
     *
     * @param[in] o Oggetto da confrontare con l'istanza corrente.
     * @return true se le fasce orarie sono temporalmente identiche, false altrimenti.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        FasciaOraria altra = (FasciaOraria) o;
        return Objects.equals(data, altra.data)
                && Objects.equals(oraInizio, altra.oraInizio)
                && Objects.equals(oraFine, altra.oraFine);
    }

    /**
     * @brief Calcola il codice hash combinando data, orario di inizio e orario di fine.
     * @return Intero rappresentante l'hash code dell'oggetto.
     */
    @Override
    public int hashCode() {
        return Objects.hash(data, oraInizio, oraFine);
    }

    /**
     * @brief Restituisce una rappresentazione in formato testuale della fascia oraria.
     * @return Stringa formattata (es. "dd/MM/yyyy [HH:mm - HH:mm]").
     */
    @Override
    public String toString() {
        return data.format(FORMATO_DATA) + " ["
                + oraInizio.format(FORMATO_ORA) + " - "
                + oraFine.format(FORMATO_ORA) + "]";
    }
}