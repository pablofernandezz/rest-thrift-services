package es.udc.ws.app.client.service.exceptions;

public class ClientEncuestaYaCanceladaException extends Exception {

    private final Long encuestaId;

    public ClientEncuestaYaCanceladaException(Long encuestaId) {
        super("Encuesta con id=\"" + encuestaId + "\" ya estaba cancelada.");
        this.encuestaId = encuestaId;
    }

    public Long getEncuestaId() {
        return encuestaId;
    }
}