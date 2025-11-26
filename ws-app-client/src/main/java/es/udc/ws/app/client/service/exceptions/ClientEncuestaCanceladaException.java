package es.udc.ws.app.client.service.exceptions;

public class ClientEncuestaCanceladaException extends Exception {

    private final Long encuestaId;

    public ClientEncuestaCanceladaException(Long encuestaId) {
        super("Encuesta con id=\"" + encuestaId + "\" ya está cancelada y no se puede responder.");
        this.encuestaId = encuestaId;
    }

    public Long getEncuestaId() {
        return encuestaId;
    }
}