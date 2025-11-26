package es.udc.ws.app.client.service.exceptions;

public class ClientEncuestaYaExpiradaException extends Exception {

    private final Long encuestaId;

    public ClientEncuestaYaExpiradaException(Long encuestaId) {
        super("Encuesta con id=\"" + encuestaId + "\" ya expiró y no se puede cancelar.");
        this.encuestaId = encuestaId;
    }

    public Long getEncuestaId() {
        return encuestaId;
    }
}