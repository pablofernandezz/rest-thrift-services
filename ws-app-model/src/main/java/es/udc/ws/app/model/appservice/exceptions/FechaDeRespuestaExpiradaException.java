package es.udc.ws.app.model.appservice.exceptions;

public class FechaDeRespuestaExpiradaException extends ModelException{
    private final Long encuestaId;
    private final Long fechaFin;

    public FechaDeRespuestaExpiradaException(Long encuestaId, LocalDateTime fechaFin) {
        super("Encuesta con id=\"" + encuestaId + "\" expiró en la fecha \"" + fechaFin + "\" y no se puede responder.");
        this.encuestaId = encuestaId;
        this.fechaFin = fechaFin;
    }

    public Long getEncuestaId() {
        return encuestaId;
    }

    public LocalDateTime getFechaFin() {
        return fechaFin;
    }
}