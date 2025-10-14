package es.udc.ws.app.model.appservice.exceptions;

public class EncuestaYaExpiradaException extends ModelException {

    private final Long encuestaId;

    public EncuestaYaExpiradaException(Long encuestaId) {
        super("Encuesta con id=\"" + encuestaId + "\" ya expiró y no se puede cancelar.");
        this.encuestaId = encuestaId;
    }

    public Long getEncuestaId() {
        return encuestaId;
    }
}