/**
 * @file TipologiaAttivita.java
 * @brief Categorizzazione delle attività e degli eventi accademici oggetto di prenotazione.
 *
 * Questa enumerazione definisce le diverse tipologie di impiego per le quali è possibile
 * riservare un'aula dipartimentale (didattica frontale, verifiche di profitto, conferenze o altro).
 * Consente di classificare le prenotazioni a fini organizzativi e per la generazione
 * del prospetto orario settimanale.
 *
 * @author Gruppo 11
 * @version 1.0
 */
package it.unisa.ingsoft.prenotazioni.model;

public enum TipologiaAttivita {

    /**
     * @brief Lezione frontale, esercitazione o laboratorio curriculare di un corso universitario.
     */
    LEZIONE,

    /**
     * @brief Prova d'esame di profitto scritta, orale o seduta di laurea.
     */
    ESAME,

    /**
     * @brief Seminario accademico, conferenza, workshop di ricerca o incontro tematico.
     */
    SEMINARIO,

    /**
     * @brief Attività generica non classificata nelle precedenti categorie (es. riunione di dipartimento, assemblea).
     */
    ALTRO
}
