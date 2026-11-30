package it.unisa.ingsoft.prenotazioni.model;

/**
 * @brief Enumerazione delle tipologie di attività per cui è possibile prenotare un'aula.
 */
public enum TipologiaAttivita {
    /** Attività didattica frontale o esercitazione di corso. */
    LEZIONE,

    /** Prova d'esame scritta, orale o verifica di profitto. */
    ESAME,

    /** Evento seminariale, conferenza o incontro tematico. */
    SEMINARIO,

    /** Altra tipologia di attività accademica o istituzionale. */
    ALTRO
}