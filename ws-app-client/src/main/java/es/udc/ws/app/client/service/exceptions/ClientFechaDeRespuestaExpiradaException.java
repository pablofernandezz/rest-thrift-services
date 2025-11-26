package es.udc.ws.app.client.service.exceptions;

public class ClientFechaDeRespuestaExpiradaException extends Exception {

    private final Long encuestaId;
    private final String fechaFin;

    public ClientFechaDeRespuestaExpiradaException(Long encuestaId, String fechaFin) {
        super("Encuesta con id=\"" + encuestaId + "\" expiró en la fecha \"" + fechaFin + "\" y no se puede responder.");
        this.encuestaId = encuestaId;
        this.fechaFin = fechaFin;
    }

    public Long getEncuestaId() {
        return encuestaId;
    }

    public String getFechaFin() {
        return fechaFin;
    }
}