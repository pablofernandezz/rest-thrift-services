package es.udc.ws.app.restservice.json;

import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import es.udc.ws.app.model.appservice.exceptions.EncuestaCanceladaException;
import es.udc.ws.app.model.appservice.exceptions.EncuestaYaCanceladaException;
import es.udc.ws.app.model.appservice.exceptions.EncuestaYaExpiradaException;
import es.udc.ws.app.model.appservice.exceptions.FechaDeRespuestaExpiradaException;
import es.udc.ws.app.model.appservice.exceptions.FechaFinInvalidaException;
import es.udc.ws.util.exceptions.InputValidationException;
import es.udc.ws.util.exceptions.InstanceNotFoundException;

public class AppExceptionToJsonConversor {

    public static ObjectNode toInputValidationException(InputValidationException ex) {
        ObjectNode exceptionObject = JsonNodeFactory.instance.objectNode();
        exceptionObject.put("errorType", "InputValidation");
        exceptionObject.put("message", ex.getMessage());
        return exceptionObject;
    }

    public static ObjectNode toInstanceNotFoundException(InstanceNotFoundException ex) {
        ObjectNode exceptionObject = JsonNodeFactory.instance.objectNode();

        exceptionObject.put("errorType", "InstanceNotFound");
        exceptionObject.put("instanceId", (ex.getInstanceId() != null) ? ex.getInstanceId().toString() : null);
        exceptionObject.put("instanceType", ex.getInstanceType().substring(ex.getInstanceType().lastIndexOf('.') + 1));

        return exceptionObject;
    }

    public static ObjectNode toFechaFinInvalidaException(FechaFinInvalidaException ex) {
        ObjectNode exceptionObject = JsonNodeFactory.instance.objectNode();
        exceptionObject.put("errorType", "FechaFinInvalida");
        exceptionObject.put("message", ex.getMessage());
        if (ex.getFechaFin() != null) {
            exceptionObject.put("fechaFin", ex.getFechaFin().toString());
        }
        return exceptionObject;
    }

    public static ObjectNode toEncuestaCanceladaException(EncuestaCanceladaException ex) {
        ObjectNode exceptionObject = JsonNodeFactory.instance.objectNode();
        exceptionObject.put("errorType", "EncuestaCancelada");
        exceptionObject.put("encuestaId", ex.getEncuestaId());
        return exceptionObject;
    }

    public static ObjectNode toEncuestaYaCanceladaException(EncuestaYaCanceladaException ex) {
        ObjectNode exceptionObject = JsonNodeFactory.instance.objectNode();
        exceptionObject.put("errorType", "EncuestaYaCancelada");
        exceptionObject.put("encuestaId", ex.getEncuestaId());
        return exceptionObject;
    }

    public static ObjectNode toEncuestaYaExpiradaException(EncuestaYaExpiradaException ex) {
        ObjectNode exceptionObject = JsonNodeFactory.instance.objectNode();
        exceptionObject.put("errorType", "EncuestaYaExpirada");
        exceptionObject.put("encuestaId", ex.getEncuestaId());
        return exceptionObject;
    }

    public static ObjectNode toFechaDeRespuestaExpiradaException(FechaDeRespuestaExpiradaException ex) {
        ObjectNode exceptionObject = JsonNodeFactory.instance.objectNode();
        exceptionObject.put("errorType", "FechaDeRespuestaExpirada");
        exceptionObject.put("encuestaId", ex.getEncuestaId());
        if (ex.getFechaFin() != null) {
            exceptionObject.put("fechaFin", ex.getFechaFin().toString());
        }
        return exceptionObject;
    }
}