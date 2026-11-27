package it.unisa.ingsoft.prenotazioni.model;

import it.unisa.ingsoft.prenotazioni.persistence.ArchivioDAO;

public class GestorePrenotazioni implements ServizioDipartimento {
    private final ArchivioDAO archivio;

    public GestorePrenotazioni(ArchivioDAO archivio) {
        this.archivio = archivio;
    }
}
