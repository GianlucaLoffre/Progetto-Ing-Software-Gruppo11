/**
 * @file Dotazioni.java
 * @brief Tipologie di risorse e attrezzature tecnologiche disponibili nelle aule dipartimentali.
 *
 * Questa enumerazione definisce le dotazioni hardware e multimediali che possono essere
 * associate a un'{@link it.unisa.ingsoft.prenotazioni.model.Aula}. Consente la classificazione
 * delle caratteristiche dell'aula e supporta i criteri di ricerca e filtraggio per le prenotazioni.
 *
 * @author Gruppo 11
 * @version 1.0
 */
package it.unisa.ingsoft.prenotazioni.model;

public enum Dotazioni {

    /**
     * @brief Videoproiettore per la proiezione di slide e contenuti multimediali su telo/schermo.
     */
    PROIETTORE,

    /**
     * @brief Lavagna Interattiva Multimediale (LIM) o schermo touch digitale per la didattica interattiva.
     */
    LAVAGNA_INTERATTIVA_MULTIMEDIALE,

    /**
     * @brief Postazione PC desktop dedicata a uso esclusivo del docente o relatore.
     */
    PC_DOCENTE,

    /**
     * @brief Sistema di amplificazione sonora con microfoni e diffusori ambientali.
     */
    IMPIANTO_AUDIO,

    /**
     * @brief Prese di alimentazione elettrica o USB distribuite sui banchi per i dispositivi degli studenti.
     */
    PRESE_STUDENTI
}