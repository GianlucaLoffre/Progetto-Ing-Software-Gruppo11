package it.unisa.ingsoft.prenotazioni.model;

/**
 * @brief Enumerazione dei possibili stati operativi di un'aula universitaria.
 */
public enum StatoAula {
    /** L'aula è agibile e regolarmente disponibile per le prenotazioni. */
    DISPONIBILE,

    /** L'aula è temporaneamente non disponibile per interventi di manutenzione. */
    IN_MANUTENZIONE
}