package es.udc.ws.app.model.appservice.exceptions;

import java.time.LocalDateTime;

public class FechaFinInvalidaException extends ModelException {

    private final LocalDateTime fechaFin;

    public FechaFinInvalidaException(LocalDateTime fechaFin) {
        super("La fecha de fin \"" + fechaFin + "\" debe ser una fecha futura.");
        this.fechaFin = fechaFin;
    }

    public LocalDateTime getFechaFin() {
        return fechaFin;
    }
}