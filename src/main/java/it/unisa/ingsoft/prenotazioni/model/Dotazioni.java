package it.unisa.ingsoft.prenotazioni.model;

/**
 * @brief Enumerazione delle dotazioni tecniche disponibili nelle aule universitarie.
 */
public enum Dotazioni {
    /** Videoproiettore presente in aula. */
    PROIETTORE,

    /** Lavagna interattiva multimediale (LIM). */
    LAVAGNA_INTERATTIVA_MULTIMEDIALE,

    /** Postazione PC riservata al docente. */
    PC_DOCENTE,

    /** Impianto audio con microfono e altoparlanti. */
    IMPIANTO_AUDIO,

    /** Prese di corrente elettrica disponibili per gli studenti. */
    PRESE_STUDENTI
}
