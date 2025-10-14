package es.udc.ws.app.model.appservice.exceptions;

public class EncuestaCanceladaException extends ModelException {

    private final Long encuestaId;

    public EncuestaCanceladaException(Long encuestaId) {
        super("Encuesta con id=\"" + encuestaId + "\" ya está cancelada y no se puede responder.");
        this.encuestaId = encuestaId;
    }

    public Long getEncuestaId() {
        return encuestaId;
    }
}