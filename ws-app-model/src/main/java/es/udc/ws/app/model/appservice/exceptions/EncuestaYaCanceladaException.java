package es.udc.ws.app.model.appservice.exceptions;

public class EncuestaYaCanceladaException extends ModelException {

    private final Long encuestaId;

    public EncuestaYaCanceladaException(Long encuestaId) {
        super("Encuesta con id=\"" + encuestaId + "\" ya estaba cancelada.");
        this.encuestaId = encuestaId;
    }

    public Long getEncuestaId() {
        return encuestaId;
    }
}