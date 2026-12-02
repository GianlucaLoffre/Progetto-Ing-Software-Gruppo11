/**
 * @file StatoAula.java
 * @brief Stato di agibilità e disponibilità operativa di un'aula dipartimentale.
 *
 * Questa enumerazione definisce gli stati operativi che un'{@link it.unisa.ingsoft.prenotazioni.model.Aula}
 * può assumere nel sistema. Determina se l'aula può essere selezionata e riservata per le prenotazioni,
 * fungendo da vincolo fondamentale per i controlli di integrità di business.
 *
 * @author Gruppo 11
 * @version 1.0
 */
package it.unisa.ingsoft.prenotazioni.model;

public enum StatoAula {

    /**
     * @brief L'aula è pienamente agibile, accessibile e disponibile per essere prenotata.
     */
    DISPONIBILE,

    /**
     * @brief L'aula è temporaneamente non agibile per lavori di manutenzione ordinaria/straordinaria,
     * guasti alle strutture o sanificazione. In questo stato non è possibile registrare nuove prenotazioni.
     */
    IN_MANUTENZIONE
}