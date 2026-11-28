package it.unisa.ingsoft.prenotazioni.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;

public class FasciaOraria implements Serializable {

    private static final long serialVersionUID = 1L;

    private LocalDate data;
    private LocalTime oraInizio;
    private LocalTime oraFine;

    public FasciaOraria(LocalDate data, LocalTime oraInizio, LocalTime oraFine) {
        this.data = data;
        this.oraInizio = oraInizio;
        this.oraFine = oraFine;
    }

    public LocalDate getData() {
        return data;
    }

    public void setData(LocalDate data) {
        this.data = data;
    }

    public LocalTime getOraInizio() {
        return oraInizio;
    }

    public void setOraInizio(LocalTime oraInizio) {
        this.oraInizio = oraInizio;
    }

    public LocalTime getOraFine() {
        return oraFine;
    }

    public void setOraFine(LocalTime oraFine) {
        this.oraFine = oraFine;
    }

    public boolean siSovrappone(FasciaOraria altra) {
        return false;
    }

    @Override
    public boolean equals(Object o) {
        return false;
    }

    @Override
    public int hashCode() {
        return 0;
    }

    @Override
    public String toString() {
        return null;
    }
}
